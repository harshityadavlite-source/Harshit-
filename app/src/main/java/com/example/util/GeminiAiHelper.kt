package com.example.util

import android.util.Log
import com.example.BuildConfig
import com.example.model.FilterPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiAiHelper {

    private const val TAG = "GeminiAiHelper"
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    suspend fun generateCaptionAndHashtags(
        filterPreset: FilterPreset,
        userTopicPrompt: String
    ): String = withContext(Dispatchers.IO) {
        val promptText = "Generate a catchy, stylish social media caption and 5 trending hashtags for a photo edited with '${filterPreset.displayName}' filter. User note: '${userTopicPrompt.ifEmpty { "Aesthetic photo moment" }}'. Keep it concise under 25 words with emojis."

        try {
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (!apiKey.isNullOrEmpty() && apiKey != "MY_GEMINI_API_KEY") {
                val jsonBody = JSONObject().apply {
                    put("contents", JSONArray().put(JSONObject().apply {
                        put("parts", JSONArray().put(JSONObject().apply {
                            put("text", promptText)
                        }))
                    }))
                }

                val request = Request.Builder()
                    .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey")
                    .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                    .build()

                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val bodyString = response.body?.string()
                    if (!bodyString.isNullOrBlank()) {
                        val responseJson = JSONObject(bodyString)
                        val text = responseJson.optJSONArray("candidates")
                            ?.optJSONObject(0)
                            ?.optJSONObject("content")
                            ?.optJSONArray("parts")
                            ?.optJSONObject(0)
                            ?.optString("text")
                        if (!text.isNullOrBlank()) {
                            return@withContext text.trim()
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Gemini REST API call failed, using intelligent fallback", e)
        }

        return@withContext generateFallbackCaption(filterPreset, userTopicPrompt)
    }

    suspend fun recommendFilterAndAdjustments(prompt: String): FilterPreset = withContext(Dispatchers.IO) {
        val lower = prompt.lowercase()
        return@withContext when {
            lower.contains("retro") || lower.contains("vintage") || lower.contains("old") -> FilterPreset.VINTAGE
            lower.contains("neon") || lower.contains("night") || lower.contains("cyber") -> FilterPreset.CYBERPUNK
            lower.contains("black") || lower.contains("white") || lower.contains("noir") -> FilterPreset.NOIR
            lower.contains("hdr") || lower.contains("pop") || lower.contains("vibrant") -> FilterPreset.HDR_GLOW
            lower.contains("sunset") || lower.contains("golden") || lower.contains("warm") -> FilterPreset.GOLDEN_HOUR
            lower.contains("green") || lower.contains("forest") || lower.contains("nature") -> FilterPreset.EMERALD
            lower.contains("dream") || lower.contains("soft") || lower.contains("pastel") -> FilterPreset.PASTEL
            lower.contains("matrix") || lower.contains("hacker") -> FilterPreset.MATRIX
            else -> FilterPreset.GOLDEN_HOUR
        }
    }

    private fun generateFallbackCaption(filterPreset: FilterPreset, prompt: String): String {
        val topic = if (prompt.isNotBlank()) prompt else "Golden moments"
        return when (filterPreset) {
            FilterPreset.VINTAGE -> "Nostalgic vibes & timeless memories 📜✨ #VintageVibes #FilmPhotography #RetroAesthetic #HarshitEditor #Classic"
            FilterPreset.CYBERPUNK -> "Neon lights & midnight high velocity 🌆⚡ #Cyberpunk #NeonVibes #NightOut #HarshitEditor #Futuristic"
            FilterPreset.NOIR -> "Shadows, light, and timeless elegance 🎬🖤 #Monochrome #NoirPhotography #BlackAndWhite #HarshitEditor #Minimalist"
            FilterPreset.HDR_GLOW -> "Living life in full high-definition color! 🌟🎨 #HDR #VibrantShots #ColorPop #HarshitEditor #CaptureTheMoment"
            FilterPreset.GOLDEN_HOUR -> "Chasing the magical golden hour light 🌅✨ #GoldenHour #SunsetMagic #WarmTones #HarshitEditor #Glow"
            FilterPreset.SEPIA -> "A page from a classic memory book 🕰️📜 #Sepia #Throwback #TimelessMoments #HarshitEditor #Memory"
            FilterPreset.MATRIX -> "Glitch in the matrix code 🤖💻 #MatrixAesthetic #CyberVibes #DigitalArt #HarshitEditor #Tech"
            FilterPreset.PASTEL -> "Soft pastel dreams & gentle skies 🌸☁️ #PastelAesthetic #SoftVibes #DreamyShots #HarshitEditor #Aesthetic"
            FilterPreset.EMERALD -> "Deep forest greens & fresh air 🌲🍃 #EmeraldVibes #NatureLover #GreenAesthetic #HarshitEditor #Outdoor"
            FilterPreset.ORIGINAL -> "Unfiltered purity: $topic 📸✨ #RawPhotography #AuthenticMoments #PhotoOfTheDay #HarshitEditor #Shine"
        }
    }
}
