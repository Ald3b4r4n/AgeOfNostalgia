package io.github.ald3b4r4n.nostalgia.core

import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CoreTest {

    /** Monta uma ISO mínima (2048 bytes por setor) com GAME/A.TXT. */
    private fun tinyIso(rawSectors: Boolean, gap: Int): File {
        val sectors = 24
        val data = ByteArray(sectors * 2048)
        fun dirRecord(name: ByteArray, lba: Int, size: Int, dir: Boolean): ByteArray {
            val len = 33 + name.size + (if (name.size % 2 == 0) 1 else 0)
            val r = ByteArray(len)
            r[0] = len.toByte()
            for (i in 0..3) { r[2 + i] = (lba shr (8 * i)).toByte(); r[10 + i] = (size shr (8 * i)).toByte() }
            r[25] = if (dir) 2 else 0
            r[32] = name.size.toByte()
            name.copyInto(r, 33)
            return r
        }
        val pvd = 16 * 2048
        data[pvd] = 1
        "CD001".toByteArray().copyInto(data, pvd + 1)
        "TESTE".toByteArray().copyInto(data, pvd + 40)
        dirRecord(byteArrayOf(0), 18, 2048, true).copyInto(data, pvd + 156)
        // raiz (setor 18): ".", "..", GAME
        var p = 18 * 2048
        for (r in listOf(dirRecord(byteArrayOf(0), 18, 2048, true), dirRecord(byteArrayOf(1), 18, 2048, true),
            dirRecord("GAME".toByteArray(), 19, 2048, true))) { r.copyInto(data, p); p += r.size }
        p = 19 * 2048
        for (r in listOf(dirRecord(byteArrayOf(0), 19, 2048, true), dirRecord(byteArrayOf(1), 18, 2048, true),
            dirRecord("A.TXT;1".toByteArray(), 20, 5, false))) { r.copyInto(data, p); p += r.size }
        "OLA!!".toByteArray().copyInto(data, 20 * 2048)

        val out = Files.createTempFile("disc", ".img").toFile()
        out.outputStream().use { os ->
            repeat(gap) { os.write(ByteArray(if (rawSectors) 2352 else 2048)) }
            for (s in 0 until sectors) {
                if (rawSectors) {
                    os.write(ByteArray(16)); os.write(data, s * 2048, 2048); os.write(ByteArray(288))
                } else os.write(data, s * 2048, 2048)
            }
        }
        return out
    }

    @Test
    fun readsPlainAndRawImages() {
        for ((raw, gap) in listOf(false to 0, true to 0, true to 150)) {
            val img = tinyIso(raw, gap)
            val target = Files.createTempDirectory("out").toFile()
            DiscImage.open(img).use { disc ->
                assertEquals("TESTE", disc.volumeId)
                assertEquals(listOf("GAME", "GAME/A.TXT"), disc.entries().map { it.path })
                disc.extractAll(target)
            }
            assertEquals("OLA!!", File(target, "GAME/A.TXT").readText())
            target.deleteRecursively(); img.delete()
        }
    }

    @Test
    fun realImageWhenGiven() {
        val path = System.getProperty("nostalgia.testImage") ?: return
        DiscImage.open(File(path)).use { disc ->
            val names = disc.entries().map { it.path }
            assertTrue("GAME/EMPIRES2.CAB" in names)
            assertTrue("GAME/DATA/EMPIRES2.DAT" in names)
        }
    }

    @Test
    fun quickGameArguments() {
        val args = LaunchOptions(quickGame = true, map = "Islands", cheats = true).arguments(desktop = true)
        assertTrue(args.containsAll(listOf("--game", "--map", "Islands", "--cheats", "--fullscreen")))
        val load = LaunchOptions(load = "x.gam").arguments(desktop = false)
        assertEquals(listOf("--load", "x.gam"), load.take(2))
        assertTrue("--fullscreen" !in load)
    }

    @Test
    fun manifestAndSnapshots() {
        val items = DataPackage.parseManifest("0a1b2c3d 12 assets/a.txt\nlixo\n")
        assertEquals(1, items.size)
        assertEquals(0x0a1b2c3dL, items[0].crc)
        val dir = Files.createTempDirectory("saves").toFile()
        File(dir, "Partida.gam").writeText("save")
        val mgr = SaveManager(dir)
        val snap = mgr.snapshot(mgr.saves().single())
        assertEquals(1, mgr.snapshots().size)
        val restored = mgr.restore(snap)
        assertEquals("save", restored.readText())
        assertEquals(2, mgr.saves().size)
        dir.deleteRecursively()
    }

    @Test
    fun allCheatsAreKnownToTheEngine() {
        assertEquals(13, Cheats.all.size)
        assertTrue(Cheats.all.all { it.code == it.code.lowercase() })
    }
}
