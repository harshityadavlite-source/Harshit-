package com.example.util

import android.graphics.SurfaceTexture
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLSurface
import android.opengl.GLES11Ext
import android.opengl.GLES20
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import android.view.Surface
import com.example.model.FilterPreset
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer

class GpuVideoFilterRenderer(
    private val textureViewSurface: SurfaceTexture,
    private val viewWidth: Int,
    private val viewHeight: Int
) : SurfaceTexture.OnFrameAvailableListener {

    private val TAG = "GpuVideoFilterRenderer"

    private var renderThread: HandlerThread? = null
    private var renderHandler: Handler? = null

    private var eglDisplay: EGLDisplay = EGL14.EGL_NO_DISPLAY
    private var eglContext: EGLContext = EGL14.EGL_NO_CONTEXT
    private var eglSurface: EGLSurface = EGL14.EGL_NO_SURFACE

    private var oesTextureId = 0
    private var videoSurfaceTexture: SurfaceTexture? = null
    private var videoSurface: Surface? = null

    private var program = 0
    private var aPositionHandle = 0
    private var aTextureHandle = 0
    private var uSTMatrixHandle = 0
    private var uBrightnessHandle = 0
    private var uContrastHandle = 0
    private var uSaturationHandle = 0
    private var uTemperatureHandle = 0
    private var uVignetteHandle = 0
    private var uFilterPresetHandle = 0

    private val stMatrix = FloatArray(16)

    // GPU Filter Uniform Variables
    @Volatile var currentFilterPreset: FilterPreset = FilterPreset.ORIGINAL
    @Volatile var brightness: Float = 0f       // -100 to 100 -> -0.5 to 0.5
    @Volatile var contrast: Float = 1.0f      // 0.5 to 2.0
    @Volatile var saturation: Float = 1.0f    // 0.0 to 2.0
    @Volatile var temperature: Float = 0f     // -50 to 50 -> -0.2 to 0.2
    @Volatile var vignette: Float = 0f        // 0 to 100 -> 0.0 to 1.0

    private val quadVertices: FloatBuffer
    private val textureVertices: FloatBuffer

    var onSurfacePreparedListener: ((Surface) -> Unit)? = null

    init {
        val quadCoords = floatArrayOf(
            -1.0f, -1.0f,
             1.0f, -1.0f,
            -1.0f,  1.0f,
             1.0f,  1.0f
        )
        quadVertices = ByteBuffer.allocateDirect(quadCoords.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .put(quadCoords)
        quadVertices.position(0)

        val texCoords = floatArrayOf(
            0.0f, 0.0f,
            1.0f, 0.0f,
            0.0f, 1.0f,
            1.0f, 1.0f
        )
        textureVertices = ByteBuffer.allocateDirect(texCoords.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .put(texCoords)
        textureVertices.position(0)
    }

    fun start() {
        renderThread = HandlerThread("GpuFilterRenderThread").apply { start() }
        renderHandler = Handler(renderThread!!.looper)
        renderHandler?.post {
            initEGL()
            initGLShaders()
            initOesTexture()
        }
    }

    private fun initEGL() {
        eglDisplay = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
        val version = IntArray(2)
        EGL14.eglInitialize(eglDisplay, version, 0, version, 1)

        val configAttribs = intArrayOf(
            EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
            EGL14.EGL_RED_SIZE, 8,
            EGL14.EGL_GREEN_SIZE, 8,
            EGL14.EGL_BLUE_SIZE, 8,
            EGL14.EGL_ALPHA_SIZE, 8,
            EGL14.EGL_NONE
        )
        val configs = arrayOfNulls<EGLConfig>(1)
        val numConfigs = IntArray(1)
        EGL14.eglChooseConfig(eglDisplay, configAttribs, 0, configs, 0, 1, numConfigs, 0)

        val contextAttribs = intArrayOf(
            EGL14.EGL_CONTEXT_CLIENT_VERSION, 2,
            EGL14.EGL_NONE
        )
        eglContext = EGL14.eglCreateContext(eglDisplay, configs[0], EGL14.EGL_NO_CONTEXT, contextAttribs, 0)

        val surfaceAttribs = intArrayOf(EGL14.EGL_NONE)
        eglSurface = EGL14.eglCreateWindowSurface(eglDisplay, configs[0], textureViewSurface, surfaceAttribs, 0)

        EGL14.eglMakeCurrent(eglDisplay, eglSurface, eglSurface, eglContext)
        GLES20.glViewport(0, 0, viewWidth, viewHeight)
    }

    private fun initGLShaders() {
        val vertexShaderCode = """
            attribute vec4 aPosition;
            attribute vec4 aTextureCoord;
            uniform mat4 uSTMatrix;
            varying vec2 vTextureCoord;
            void main() {
                gl_Position = aPosition;
                vTextureCoord = (uSTMatrix * aTextureCoord).xy;
            }
        """.trimIndent()

        val fragmentShaderCode = """
            #extension GL_OES_EGL_image_external : require
            precision mediump float;
            varying vec2 vTextureCoord;
            uniform samplerExternalOES sTexture;

            uniform float uBrightness;
            uniform float uContrast;
            uniform float uSaturation;
            uniform float uTemperature;
            uniform float uVignette;
            uniform int uFilterPreset;

            void main() {
                vec4 color = texture2D(sTexture, vTextureCoord);
                vec3 rgb = color.rgb;

                // Preset Filters
                if (uFilterPreset == 1) { // Vintage
                    rgb = vec3(
                        dot(rgb, vec3(0.9, 0.1, 0.1)) + 0.05,
                        dot(rgb, vec3(0.1, 0.8, 0.1)) + 0.06,
                        dot(rgb, vec3(0.1, 0.1, 0.6)) + 0.1
                    );
                } else if (uFilterPreset == 2) { // Cyberpunk
                    rgb.r = pow(rgb.r, 0.8) * 1.2;
                    rgb.g = pow(rgb.g, 1.1) * 0.7;
                    rgb.b = pow(rgb.b, 0.7) * 1.3;
                } else if (uFilterPreset == 3) { // Noir B&W
                    float gray = dot(rgb, vec3(0.299, 0.587, 0.114));
                    rgb = vec3(gray);
                } else if (uFilterPreset == 4) { // HDR Glow
                    rgb = clamp((rgb - 0.5) * 1.35 + 0.5, 0.0, 1.0);
                } else if (uFilterPreset == 5) { // Golden Hour
                    rgb.r *= 1.2;
                    rgb.g *= 1.1;
                    rgb.b *= 0.8;
                } else if (uFilterPreset == 6) { // Sepia
                    float r = dot(rgb, vec3(0.393, 0.769, 0.189));
                    float g = dot(rgb, vec3(0.349, 0.686, 0.168));
                    float b = dot(rgb, vec3(0.272, 0.534, 0.131));
                    rgb = vec3(r, g, b);
                } else if (uFilterPreset == 7) { // CRT Scanlines
                    float scanline = sin(vTextureCoord.y * 700.0) * 0.12;
                    rgb -= scanline;
                } else if (uFilterPreset == 8) { // Matrix
                    float gray = dot(rgb, vec3(0.299, 0.587, 0.114));
                    rgb = vec3(gray * 0.2, gray * 1.35, gray * 0.2);
                } else if (uFilterPreset == 9) { // Emerald
                    rgb.r *= 0.7;
                    rgb.g *= 1.25;
                    rgb.b *= 1.1;
                }

                // Brightness
                rgb += uBrightness;

                // Contrast
                rgb = (rgb - 0.5) * uContrast + 0.5;

                // Saturation
                float grayVal = dot(rgb, vec3(0.299, 0.587, 0.114));
                rgb = mix(vec3(grayVal), rgb, uSaturation);

                // Temperature/Warmth
                rgb.r += uTemperature;
                rgb.b -= uTemperature;

                // Vignette
                if (uVignette > 0.0) {
                    vec2 uv = vTextureCoord - 0.5;
                    float dist = length(uv);
                    float vFactor = smoothstep(0.7, 0.25, dist * (uVignette * 1.2 + 0.5));
                    rgb *= vFactor;
                }

                gl_FragColor = vec4(clamp(rgb, 0.0, 1.0), color.a);
            }
        """.trimIndent()

        val vShader = compileShader(GLES20.GL_VERTEX_SHADER, vertexShaderCode)
        val fShader = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentShaderCode)

        program = GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, vShader)
            GLES20.glAttachShader(it, fShader)
            GLES20.glLinkProgram(it)
        }

        aPositionHandle = GLES20.glGetAttribLocation(program, "aPosition")
        aTextureHandle = GLES20.glGetAttribLocation(program, "aTextureCoord")
        uSTMatrixHandle = GLES20.glGetUniformLocation(program, "uSTMatrix")

        uBrightnessHandle = GLES20.glGetUniformLocation(program, "uBrightness")
        uContrastHandle = GLES20.glGetUniformLocation(program, "uContrast")
        uSaturationHandle = GLES20.glGetUniformLocation(program, "uSaturation")
        uTemperatureHandle = GLES20.glGetUniformLocation(program, "uTemperature")
        uVignetteHandle = GLES20.glGetUniformLocation(program, "uVignette")
        uFilterPresetHandle = GLES20.glGetUniformLocation(program, "uFilterPreset")
    }

    private fun compileShader(type: Int, shaderCode: String): Int {
        return GLES20.glCreateShader(type).also { shader ->
            GLES20.glShaderSource(shader, shaderCode)
            GLES20.glCompileShader(shader)
        }
    }

    private fun initOesTexture() {
        val textures = IntArray(1)
        GLES20.glGenTextures(1, textures, 0)
        oesTextureId = textures[0]

        GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, oesTextureId)
        GLES20.glTexParameterf(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR.toFloat())
        GLES20.glTexParameterf(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR.toFloat())
        GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)

        videoSurfaceTexture = SurfaceTexture(oesTextureId)
        videoSurfaceTexture?.setOnFrameAvailableListener(this)
        videoSurface = Surface(videoSurfaceTexture)

        videoSurface?.let { surf ->
            onSurfacePreparedListener?.invoke(surf)
        }
    }

    override fun onFrameAvailable(surfaceTexture: SurfaceTexture?) {
        renderHandler?.post {
            drawFrame()
        }
    }

    private fun drawFrame() {
        if (eglDisplay == EGL14.EGL_NO_DISPLAY || eglSurface == EGL14.EGL_NO_SURFACE) return

        try {
            videoSurfaceTexture?.updateTexImage()
            videoSurfaceTexture?.getTransformMatrix(stMatrix)
        } catch (e: Exception) {
            Log.e(TAG, "Failed updating video texture frame", e)
            return
        }

        GLES20.glClearColor(0f, 0f, 0f, 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)

        GLES20.glUseProgram(program)

        // Pass Uniforms to GPU
        val bVal = (brightness / 200f) // map -100..100 to -0.5..0.5
        val tVal = (temperature / 250f) // map -50..50 to -0.2..0.2
        val vVal = (vignette / 100f).coerceIn(0f, 1f)

        val presetCode = when (currentFilterPreset) {
            FilterPreset.ORIGINAL -> 0
            FilterPreset.VINTAGE -> 1
            FilterPreset.CYBERPUNK -> 2
            FilterPreset.NOIR -> 3
            FilterPreset.HDR_GLOW -> 4
            FilterPreset.GOLDEN_HOUR -> 5
            FilterPreset.SEPIA -> 6
            FilterPreset.MATRIX -> 8
            FilterPreset.EMERALD -> 9
            FilterPreset.PASTEL -> 7 // CRT scanline preset code mapping
        }

        GLES20.glUniform1f(uBrightnessHandle, bVal)
        GLES20.glUniform1f(uContrastHandle, contrast)
        GLES20.glUniform1f(uSaturationHandle, saturation)
        GLES20.glUniform1f(uTemperatureHandle, tVal)
        GLES20.glUniform1f(uVignetteHandle, vVal)
        GLES20.glUniform1i(uFilterPresetHandle, presetCode)

        GLES20.glUniformMatrix4fv(uSTMatrixHandle, 1, false, stMatrix, 0)

        quadVertices.position(0)
        GLES20.glVertexAttribPointer(aPositionHandle, 2, GLES20.GL_FLOAT, false, 8, quadVertices)
        GLES20.glEnableVertexAttribArray(aPositionHandle)

        textureVertices.position(0)
        GLES20.glVertexAttribPointer(aTextureHandle, 2, GLES20.GL_FLOAT, false, 8, textureVertices)
        GLES20.glEnableVertexAttribArray(aTextureHandle)

        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, oesTextureId)

        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)

        EGL14.eglSwapBuffers(eglDisplay, eglSurface)
    }

    fun release() {
        renderHandler?.post {
            videoSurface?.release()
            videoSurfaceTexture?.release()
            if (program != 0) GLES20.glDeleteProgram(program)
            if (eglDisplay != EGL14.EGL_NO_DISPLAY) {
                EGL14.eglMakeCurrent(eglDisplay, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
                EGL14.eglDestroySurface(eglDisplay, eglSurface)
                EGL14.eglDestroyContext(eglDisplay, eglContext)
                EGL14.eglTerminate(eglDisplay)
            }
            eglDisplay = EGL14.EGL_NO_DISPLAY
            eglContext = EGL14.EGL_NO_CONTEXT
            eglSurface = EGL14.EGL_NO_SURFACE
        }
        renderThread?.quitSafely()
    }
}
