package com.example.kotlin1.model

data class QuestionModel(
    val question: String = "",
    val options: List<String> = listOf(),
    val answerIndex: Int = 0
)
