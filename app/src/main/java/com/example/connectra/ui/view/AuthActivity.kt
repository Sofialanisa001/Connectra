package com.example.connectra.ui.view

import android.content.Context
import android.graphics.Rect
import android.os.Bundle
import android.view.MotionEvent
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.connectra.R
import kotlin.math.abs
import androidx.appcompat.app.AppCompatDelegate


class AuthActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_auth)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.nav_host_fragment)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Forzar siempre modo claro
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
    }

    private var startX: Float = 0f
    private var startY: Float = 0f

    // in pixels. if the finger moves more than 20px, it's a movement
    private val CLICK_ACTION_THRESHOLD = 20

    override fun dispatchTouchEvent(event: MotionEvent?): Boolean {
        if (event != null) {
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    // save the coordinates when the user touches the screen
                    startX = event.x
                    startY = event.y
                }
                MotionEvent.ACTION_UP -> {
                    // when the user lifts the finger, check if it's a click or a movement
                    val endX = event.x
                    val endY = event.y

                    // if the distance is less than 20px, it's a click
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