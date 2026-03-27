package com.example.calculatorapp.ui

import android.content.Context
import android.media.MediaPlayer
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.calculatorapp.R
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculatorapp.state.CalculatorState
import com.example.calculatorapp.ui.components.CalcButton

@Composable
fun CalculatorScreen(context: Context) {

    val state = remember { CalculatorState() }


    val resultSound = remember { MediaPlayer.create(context, R.raw.result_sound) }
    val errorSound = remember { MediaPlayer.create(context, R.raw.error_sound) }

    // Assign callbacks
    state.onResult = { resultSound.start() }
    state.onError = { errorSound.start() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A)),
        verticalArrangement = Arrangement.SpaceBetween
    ) {

        // Display
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.BottomEnd
        ) {
            Text(
                text = if (state.expression.value.isEmpty()) "0" else state.expression.value,
                fontSize = 42.sp,
                color = Color.White,
                modifier = Modifier.padding(24.dp)
            )
        }

        // Buttons
        Column(
            modifier = Modifier.weight(2f),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {

            val buttons = listOf(
                listOf("C", "⌫", "%", "^"),
                listOf("7", "8", "9", "/"),
                listOf("4", "5", "6", "*"),
                listOf("1", "2", "3", "-"),
                listOf("0", ".", "=", "+")
            )

            buttons.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    row.forEach { label ->
                        CalcButton(label) {
                            state.onButtonClick(label)
                        }
                    }
                }
            }
        }
    }
}