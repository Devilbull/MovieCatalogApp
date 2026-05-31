package com.example.mymoviecatalogapp.data.repository

import com.example.mymoviecatalogapp.data.db.QuizScoreDao
import com.example.mymoviecatalogapp.data.model.quiz.QuizScore
import kotlinx.coroutines.flow.Flow

class QuizRepositoryImpl(
    private val quizScoreDao: QuizScoreDao,

): QuizRepository {
    override suspend fun saveQuizScore(score: QuizScore) {
        quizScoreDao.addScore(quizScore = score)
    }

    override fun getAllQuizScores(): Flow<List<QuizScore>> {
        return quizScoreDao.getAllScores()
    }

    override fun getQuizHighScore(): Flow<Double?> {
        return quizScoreDao.getHighScore()
    }
}