package com.example.quez

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizResultDao {

    // Save a completed quiz
    @Insert
    suspend fun insertQuizResult(result: QuizResult)

    // Retrieve all quizzes, newest first
    @Query("""
        SELECT * FROM quiz_results
        ORDER BY dateCompleted DESC, id DESC
    """)
    fun getAllQuizResults(): Flow<List<QuizResult>>

    // Retrieve the 10 most recent quizzes
    @Query("""
        SELECT * FROM quiz_results
        ORDER BY dateCompleted DESC, id DESC
        LIMIT 10
    """)
    fun getRecentQuizzes(): Flow<List<QuizResult>>

    // Delete a specific quiz result
    @Query("DELETE FROM quiz_results WHERE id = :id")
    suspend fun deleteQuizResult(id: Int)

    // Clear all quiz statistics
    @Query("DELETE FROM quiz_results")
    suspend fun deleteAllQuizResults()
}