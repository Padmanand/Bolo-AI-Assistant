package com.scaler.hackos.bolo.data.model

import kotlin.collections.listOf

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctAnswerIndex: Int,
    val explanation: String
)

data class LearningLesson(
    val id: Long = 0,
    val subject: String, // Mathematics, Science, English, General Knowledge
    val topic: String,
    val explanation: String,
    val indianExample: String,
    val quizQuestions: List<QuizQuestion> = listOf(),
    val difficulty: String = "Beginner",
    val timestamp: String
)

data class VocabularyWord(
    val id: Long = 0,
    val englishWord: String,
    val regionalWord: String,
    val meaning: String,
    val exampleSentence: String,
    val pronunciationHint: String
)
