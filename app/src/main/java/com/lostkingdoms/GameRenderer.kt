package com.lostkingdoms

import android.opengl.GLES30
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin

class GameRenderer : GLSurfaceView.Renderer {
    private var program = 0
    private var positionHandle = 0
    private var colorHandle = 0
    private var mvpHandle = 0
    private var tintHandle = 0
    private val projection = FloatArray(16)
    private val view = FloatArray(16)
    private val model = FloatArray(16)
    private val mvp = FloatArray(16)
    private var moveX = 0f
    private var moveY = 0f
    private var playerX = 0f
    private var playerZ = 0f
    private var angle = 0f
    private lateinit var vertexBuffer: FloatBuffer
    private val cubeVertices = makeCube()

    @Synchronized fun setMovement(x: Float, y: Float) {
        moveX = x.coerceIn(-1f, 1f)
        moveY = y.coerceIn(-1f, 1f)
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES30.glClearColor(0.48f, 0.72f, 0.88f, 1f)
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        val vertexShader = compileShader(GLES30.GL_VERTEX_SHADER, VERTEX_SHADER)
        val fragmentShader = compileShader(GLES30.GL_FRAGMENT_SHADER, FRAGMENT_SHADER)
        program = GLES30.glCreateProgram()
        GLES30.glAttachShader(program, vertexShader)
        GLES30.glAttachShader(program, fragmentShader)
        GLES30.glLinkProgram(program)
        val status = IntArray(1)
        GLES30.glGetProgramiv(program, GLES30.GL_LINK_STATUS, status, 0)
        if (status[0] == 0) {
            val log = GLES30.glGetProgramInfoLog(program)
            GLES30.glDeleteProgram(program)
            throw RuntimeException("Shader link failed: $log")
        }
        positionHandle = GLES30.glGetAttribLocation(program, "aPosition")
        colorHandle = GLES30.glGetAttribLocation(program, "aColor")
        mvpHandle = GLES30.glGetUniformLocation(program, "uMvp")
        tintHandle = GLES30.glGetUniformLocation(program, "uTint")
        vertexBuffer = ByteBuffer.allocateDirect(cubeVertices.size * 4)
            .order(ByteOrder.nativeOrder()).asFloatBuffer()
        vertexBuffer.put(cubeVertices).position(0)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES30.glViewport(0, 0, width, height)
        val ratio = width.toFloat() / height.coerceAtLeast(1)
        Matrix.perspectiveM(projection, 0, 58f, ratio, 0.1f, 150f)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)
        synchronized(this) {
            playerX += moveX * 0.045f
            playerZ += moveY * 0.045f
            if (moveX != 0f || moveY != 0f) angle = kotlin.math.atan2(moveX, moveY)
        }
        val camX = playerX + sin(angle) * 5.5f
        val camZ = playerZ + cos(angle) * 5.5f + 7.0f
        Matrix.setLookAtM(view, 0, camX, 4.2f, camZ, playerX, 0.8f, playerZ, 0f, 1f, 0f)
        GLES30.glUseProgram(program)
        drawCube(0f, -0.65f, 0f, 18f, 0.5f, 18f, 0.28f, 0.55f, 0.25f)
        drawCube(0f, -0.82f, 8.8f, 18f, 0.18f, 3.5f, 0.78f, 0.68f, 0.43f)
        drawCube(0f, -1.15f, -12f, 60f, 0.12f, 30f, 0.12f, 0.42f, 0.68f)
        drawCube(-22f, -1.15f, 0f, 30f, 0.12f, 60f, 0.12f, 0.42f, 0.68f)
        drawCube(22f, -1.15f, 0f, 30f, 0.12f, 60f, 0.12f, 0.42f, 0.68f)
        drawCube(-3.5f, 0.15f, -2.8f, 2.8f, 1.8f, 2.5f, 0.48f, 0.27f, 0.13f)
        drawCube(-3.5f, 2.05f, -2.8f, 3.2f, 0.35f, 2.9f, 0.28f, 0.12f, 0.08f)
        for (i in 0 until 12) {
            val x = (i % 4) * 4.2f - 7.5f
            val z = (i / 4) * -4.0f - 4.0f
            drawCube(x, 0.25f, z, 0.45f, 1.5f, 0.45f, 0.35f, 0.20f, 0.10f)
            drawCube(x, 1.8f, z, 2.2f, 2.0f, 2.2f, 0.12f, 0.38f, 0.16f)
        }
        drawCube(playerX, 0.45f, playerZ, 0.65f, 1.35f, 0.45f, 0.12f, 0.30f, 0.75f)
        drawCube(playerX, 1.25f, playerZ, 0.48f, 0.48f, 0.48f, 0.78f, 0.58f, 0.40f)
    }

    private fun drawCube(x: Float, y: Float, z: Float, sx: Float, sy: Float, sz: Float,
                         r: Float, g: Float, b: Float) {
        Matrix.setIdentityM(model, 0)
        Matrix.translateM(model, 0, x, y, z)
        Matrix.scaleM(model, 0, sx, sy, sz)
        val mv = FloatArray(16)
        Matrix.multiplyMM(mv, 0, view, 0, model, 0)
        Matrix.multiplyMM(mvp, 0, projection, 0, mv, 0)
        GLES30.glUniformMatrix4fv(mvpHandle, 1, false, mvp, 0)
        GLES30.glUniform3f(tintHandle, r, g, b)
        vertexBuffer.position(0)
        GLES30.glEnableVertexAttribArray(positionHandle)
        GLES30.glVertexAttribPointer(positionHandle, 3, GLES30.GL_FLOAT, false, 6 * 4, vertexBuffer)
        vertexBuffer.position(3)
        GLES30.glEnableVertexAttribArray(colorHandle)
        GLES30.glVertexAttribPointer(colorHandle, 3, GLES30.GL_FLOAT, false, 6 * 4, vertexBuffer)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, 36)
    }

    private fun compileShader(type: Int, source: String): Int {
        val shader = GLES30.glCreateShader(type)
        GLES30.glShaderSource(shader, source)
        GLES30.glCompileShader(shader)
        val status = IntArray(1)
        GLES30.glGetShaderiv(shader, GLES30.GL_COMPILE_STATUS, status, 0)
        if (status[0] == 0) throw RuntimeException("Shader compile failed: " + GLES30.glGetShaderInfoLog(shader))
        return shader
    }

    private fun makeCube(): FloatArray {
        val p = floatArrayOf(
            -0.5f,-0.5f, 0.5f,  0.5f,-0.5f, 0.5f,  0.5f,0.5f,0.5f,  -0.5f,-0.5f,0.5f,  0.5f,0.5f,0.5f,  -0.5f,0.5f,0.5f,
            0.5f,-0.5f,-0.5f, -0.5f,-0.5f,-0.5f, -0.5f,0.5f,-0.5f, 0.5f,-0.5f,-0.5f, -0.5f,0.5f,-0.5f, 0.5f,0.5f,-0.5f,
            -0.5f,-0.5f,-0.5f, -0.5f,-0.5f,0.5f, -0.5f,0.5f,0.5f, -0.5f,-0.5f,-0.5f, -0.5f,0.5f,0.5f, -0.5f,0.5f,-0.5f,
            0.5f,-0.5f,0.5f, 0.5f,-0.5f,-0.5f, 0.5f,0.5f,-0.5f, 0.5f,-0.5f,0.5f, 0.5f,0.5f,-0.5f, 0.5f,0.5f,0.5f,
            -0.5f,0.5f,0.5f, 0.5f,0.5f,0.5f, 0.5f,0.5f,-0.5f, -0.5f,0.5f,0.5f, 0.5f,0.5f,-0.5f, -0.5f,0.5f,-0.5f,
            -0.5f,-0.5f,-0.5f, 0.5f,-0.5f,-0.5f, 0.5f,-0.5f,0.5f, -0.5f,-0.5f,-0.5f, 0.5f,-0.5f,0.5f, -0.5f,-0.5f,0.5f
        )
        val out = FloatArray(36 * 6)
        for (i in 0 until 36) {
            out[i * 6] = p[i * 3]
            out[i * 6 + 1] = p[i * 3 + 1]
            out[i * 6 + 2] = p[i * 3 + 2]
            out[i * 6 + 3] = 1f
            out[i * 6 + 4] = 1f
            out[i * 6 + 5] = 1f
        }
        return out
    }

    companion object {
        private const val VERTEX_SHADER = """
            #version 300 es
            in vec3 aPosition;
            in vec3 aColor;
            uniform mat4 uMvp;
            out vec3 vColor;
            void main() {
                gl_Position = uMvp * vec4(aPosition, 1.0);
                vColor = aColor;
            }
        """
        private const val FRAGMENT_SHADER = """
            #version 300 es
            precision mediump float;
            in vec3 vColor;
            uniform vec3 uTint;
            out vec4 fragColor;
            void main() {
                fragColor = vec4(vColor * uTint, 1.0);
            }
        """
    }
}
