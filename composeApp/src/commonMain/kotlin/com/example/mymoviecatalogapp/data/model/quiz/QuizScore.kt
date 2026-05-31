package com.example.mymoviecatalogapp.data.model.quiz

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlin.time.Clock


@Entity(tableName = "quiz_score")
data class QuizScore(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val score: Double,
    val correctAnswers: Int,
    val timestamp: Long = Clock.System.now().toEpochMilliseconds()
)
