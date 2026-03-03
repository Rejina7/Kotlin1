package com.example.kotlin1.model

data class QuestionModel(
    val id: String = "",
    val category: String = "",
    val question: String = "",
    val options: List<String> = listOf(),
    val answerIndex: Int = 0
)
