package com.lostkingdoms

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var gameView: GameView
    private lateinit var touchOverlay: TouchOverlay

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility =
            (View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
        val root = FrameLayout(this)
        gameView = GameView(this)
        root.addView(gameView, FrameLayout.LayoutParams(-1, -1))
        touchOverlay = TouchOverlay(this) { x, y -> gameView.setMovement(x, y) }
        root.addView(touchOverlay, FrameLayout.LayoutParams(-1, -1))
        val title = TextView(this).apply {
            text = "LOST KINGDOMS  •  الجزيرة الأولى"
            textSize = 15f
            setTextColor(0xFFFFFFFF.toInt())
            setShadowLayer(5f, 1f, 2f, 0xFF000000.toInt())
            setPadding(22, 18, 22, 18)
        }
        root.addView(title, FrameLayout.LayoutParams(-2, -2, Gravity.TOP or Gravity.START))
        setContentView(root)
    }
    override fun onPause() { super.onPause(); gameView.onPause() }
    override fun onResume() {
        super.onResume()
        if (::gameView.isInitialized) gameView.onResume()
    }
}
