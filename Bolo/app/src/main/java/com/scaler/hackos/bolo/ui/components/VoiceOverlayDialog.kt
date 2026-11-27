package com.scaler.hackos.bolo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.scaler.hackos.bolo.data.model.AiIntentResult
import com.scaler.hackos.bolo.data.model.Language
import com.scaler.hackos.bolo.localization.BoloStrings
import com.scaler.hackos.bolo.ui.theme.DeepBluePrimary
import com.scaler.hackos.bolo.ui.theme.SaffronSecondary
import com.scaler.hackos.bolo.ui.theme.SubtleGreenAccent
import kotlin.collections.listOf

@Composable
fun VoiceOverlayDialog(
    isVisible: Boolean,
    isListening: Boolean,
    isSpeaking: Boolean = false,
    isAiLoading: Boolean = false,
    partialText: String,
    recognizedText: String,
    errorMessage: String?,
    aiResult: AiIntentResult?,
    currentLanguage: Language,
    onDismiss: () -> Unit,
    onStartMic: () -> Unit,
    onProcessText: (String) -> Unit,
    onSpeakTts: (String) -> Unit,
    onStopTts: () -> Unit = {},
    onConfirmAction: (AiIntentResult) -> Unit
) {
    if (!isVisible) return

    // Clear editable text when dialog appears or when new speech is finalized
    var editableText by remember(isVisible) { mutableStateOf(recognizedText) }

    LaunchedEffect(recognizedText) {
        if (recognizedText.length > 0) {
            editableText = recognizedText
        }
    }

    val quickPrompts = listOf(
        "Do kilo cheeni aur ek litre tel add karo",
        "Mere mohalle me paani ki samasya hai Ward 12",
        "Speed ka formula kya hota hai?"
    )

    val scrollState = rememberScrollState()

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .fillMaxSize()
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Bar with Close button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = BoloStrings.appName(currentLanguage),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = DeepBluePrimary
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Listening Mic Indicator
                MicButton(
                    isListening = isListening,
                    currentLanguage = currentLanguage,
                    buttonSize = 64.dp,
                    onClick = onStartMic
                )

                // Live Speech Preview when user is actively speaking
                if (isListening) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Mic, contentDescription = null, tint = SaffronSecondary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (partialText.length > 0) "Listening: \"$partialText\"" else "Listening to your voice...",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = SaffronSecondary
                        )
                    }
                }

                if (errorMessage != null && errorMessage.length > 0) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = errorMessage,
                        fontSize = 11.sp,
                        color = SaffronSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Recognized Speech Preview / Editable Box with Process Button
                Text(
                    text = BoloStrings.editPrompt(currentLanguage),
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = editableText,
                        onValueChange = { editableText = it },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = DeepBluePrimary,
                            unfocusedTextColor = DeepBluePrimary,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = SaffronSecondary,
                            unfocusedBorderColor = Color.LightGray,
                            focusedPlaceholderColor = Color.Gray,
                            unfocusedPlaceholderColor = Color.Gray
                        ),
                        trailingIcon = {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Text", tint = DeepBluePrimary)
                        },
                        placeholder = { Text("Speak or type command here...", color = Color.Gray) }
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            if (editableText.length > 0) {
                                onProcessText(editableText)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronSecondary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(56.dp)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Process", tint = Color.White)
                    }
                }

                // AI Progress Bar Indicator
                if (isAiLoading) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SaffronSecondary.copy(alpha = 0.1f))
                            .padding(14.dp)
                    ) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth().height(6.dp),
                            color = SaffronSecondary,
                            trackColor = Color.LightGray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "✨ Analyzing with Gemini AI...",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepBluePrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Quick Command Chips
                Text(
                    text = "Quick Voice Command Chips (1-Tap Test):",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepBluePrimary,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(6.dp))

                for (i in 0..2) {
                    val prompt = quickPrompts[i]
                    SuggestionChip(
                        onClick = {
                            editableText = prompt
                            onProcessText(prompt)
                        },
                        label = { Text(prompt, fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // AI Recognized Result Summary Box (Scrollable & Full Output View)
                if (aiResult != null) {
                    val summaryText = when (aiResult) {
                        is AiIntentResult.ShopOrderIntent -> aiResult.summaryText
                        is AiIntentResult.CivicComplaintIntent -> aiResult.summaryText
                        is AiIntentResult.LearnQuestionIntent -> aiResult.summaryText
                        is AiIntentResult.GeneralIntent -> aiResult.responseText
                        is AiIntentResult.UnknownIntent -> aiResult.responseText
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(DeepBluePrimary.copy(alpha = 0.06f))
                            .padding(14.dp)
                    ) {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "AI Intent Summary & Response",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SaffronSecondary
                                )

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isSpeaking) {
                                        IconButton(onClick = onStopTts) {
                                            Icon(
                                                Icons.Default.VolumeOff,
                                                contentDescription = "Stop Voice",
                                                tint = SaffronSecondary
                                            )
                                        }
                                    }
                                    IconButton(onClick = { onSpeakTts(summaryText) }) {
                                        Icon(
                                            Icons.Default.VolumeUp,
                                            contentDescription = "Listen Response",
                                            tint = SaffronSecondary
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = summaryText,
                                fontSize = 14.sp,
                                color = DeepBluePrimary,
                                fontWeight = FontWeight.Medium,
                                lineHeight = 20.sp
                            )
                        }
                    }

                    if (isSpeaking) {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onStopTts,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = SaffronSecondary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.VolumeOff, contentDescription = null, tint = SaffronSecondary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Stop Voice Playback", fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Action Confirmation Button
                    Button(
                        onClick = { onConfirmAction(aiResult) },
                        colors = ButtonDefaults.buttonColors(containerColor = SubtleGreenAccent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (aiResult) {
                                is AiIntentResult.ShopOrderIntent -> BoloStrings.confirmOrder(currentLanguage)
                                is AiIntentResult.CivicComplaintIntent -> BoloStrings.confirmDraft(currentLanguage)
                                else -> "Confirm Action"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
