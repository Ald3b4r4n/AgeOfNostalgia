package io.github.ald3b4r4n.nostalgia.core

import java.io.Closeable
import java.io.File
import java.io.IOException
import java.io.RandomAccessFile

/**
 * Imagem de CD (ISO, BIN/CUE, IMG, B6I do BlindWrite, MDF...) lida como ISO 9660.
 *
 * Não depende do formato do arquivo: procura o descritor de volume primário ("CD001")
 * no setor 16 com cada combinação conhecida de tamanho de setor (2048 ou 2352 bruto),
 * deslocamento dos dados do usuário (Mode 1 = 16, Mode 2 = 24) e pregap (0 ou 150
 * setores, como nas imagens BlindWrite). Assim aceita qualquer cópia fiel do CD.
 */
class DiscImage private constructor(
    private val raf: RandomAccessFile,
    private val sectorSize: Int,
    private val dataOffset: Int,
    private val gap: Long,
) : Closeable {

    data class Entry(val path: String, val isDirectory: Boolean, val lba: Long, val size: Long)

    val volumeId: String
    private val rootLba: Long
    private val rootSize: Long

    init {
        val pvd = read(16, 2048)
        volumeId = String(pvd, 40, 32, Charsets.ISO_8859_1).trim { it <= ' ' }
        rootLba = u32(pvd, 156 + 2)
        rootSize = u32(pvd, 156 + 10)
    }

    /** Todos os arquivos e pastas do disco, com caminhos separados por "/". */
    fun entries(): List<Entry> {
        val out = mutableListOf<Entry>()
        walk(rootLba, rootSize, "", out, 0)
        return out
    }

    private fun walk(lba: Long, size: Long, prefix: String, out: MutableList<Entry>, depth: Int) {
        if (depth > 32) throw IOException(tr("Estrutura de pastas inválida no disco", "Estructura de carpetas no válida en el disco", "Invalid folder structure on the disc"))
        val data = read(lba, size.toInt())
        var p = 0
        while (p < data.size) {
            val len = data[p].toInt() and 0xFF
            if (len == 0) {
                p = (p / 2048 + 1) * 2048
                continue
            }
            if (p + len > data.size) break
            val nameLen = data[p + 32].toInt() and 0xFF
            val raw = String(data, p + 33, nameLen, Charsets.ISO_8859_1)
            if (!(nameLen == 1 && (raw[0] == '\u0000' || raw[0] == '\u0001'))) {
                val name = raw.substringBefore(';').trimEnd('.')
                val entryLba = u32(data, p + 2)
                val entrySize = u32(data, p + 10)
                val dir = (data[p + 25].toInt() and 2) != 0
                val path = if (prefix.isEmpty()) name else "$prefix/$name"
                safeName(name)
                out += Entry(path, dir, entryLba, entrySize)
                if (dir) walk(entryLba, entrySize, path, out, depth + 1)
            }
            p += len
        }
    }

    /**
     * Extrai o disco inteiro para [target], informando o progresso em bytes.
     * Os nomes ficam como no CD (maiúsculas), como o OpenAoK espera.
     */
    fun extractAll(
        target: File,
        include: (Entry) -> Boolean = { true },
        isCancelled: () -> Boolean = { false },
        onProgress: (done: Long, total: Long) -> Unit = { _, _ -> },
    ) {
        val all = entries().filter(include)
        val total = all.filterNot { it.isDirectory }.sumOf { it.size }
        var done = 0L
        target.mkdirs()
        val root = target.canonicalFile
        for (e in all) {
            if (isCancelled()) throw InterruptedException("Cancelado")
            val out = File(root, e.path)
            if (!out.canonicalPath.startsWith(root.path)) throw IOException(tr("Caminho inválido no disco: ${e.path}", "Ruta no válida en el disco: ${e.path}", "Invalid path on the disc: ${e.path}"))
            if (e.isDirectory) {
                out.mkdirs()
                continue
            }
            out.parentFile?.mkdirs()
            out.outputStream().buffered(1 shl 20).use { os ->
                var remaining = e.size
                var lba = e.lba
                val chunkSectors = 256
                while (remaining > 0) {
                    if (isCancelled()) throw InterruptedException("Cancelado")
                    val n = minOf(remaining, chunkSectors * 2048L).toInt()
                    os.write(read(lba, n))
                    lba += chunkSectors
                    remaining -= n
                    done += n
                    onProgress(done, total)
                }
            }
        }
        onProgress(total, total)
    }

    /** Lê [length] bytes de dados a partir do setor lógico [lba]. */
    private fun read(lba: Long, length: Int): ByteArray {
        val out = ByteArray(length)
        if (sectorSize == 2048) {
            raf.seek((lba + gap) * 2048)
            raf.readFully(out)
            return out
        }
        var pos = 0
        var sector = lba
        while (pos < length) {
            val n = minOf(2048, length - pos)
            raf.seek((sector + gap) * sectorSize + dataOffset)
            raf.readFully(out, pos, n)
            pos += n
            sector++
        }
        return out
    }

    override fun close() = raf.close()

    companion object {
        private val LAYOUTS = listOf(
            Triple(2048, 0, 0L),
            Triple(2352, 16, 0L),
            Triple(2352, 24, 0L),
            Triple(2352, 16, 150L),
            Triple(2352, 24, 150L),
            Triple(2048, 0, 150L),
            Triple(2336, 8, 0L),
        )

        /** Abre [file] descobrindo o layout dos setores; lança IOException se não for um CD de dados. */
        fun open(file: File): DiscImage {
            val raf = RandomAccessFile(file, "r")
            try {
                val sig = ByteArray(6)
                for ((size, offset, gap) in LAYOUTS) {
                    val pos = (16 + gap) * size + offset
                    if (pos + 6 > raf.length()) continue
                    raf.seek(pos)
                    raf.readFully(sig)
                    if (sig[0].toInt() == 1 && String(sig, 1, 5, Charsets.US_ASCII) == "CD001") {
                        return DiscImage(raf, size, offset, gap)
                    }
                }
            } catch (e: Exception) {
                raf.close()
                throw e
            }
            raf.close()
            throw IOException(tr("Não encontrei um sistema de arquivos ISO 9660 em ${file.name}", "No se encontró un sistema de archivos ISO 9660 en ${file.name}", "No ISO 9660 file system found in ${file.name}"))
        }

        private fun u32(b: ByteArray, at: Int): Long =
            (b[at].toLong() and 0xFF) or ((b[at + 1].toLong() and 0xFF) shl 8) or
                ((b[at + 2].toLong() and 0xFF) shl 16) or ((b[at + 3].toLong() and 0xFF) shl 24)

        private fun safeName(name: String) {
            if (name.isEmpty() || name == "." || name == ".." || '/' in name || '\\' in name || ':' in name) {
                throw IOException(tr("Nome de arquivo inválido no disco: $name", "Nombre de archivo no válido en el disco: $name", "Invalid file name on the disc: $name"))
            }
        }

        /** Extensões que o importador aceita como imagem de disco. */
        val EXTENSIONS = setOf("iso", "bin", "img", "b6i", "mdf", "nrg", "ccd", "b5i")
    }
}
