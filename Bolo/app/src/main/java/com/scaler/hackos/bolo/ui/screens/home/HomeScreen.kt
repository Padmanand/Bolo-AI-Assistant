package com.scaler.hackos.bolo.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scaler.hackos.bolo.data.model.Language
import com.scaler.hackos.bolo.localization.BoloStrings
import com.scaler.hackos.bolo.ui.components.BoloNavDestination
import com.scaler.hackos.bolo.ui.components.MicButton
import com.scaler.hackos.bolo.ui.theme.DeepBluePrimary
import com.scaler.hackos.bolo.ui.theme.SaffronSecondary
import com.scaler.hackos.bolo.ui.theme.SubtleGreenAccent
import kotlin.collections.listOf

@Composable
fun HomeScreen(
    currentLanguage: Language,
    isListening: Boolean,
    onStartListening: () -> Unit,
    onNavigate: (BoloNavDestination) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Banner Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DeepBluePrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Namaste! 🙏",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = SaffronSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = BoloStrings.speakUnderstandAct(currentLanguage),
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        // Hero Oversized Microphone Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    Text(
                        text = "Speak Your Request in ${currentLanguage.nativeName}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepBluePrimary
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    MicButton(
                        isListening = isListening,
                        currentLanguage = currentLanguage,
                        buttonSize = 90.dp,
                        onClick = onStartListening
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Example: \"Do kilo cheeni aur ek litre tel add karo\"",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
        }

        // 3 Core Module Shortcuts
        item {
            Text(
                text = "Assistant Modules",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DeepBluePrimary
            )
        }

        item {
            ModuleShortcutCard(
                title = BoloStrings.navShop(currentLanguage),
                subtitle = "Kirana orders, Udhar ledger & digital bills",
                icon = Icons.Default.AccountBalance,
                badgeColor = SaffronSecondary,
                onClick = { onNavigate(BoloNavDestination.SHOP) }
            )
        }

        item {
            ModuleShortcutCard(
                title = BoloStrings.navCivic(currentLanguage),
                subtitle = "Water, streetlights & civic complaint drafts",
                icon = Icons.Default.AccountBalance,
                badgeColor = DeepBluePrimary,
                onClick = { onNavigate(BoloNavDestination.CIVIC) }
            )
        }

        item {
            ModuleShortcutCard(
                title = BoloStrings.navLearn(currentLanguage),
                subtitle = "Multilingual Q&A, textbook scanner & quizzes",
                icon = Icons.Default.School,
                badgeColor = SubtleGreenAccent,
                onClick = { onNavigate(BoloNavDestination.LEARN) }
            )
        }

        // Sample Voice Prompts List
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Try Speaking These Commands",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DeepBluePrimary
            )
        }

        val samplePrompts = listOf(
            "\"Ramesh ke khate me 350 rupaye udhar add karo\"",
            "\"Mere mohalle me paani ki samasya hai\"",
            "\"Speed ka matalab kya hota hai?\""
        )

        samplePrompts.forEach { promptStr: String ->
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onStartListening() }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = null,
                            tint = SaffronSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = promptStr,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = DeepBluePrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModuleShortcutCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeColor: Color,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(badgeColor.copy(alpha = 0.15f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = badgeColor,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepBluePrimary
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = "Navigate",
                tint = Color.Gray
            )
        }
    }
}
