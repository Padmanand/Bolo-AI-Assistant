package com.scaler.hackos.bolo.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scaler.hackos.bolo.data.model.Language
import com.scaler.hackos.bolo.localization.BoloStrings
import com.scaler.hackos.bolo.ui.theme.SaffronSecondary

@Composable
fun MicButton(
    isListening: Boolean,
    currentLanguage: Language,
    buttonSize: Dp = 80.dp,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "micPulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (isListening) 1.25f else 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(buttonSize * 1.4f)
        ) {
            // Pulsing background ring
            Box(
                modifier = Modifier
                    .size(buttonSize * 1.3f)
                    .scale(scale)
                    .clip(CircleShape)
                    .background(
                        if (isListening) Color(0xFFFF9933).copy(alpha = 0.35f)
                        else SaffronSecondary.copy(alpha = 0.15f)
                    )
            )

            // Inner Mic Circle
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(buttonSize)
                    .clip(CircleShape)
                    .background(SaffronSecondary)
                    .clickable { onClick() }
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = "Microphone",
                    tint = Color.White,
                    modifier = Modifier.size(buttonSize * 0.5f)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (isListening) BoloStrings.listening(currentLanguage) else BoloStrings.speakNow(currentLanguage),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = SaffronSecondary
        )
    }
}
