package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DEFAULT_SAMPLE_IMAGES
import com.example.ui.theme.StudioCardBg
import com.example.ui.theme.StudioDarkBg
import com.example.ui.theme.StudioPrimaryIndigo
import com.example.ui.theme.StudioSecondaryPink
import com.example.ui.theme.StudioTertiaryCyan
import com.example.ui.theme.StudioTextMuted
import com.example.ui.theme.StudioTextPrimary
import com.example.viewmodel.EditorViewModel

@Composable
fun CollageStudioScreen(
    viewModel: EditorViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val collageImages by viewModel.selectedCollageImages.collectAsState()
    val cornerRadius by viewModel.collageCornerRadius.collectAsState()
    val spacing by viewModel.collageSpacing.collectAsState()

    var frameColor by remember { mutableStateOf(StudioCardBg) }

    val frameColors = listOf(
        StudioCardBg,
        Color.White,
        Color.Black,
        StudioPrimaryIndigo,
        StudioSecondaryPink,
        StudioTertiaryCyan
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioDarkBg)
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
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
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Collage Grid Studio",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = StudioTextPrimary
                )
            }

            Button(
                onClick = {
                    viewModel.saveCurrentProject("Collage Grid Edit")
                    viewModel.exportCurrentToGallery(context) { uri ->
                        if (uri != null) {
                            Toast.makeText(context, "Collage Saved & Exported to System Gallery! 🖼️", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(context, "Collage Saved to App Projects!", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                modifier = Modifier
                    .testTag("save_collage_button")
                    .height(40.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StudioSecondaryPink),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = "Save Collage",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        // Live Collage Preview Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(16.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(frameColor)
                .padding(spacing.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(spacing.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(spacing.dp)
                ) {
                    if (collageImages.isNotEmpty()) {
                        Image(
                            painter = painterResource(id = collageImages[0].drawableResId),
                            contentDescription = "Collage Item 1",
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(cornerRadius.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                    if (collageImages.size > 1) {
                        Image(
                            painter = painterResource(id = collageImages[1].drawableResId),
                            contentDescription = "Collage Item 2",
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(cornerRadius.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                if (collageImages.size > 2) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(spacing.dp)
                    ) {
                        Image(
                            painter = painterResource(id = collageImages[2].drawableResId),
                            contentDescription = "Collage Item 3",
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(cornerRadius.dp)),
                            contentScale = ContentScale.Crop
                        )
                        if (collageImages.size > 3) {
                            Image(
                                painter = painterResource(id = collageImages[3].drawableResId),
                                contentDescription = "Collage Item 4",
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(cornerRadius.dp)),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(cornerRadius.dp))
                                    .background(StudioDarkBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.GridOn,
                                    contentDescription = "Empty Grid",
                                    tint = StudioTextMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        // Customization Controls Sheet
        Card(
            colors = CardDefaults.cardColors(containerColor = StudioCardBg),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "COLLAGE STYLING CONTROLS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = StudioTertiaryCyan
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Corner Roundness",
                        style = MaterialTheme.typography.titleSmall,
                        color = StudioTextPrimary
                    )
                    Text(
                        text = "${cornerRadius.toInt()} dp",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = StudioSecondaryPink
                    )
                }
                Slider(
                    value = cornerRadius,
                    onValueChange = { viewModel.setCollageCornerRadius(it) },
                    valueRange = 0f..32f,
                    colors = SliderDefaults.colors(
                        thumbColor = StudioSecondaryPink,
                        activeTrackColor = StudioPrimaryIndigo,
                        inactiveTrackColor = StudioDarkBg
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Grid Spacing Gap",
                        style = MaterialTheme.typography.titleSmall,
                        color = StudioTextPrimary
                    )
                    Text(
                        text = "${spacing.toInt()} dp",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = StudioTertiaryCyan
                    )
                }
                Slider(
                    value = spacing,
                    onValueChange = { viewModel.setCollageSpacing(it) },
                    valueRange = 0f..24f,
                    colors = SliderDefaults.colors(
                        thumbColor = StudioTertiaryCyan,
                        activeTrackColor = StudioPrimaryIndigo,
                        inactiveTrackColor = StudioDarkBg
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Frame Background Color",
                    style = MaterialTheme.typography.titleSmall,
                    color = StudioTextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    frameColors.forEach { color ->
                        val isSel = frameColor == color
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isSel) 3.dp else 1.dp,
                                    color = if (isSel) StudioSecondaryPink else StudioDarkBg,
                                    shape = CircleShape
                                )
                                .clickable { frameColor = color }
                        )
                    }
                }
            }
        }
    }
}
