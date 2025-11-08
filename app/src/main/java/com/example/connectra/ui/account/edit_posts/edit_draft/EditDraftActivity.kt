package com.example.connectra.ui.account.edit_posts.edit_draft

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.WindowCompat
import com.example.connectra.R
import android.content.Context
import android.graphics.Rect
import android.view.MotionEvent
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import kotlin.math.abs

class EditDraftActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Forzar siempre modo claro
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)

        super.onCreate(savedInstanceState)

        // Hace que el contenido respete los bordes del sistema (reloj, barra de navegación)
        WindowCompat.setDecorFitsSystemWindows(window, true)

        setContentView(R.layout.activity_edit_draft)

        if (savedInstanceState == null) {
            val fragment = EditDraftFragment()

            fragment.arguments = intent.extras

            supportFragmentManager.beginTransaction()
                .replace(R.id.editDraftContainer, fragment)
                .commit()
        }

    }

    private var startX: Float = 0f
    private var startY: Float = 0f
    private val CLICK_ACTION_THRESHOLD = 20

    override fun dispatchTouchEvent(event: MotionEvent?): Boolean {
        if (event != null) {
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = event.x
                    startY = event.y
                }
                MotionEvent.ACTION_UP -> {
                    val endX = event.x
                    val endY = event.y

                    if (isAClick(startX, endX, startY, endY)) {
                        val v = currentFocus
                        if (v is EditText) {
                            val outRect = Rect()
                            v.getGlobalVisibleRect(outRect)
                            if (!outRect.contains(event.rawX.toInt(), event.rawY.toInt())) {
                                v.clearFocus()
                                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                                imm.hideSoftInputFromWindow(v.windowToken, 0)
                            }
                        }
                    }
                }
            }
        }
        return super.dispatchTouchEvent(event)
    }

    private fun isAClick(startX: Float, endX: Float, startY: Float, endY: Float): Boolean {
        val deltaX = abs(startX - endX)
        val deltaY = abs(startY - endY)
        return deltaX < CLICK_ACTION_THRESHOLD && deltaY < CLICK_ACTION_THRESHOLD
    }

}