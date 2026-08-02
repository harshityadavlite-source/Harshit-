package com.example.viewmodel

import android.app.Application
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.EditedProject
import com.example.model.CropAspectRatio
import com.example.model.DEFAULT_SAMPLE_IMAGES
import com.example.model.FilterPreset
import com.example.model.SampleImage
import com.example.model.StickerOverlayState
import com.example.model.TextOverlayState
import com.example.util.GeminiAiHelper
import com.example.util.MediaStoreExporter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class EditorTab {
    FILTERS, ADJUST, TRANSFORM, TEXT, STICKERS, COLLAGE, AI_MAGIC
}

data class EditingSnapshot(
    val filter: FilterPreset,
    val brightness: Float,
    val contrast: Float,
    val saturation: Float,
    val temperature: Float,
    val vignette: Float,
    val rotation: Int,
    val flipH: Boolean,
    val flipV: Boolean,
    val aspectRatio: CropAspectRatio,
    val textOverlay: TextOverlayState,
    val stickerOverlay: StickerOverlayState
)

class EditorViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val projectDao = db.projectDao()

    val savedProjects: StateFlow<List<EditedProject>> = projectDao.getAllProjects()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Editor State
    private val _selectedImage = MutableStateFlow(DEFAULT_SAMPLE_IMAGES[0])
    val selectedImage: StateFlow<SampleImage> = _selectedImage.asStateFlow()

    private val _currentFilter = MutableStateFlow(FilterPreset.ORIGINAL)
    val currentFilter: StateFlow<FilterPreset> = _currentFilter.asStateFlow()

    private val _brightness = MutableStateFlow(0f) // -100 to 100
    val brightness: StateFlow<Float> = _brightness.asStateFlow()

    private val _contrast = MutableStateFlow(1.0f) // 0.5 to 2.0
    val contrast: StateFlow<Float> = _contrast.asStateFlow()

    private val _saturation = MutableStateFlow(1.0f) // 0.0 to 2.0
    val saturation: StateFlow<Float> = _saturation.asStateFlow()

    private val _temperature = MutableStateFlow(0f) // -50 to 50
    val temperature: StateFlow<Float> = _temperature.asStateFlow()

    private val _vignette = MutableStateFlow(0f) // 0 to 100
    val vignette: StateFlow<Float> = _vignette.asStateFlow()

    private val _rotation = MutableStateFlow(0) // 0, 90, 180, 270
    val rotation: StateFlow<Int> = _rotation.asStateFlow()

    private val _flipH = MutableStateFlow(false)
    val flipH: StateFlow<Boolean> = _flipH.asStateFlow()

    private val _flipV = MutableStateFlow(false)
    val flipV: StateFlow<Boolean> = _flipV.asStateFlow()

    private val _aspectRatio = MutableStateFlow(CropAspectRatio.FREE)
    val aspectRatio: StateFlow<CropAspectRatio> = _aspectRatio.asStateFlow()

    private val _textOverlay = MutableStateFlow(TextOverlayState())
    val textOverlay: StateFlow<TextOverlayState> = _textOverlay.asStateFlow()

    private val _stickerOverlay = MutableStateFlow(StickerOverlayState())
    val stickerOverlay: StateFlow<StickerOverlayState> = _stickerOverlay.asStateFlow()

    private val _activeTab = MutableStateFlow(EditorTab.FILTERS)
    val activeTab: StateFlow<EditorTab> = _activeTab.asStateFlow()

    private val _aiCaption = MutableStateFlow("")
    val aiCaption: StateFlow<String> = _aiCaption.asStateFlow()

    private val _isGeneratingCaption = MutableStateFlow(false)
    val isGeneratingCaption: StateFlow<Boolean> = _isGeneratingCaption.asStateFlow()

    private val _showOriginalCompare = MutableStateFlow(false)
    val showOriginalCompare: StateFlow<Boolean> = _showOriginalCompare.asStateFlow()

    // GPU Video Media State
    private val _videoUri = MutableStateFlow<Uri?>(null)
    val videoUri: StateFlow<Uri?> = _videoUri.asStateFlow()

    private val _isVideoMode = MutableStateFlow(false)
    val isVideoMode: StateFlow<Boolean> = _isVideoMode.asStateFlow()

    private val _isVideoPlaying = MutableStateFlow(true)
    val isVideoPlaying: StateFlow<Boolean> = _isVideoPlaying.asStateFlow()

    fun setVideoUri(uri: Uri?) {
        _videoUri.value = uri
        _isVideoMode.value = (uri != null)
        _isVideoPlaying.value = true
    }

    fun setIsVideoMode(enabled: Boolean) {
        _isVideoMode.value = enabled
        if (enabled && _isVideoPlaying.value.not()) {
            _isVideoPlaying.value = true
        }
    }

    fun toggleVideoPlaying() {
        _isVideoPlaying.value = !_isVideoPlaying.value
    }

    // Undo / Redo stacks
    private val undoStack = mutableListOf<EditingSnapshot>()
    private val redoStack = mutableListOf<EditingSnapshot>()

    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()

    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    // Collage State
    private val _selectedCollageImages = MutableStateFlow(
        listOf(DEFAULT_SAMPLE_IMAGES[0], DEFAULT_SAMPLE_IMAGES[1], DEFAULT_SAMPLE_IMAGES[2])
    )
    val selectedCollageImages: StateFlow<List<SampleImage>> = _selectedCollageImages.asStateFlow()

    private val _collageCornerRadius = MutableStateFlow(16f)
    val collageCornerRadius: StateFlow<Float> = _collageCornerRadius.asStateFlow()

    private val _collageSpacing = MutableStateFlow(8f)
    val collageSpacing: StateFlow<Float> = _collageSpacing.asStateFlow()

    fun selectSampleImage(image: SampleImage) {
        saveSnapshotForUndo()
        _selectedImage.value = image
    }

    fun setFilter(filter: FilterPreset) {
        saveSnapshotForUndo()
        _currentFilter.value = filter
    }

    fun setBrightness(value: Float) {
        _brightness.value = value
    }

    fun setContrast(value: Float) {
        _contrast.value = value
    }

    fun setSaturation(value: Float) {
        _saturation.value = value
    }

    fun setTemperature(value: Float) {
        _temperature.value = value
    }

    fun setVignette(value: Float) {
        _vignette.value = value
    }

    fun rotate90() {
        saveSnapshotForUndo()
        _rotation.value = (_rotation.value + 90) % 360
    }

    fun toggleFlipH() {
        saveSnapshotForUndo()
        _flipH.value = !_flipH.value
    }

    fun toggleFlipV() {
        saveSnapshotForUndo()
        _flipV.value = !_flipV.value
    }

    fun setCropAspectRatio(ratio: CropAspectRatio) {
        saveSnapshotForUndo()
        _aspectRatio.value = ratio
    }

    fun updateTextOverlay(
        text: String? = null,
        color: Color? = null,
        fontSizeSp: Int? = null,
        isBold: Boolean? = null,
        hasBackground: Boolean? = null,
        positionX: Float? = null,
        positionY: Float? = null,
        rotationDeg: Float? = null
    ) {
        val current = _textOverlay.value
        _textOverlay.value = current.copy(
            text = text ?: current.text,
            color = color ?: current.color,
            fontSizeSp = fontSizeSp ?: current.fontSizeSp,
            isBold = isBold ?: current.isBold,
            hasBackground = hasBackground ?: current.hasBackground,
            positionX = positionX ?: current.positionX,
            positionY = positionY ?: current.positionY,
            rotationDeg = rotationDeg ?: current.rotationDeg
        )
    }

    fun setSticker(emoji: String) {
        saveSnapshotForUndo()
        _stickerOverlay.value = StickerOverlayState(
            emoji = emoji,
            scale = 1.0f,
            positionX = 0f,
            positionY = 0f
        )
    }

    fun clearSticker() {
        saveSnapshotForUndo()
        _stickerOverlay.value = StickerOverlayState()
    }

    fun updateStickerPosition(scale: Float? = null, posX: Float? = null, posY: Float? = null, rotationDeg: Float? = null) {
        val current = _stickerOverlay.value
        _stickerOverlay.value = current.copy(
            scale = scale ?: current.scale,
            positionX = posX ?: current.positionX,
            positionY = posY ?: current.positionY,
            rotationDeg = rotationDeg ?: current.rotationDeg
        )
    }

    fun setActiveTab(tab: EditorTab) {
        _activeTab.value = tab
    }

    fun toggleShowOriginalCompare(show: Boolean) {
        _showOriginalCompare.value = show
    }

    fun resetAllAdjustments() {
        saveSnapshotForUndo()
        _currentFilter.value = FilterPreset.ORIGINAL
        _brightness.value = 0f
        _contrast.value = 1.0f
        _saturation.value = 1.0f
        _temperature.value = 0f
        _vignette.value = 0f
        _rotation.value = 0
        _flipH.value = false
        _flipV.value = false
        _aspectRatio.value = CropAspectRatio.FREE
        _textOverlay.value = TextOverlayState()
        _stickerOverlay.value = StickerOverlayState()
    }

    // AI Tools
    fun generateAiCaption(userPromptNote: String = "") {
        viewModelScope.launch {
            _isGeneratingCaption.value = true
            val result = GeminiAiHelper.generateCaptionAndHashtags(
                filterPreset = _currentFilter.value,
                userTopicPrompt = userPromptNote
            )
            _aiCaption.value = result
            _isGeneratingCaption.value = false
        }
    }

    fun applyAiRecommendedFilter(prompt: String) {
        viewModelScope.launch {
            val filter = GeminiAiHelper.recommendFilterAndAdjustments(prompt)
            setFilter(filter)
            generateAiCaption("Smart filter $prompt")
        }
    }

    // Save Project to Room DB
    fun saveCurrentProject(titleInput: String = "") {
        viewModelScope.launch {
            val title = titleInput.ifBlank { "Harshit Edit - ${_selectedImage.value.title}" }
            val project = EditedProject(
                title = title,
                imageDrawableName = _selectedImage.value.drawableResName,
                filterName = _currentFilter.value.displayName,
                brightness = _brightness.value,
                contrast = _contrast.value,
                saturation = _saturation.value,
                temperature = _temperature.value,
                vignette = _vignette.value,
                textOverlayContent = _textOverlay.value.text,
                stickerOverlayEmoji = _stickerOverlay.value.emoji,
                aiCaption = _aiCaption.value
            )
            projectDao.insertProject(project)
        }
    }

    fun deleteProject(project: EditedProject) {
        viewModelScope.launch {
            projectDao.deleteProject(project)
        }
    }

    // Export using MediaStore API
    fun exportCurrentToGallery(
        context: android.content.Context,
        onResult: (Uri?) -> Unit
    ) {
        viewModelScope.launch {
            val bitmap = BitmapFactory.decodeResource(
                context.resources,
                _selectedImage.value.drawableResId
            )
            val exportedUri = if (bitmap != null) {
                MediaStoreExporter.exportBitmapToGallery(
                    context = context,
                    bitmap = bitmap,
                    title = "HarshitEditor_${System.currentTimeMillis()}"
                )
            } else null
            onResult(exportedUri)
        }
    }

    fun exportVideoToGallery(
        context: android.content.Context,
        videoUri: Uri,
        onResult: (Uri?) -> Unit
    ) {
        viewModelScope.launch {
            val exportedUri = MediaStoreExporter.exportMediaFileToGallery(
                context = context,
                sourceUri = videoUri,
                title = "HarshitVideo_${System.currentTimeMillis()}",
                isVideo = true
            )
            onResult(exportedUri)
        }
    }

    // Collage
    fun setCollageCornerRadius(radius: Float) {
        _collageCornerRadius.value = radius
    }

    fun setCollageSpacing(spacing: Float) {
        _collageSpacing.value = spacing
    }

    // Undo / Redo mechanics
    private fun getCurrentSnapshot(): EditingSnapshot {
        return EditingSnapshot(
            filter = _currentFilter.value,
            brightness = _brightness.value,
            contrast = _contrast.value,
            saturation = _saturation.value,
            temperature = _temperature.value,
            vignette = _vignette.value,
            rotation = _rotation.value,
            flipH = _flipH.value,
            flipV = _flipV.value,
            aspectRatio = _aspectRatio.value,
            textOverlay = _textOverlay.value,
            stickerOverlay = _stickerOverlay.value
        )
    }

    private fun saveSnapshotForUndo() {
        undoStack.add(getCurrentSnapshot())
        if (undoStack.size > 20) undoStack.removeAt(0)
        redoStack.clear()
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = false
    }

    fun undo() {
        if (undoStack.isNotEmpty()) {
            redoStack.add(getCurrentSnapshot())
            val previous = undoStack.removeAt(undoStack.size - 1)
            applySnapshot(previous)
            _canUndo.value = undoStack.isNotEmpty()
            _canRedo.value = redoStack.isNotEmpty()
        }
    }

    fun redo() {
        if (redoStack.isNotEmpty()) {
            undoStack.add(getCurrentSnapshot())
            val next = redoStack.removeAt(redoStack.size - 1)
            applySnapshot(next)
            _canUndo.value = undoStack.isNotEmpty()
            _canRedo.value = redoStack.isNotEmpty()
        }
    }

    private fun applySnapshot(snapshot: EditingSnapshot) {
        _currentFilter.value = snapshot.filter
        _brightness.value = snapshot.brightness
        _contrast.value = snapshot.contrast
        _saturation.value = snapshot.saturation
        _temperature.value = snapshot.temperature
        _vignette.value = snapshot.vignette
        _rotation.value = snapshot.rotation
        _flipH.value = snapshot.flipH
        _flipV.value = snapshot.flipV
        _aspectRatio.value = snapshot.aspectRatio
        _textOverlay.value = snapshot.textOverlay
        _stickerOverlay.value = snapshot.stickerOverlay
    }
}
