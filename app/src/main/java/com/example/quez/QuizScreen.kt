
package com.example.quez

import android.content.Context
import android.net.Uri

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.*
import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend

import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException

import org.json.JSONArray

// Structure of each quiz question
data class QuizQuestion(
    val question: String,
    val choices: List<String>,
    val correctAnswer: Int
)

@Composable
fun QuizScreen(
    pdfUri: Uri,
    onBack: () -> Unit
) {

    val context = LocalContext.current

    // Custom font
    val megapixel = FontFamily(
        Font(R.font.megapixel)
    )

    // Application colors
    val textColor = Color(0xFF434343)
    val correctColor = Color(0xFF2B9B71)
    val incorrectColor = Color(0xFFCD4556)
    val defaultChoiceColor = Color(0xFFF0F0F0)

    // Initialize Gemini
    val model = remember {
        Firebase.ai(
            backend = GenerativeBackend.googleAI()
        ).generativeModel("gemini-3.5-flash-lite")
    }

    // Quiz states
    var isProcessing by remember {
        mutableStateOf(true)
    }

    var statusMessage by remember {
        mutableStateOf("Preparing your quiz...")
    }

    var questions by remember {
        mutableStateOf<List<QuizQuestion>>(emptyList())
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    var currentQuestionIndex by remember {
        mutableIntStateOf(0)
    }

    var selectedChoice by remember {
        mutableIntStateOf(-1)
    }

    var isConfirmed by remember {
        mutableStateOf(false)
    }

    var isFinished by remember {
        mutableStateOf(false)
    }

    var score by remember {
        mutableIntStateOf(0)
    }

    // Store confirmed answers
    val userAnswers = remember {
        mutableStateListOf<Int>()
    }

    // Generate quiz questions
    LaunchedEffect(pdfUri) {

        // Reset quiz states
        isProcessing = true
        errorMessage = ""
        questions = emptyList()
        currentQuestionIndex = 0
        selectedChoice = -1
        isConfirmed = false
        isFinished = false
        score = 0
        userAnswers.clear()

        try {

            statusMessage = "Reading your PDF..."

            val extractedText = extractPdfText(
                context = context,
                uri = pdfUri
            )

            if (extractedText.isBlank()) {
                error(
                    "No readable text was found in this PDF."
                )
            }

            statusMessage =
                "Generating your quiz questions..."

            // Gemini question generation prompt
            val prompt = """
                Create exactly 10 multiple-choice questions
                based on the following study material.

                Question requirements:
                - Write clear and concise questions.
                - Focus on important concepts and facts.
                - Each question must have exactly four choices.
                - Each question must have only one correct answer.
                - Avoid repetitive or ambiguous questions.
                - Use only information supported by the study material.

                Answer choice requirements:
                - Keep every choice short and concise.
                - Prefer 1 to 5 words per choice.
                - Use short phrases instead of complete sentences.
                - Use longer choices only when necessary for accuracy.
                - Remove unnecessary words and explanations.
                - Preserve important technical terms.
                - Make all choices plausible and distinct.
                - Keep the choices similar in length.
                - Avoid making the correct answer noticeably longer.
                - Do not use A, B, C, or D labels.
                - Do not include numbering or bullet points.
                - Do not use "All of the above."
                - Do not use "None of the above."

                Output requirements:
                - Randomize the position of the correct answer.
                - Return only a valid JSON array.
                - Do not include Markdown or code fences.
                - Do not include explanations.
                - Do not include question numbers.
                - Use a zero-based index for correctAnswer.
                - Valid correctAnswer values are 0, 1, 2, and 3.

                Follow this exact JSON structure:

                [
                    {
                        "question": "Which memory is volatile?",
                        "choices": [
                            "RAM",
                            "ROM",
                            "SSD",
                            "Flash memory"
                        ],
                        "correctAnswer": 0
                    }
                ]

                The example is for formatting only.

                Generate questions using the study material below.

                Study material:

                $extractedText
            """.trimIndent()

            // Generate questions
            val response = model.generateContent(prompt)

            val generatedText = response.text
                ?.takeIf { it.isNotBlank() }
                ?: error(
                    "The AI did not return any questions."
                )

            // Parse generated questions
            questions = parseQuestions(generatedText)

            // Validate question count
            require(questions.size == 10) {
                "The AI did not return exactly 10 questions."
            }

            statusMessage = "Your questions are ready!"

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            errorMessage = e.localizedMessage
                ?: "Something went wrong while preparing your quiz."

        } finally {

            isProcessing = false
        }
    }

    // Main layout
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .displayCutoutPadding()
            .padding(
                start = 20.dp,
                end = 20.dp,
                top = 4.dp,
                bottom = 20.dp
            ),

        horizontalAlignment = Alignment.CenterHorizontally,

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        when {

            // Loading screen
            isProcessing -> {

                CircularProgressIndicator(
                    color = textColor
                )

                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = textColor
                )

                Text(
                    text = statusMessage,
                    color = textColor,
                    fontFamily = megapixel,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Please wait while we prepare your questions.",
                    color = textColor,
                    textAlign = TextAlign.Center
                )
            }

            // Error screen
            errorMessage.isNotBlank() -> {

                Text(
                    text = "Unable to prepare your quiz.",
                    color = textColor,
                    fontFamily = megapixel,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = errorMessage,
                    color = incorrectColor
                )

                Button(
                    onClick = onBack,

                    shape = RoundedCornerShape(0.dp),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = textColor,
                        contentColor = Color.White
                    )
                ) {

                    Text(
                        text = "Back to Review",
                        fontFamily = megapixel,
                        fontSize = 18.sp
                    )
                }
            }

            // Quiz completion screen

// Quiz completion screen
            isFinished -> {

                QuizProgressIndicators(
                    questions = questions,
                    userAnswers = userAnswers,
                    currentQuestionIndex = currentQuestionIndex
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),

                    horizontalAlignment = Alignment.CenterHorizontally,

                    verticalArrangement = Arrangement.spacedBy(
                        12.dp,
                        Alignment.CenterVertically
                    )
                ) {

                    Text(
                        text = "Quiz Completed!",
                        fontFamily = megapixel,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = textColor
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Final score
                    Text(
                        text = "$score/${questions.size}",
                        fontFamily = megapixel,
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Correct answers
                    Text(
                        text = "Correct: $score",
                        color = correctColor,
                        fontFamily = megapixel,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    // Incorrect answers
                    Text(
                        text = "Incorrect: ${questions.size - score}",
                        color = incorrectColor,
                        fontFamily = megapixel,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                // Back to Review button
                Button(
                    onClick = onBack,

                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 55.dp),

                    shape = RoundedCornerShape(0.dp),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = textColor,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Back to Review",
                        fontFamily = megapixel,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Main question screen
            questions.isNotEmpty() -> {

                val currentQuestion =
                    questions[currentQuestionIndex]

                // Custom PNG progress indicators
                QuizProgressIndicators(
                    questions = questions,
                    userAnswers = userAnswers,
                    currentQuestionIndex = currentQuestionIndex
                )

                key(currentQuestionIndex) {

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),

                        horizontalAlignment = Alignment.CenterHorizontally,

                        verticalArrangement = Arrangement.spacedBy(
                            8.dp,
                            Alignment.CenterVertically
                        )
                    ) {

                        // Current question
                        Text(
                            text = currentQuestion.question,
                            color = textColor,
                            fontFamily = megapixel,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            lineHeight = 30.sp,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )

                        // Display answer choices
                        currentQuestion.choices.forEachIndexed {
                                index, choice ->

                            val isSelected =
                                selectedChoice == index

                            val isCorrect =
                                index == currentQuestion.correctAnswer

                            // Answer button background
                            val buttonColor = when {

                                isConfirmed && isCorrect ->
                                    correctColor

                                isConfirmed && isSelected ->
                                    incorrectColor

                                isSelected ->
                                    textColor

                                else ->
                                    defaultChoiceColor
                            }

                            // Answer button text color
                            val buttonTextColor = when {

                                isConfirmed && isCorrect ->
                                    Color.White

                                isSelected ->
                                    Color.White

                                else ->
                                    textColor
                            }

                            // Rectangular answer button
                            Button(
                                onClick = {
                                    selectedChoice = index
                                },

                                enabled = !isConfirmed,

                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp),

                                contentPadding = PaddingValues(
                                    horizontal = 12.dp,
                                    vertical = 4.dp
                                ),

                                shape = RoundedCornerShape(0.dp),

                                colors = ButtonDefaults.buttonColors(
                                    containerColor =
                                        buttonColor,

                                    contentColor =
                                        buttonTextColor,

                                    disabledContainerColor =
                                        buttonColor,

                                    disabledContentColor =
                                        buttonTextColor
                                )
                            ) {

                                Text(
                                    text = choice,
                                    fontFamily = megapixel,
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                // Confirm / Next Question / Finish Quiz
                Button(
                    onClick = {

                        if (!isConfirmed &&
                            selectedChoice in
                            currentQuestion.choices.indices
                        ) {

                            // Confirm selected answer
                            isConfirmed = true

                            // Store answer
                            userAnswers.add(selectedChoice)

                            // Update score
                            if (selectedChoice ==
                                currentQuestion.correctAnswer
                            ) {
                                score++
                            }

                        } else if (isConfirmed) {

                            // Proceed to next question
                            if (currentQuestionIndex <
                                questions.lastIndex
                            ) {

                                currentQuestionIndex++
                                selectedChoice = -1
                                isConfirmed = false

                            } else {

                                isFinished = true
                            }
                        }
                    },

                    enabled = selectedChoice != -1,

                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 55.dp),

                    shape = RoundedCornerShape(0.dp),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = textColor,
                        contentColor = Color.White,

                        disabledContainerColor =
                            Color(0xFFD9D9D9),

                        disabledContentColor =
                            Color(0xFF909090)
                    )
                ) {

                    Text(
                        text = when {
                            !isConfirmed -> "Confirm"

                            currentQuestionIndex == questions.lastIndex ->
                                "Finish Quiz"

                            else -> "Next Question"
                        },
                        fontFamily = megapixel,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

// Custom PNG quiz progress indicators
@Composable
private fun QuizProgressIndicators(
    questions: List<QuizQuestion>,
    userAnswers: List<Int>,
    currentQuestionIndex: Int
) {

    Row(
        modifier = Modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.spacedBy(
                18.dp,
                Alignment.CenterHorizontally
            ),

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        questions.forEachIndexed { index, question ->

            val hasAnswered =
                index < userAnswers.size

            val isCorrect =
                hasAnswered &&
                        userAnswers[index] == question.correctAnswer

            // Select progress PNG
            val imageResource = when {

                hasAnswered && isCorrect ->
                    R.drawable.q_quiz_correct

                hasAnswered ->
                    R.drawable.q_quiz_incorrect

                index == currentQuestionIndex ->
                    R.drawable.q_quiz_current

                else ->
                    R.drawable.q_quiz_future
            }

            // Accessibility description
            val description = when {

                hasAnswered && isCorrect ->
                    "Question ${index + 1}: Correct"

                hasAnswered ->
                    "Question ${index + 1}: Incorrect"

                index == currentQuestionIndex ->
                    "Question ${index + 1}: Current"

                else ->
                    "Question ${index + 1}: Unanswered"
            }

            // Display small progress square
            Image(
                painter = painterResource(
                    id = imageResource
                ),

                contentDescription = description,

                modifier = Modifier.size(16.dp),

                contentScale = ContentScale.Fit
            )
        }
    }
}

// Convert generated JSON into individual questions
private fun parseQuestions(
    response: String
): List<QuizQuestion> {

    // Remove possible Markdown code fences
    val cleanedResponse = response
        .trim()
        .removePrefix("```json")
        .removePrefix("```")
        .removeSuffix("```")
        .trim()

    val jsonArray = JSONArray(cleanedResponse)

    val questionList = mutableListOf<QuizQuestion>()

    for (i in 0 until jsonArray.length()) {

        val jsonQuestion =
            jsonArray.getJSONObject(i)

        // Extract question
        val question = jsonQuestion
            .getString("question")
            .trim()

        // Extract answer choices
        val choicesArray =
            jsonQuestion.getJSONArray("choices")

        val choices = mutableListOf<String>()

        for (j in 0 until choicesArray.length()) {

            // Remove accidental letter labels
            val choice = choicesArray
                .getString(j)
                .trim()
                .replace(
                    Regex("^[A-Da-d][.)]\\s+"),
                    ""
                )
                .trim()

            choices.add(choice)
        }

        // Validate question
        require(question.isNotBlank()) {

            "Question ${i + 1} is empty."
        }

        // Validate answer choices
        require(
            choices.size == 4 &&
                    choices.all { it.isNotBlank() } &&
                    choices.map { it.lowercase() }
                        .distinct().size == 4
        ) {

            "Question ${i + 1} has invalid answer choices."
        }

        // Extract correct answer
        val correctAnswer =
            jsonQuestion.getInt("correctAnswer")

        // Validate correct answer
        require(correctAnswer in 0..3) {

            "Question ${i + 1} has an invalid correct answer."
        }

        // Add question to list
        questionList.add(
            QuizQuestion(
                question = question,
                choices = choices,
                correctAnswer = correctAnswer
            )
        )
    }

    return questionList
}

// Extract readable text from selected PDF
private suspend fun extractPdfText(
    context: Context,
    uri: Uri
): String = withContext(Dispatchers.IO) {

    val inputStream = context.contentResolver
        .openInputStream(uri)
        ?: error(
            "Unable to open the selected PDF."
        )

    inputStream.use { stream ->

        PDDocument.load(stream).use { document ->

            PDFTextStripper().getText(document)
        }
    }
}
