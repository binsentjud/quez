package com.example.quez

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StatsScreen() {

    val context = LocalContext.current

    // Custom font
    val megapixel = FontFamily(
        Font(R.font.megapixel)
    )

    // Application colors
    val textColor = Color(0xFF434343)
    val secondaryTextColor = Color(0xFF909090)
    val cardColor = Color(0xFFF0F0F0)

    // Initialize database
    val database = remember {
        QuizDatabase.getDatabase(context)
    }

    val quizResultDao = remember(database) {
        database.quizResultDao()
    }

    // Retrieve all completed quizzes
    val allQuizzesFlow = remember(quizResultDao) {
        quizResultDao.getAllQuizResults()
    }

    val allQuizzes by allQuizzesFlow.collectAsState(
        initial = null
    )

    val quizResults = allQuizzes.orEmpty()

    // Calculate overview statistics
    val totalQuizzes = quizResults.size

    val averageCorrect = if (quizResults.isNotEmpty()) {
        quizResults.map { it.score }.average()
    } else {
        0.0
    }

    val formattedAverage = String.format(
        Locale.getDefault(),
        "%.1f",
        averageCorrect
    )

    // Display only the 10 most recent quizzes
    val recentQuizzes = quizResults.take(10)

    // Date format
    val dateFormatter = remember {
        SimpleDateFormat(
            "MMM dd, yyyy",
            Locale.getDefault()
        )
    }

    // Main layout
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .displayCutoutPadding()
    ) {

        when {

            // Loading statistics
            allQuizzes == null -> {

                Text(
                    text = "Loading...",
                    fontFamily = megapixel,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(
                        Alignment.Center
                    )
                )
            }

            // Empty statistics
            quizResults.isEmpty() -> {

                Text(
                    text = "No statistics yet :(",
                    fontFamily = megapixel,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(
                        Alignment.Center
                    )
                )
            }

            // Display statistics
            else -> {

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),

                    contentPadding = PaddingValues(
                        top = 16.dp,
                        bottom = 16.dp
                    ),

                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    // =========================
                    // OVERVIEW
                    // =========================

                    item {

                        Text(
                            text = "Overview",
                            fontFamily = megapixel,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        )
                    }

                    item {

                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            // Total quizzes finished
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp)
                                    .background(cardColor)
                                    .padding(horizontal = 12.dp),

                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Text(
                                    text = "Quizzes Finished",
                                    fontFamily = megapixel,
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor,
                                    modifier = Modifier.weight(1f)
                                )

                                Text(
                                    text = totalQuizzes.toString(),
                                    fontFamily = megapixel,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )
                            }

                            // Average correct answers
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp)
                                    .background(cardColor)
                                    .padding(horizontal = 12.dp),

                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Text(
                                    text = "Average Score",
                                    fontFamily = megapixel,
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor,
                                    modifier = Modifier.weight(1f)
                                )

                                Text(
                                    text = "$formattedAverage/10",
                                    fontFamily = megapixel,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )
                            }
                        }
                    }

                    item {

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )
                    }

                    // =========================
                    // RECENT QUIZZES
                    // =========================

                    item {

                        Text(
                            text = "Recent Quizzes",
                            fontFamily = megapixel,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        )
                    }

                    // Recent quiz records
                    items(
                        items = recentQuizzes,
                        key = { result -> result.id }
                    ) { result ->

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(cardColor)
                                .padding(12.dp),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            // Topic and completion date
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {

                                Text(
                                    text = result.topic,
                                    fontFamily = megapixel,
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )

                                Spacer(
                                    modifier = Modifier.height(1.dp)
                                )

                                Text(
                                    text = dateFormatter.format(
                                        Date(result.dateCompleted)
                                    ),
                                    fontFamily = megapixel,
                                    fontSize = 16.sp,
                                    color = secondaryTextColor
                                )
                            }

                            Spacer(
                                modifier = Modifier.width(12.dp)
                            )

                            // Quiz score
                            Text(
                                text = "${result.score}/${result.totalQuestions}",
                                fontFamily = megapixel,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                color = textColor,
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }
            }
        }
    }
}
