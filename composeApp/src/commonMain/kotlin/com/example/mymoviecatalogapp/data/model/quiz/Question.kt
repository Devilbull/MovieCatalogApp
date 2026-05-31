package com.example.mymoviecatalogapp.data.model.quiz

data class Question(
    val text: String,
    val type: QuestionType,
    val movieTitle: String,
    val correctAns: String,
    val choices: List<String>,
    val picture: String? = null,
)
