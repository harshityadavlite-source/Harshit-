package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.StudioDarkBg
import com.example.ui.theme.StudioPrimaryIndigo
import com.example.ui.theme.StudioSecondaryPink
import com.example.ui.theme.StudioTertiaryCyan
import com.example.ui.theme.StudioTextMuted
import com.example.ui.theme.StudioTextPrimary
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onContinueToHome: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(2200)
        onContinueToHome()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scalePulse by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioDarkBg),
        contentAlignment = Alignment.Center
    ) {
        // Glowing background gradient circle
        Box(
            modifier = Modifier
                .size(280.dp)
                .scale(scalePulse)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            StudioPrimaryIndigo.copy(alpha = 0.4f),
                            StudioSecondaryPink.copy(alpha = 0.2f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            // Logo Container with Neon Circular Ring
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(StudioPrimaryIndigo, StudioSecondaryPink, StudioTertiaryCyan)
                        )
                    )
                    .border(3.dp, StudioSecondaryPink, CircleShape)
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.harshit_brand_logo),
                    contentDescription = "Harshit Editor Brand Logo",
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "HARSHIT EDITOR",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp
                ),
                color = StudioTextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Creative Visual Media & Photo Studio",
                style = MaterialTheme.typography.bodyMedium,
                color = StudioTextMuted
            )

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = onContinueToHome,
                modifier = Modifier
                    .testTag("splash_enter_button")
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StudioPrimaryIndigo
                )
            ) {
                Text(
                    text = "Open Editor Studio ✨",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
        }
    }
}
