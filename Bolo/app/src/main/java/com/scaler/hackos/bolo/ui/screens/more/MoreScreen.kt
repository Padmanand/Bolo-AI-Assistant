package com.scaler.hackos.bolo.ui.screens.more

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scaler.hackos.bolo.data.model.Language
import com.scaler.hackos.bolo.localization.BoloStrings
import com.scaler.hackos.bolo.ui.theme.DeepBluePrimary
import com.scaler.hackos.bolo.ui.theme.SaffronSecondary
import com.scaler.hackos.bolo.ui.theme.SubtleGreenAccent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreScreen(
    currentLanguage: Language,
    onLanguageSelected: (Language) -> Unit,
    isLiveAiEnabled: Boolean,
    onToggleLiveAi: (Boolean) -> Unit,
    apiKey: String,
    onSaveApiKey: (String) -> Unit,
    onResetDatabase: () -> Unit
) {
    var apiKeyInput by remember(apiKey) { mutableStateOf(apiKey) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App Header
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DeepBluePrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(text = "BOLO Assistant Settings", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SaffronSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = BoloStrings.tagline(currentLanguage), fontSize = 12.sp, color = Color.White.copy(alpha = 0.9f))
                }
            }
        }

        // Language Selector Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Language, contentDescription = null, tint = DeepBluePrimary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(text = "Preferred Language", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DeepBluePrimary)
                    }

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
                                modifier = Modifier.padding(12.dp),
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
                                    Text(text = "Selected", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SaffronSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Live AI vs Demo Mode Switch Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Psychology, contentDescription = null, tint = SaffronSecondary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(text = "Live AI Mode (Gemini)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DeepBluePrimary)
                                Text(
                                    text = if (isLiveAiEnabled) "Connected to Firebase AI" else "Using Demo Fallback Engine",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        Switch(
                            checked = isLiveAiEnabled,
                            onCheckedChange = { onToggleLiveAi(it) }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = apiKeyInput,
                        onValueChange = {
                            apiKeyInput = it
                            onSaveApiKey(it)
                        },
                        label = { Text("Gemini API Key (Optional)") },
                        placeholder = { Text("Enter Google AI Studio API Key...", color = Color.Gray) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = DeepBluePrimary,
                            unfocusedTextColor = DeepBluePrimary,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = SaffronSecondary,
                            unfocusedBorderColor = Color.LightGray,
                            focusedPlaceholderColor = Color.Gray,
                            unfocusedPlaceholderColor = Color.Gray
                        )
                    )
                }
            }
        }

        // Database & Reset Options
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Database & Offline Storage", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DeepBluePrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Preloaded with sample Kirana products, Udhar ledger, civic complaints & educational quizzes.", fontSize = 12.sp, color = Color.Gray)

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = onResetDatabase,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = DeepBluePrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Reset Demo Data & Clear Cache", color = DeepBluePrimary)
                    }
                }
            }
        }

        // About & Principles
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = SubtleGreenAccent)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(text = "About BOLO", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DeepBluePrimary)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "BOLO – Your Voice. Your Language. Your Digital Assistant.", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = SaffronSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Three Core Principles: Speak. Understand. Act.", fontSize = 12.sp, color = Color.DarkGray)
                    Text(text = "Built for Indian kirana shopkeepers, street vendors, citizens, and learners.", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Version 1.0.0 • Offline-First Native Architecture", fontSize = 11.sp, color = Color.LightGray)
                }
            }
        }
    }
}
