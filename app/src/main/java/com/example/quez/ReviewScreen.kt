package com.example.quez

import android.net.Uri

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.offset

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ReviewScreen(
    onStartQuiz: (Uri) -> Unit
) {

    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->

        if (uri != null) {
            onStartQuiz(uri)
        }
    }

    val megapixel = FontFamily(
        Font(R.font.megapixel)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),

        contentAlignment = Alignment.Center
    ) {

        // Upload PNG at the exact center
        Image(
            painter = painterResource(
                id = R.drawable.q_review_upload
            ),

            contentDescription = "Choose a PDF",

            modifier = Modifier
                .size(175.dp)
                .align(Alignment.Center)
                .clickable {
                    pdfPicker.launch(
                        arrayOf("application/pdf")
                    )
                },

            contentScale = ContentScale.Fit
        )

        // Upload PDF label below the PNG
        Text(
            text = "Upload PDF",

            color = Color(0xFF434343),

            fontFamily = megapixel,

            fontSize = 23.sp,

            fontWeight = FontWeight.Bold,

            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = 115.dp)
        )
    }
}