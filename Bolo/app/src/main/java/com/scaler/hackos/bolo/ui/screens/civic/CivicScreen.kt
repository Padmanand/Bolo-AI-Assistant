package com.scaler.hackos.bolo.ui.screens.civic

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scaler.hackos.bolo.data.model.CivicComplaint
import com.scaler.hackos.bolo.data.model.Language
import com.scaler.hackos.bolo.ui.theme.DeepBluePrimary
import com.scaler.hackos.bolo.ui.theme.SaffronSecondary
import com.scaler.hackos.bolo.ui.theme.SubtleGreenAccent
import kotlin.collections.listOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CivicScreen(
    complaints: List<CivicComplaint>,
    currentLanguage: Language,
    onStartVoiceComplaint: () -> Unit,
    onSubmitManualComplaint: (String, String) -> Unit,
    onAttachPhoto: () -> Unit
) {
    var textInput by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Water Supply") }
    var attachedLocation by remember { mutableStateOf("Ward 12, Main Market Road") }

    val categories = listOf(
        "Water Supply", "Broken Streetlight", "Garbage Collection", "Road Damage", "Ration Card Issue", "Birth Certificate"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Voice Hero Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DeepBluePrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Civic Problem Assistant",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = SaffronSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Speak your complaint naturally in ${currentLanguage.nativeName}",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onStartVoiceComplaint,
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronSecondary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Speak Civic Complaint", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        // Category Filter Chips
        item {
            Text(text = "Select Category", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DeepBluePrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (cat in categories) {
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontWeight = if (selectedCategory == cat) FontWeight.Bold else FontWeight.Normal) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Manual Text & Attachment Box
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Describe Issue or Location Details", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DeepBluePrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = textInput,
                        onValueChange = { textInput = it },
                        placeholder = { Text("e.g. Streetlight pole #4 flickering near main bus stand", color = Color.Gray) },
                        modifier = Modifier.fillMaxWidth(),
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
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row {
                            IconButton(onClick = onAttachPhoto) {
                                Icon(Icons.Default.CameraAlt, contentDescription = "Camera", tint = DeepBluePrimary)
                            }
                            IconButton(onClick = { attachedLocation = "GPS: Lat 12.9716, Long 77.5946 (Fetched)" }) {
                                Icon(Icons.Default.LocationOn, contentDescription = "Location", tint = SaffronSecondary)
                            }
                        }

                        Button(
                            onClick = {
                                if (textInput.length > 0) {
                                    onSubmitManualComplaint(selectedCategory, textInput)
                                    textInput = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepBluePrimary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Save Draft", color = Color.White)
                        }
                    }

                    if (attachedLocation.length > 0) {
                        Text(text = "Location: $attachedLocation", fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }
        }

        // Government Disclaimer Badge
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = SaffronSecondary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Disclaimer: Complaints are saved as clearly labelled Local Drafts. No official government portal is modified without user confirmation.",
                        fontSize = 11.sp,
                        color = Color(0xFF795548)
                    )
                }
            }
        }

        // Complaint Drafts History
        item {
            Text(text = "Saved Local Drafts (${complaints.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DeepBluePrimary)
        }

        for (complaint in complaints) {
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = complaint.category, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DeepBluePrimary)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(SaffronSecondary.copy(alpha = 0.2f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(text = complaint.status, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SaffronSecondary)
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = complaint.description, fontSize = 14.sp, color = Color.DarkGray)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Location: ${complaint.location} • ${complaint.timestamp}", fontSize = 11.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "AI Suggested Action: ${complaint.aiSuggestedAction}", fontSize = 12.sp, color = SubtleGreenAccent, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}
