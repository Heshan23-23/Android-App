package com.example.hello

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalculatorScreen()
        }
    }
}

@Composable
fun CalculatorScreen() {
    var displayText by remember { mutableStateOf("0") }
    var firstNumber by remember { mutableStateOf("") }
    var currentOperator by remember { mutableStateOf("") }
    var isReadyForNextNumber by remember { mutableStateOf(false) }

    fun onNumberClick(number: String) {
        if (displayText == "0" || isReadyForNextNumber) {
            displayText = number
            isReadyForNextNumber = false
        } else {
            displayText += number
        }
    }

    fun onOperatorClick(op: String) {
        firstNumber = displayText
        currentOperator = op
        isReadyForNextNumber = true
    }

    fun onEqualClick() {
        if (currentOperator.isEmpty() || firstNumber.isEmpty()) return
        val num1 = firstNumber.toDoubleOrNull() ?: 0.0
        val num2 = displayText.toDoubleOrNull() ?: 0.0

        val result: Any = when (currentOperator) {
            "+" -> num1 + num2
            "-" -> num1 - num2
            "*" -> num1 * num2
            "/" -> if (num2 != 0.0) num1 / num2 else "Error"
            else -> 0.0
        }

        displayText = if (result is Double) {
            if (result % 1 == 0.0) result.toInt().toString() else result.toString()
        } else {
            result.toString()
        }
        currentOperator = ""
        firstNumber = ""
    }

    fun onClearClick() {
        displayText = "0"
        firstNumber = ""
        currentOperator = ""
        isReadyForNextNumber = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF17171C))
            .padding(16.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = displayText,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp, end = 8.dp),
            color = Color.White,
            fontSize = 64.sp,
            textAlign = TextAlign.End,
            maxLines = 1
        )

        val buttonRows = listOf(
            listOf("C", null, null, "/"),
            listOf("7", "8", "9", "*"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("0", null, "=")
        )

        buttonRows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { label ->
                    when {
                        label == "0" -> {
                            Button(
                                onClick = { onNumberClick("0") },
                                modifier = Modifier
                                    .weight(2f)
                                    .height(80.dp),
                                shape = RoundedCornerShape(40.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF333333),
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(text = "0", fontSize = 28.sp)
                            }
                        }
                        label == null -> {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                        else -> {
                            val isOperator = label in listOf("+", "-", "*", "/", "=")
                            val isClear = label == "C"

                            val containerColor = when {
                                isOperator -> Color(0xFFFF9F0A)
                                isClear    -> Color(0xFFA5A5A5)
                                else       -> Color(0xFF333333)
                            }

                            Button(
                                onClick = {
                                    when (label) {
                                        "C" -> onClearClick()
                                        "=" -> onEqualClick()
                                        "+", "-", "*", "/" -> onOperatorClick(label)
                                        else -> onNumberClick(label)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(80.dp),
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = containerColor,
                                    contentColor = if (isClear) Color.Black else Color.White
                                ),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(text = label, fontSize = 28.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}