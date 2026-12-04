package com.example.quez

import android.content.Context
import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

@Composable
fun SettingsScreen() {

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val megapixel = FontFamily(Font(R.font.megapixel))

    val textColor = Color(0xFF434343)
    val cardColor = Color(0xFFF0F0F0)
    val resetColor = Color(0xFFCD4556)

    var vibrationEnabled by remember {
        mutableStateOf(
            GameplaySettings.isVibrationEnabled(context)
        )
    }

    var colorPulseEnabled by remember {
        mutableStateOf(
            GameplaySettings.isColorPulseEnabled(context)
        )
    }

    var confirmReset by remember {
        mutableStateOf(false)
    }

    var isResetting by remember {
        mutableStateOf(false)
    }

    val database = remember(context) {
        QuizDatabase.getDatabase(context)
    }

    val quizResultDao = remember(database) {
        database.quizResultDao()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .displayCutoutPadding()
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = 20.dp,
                vertical = 16.dp
            )
    ) {

        // GAMEPLAY SECTION

        Text(
            text = "Gameplay",
            fontFamily = megapixel,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )

        Spacer(Modifier.height(8.dp))

        // VIBRATION

        GameplaySettingButton(
            label = "Vibration",
            isEnabled = vibrationEnabled,
            fontFamily = megapixel,
            onClick = {

                confirmReset = false

                vibrationEnabled = !vibrationEnabled

                GameplaySettings.setVibrationEnabled(
                    context,
                    vibrationEnabled
                )
            }
        )

        Spacer(Modifier.height(8.dp))

        // COLOR PULSE

        GameplaySettingButton(
            label = "Color Pulse",
            isEnabled = colorPulseEnabled,
            fontFamily = megapixel,
            onClick = {

                confirmReset = false

                colorPulseEnabled = !colorPulseEnabled

                GameplaySettings.setColorPulseEnabled(
                    context,
                    colorPulseEnabled
                )
            }
        )

        // SECTION SPACING

        Spacer(Modifier.height(28.dp))

        // DATA MANAGEMENT SECTION

        Text(
            text = "Data Management",
            fontFamily = megapixel,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )

        Spacer(Modifier.height(8.dp))

        // RESET EVERYTHING BUTTON

        Button(
            onClick = {

                if (!confirmReset) {

                    // FIRST PRESS
                    confirmReset = true

                } else {

                    // SECOND PRESS
                    isResetting = true

                    coroutineScope.launch {

                        try {

                            // DELETE ALL QUIZ STATISTICS

                            quizResultDao.deleteAllQuizResults()

                            // DELETE GENERATED QUESTION HISTORY

                            context.getSharedPreferences(
                                "quiz_question_history",
                                Context.MODE_PRIVATE
                            ).edit {
                                clear()
                            }

                        } catch (e: CancellationException) {

                            throw e

                        } catch (_: Exception) {

                            Toast.makeText(
                                context,
                                "Unable to reset statistics.",
                                Toast.LENGTH_SHORT
                            ).show()

                        } finally {

                            confirmReset = false
                            isResetting = false
                        }
                    }
                }
            },

            enabled = !isResetting,

            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),

            shape = RoundedCornerShape(0.dp),

            colors = ButtonDefaults.buttonColors(

                containerColor = if (confirmReset) {
                    resetColor
                } else {
                    cardColor
                },

                contentColor = if (confirmReset) {
                    cardColor
                } else {
                    textColor
                },

                disabledContainerColor = resetColor,
                disabledContentColor = cardColor
            ),

            contentPadding = PaddingValues(
                horizontal = 12.dp,
                vertical = 0.dp
            )
        ) {

            Text(
                text = when {
                    isResetting -> "Resetting..."
                    confirmReset -> "Confirm"
                    else -> "Reset Everything"
                },
                fontFamily = megapixel,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )
        }
    }
}

// REUSABLE GAMEPLAY SETTING BUTTON

@Composable
private fun GameplaySettingButton(

    label: String,
    isEnabled: Boolean,
    fontFamily: FontFamily,
    onClick: () -> Unit

) {

    val backgroundColor = if (isEnabled) {
        Color(0xFFF0F0F0)
    } else {
        Color(0xFF434343)
    }

    val foregroundColor = if (isEnabled) {
        Color(0xFF434343)
    } else {
        Color(0xFFF0F0F0)
    }

    Button(

        onClick = onClick,

        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),

        shape = RoundedCornerShape(0.dp),

        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = foregroundColor
        ),

        contentPadding = PaddingValues(
            horizontal = 12.dp,
            vertical = 0.dp
        )
    ) {

        Row(

            modifier = Modifier.fillMaxWidth(),

            verticalAlignment = Alignment.CenterVertically

        ) {

            Text(
                text = label,
                fontFamily = fontFamily,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = foregroundColor,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = if (isEnabled) "ON" else "OFF",
                fontFamily = fontFamily,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = foregroundColor
            )
        }
    }
}