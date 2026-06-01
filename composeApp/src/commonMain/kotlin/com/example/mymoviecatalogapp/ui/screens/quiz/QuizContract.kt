package com.example.mymoviecatalogapp.ui.screens.quiz

import com.example.mymoviecatalogapp.data.model.quiz.Question
import com.example.mymoviecatalogapp.data.model.quiz.QuizPart

interface QuizContract {

    data class UiState(
        val currPart: QuizPart = QuizPart.Intro,
        val score: Double = .0,
        val error: String? = null,
        val correctAns: Int = 0,
        val wrongAns: Int = 0,
        val duration: Int = 60,
        val questionPlace: Int = 0, // [0,9]
        val exit: Boolean =false,
        val currentQuestion: Question? = null,
        val selectedAnswer: String? = null,

        )

    sealed interface Intent {
        object StartQuiz : Intent
        data class SelectAnswer(val answer: String) : Intent
        object LeaveQuiz : Intent
        object CloseExitDialog : Intent 
        object RequestExit : Intent
    }
}