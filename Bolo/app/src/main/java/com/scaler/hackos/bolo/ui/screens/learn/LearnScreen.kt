package com.scaler.hackos.bolo.ui.screens.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.School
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
import com.scaler.hackos.bolo.data.model.Language
import com.scaler.hackos.bolo.data.model.LearningLesson
import com.scaler.hackos.bolo.data.model.VocabularyWord
import com.scaler.hackos.bolo.ui.theme.DeepBluePrimary
import com.scaler.hackos.bolo.ui.theme.SaffronSecondary
import com.scaler.hackos.bolo.ui.theme.SubtleGreenAccent
import kotlin.collections.listOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnScreen(
    lessons: List<LearningLesson>,
    vocabularyWords: List<VocabularyWord>,
    currentLanguage: Language,
    onStartVoiceQuestion: () -> Unit,
    onScanTextbook: () -> Unit,
    onSpeakWord: (String) -> Unit
) {
    var quizAnswerIndex by remember { mutableIntStateOf(-1) }
    var quizSubmitted by remember { mutableStateOf(false) }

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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Learn & Education Assistant",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = SaffronSecondary
                        )
                        IconButton(onClick = onScanTextbook) {
                            Icon(Icons.Default.CameraAlt, contentDescription = "Scan Textbook", tint = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Ask any question in ${currentLanguage.nativeName} or scan textbook photo",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onStartVoiceQuestion,
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronSecondary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Ask AI Question by Voice", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        // Daily Vocabulary Card
        if (vocabularyWords.size > 0) {
            val vocab = vocabularyWords[0]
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
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.size(36.dp).clip(CircleShape).background(SubtleGreenAccent.copy(alpha = 0.15f))
                                ) {
                                    Icon(Icons.Default.School, contentDescription = null, tint = SubtleGreenAccent, modifier = Modifier.size(20.dp))
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(text = "Daily Vocabulary Word", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DeepBluePrimary)
                            }
                            IconButton(onClick = { onSpeakWord("${vocab.englishWord}. ${vocab.regionalWord}. ${vocab.meaning}") }) {
                                Icon(Icons.Default.VolumeUp, contentDescription = "Pronounce", tint = SaffronSecondary)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "${vocab.englishWord} = ${vocab.regionalWord}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DeepBluePrimary)
                        Text(text = "Pronunciation: ${vocab.pronunciationHint}", fontSize = 12.sp, color = SaffronSecondary, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "Meaning: ${vocab.meaning}", fontSize = 13.sp, color = Color.DarkGray)
                        Text(text = "Example: \"${vocab.exampleSentence}\"", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
        }

        // Interactive Practice Quiz
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Interactive Quick Quiz", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DeepBluePrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "If an auto-rickshaw travels 60 km in 2 hours, what is its speed?", fontSize = 14.sp, color = Color.DarkGray)

                    Spacer(modifier = Modifier.height(12.dp))
                    val options = listOf("15 km/hr", "30 km/hr", "45 km/hr", "60 km/hr")
                    for (index in 0..3) {
                        val opt = options[index]
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (quizAnswerIndex == index) SubtleGreenAccent.copy(alpha = 0.2f) else Color(0xFFF1F5F9)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    quizAnswerIndex = index
                                    quizSubmitted = true
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "${index + 1}. $opt", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = DeepBluePrimary)
                            }
                        }
                    }

                    if (quizSubmitted) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SubtleGreenAccent)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (quizAnswerIndex == 1) "Correct! Speed = Distance / Time = 60 / 2 = 30 km/hr" else "Correct Answer is 30 km/hr (60 / 2)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (quizAnswerIndex == 1) SubtleGreenAccent else Color.Red
                            )
                        }
                    }
                }
            }
        }

        // Lessons List
        item {
            Text(text = "Recent Lessons (${lessons.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DeepBluePrimary)
        }

        for (lesson in lessons) {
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
                            Text(text = "${lesson.subject}: ${lesson.topic}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DeepBluePrimary)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(SaffronSecondary.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(text = lesson.difficulty, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SaffronSecondary)
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = lesson.explanation, fontSize = 14.sp, color = Color.DarkGray)
                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(SubtleGreenAccent.copy(alpha = 0.08f))
                                .padding(10.dp)
                        ) {
                            Text(text = "🇮🇳 Real-life Example: ${lesson.indianExample}", fontSize = 12.sp, color = DeepBluePrimary, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}
