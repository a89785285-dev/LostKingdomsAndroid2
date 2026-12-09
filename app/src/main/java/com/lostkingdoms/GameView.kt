package com.lostkingdoms
import android.content.Context
import android.opengl.GLSurfaceView
class GameView(context: Context) : GLSurfaceView(context) {
    private val gameRenderer = GameRenderer()
    init {
        setEGLContextClientVersion(3)
        setRenderer(gameRenderer)
        renderMode = RENDERMODE_CONTINUOUSLY
        preserveEGLContextOnPause = true
    }
    fun setMovement(x: Float, y: Float) { gameRenderer.setMovement(x, y) }
}
