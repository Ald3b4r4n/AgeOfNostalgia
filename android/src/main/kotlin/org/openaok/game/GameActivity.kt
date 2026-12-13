package org.openaok.game

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.hardware.input.InputManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.FrameLayout
import android.widget.PopupMenu
import android.widget.TextView
import android.window.OnBackInvokedDispatcher
import io.github.ald3b4r4n.nostalgia.core.Cheats
import org.libsdl.app.SDLActivity
import kotlin.math.abs
import kotlin.system.exitProcess

/**
 * O jogo: a atividade do SDL rodando o motor (libmain.so) sobre a libSDL2.so.
 *
 * Fica no pacote org.openaok.game porque o motor exporta a função JNI
 * Java_org_openaok_game_GameActivity_nativeMouseAttached para esta classe.
 *
 * Além do que o motor já faz no toque (tocar = clique, segurar = clique direito,
 * arrastar = seleção, dois dedos = rolar, pinça = zoom), o Age of Nostalgia põe um
 * botão flutuante (⚜) que pode ser arrastado pela borda e abre o menu rápido:
 * cheats (digitados no chat pelo app), teclado e Esc.
 */
class GameActivity : SDLActivity(), InputManager.InputDeviceListener {

    private val handler = Handler(Looper.getMainLooper())

    override fun getLibraries(): Array<String> = arrayOf("SDL2", "main")

    override fun getArguments(): Array<String> = intent?.getStringArrayExtra(EXTRA_ARGS) ?: emptyArray()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        intent?.getStringExtra(EXTRA_SCALE)?.let { runCatching { nativeSetenv("SDL_RENDER_SCALE_QUALITY", it) } }
        if (Build.VERSION.SDK_INT >= 33) {
            onBackInvokedDispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT) {
                pressKey(KeyEvent.KEYCODE_BACK)
            }
        }
        handler.post { addQuickButton() }
    }

    override fun onDestroy() {
        super.onDestroy()
        // O processo termina com o jogo: a próxima partida carrega tudo de novo.
        exitProcess(0)
    }

    override fun onResume() {
        super.onResume()
        inputs().registerInputDeviceListener(this, null)
        reportMouse()
    }

    override fun onPause() {
        inputs().unregisterInputDeviceListener(this)
        super.onPause()
    }

    override fun onInputDeviceAdded(id: Int) = reportMouse()
    override fun onInputDeviceRemoved(id: Int) = reportMouse()
    override fun onInputDeviceChanged(id: Int) = reportMouse()

    private fun inputs() = getSystemService(Context.INPUT_SERVICE) as InputManager

    private fun reportMouse() {
        val mouse = InputDevice.getDeviceIds().any { id ->
            InputDevice.getDevice(id)?.let { !it.isVirtual && it.supportsSource(InputDevice.SOURCE_MOUSE) } == true
        }
        try {
            nativeMouseAttached(mouse)
        } catch (_: UnsatisfiedLinkError) {
        }
    }

    // ---------------------------------------------------------------- menu rápido

    private fun addQuickButton() {
        val layout = mLayout ?: return
        val density = resources.displayMetrics.density
        val size = (48 * density).toInt()
        val button = TextView(this).apply {
            text = "⚜"
            textSize = 22f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(246, 217, 142))
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.argb(170, 22, 34, 63))
                setStroke((2 * density).toInt(), Color.rgb(224, 176, 84))
            }
            alpha = 0.85f
            contentDescription = "Menu rápido"
        }
        val params = FrameLayout.LayoutParams(size, size).apply {
            leftMargin = (12 * density).toInt()
            topMargin = (resources.displayMetrics.heightPixels * 0.42f).toInt()
        }
        if (layout is FrameLayout) layout.addView(button, params) else layout.addView(button, ViewGroup.LayoutParams(size, size))

        // Arrastar move o botão (para não tampar o jogo); tocar abre o menu.
        var downX = 0f
        var downY = 0f
        var startX = 0f
        var startY = 0f
        var moved = false
        button.setOnTouchListener { v, e ->
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = e.rawX; downY = e.rawY; startX = v.x; startY = v.y; moved = false
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = e.rawX - downX
                    val dy = e.rawY - downY
                    if (abs(dx) + abs(dy) > 12 * density) moved = true
                    if (moved) {
                        v.x = (startX + dx).coerceIn(0f, (layout.width - v.width).toFloat())
                        v.y = (startY + dy).coerceIn(0f, (layout.height - v.height).toFloat())
                    }
                }
                MotionEvent.ACTION_UP -> if (!moved) showMenu(v)
            }
            true
        }
    }

    private fun showMenu(anchor: View) {
        val menu = PopupMenu(this, anchor)
        val cheats = menu.menu.addSubMenu("Cheats")
        Cheats.all.forEachIndexed { i, c -> cheats.add(1, 100 + i, i, "${c.title}  ·  ${c.code}") }
        menu.menu.add(0, 1, 1, "Teclado")
        menu.menu.add(0, 3, 3, "Esc (fechar menus e chat)")
        menu.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                1 -> toggleKeyboard()
                3 -> pressKey(KeyEvent.KEYCODE_ESCAPE)
                in 100 until 100 + Cheats.all.size -> typeCheat(Cheats.all[item.itemId - 100].code)
                else -> return@setOnMenuItemClickListener false
            }
            true
        }
        menu.show()
    }

    /** Abre o chat (Enter), digita o código e envia (Enter), como o jogador faria. */
    private fun typeCheat(code: String) {
        pressKey(KeyEvent.KEYCODE_ENTER)
        handler.postDelayed({
            runCatching { org.libsdl.app.NostalgiaInput.commitText(code) }
        }, 250)
        handler.postDelayed({ pressKey(KeyEvent.KEYCODE_ENTER) }, 500)
        handler.postDelayed({ hideKeyboard() }, 650)
    }

    private fun pressKey(code: Int) {
        onNativeKeyDown(code)
        onNativeKeyUp(code)
    }

    private fun toggleKeyboard() {
        val imm = getSystemService(InputMethodManager::class.java)
        val view = mSurface ?: return
        view.requestFocus()
        @Suppress("DEPRECATION")
        imm.toggleSoftInput(InputMethodManager.SHOW_FORCED, 0)
    }

    private fun hideKeyboard() {
        val imm = getSystemService(InputMethodManager::class.java)
        mSurface?.let { imm.hideSoftInputFromWindow(it.windowToken, 0) }
    }

    companion object {
        const val EXTRA_ARGS = "args"
        const val EXTRA_SCALE = "scale"

        @JvmStatic
        private external fun nativeMouseAttached(attached: Boolean)
    }
}
