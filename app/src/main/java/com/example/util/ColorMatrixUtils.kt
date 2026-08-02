package com.example.util

import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import com.example.model.FilterPreset

object ColorMatrixUtils {

    fun createCombinedColorFilter(
        preset: FilterPreset,
        brightness: Float, // -100 to 100
        contrast: Float,   // 0.5 to 2.0
        saturation: Float, // 0.0 to 2.0
        temperature: Float // -50 to 50
    ): ColorFilter {
        var values = getPresetValues(preset)

        // Brightness
        if (brightness != 0f) {
            val b = brightness * 2.55f
            val bMatrix = floatArrayOf(
                1f, 0f, 0f, 0f, b,
                0f, 1f, 0f, 0f, b,
                0f, 0f, 1f, 0f, b,
                0f, 0f, 0f, 1f, 0f
            )
            values = multiplyMatrices(values, bMatrix)
        }

        // Contrast
        if (contrast != 1.0f) {
            val c = contrast
            val t = (1.0f - c) * 128f
            val cMatrix = floatArrayOf(
                c, 0f, 0f, 0f, t,
                0f, c, 0f, 0f, t,
                0f, 0f, c, 0f, t,
                0f, 0f, 0f, 1f, 0f
            )
            values = multiplyMatrices(values, cMatrix)
        }

        // Saturation
        if (saturation != 1.0f) {
            val invSat = 1.0f - saturation
            val R = 0.213f * invSat
            val G = 0.715f * invSat
            val B = 0.072f * invSat
            val satMatrix = floatArrayOf(
                R + saturation, G, B, 0f, 0f,
                R, G + saturation, B, 0f, 0f,
                R, G, B + saturation, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
            values = multiplyMatrices(values, satMatrix)
        }

        // Temperature
        if (temperature != 0f) {
            val r = if (temperature > 0) 1f + (temperature / 100f) else 1f
            val b = if (temperature < 0) 1f - (temperature / 100f) else 1f
            val tempMatrix = floatArrayOf(
                r, 0f, 0f, 0f, 0f,
                0f, 1f, 0f, 0f, 0f,
                0f, 0f, b, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
            values = multiplyMatrices(values, tempMatrix)
        }

        return ColorFilter.colorMatrix(ColorMatrix(values))
    }

    private fun getPresetValues(preset: FilterPreset): FloatArray {
        return when (preset) {
            FilterPreset.ORIGINAL -> floatArrayOf(
                1f, 0f, 0f, 0f, 0f,
                0f, 1f, 0f, 0f, 0f,
                0f, 0f, 1f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
            FilterPreset.VINTAGE -> floatArrayOf(
                0.9f, 0.1f, 0.1f, 0f, 10f,
                0.1f, 0.8f, 0.1f, 0f, 15f,
                0.1f, 0.1f, 0.6f, 0f, 25f,
                0f, 0f, 0f, 1f, 0f
            )
            FilterPreset.CYBERPUNK -> floatArrayOf(
                1.2f, 0.2f, 0.0f, 0f, 20f,
                0.0f, 0.8f, 0.3f, 0f, -10f,
                0.3f, 0.1f, 1.4f, 0f, 30f,
                0f, 0f, 0f, 1f, 0f
            )
            FilterPreset.NOIR -> floatArrayOf(
                0.33f, 0.33f, 0.33f, 0f, -20f,
                0.33f, 0.33f, 0.33f, 0f, -20f,
                0.33f, 0.33f, 0.33f, 0f, -20f,
                0f, 0f, 0f, 1f, 0f
            )
            FilterPreset.HDR_GLOW -> floatArrayOf(
                1.25f, 0.0f, 0.0f, 0f, -10f,
                0.0f, 1.25f, 0.0f, 0f, -10f,
                0.0f, 0.0f, 1.25f, 0f, -10f,
                0f, 0f, 0f, 1f, 0f
            )
            FilterPreset.GOLDEN_HOUR -> floatArrayOf(
                1.2f, 0.1f, 0.0f, 0f, 15f,
                0.1f, 1.1f, 0.0f, 0f, 10f,
                0.0f, 0.0f, 0.7f, 0f, -10f,
                0f, 0f, 0f, 1f, 0f
            )
            FilterPreset.SEPIA -> floatArrayOf(
                0.393f, 0.769f, 0.189f, 0f, 0f,
                0.349f, 0.686f, 0.168f, 0f, 0f,
                0.272f, 0.534f, 0.131f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
            FilterPreset.MATRIX -> floatArrayOf(
                0.2f, 0.1f, 0.0f, 0f, -20f,
                0.1f, 1.4f, 0.1f, 0f, 20f,
                0.0f, 0.1f, 0.2f, 0f, -20f,
                0f, 0f, 0f, 1f, 0f
            )
            FilterPreset.PASTEL -> floatArrayOf(
                0.8f, 0.1f, 0.1f, 0f, 35f,
                0.1f, 0.8f, 0.1f, 0f, 35f,
                0.1f, 0.1f, 0.9f, 0f, 40f,
                0f, 0f, 0f, 1f, 0f
            )
            FilterPreset.EMERALD -> floatArrayOf(
                0.7f, 0.1f, 0.2f, 0f, -10f,
                0.1f, 1.2f, 0.2f, 0f, 15f,
                0.2f, 0.2f, 1.1f, 0f, 10f,
                0f, 0f, 0f, 1f, 0f
            )
        }
    }

    private fun multiplyMatrices(a: FloatArray, b: FloatArray): FloatArray {
        val result = FloatArray(20)
        for (i in 0..3) {
            for (j in 0..3) {
                result[i * 5 + j] =
                    a[i * 5 + 0] * b[0 * 5 + j] +
                    a[i * 5 + 1] * b[1 * 5 + j] +
                    a[i * 5 + 2] * b[2 * 5 + j] +
                    a[i * 5 + 3] * b[3 * 5 + j]
            }
            result[i * 5 + 4] =
                a[i * 5 + 0] * b[0 * 5 + 4] +
                a[i * 5 + 1] * b[1 * 5 + 4] +
                a[i * 5 + 2] * b[2 * 5 + 4] +
                a[i * 5 + 3] * b[3 * 5 + 4] +
                a[i * 5 + 4]
        }
        return result
    }
}
