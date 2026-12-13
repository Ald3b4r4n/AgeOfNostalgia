package io.github.ald3b4r4n.nostalgia.core

import java.util.Locale

/** Idiomas do launcher. O jogo em si fica no idioma do CD. */
enum class Language(val code: String, val label: String) {
    PT_BR("pt-BR", "Português (Brasil)"),
    ES("es", "Español"),
    EN("en", "English");

    companion object {
        fun fromCode(code: String?): Language? = entries.firstOrNull { it.code.equals(code, ignoreCase = true) }

        /** O idioma do sistema: português, espanhol ou, nos demais casos, inglês. */
        fun system(): Language = when (Locale.getDefault().language) {
            "pt" -> PT_BR
            "es" -> ES
            else -> EN
        }
    }
}

/**
 * Idioma atual do launcher. Cada processo (launcher, preparo e jogo no Android)
 * o carrega das configurações ao criar [Settings].
 */
object I18n {
    @Volatile
    var language: Language = Language.system()
}

/** O texto no idioma atual: [pt] em português do Brasil, [es] em espanhol, [en] em inglês. */
fun tr(pt: String, es: String, en: String): String = when (I18n.language) {
    Language.PT_BR -> pt
    Language.ES -> es
    Language.EN -> en
}
