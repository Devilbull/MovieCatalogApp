package com.example.mymoviecatalogapp.data.repository

import com.example.mymoviecatalogapp.data.model.quiz.QuizScore
import kotlinx.coroutines.flow.Flow

interface QuizRepository {
    suspend fun saveQuizScore(score: QuizScore)

    fun getAllQuizScores(): Flow<List<QuizScore>>

    fun getQuizHighScore(): Flow<Double?>

}