package com.scaler.hackos.bolo.ui.screens.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scaler.hackos.bolo.data.model.Language
import com.scaler.hackos.bolo.localization.BoloStrings
import com.scaler.hackos.bolo.ui.theme.DeepBluePrimary
import com.scaler.hackos.bolo.ui.theme.SaffronSecondary

@Composable
fun OnboardingScreen(
    currentLanguage: Language,
    onLanguageSelected: (Language) -> Unit,
    onContinue: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBluePrimary)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 40.dp)
        ) {
            Text(
                text = "BOLO",
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold,
                color = SaffronSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = BoloStrings.tagline(currentLanguage),
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.9f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = BoloStrings.speakUnderstandAct(currentLanguage),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = SaffronSecondary,
                textAlign = TextAlign.Center
            )
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Choose Your Language / अपनी भाषा चुनें",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = DeepBluePrimary
                )

                Spacer(modifier = Modifier.height(12.dp))

                for (lang in Language.entries) {
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (lang == currentLanguage) SaffronSecondary.copy(alpha = 0.15f) else Color(0xFFF8FAFC)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        onClick = { onLanguageSelected(lang) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${lang.flagEmoji} ${lang.nativeName} (${lang.displayName})",
                                fontWeight = if (lang == currentLanguage) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 15.sp,
                                color = DeepBluePrimary
                            )
                            if (lang == currentLanguage) {
                                Text(
                                    text = "Selected",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SaffronSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = onContinue,
            colors = ButtonDefaults.buttonColors(containerColor = SaffronSecondary),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 100.dp)
                .height(54.dp)
        ) {
            Text(
                text = "Get Started",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(Icons.Default.ArrowForward, contentDescription = null, tint = Color.White)
        }
    }
}
