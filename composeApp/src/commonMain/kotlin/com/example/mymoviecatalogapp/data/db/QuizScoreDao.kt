package com.example.mymoviecatalogapp.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.mymoviecatalogapp.data.model.quiz.QuizScore
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizScoreDao {

    @Insert
    suspend fun addScore(quizScore: QuizScore)

    @Query("SELECT * FROM quiz_score ORDER BY timestamp DESC")
    fun getAllScores(): Flow<List<QuizScore>>

    @Query("SELECT MAX(score) FROM quiz_score")
    fun getHighScore(): Flow<Double?>

}