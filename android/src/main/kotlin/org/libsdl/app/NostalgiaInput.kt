package org.libsdl.app

/** Acesso ao SDLInputConnection (privado do pacote) para digitar texto no jogo. */
object NostalgiaInput {
    fun commitText(text: String) = SDLInputConnection.nativeCommitText(text, 1)
}
