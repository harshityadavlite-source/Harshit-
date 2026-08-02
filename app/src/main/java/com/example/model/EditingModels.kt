package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.R

enum class FilterPreset(
    val displayName: String,
    val description: String,
    val iconEmoji: String
) {
    ORIGINAL("Original", "Natural untouched photo", "✨"),
    VINTAGE("Vintage", "Warm faded retro film tones", "📜"),
    CYBERPUNK("Cyberpunk", "Neon magenta and cyan glow", "🌆"),
    NOIR("Noir", "Dramatic deep monochrome contrast", "🎬"),
    HDR_GLOW("HDR Glow", "High dynamic range pop", "🌟"),
    GOLDEN_HOUR("Golden Hour", "Rich warm sunset lighting", "🌅"),
    SEPIA("Sepia", "Timeless nostalgic brown tint", "🕰️"),
    MATRIX("Matrix", "Sci-Fi cyberpunk emerald green", "🤖"),
    PASTEL("Pastel Dreams", "Soft muted dreamy hues", "🌸"),
    EMERALD("Emerald Chill", "Cool forest teal tones", "🌲")
}

enum class CropAspectRatio(val displayName: String, val ratio: Float?) {
    FREE("Free", null),
    RATIO_1_1("1:1 Square", 1.0f),
    RATIO_4_5("4:5 Insta", 0.8f),
    RATIO_16_9("16:9 Landscape", 1.777f),
    RATIO_9_16("9:16 Story/Reels", 0.5625f),
    RATIO_3_2("3:2 Classic", 1.5f)
}

data class TextOverlayState(
    val text: String = "",
    val color: Color = Color.White,
    val fontSizeSp: Int = 24,
    val isBold: Boolean = true,
    val hasBackground: Boolean = true,
    val backgroundColor: Color = Color.Black.copy(alpha = 0.6f),
    val positionX: Float = 0f,
    val positionY: Float = 0f,
    val rotationDeg: Float = 0f
)

data class StickerOverlayState(
    val emoji: String = "",
    val scale: Float = 1.0f,
    val positionX: Float = 0f,
    val positionY: Float = 0f,
    val rotationDeg: Float = 0f
)

data class SampleImage(
    val id: String,
    val title: String,
    val category: String,
    val drawableResName: String,
    val drawableResId: Int
)

val DEFAULT_SAMPLE_IMAGES = listOf(
    SampleImage(
        id = "sample_1",
        title = "Harshit Editor Brand Cover",
        category = "Official Brand",
        drawableResName = "harshit_brand_logo",
        drawableResId = R.drawable.harshit_brand_logo
    ),
    SampleImage(
        id = "sample_2",
        title = "Harshit Studio Portrait",
        category = "Official Portrait",
        drawableResName = "harshit_brand_logo",
        drawableResId = R.drawable.harshit_brand_logo
    ),
    SampleImage(
        id = "sample_3",
        title = "Harshit Creative Master",
        category = "Official Creative",
        drawableResName = "harshit_brand_logo",
        drawableResId = R.drawable.harshit_brand_logo
    )
)

val POPULAR_STICKERS = listOf(
    "🔥", "✨", "🚀", "👑", "📸", "💖", "⚡", "🎨", "💫", "🌟", 
    "🌈", "🕶️", "💎", "🎯", "🎵", "💬", "🏖️", "🎉", "🍕", "🦾"
)

data class StickerCategory(
    val categoryName: String,
    val iconEmoji: String,
    val stickers: List<String>
)

val STICKER_CATEGORIES = listOf(
    StickerCategory(
        categoryName = "Trending 🔥",
        iconEmoji = "🔥",
        stickers = listOf("🔥", "✨", "👑", "🚀", "⚡", "📸", "💎", "🎨", "💫", "🌟", "🕶️", "🏆")
    ),
    StickerCategory(
        categoryName = "Creator 🎬",
        iconEmoji = "🎬",
        stickers = listOf("🎬", "📹", "📷", "🎙️", "🎧", "📼", "📀", "🎞️", "✂️", "💬", "📢", "🔔")
    ),
    StickerCategory(
        categoryName = "Expressions 😀",
        iconEmoji = "😀",
        stickers = listOf("😎", "🥳", "🤩", "🤯", "🤖", "👾", "😜", "😇", "😈", "🤡", "🧐", "👻")
    ),
    StickerCategory(
        categoryName = "Glow & Magic ✨",
        iconEmoji = "✨",
        stickers = listOf("✨", "⚡", "💥", "🪐", "🌌", "🌙", "☀️", "🔮", "🎆", "🌈", "☄️", "🎇")
    ),
    StickerCategory(
        categoryName = "Hearts & Vibe 💖",
        iconEmoji = "💖",
        stickers = listOf("💖", "❤️‍🔥", "💘", "💝", "🌸", "🌹", "🦋", "🦄", "🕊️", "🍀", "🎀", "💌")
    ),
    StickerCategory(
        categoryName = "Badges & Fun 🎯",
        iconEmoji = "🎯",
        stickers = listOf("🎯", "🍕", "🍔", "☕", "🍿", "🎮", "🎸", "🥊", "🛹", "🚗", "✈️", "🏖️")
    )
)
