package com.example.quez

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun UserScreen() {

    val megapixel = FontFamily(Font(R.font.megapixel))
    val textColor = Color(0xFF434343)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .displayCutoutPadding()
            .padding(20.dp),

        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Guest User",
                fontFamily = megapixel,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Your quiz progress is saved on this device.",
                fontFamily = megapixel,
                fontSize = 16.sp,
                color = textColor,
                textAlign = TextAlign.Center
            )
        }
    }
}