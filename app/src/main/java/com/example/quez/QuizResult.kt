package com.example.quez

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quiz_results")
data class QuizResult(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val topic: String,

    val fileName: String,

    val score: Int,

    val totalQuestions: Int,

    val dateCompleted: Long = System.currentTimeMillis()
)