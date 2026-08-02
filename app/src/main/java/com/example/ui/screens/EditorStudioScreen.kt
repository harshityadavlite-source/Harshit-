package com.example.ui.screens

import com.example.R
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed as itemsIndexedGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CropAspectRatio
import com.example.model.FilterPreset
import com.example.model.POPULAR_STICKERS
import com.example.model.STICKER_CATEGORIES
import com.example.model.StickerOverlayState
import com.example.ui.components.GpuVideoPreviewComponent
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCardBg
import com.example.ui.theme.StudioDarkBg
import com.example.ui.theme.StudioPrimaryIndigo
import com.example.ui.theme.StudioSecondaryPink
import com.example.ui.theme.StudioTertiaryCyan
import com.example.ui.theme.StudioTextMuted
import com.example.ui.theme.StudioTextPrimary
import com.example.util.ColorMatrixUtils
import com.example.viewmodel.EditorTab
import com.example.viewmodel.EditorViewModel
import kotlin.math.roundToInt

@Composable
fun EditorStudioScreen(
    viewModel: EditorViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val activeImage by viewModel.selectedImage.collectAsState()
    val currentFilter by viewModel.currentFilter.collectAsState()
    val brightness by viewModel.brightness.collectAsState()
    val contrast by viewModel.contrast.collectAsState()
    val saturation by viewModel.saturation.collectAsState()
    val temperature by viewModel.temperature.collectAsState()
    val vignette by viewModel.vignette.collectAsState()
    val rotation by viewModel.rotation.collectAsState()
    val flipH by viewModel.flipH.collectAsState()
    val flipV by viewModel.flipV.collectAsState()
    val aspectRatio by viewModel.aspectRatio.collectAsState()
    val textOverlay by viewModel.textOverlay.collectAsState()
    val stickerOverlay by viewModel.stickerOverlay.collectAsState()
    val activeTab by viewModel.activeTab.collectAsState()
    val aiCaption by viewModel.aiCaption.collectAsState()
    val isGeneratingCaption by viewModel.isGeneratingCaption.collectAsState()
    val showOriginalCompare by viewModel.showOriginalCompare.collectAsState()

    val canUndo by viewModel.canUndo.collectAsState()
    val canRedo by viewModel.canRedo.collectAsState()

    val videoUri by viewModel.videoUri.collectAsState()
    val isVideoMode by viewModel.isVideoMode.collectAsState()
    val isVideoPlaying by viewModel.isVideoPlaying.collectAsState()

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            viewModel.setVideoUri(uri)
            Toast.makeText(context, "Loaded Video! Live OpenGL ES Filter Engine Active 🎬⚡", Toast.LENGTH_SHORT).show()
        }
    }

    var showSaveDialog by remember { mutableStateOf(false) }
    var saveTitleInput by remember { mutableStateOf("") }
    var showStickerBottomSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioDarkBg)
    ) {
        // Top Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = StudioTextPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, StudioSecondaryPink, CircleShape)
                        .padding(1.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.harshit_brand_logo),
                        contentDescription = "Harshit Editor Brand Avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { viewModel.undo() },
                    enabled = canUndo,
                    modifier = Modifier.testTag("undo_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Default.Undo,
                        contentDescription = "Undo",
                        tint = if (canUndo) StudioTextPrimary else StudioTextMuted.copy(alpha = 0.4f)
                    )
                }

                IconButton(
                    onClick = { viewModel.redo() },
                    enabled = canRedo,
                    modifier = Modifier.testTag("redo_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Default.Redo,
                        contentDescription = "Redo",
                        tint = if (canRedo) StudioTextPrimary else StudioTextMuted.copy(alpha = 0.4f)
                    )
                }

                IconButton(
                    onClick = { viewModel.toggleShowOriginalCompare(!showOriginalCompare) },
                    modifier = Modifier.testTag("compare_original_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Visibility,
                        contentDescription = "Compare Original",
                        tint = if (showOriginalCompare) StudioSecondaryPink else StudioTextMuted
                    )
                }

                IconButton(onClick = { viewModel.resetAllAdjustments() }) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Reset All",
                        tint = StudioTextMuted
                    )
                }
            }

            Button(
                onClick = { showSaveDialog = true },
                modifier = Modifier
                    .testTag("save_project_button")
                    .height(40.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StudioPrimaryIndigo)
            ) {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = "Save",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Save",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
        }

        // Media Type Selector & Import Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(StudioCardBg)
                    .padding(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (!isVideoMode) StudioPrimaryIndigo else Color.Transparent)
                        .clickable { viewModel.setIsVideoMode(false) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Image, contentDescription = "Photo Mode", tint = Color.White, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Photo", color = Color.White, style = MaterialTheme.typography.labelMedium)
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (isVideoMode) StudioSecondaryPink else Color.Transparent)
                        .clickable { viewModel.setIsVideoMode(true) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Videocam, contentDescription = "GPU Video Mode", tint = Color.White, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("GPU Video 🎬", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Button(
                onClick = { videoPickerLauncher.launch("video/*") },
                colors = ButtonDefaults.buttonColors(containerColor = StudioCardBg),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(34.dp)
            ) {
                Icon(Icons.Default.Videocam, contentDescription = "Import Video", tint = StudioTertiaryCyan, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Pick Video", color = StudioTertiaryCyan, style = MaterialTheme.typography.labelMedium)
            }
        }

        // Main Editor Interactive Canvas Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            val colorFilter = if (showOriginalCompare) null else ColorMatrixUtils.createCombinedColorFilter(
                preset = currentFilter,
                brightness = brightness,
                contrast = contrast,
                saturation = saturation,
                temperature = temperature
            )

            val aspectModifier = if (aspectRatio.ratio != null) {
                Modifier.aspectRatio(aspectRatio.ratio!!)
            } else {
                Modifier.fillMaxSize()
            }

            Box(
                modifier = aspectModifier
                    .drawWithContent {
                        drawContent()
                        // Vignette dark border overlay
                        if (vignette > 0f && !showOriginalCompare && !isVideoMode) {
                            val vAlpha = (vignette / 100f).coerceIn(0f, 0.85f)
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = vAlpha))
                                )
                            )
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                if (isVideoMode) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        GpuVideoPreviewComponent(
                            videoUri = videoUri,
                            currentFilter = if (showOriginalCompare) FilterPreset.ORIGINAL else currentFilter,
                            brightness = if (showOriginalCompare) 0f else brightness,
                            contrast = if (showOriginalCompare) 1f else contrast,
                            saturation = if (showOriginalCompare) 1f else saturation,
                            temperature = if (showOriginalCompare) 0f else temperature,
                            vignette = if (showOriginalCompare) 0f else vignette,
                            isPlaying = isVideoPlaying,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    rotationZ = rotation.toFloat()
                                    scaleX = if (flipH) -1f else 1f
                                    scaleY = if (flipV) -1f else 1f
                                }
                        )

                        // GPU Filter Badge
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(StudioSecondaryPink.copy(alpha = 0.85f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "GPU OPENGL ES 2.0 LIVE SHADER ⚡",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Play/Pause Overlay Controller
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.75f))
                                .clickable { viewModel.toggleVideoPlaying() }
                                .padding(10.dp)
                        ) {
                            Icon(
                                imageVector = if (isVideoPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play/Pause Video",
                                tint = StudioTertiaryCyan,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                } else {
                    Image(
                        painter = painterResource(id = activeImage.drawableResId),
                        contentDescription = "Main Edited Canvas",
                        colorFilter = colorFilter,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                rotationZ = rotation.toFloat()
                                scaleX = if (flipH) -1f else 1f
                                scaleY = if (flipV) -1f else 1f
                            },
                        contentScale = ContentScale.Fit
                    )
                }

                // Draggable Text Overlay Layer
                if (textOverlay.text.isNotBlank() && !showOriginalCompare) {
                    var textOffsetX by remember { mutableStateOf(textOverlay.positionX) }
                    var textOffsetY by remember { mutableStateOf(textOverlay.positionY) }

                    Box(
                        modifier = Modifier
                            .offset { IntOffset(textOffsetX.roundToInt(), textOffsetY.roundToInt()) }
                            .pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    textOffsetX += dragAmount.x
                                    textOffsetY += dragAmount.y
                                    viewModel.updateTextOverlay(
                                        positionX = textOffsetX,
                                        positionY = textOffsetY
                                    )
                                }
                            }
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (textOverlay.hasBackground) textOverlay.backgroundColor
                                else Color.Transparent
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = textOverlay.text,
                            color = textOverlay.color,
                            fontSize = textOverlay.fontSizeSp.sp,
                            fontWeight = if (textOverlay.isBold) FontWeight.Bold else FontWeight.Normal,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Draggable and Resizable Interactive Sticker Overlay
                if (stickerOverlay.emoji.isNotBlank() && !showOriginalCompare) {
                    DraggableResizableStickerComponent(
                        stickerOverlay = stickerOverlay,
                        onUpdatePositionAndScale = { scale, posX, posY, rotationDeg ->
                            viewModel.updateStickerPosition(
                                scale = scale,
                                posX = posX,
                                posY = posY,
                                rotationDeg = rotationDeg
                            )
                        },
                        onRemoveSticker = {
                            viewModel.clearSticker()
                        }
                    )
                }

                // Comparison Badge
                if (showOriginalCompare) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(12.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(StudioSecondaryPink)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "ORIGINAL UNFILTERED VIEW",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Bottom Navigation Tabs Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioCardBg)
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            TabCategoryButton(
                icon = Icons.Default.Palette,
                label = "Filters",
                isSelected = activeTab == EditorTab.FILTERS,
                onClick = { viewModel.setActiveTab(EditorTab.FILTERS) }
            )
            TabCategoryButton(
                icon = Icons.Default.Tune,
                label = "Adjust",
                isSelected = activeTab == EditorTab.ADJUST,
                onClick = { viewModel.setActiveTab(EditorTab.ADJUST) }
            )
            TabCategoryButton(
                icon = Icons.Default.Crop,
                label = "Transform",
                isSelected = activeTab == EditorTab.TRANSFORM,
                onClick = { viewModel.setActiveTab(EditorTab.TRANSFORM) }
            )
            TabCategoryButton(
                icon = Icons.Default.TextFields,
                label = "Text",
                isSelected = activeTab == EditorTab.TEXT,
                onClick = { viewModel.setActiveTab(EditorTab.TEXT) }
            )
            TabCategoryButton(
                icon = Icons.Default.EmojiEmotions,
                label = "Stickers",
                isSelected = activeTab == EditorTab.STICKERS,
                onClick = { viewModel.setActiveTab(EditorTab.STICKERS) }
            )
            TabCategoryButton(
                icon = Icons.Default.AutoAwesome,
                label = "AI Magic",
                isSelected = activeTab == EditorTab.AI_MAGIC,
                onClick = { viewModel.setActiveTab(EditorTab.AI_MAGIC) }
            )
        }

        // Bottom Controls Panel Container
        AnimatedVisibility(
            visible = true,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it })
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(StudioCardBg)
                    .padding(12.dp)
            ) {
                when (activeTab) {
                    EditorTab.FILTERS -> FiltersTabSheet(viewModel = viewModel)
                    EditorTab.ADJUST -> AdjustmentsTabSheet(viewModel = viewModel)
                    EditorTab.TRANSFORM -> TransformTabSheet(viewModel = viewModel)
                    EditorTab.TEXT -> TextTabSheet(viewModel = viewModel)
                    EditorTab.STICKERS -> StickersTabSheet(
                        viewModel = viewModel,
                        onOpenBottomSheet = { showStickerBottomSheet = true }
                    )
                    EditorTab.AI_MAGIC -> AiMagicTabSheet(
                        viewModel = viewModel,
                        aiCaption = aiCaption,
                        isGenerating = isGeneratingCaption,
                        onCopyCaption = { caption ->
                            clipboardManager.setText(AnnotatedString(caption))
                            Toast.makeText(context, "AI Caption Copied!", Toast.LENGTH_SHORT).show()
                        }
                    )
                    EditorTab.COLLAGE -> {}
                }
            }
        }
    }

    // Save Title Dialog
    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = {
                Text(
                    text = "Save & Export Media",
                    color = StudioTextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = "Enter a title to save to project database or export to device gallery:",
                        color = StudioTextMuted,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = saveTitleInput,
                        onValueChange = { saveTitleInput = it },
                        placeholder = { Text("e.g. Sunset Glow #1") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = StudioPrimaryIndigo,
                            unfocusedBorderColor = StudioTextMuted
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            viewModel.saveCurrentProject(saveTitleInput)
                            showSaveDialog = false
                            saveTitleInput = ""
                            Toast.makeText(context, "Saved to App Projects!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = StudioPrimaryIndigo),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Save Local", color = Color.White)
                    }

                    Button(
                        onClick = {
                            viewModel.saveCurrentProject(saveTitleInput)
                            viewModel.exportCurrentToGallery(context) { exportedUri ->
                                showSaveDialog = false
                                saveTitleInput = ""
                                if (exportedUri != null) {
                                    Toast.makeText(
                                        context,
                                        "Exported to System MediaStore Gallery! 🖼️",
                                        Toast.LENGTH_LONG
                                    ).show()
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Saved project locally",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = StudioSecondaryPink),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Export Gallery 📸", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancel", color = StudioTextMuted)
                }
            },
            containerColor = StudioCardBg
        )
    }

    // Sticker Selection Bottom Sheet
    if (showStickerBottomSheet) {
        StickerSelectionBottomSheet(
            onStickerSelected = { emoji ->
                viewModel.setSticker(emoji)
                showStickerBottomSheet = false
                Toast.makeText(context, "Sticker Placed! Drag or use corner handles to scale 🎨", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showStickerBottomSheet = false }
        )
    }
}

@Composable
private fun TabCategoryButton(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) StudioSecondaryPink else StudioTextMuted,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            ),
            color = if (isSelected) StudioSecondaryPink else StudioTextMuted
        )
    }
}

@Composable
private fun FiltersTabSheet(viewModel: EditorViewModel) {
    val activeImage by viewModel.selectedImage.collectAsState()
    val currentFilter by viewModel.currentFilter.collectAsState()

    Column {
        Text(
            text = "LIVE FILTER PRESETS",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            ),
            color = StudioTertiaryCyan
        )
        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(end = 12.dp)
        ) {
            items(FilterPreset.entries.toTypedArray()) { preset ->
                val isSelected = preset == currentFilter
                Box(
                    modifier = Modifier
                        .width(95.dp)
                        .height(130.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) StudioSecondaryPink else StudioCardBg,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { viewModel.setFilter(preset) }
                ) {
                    Image(
                        painter = painterResource(id = activeImage.drawableResId),
                        contentDescription = preset.displayName,
                        colorFilter = ColorMatrixUtils.createCombinedColorFilter(
                            preset = preset,
                            brightness = 0f,
                            contrast = 1.0f,
                            saturation = 1.0f,
                            temperature = 0f
                        ),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = preset.iconEmoji,
                            fontSize = 16.sp
                        )
                        Text(
                            text = preset.displayName,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdjustmentsTabSheet(viewModel: EditorViewModel) {
    val brightness by viewModel.brightness.collectAsState()
    val contrast by viewModel.contrast.collectAsState()
    val saturation by viewModel.saturation.collectAsState()
    val temperature by viewModel.temperature.collectAsState()
    val vignette by viewModel.vignette.collectAsState()

    var selectedAdjustMode by remember { mutableStateOf("Brightness") }

    Column {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(listOf("Brightness", "Contrast", "Saturation", "Warmth", "Vignette")) { mode ->
                val isSel = selectedAdjustMode == mode
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSel) StudioPrimaryIndigo else StudioDarkBg)
                        .clickable { selectedAdjustMode = mode }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = mode,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isSel) Color.White else StudioTextMuted
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        when (selectedAdjustMode) {
            "Brightness" -> AdjustmentSliderRow(
                label = "Brightness Level",
                value = brightness,
                valueRange = -100f..100f,
                formattedValue = "${brightness.toInt()}",
                onValueChange = { viewModel.setBrightness(it) }
            )
            "Contrast" -> AdjustmentSliderRow(
                label = "Contrast Multiplier",
                value = contrast,
                valueRange = 0.5f..2.0f,
                formattedValue = String.format("%.2f", contrast),
                onValueChange = { viewModel.setContrast(it) }
            )
            "Saturation" -> AdjustmentSliderRow(
                label = "Color Saturation",
                value = saturation,
                valueRange = 0.0f..2.0f,
                formattedValue = String.format("%.2f", saturation),
                onValueChange = { viewModel.setSaturation(it) }
            )
            "Warmth" -> AdjustmentSliderRow(
                label = "Temperature Tint",
                value = temperature,
                valueRange = -50f..50f,
                formattedValue = "${temperature.toInt()}",
                onValueChange = { viewModel.setTemperature(it) }
            )
            "Vignette" -> AdjustmentSliderRow(
                label = "Vignette Dark Corners",
                value = vignette,
                valueRange = 0f..100f,
                formattedValue = "${vignette.toInt()}%",
                onValueChange = { viewModel.setVignette(it) }
            )
        }
    }
}

@Composable
private fun AdjustmentSliderRow(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    formattedValue: String,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = StudioTextPrimary
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(StudioPrimaryIndigo.copy(alpha = 0.2f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = formattedValue,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = StudioTertiaryCyan
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = StudioSecondaryPink,
                activeTrackColor = StudioPrimaryIndigo,
                inactiveTrackColor = StudioDarkBg
            )
        )
    }
}

@Composable
private fun TransformTabSheet(viewModel: EditorViewModel) {
    val currentAspect by viewModel.aspectRatio.collectAsState()

    Column {
        Text(
            text = "ASPECT RATIO CROP & ROTATE",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            ),
            color = StudioTertiaryCyan
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(CropAspectRatio.entries.toTypedArray()) { aspect ->
                val isSel = aspect == currentAspect
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSel) StudioSecondaryPink else StudioDarkBg)
                        .clickable { viewModel.setCropAspectRatio(aspect) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = aspect.displayName,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isSel) Color.White else StudioTextMuted
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { viewModel.rotate90() },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = StudioDarkBg),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.RotateRight,
                    contentDescription = "Rotate 90",
                    tint = StudioPrimaryIndigo
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Rotate 90°", color = StudioTextPrimary)
            }

            Button(
                onClick = { viewModel.toggleFlipH() },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = StudioDarkBg),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Flip,
                    contentDescription = "Flip Horizontal",
                    tint = StudioSecondaryPink
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Flip H", color = StudioTextPrimary)
            }

            Button(
                onClick = { viewModel.toggleFlipV() },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = StudioDarkBg),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Flip,
                    contentDescription = "Flip Vertical",
                    tint = StudioTertiaryCyan
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Flip V", color = StudioTextPrimary)
            }
        }
    }
}

@Composable
private fun TextTabSheet(viewModel: EditorViewModel) {
    val textOverlay by viewModel.textOverlay.collectAsState()

    val colors = listOf(
        Color.White,
        Color.Black,
        Color(0xFFF59E0B),
        Color(0xFFEC4899),
        Color(0xFF06B6D4),
        Color(0xFF10B981)
    )

    Column {
        OutlinedTextField(
            value = textOverlay.text,
            onValueChange = { viewModel.updateTextOverlay(text = it) },
            placeholder = { Text("Add custom caption text...", color = StudioTextMuted) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = StudioPrimaryIndigo,
                unfocusedBorderColor = StudioDarkBg
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                colors.forEach { color ->
                    val isSel = textOverlay.color == color
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (isSel) 3.dp else 1.dp,
                                color = if (isSel) StudioPrimaryIndigo else StudioDarkBg,
                                shape = CircleShape
                            )
                            .clickable { viewModel.updateTextOverlay(color = color) }
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Bg Pill",
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioTextMuted
                )
                Spacer(modifier = Modifier.width(6.dp))
                Switch(
                    checked = textOverlay.hasBackground,
                    onCheckedChange = { viewModel.updateTextOverlay(hasBackground = it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = StudioSecondaryPink,
                        checkedTrackColor = StudioPrimaryIndigo
                    )
                )
            }
        }
    }
}

@Composable
private fun StickersTabSheet(
    viewModel: EditorViewModel,
    onOpenBottomSheet: () -> Unit
) {
    val stickerOverlay by viewModel.stickerOverlay.collectAsState()

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onOpenBottomSheet,
                colors = ButtonDefaults.buttonColors(containerColor = StudioPrimaryIndigo),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEmotions,
                    contentDescription = "Pick Sticker",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Open Sticker Sheet 🏷️", color = Color.White, fontWeight = FontWeight.Bold)
            }

            if (stickerOverlay.emoji.isNotBlank()) {
                Button(
                    onClick = { viewModel.clearSticker() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Remove Sticker ❌", color = Color.Red, style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (stickerOverlay.emoji.isNotBlank()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Scale Size (${String.format("%.1f", stickerOverlay.scale)}x)",
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioTextMuted
                    )
                    Slider(
                        value = stickerOverlay.scale,
                        onValueChange = { viewModel.updateStickerPosition(scale = it) },
                        valueRange = 0.3f..3.5f,
                        colors = SliderDefaults.colors(
                            thumbColor = StudioSecondaryPink,
                            activeTrackColor = StudioPrimaryIndigo
                        )
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Rotation Angle (${stickerOverlay.rotationDeg.toInt()}°)",
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioTextMuted
                    )
                    Slider(
                        value = stickerOverlay.rotationDeg,
                        onValueChange = { viewModel.updateStickerPosition(rotationDeg = it) },
                        valueRange = -180f..180f,
                        colors = SliderDefaults.colors(
                            thumbColor = StudioTertiaryCyan,
                            activeTrackColor = StudioPrimaryIndigo
                        )
                    )
                }
            }
        } else {
            Text(
                text = "QUICK EMOJI PICKER",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                ),
                color = StudioTertiaryCyan
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(POPULAR_STICKERS) { emoji ->
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(StudioDarkBg)
                            .border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
                            .clickable { viewModel.setSticker(emoji) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = emoji, fontSize = 22.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun DraggableResizableStickerComponent(
    stickerOverlay: StickerOverlayState,
    onUpdatePositionAndScale: (scale: Float, posX: Float, posY: Float, rotationDeg: Float) -> Unit,
    onRemoveSticker: () -> Unit
) {
    var offsetX by remember(stickerOverlay.emoji) { mutableStateOf(stickerOverlay.positionX) }
    var offsetY by remember(stickerOverlay.emoji) { mutableStateOf(stickerOverlay.positionY) }
    var scale by remember(stickerOverlay.emoji) { mutableStateOf(stickerOverlay.scale) }
    var rotation by remember(stickerOverlay.emoji) { mutableStateOf(stickerOverlay.rotationDeg) }

    remember(stickerOverlay.scale, stickerOverlay.rotationDeg) {
        scale = stickerOverlay.scale
        rotation = stickerOverlay.rotationDeg
        true
    }

    var isSelected by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .pointerInput(stickerOverlay.emoji) {
                detectTransformGestures { _, pan, zoom, gestureRotation ->
                    offsetX += pan.x
                    offsetY += pan.y
                    scale = (scale * zoom).coerceIn(0.3f, 4.0f)
                    rotation += gestureRotation
                    onUpdatePositionAndScale(scale, offsetX, offsetY, rotation)
                }
            }
    ) {
        Box(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    rotationZ = rotation
                }
                .clickable { isSelected = !isSelected }
                .then(
                    if (isSelected) {
                        Modifier
                            .border(
                                width = 1.5.dp,
                                color = StudioSecondaryPink,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .padding(10.dp)
                    } else {
                        Modifier.padding(10.dp)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stickerOverlay.emoji,
                fontSize = 48.sp,
                textAlign = TextAlign.Center
            )

            if (isSelected) {
                // Delete Handle (Top-Left)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-12).dp, y = (-12).dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color.Red)
                        .clickable { onRemoveSticker() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Remove Sticker",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }

                // Resize / Scale Handle (Bottom-Right)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 12.dp, y = 12.dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(StudioSecondaryPink)
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val deltaScale = (dragAmount.x + dragAmount.y) * 0.015f
                                scale = (scale + deltaScale).coerceIn(0.3f, 4.0f)
                                onUpdatePositionAndScale(scale, offsetX, offsetY, rotation)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenInFull,
                        contentDescription = "Resize Sticker",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }

                // Rotate Handle (Top-Right)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 12.dp, y = (-12).dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(StudioPrimaryIndigo)
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                rotation += dragAmount.x
                                onUpdatePositionAndScale(scale, offsetX, offsetY, rotation)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.RotateRight,
                        contentDescription = "Rotate Sticker",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StickerSelectionBottomSheet(
    onStickerSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedCategoryIndex by remember { mutableStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = StudioCardBg,
        scrimColor = Color.Black.copy(alpha = 0.7f),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.EmojiEmotions,
                        contentDescription = "Stickers",
                        tint = StudioSecondaryPink,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sticker Gallery & Badges 🏷️✨",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = StudioTextPrimary
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = StudioTextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search stickers or badges...", color = StudioTextMuted) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = StudioTertiaryCyan
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = StudioTextMuted)
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = StudioSecondaryPink,
                    unfocusedBorderColor = StudioDarkBg,
                    focusedContainerColor = StudioDarkBg,
                    unfocusedContainerColor = StudioDarkBg
                ),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(STICKER_CATEGORIES) { index, category ->
                    val isSel = index == selectedCategoryIndex && searchQuery.isEmpty()
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSel) StudioPrimaryIndigo else StudioDarkBg)
                            .clickable {
                                selectedCategoryIndex = index
                                searchQuery = ""
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(category.iconEmoji, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = category.categoryName,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = if (isSel) Color.White else StudioTextMuted
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            val activeCategory = STICKER_CATEGORIES[selectedCategoryIndex]
            val displayedStickers = if (searchQuery.isNotBlank()) {
                STICKER_CATEGORIES.flatMap { it.stickers }.distinct()
                    .filter { it.contains(searchQuery) }
                    .ifEmpty { activeCategory.stickers }
            } else {
                activeCategory.stickers
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(6),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .padding(bottom = 16.dp)
            ) {
                items(displayedStickers) { stickerEmoji ->
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(StudioDarkBg)
                            .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
                            .clickable {
                                onStickerSelected(stickerEmoji)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stickerEmoji,
                            fontSize = 28.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AiMagicTabSheet(
    viewModel: EditorViewModel,
    aiCaption: String,
    isGenerating: Boolean,
    onCopyCaption: (String) -> Unit
) {
    var aiPromptNote by remember { mutableStateOf("") }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "GEMINI AI MAGIC ASSISTANT",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                ),
                color = StudioTertiaryCyan
            )

            Button(
                onClick = { viewModel.generateAiCaption(aiPromptNote) },
                enabled = !isGenerating,
                colors = ButtonDefaults.buttonColors(containerColor = StudioPrimaryIndigo),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = "Generate",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Generate Caption", color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (aiCaption.isNotBlank()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = StudioDarkBg),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = aiCaption,
                        style = MaterialTheme.typography.bodySmall,
                        color = StudioTextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { onCopyCaption(aiCaption) }) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy",
                            tint = StudioSecondaryPink
                        )
                    }
                }
            }
        } else {
            OutlinedTextField(
                value = aiPromptNote,
                onValueChange = { aiPromptNote = it },
                placeholder = { Text("Describe photo vibe (e.g. Sunset beach in Bali)", color = StudioTextMuted) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = StudioPrimaryIndigo,
                    unfocusedBorderColor = StudioDarkBg
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
