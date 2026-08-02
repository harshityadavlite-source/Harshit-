package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "edited_projects")
data class EditedProject(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val imageDrawableName: String,
    val filterName: String,
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val saturation: Float = 1f,
    val temperature: Float = 0f,
    val vignette: Float = 0f,
    val textOverlayContent: String = "",
    val textOverlayColorHex: String = "#FFFFFF",
    val stickerOverlayEmoji: String = "",
    val aiCaption: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
