package com.example.composecalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                CalculatorScreen()
            }
        }
    }
}

@Composable
fun CalculatorScreen() {
    var display by remember { mutableStateOf("0") }
    var operand1 by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<Char?>(null) }
    var isNewInput by remember { mutableStateOf(true) }

    fun appendNumber(n: String) {
        display = if (isNewInput || display == "0") n else display + n
        isNewInput = false
    }

    fun clearAll() {
        display = "0"
        operand1 = null
        pendingOp = null
        isNewInput = true
    }

    fun applyOp(op: Char) {
        val cur = display.toDoubleOrNull() ?: return
        if (operand1 == null) {
            operand1 = cur
        } else if (pendingOp != null) {
            operand1 = calculate(operand1!!, cur, pendingOp!!)
            display = formatNumber(operand1!!)
        }
        pendingOp = op
        isNewInput = true
    }

    fun equals() {
        val cur = display.toDoubleOrNull() ?: return
        if (operand1 != null && pendingOp != null) {
            val result = calculate(operand1!!, cur, pendingOp!!)
            display = formatNumber(result)
            operand1 = null
            pendingOp = null
            isNewInput = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Kalkulator (Compose)",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp),
            tonalElevation = 2.dp,
            shape = MaterialTheme.shapes.medium
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text(
                    text = display,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.End
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // ✅ Tambahkan @Composable di sini (ini yang bikin error tadi)
        @Composable
        fun RowScope.CalcButton(
            label: String,
            onClick: () -> Unit,
            isOper: Boolean = false
        ) {
            Button(
                onClick = onClick,
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp),
            ) {
                Text(
                    text = label,
                    fontSize = 20.sp,
                    fontWeight = if (isOper) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CalcButton("C", onClick = { clearAll() }, isOper = true)
            CalcButton("/", onClick = { applyOp('/') }, isOper = true)
            CalcButton("*", onClick = { applyOp('*') }, isOper = true)
            CalcButton("-", onClick = { applyOp('-') }, isOper = true)
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CalcButton("7", onClick = { appendNumber("7") })
            CalcButton("8", onClick = { appendNumber("8") })
            CalcButton("9", onClick = { appendNumber("9") })
            CalcButton("+", onClick = { applyOp('+') }, isOper = true)
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CalcButton("4", onClick = { appendNumber("4") })
            CalcButton("5", onClick = { appendNumber("5") })
            CalcButton("6", onClick = { appendNumber("6") })
            CalcButton("=", onClick = { equals() }, isOper = true)
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CalcButton("1", onClick = { appendNumber("1") })
            CalcButton("2", onClick = { appendNumber("2") })
            CalcButton("3", onClick = { appendNumber("3") })
            CalcButton("0", onClick = { appendNumber("0") })
        }
    }
}

private fun calculate(a: Double, b: Double, op: Char): Double {
    return when (op) {
        '+' -> a + b
        '-' -> a - b
        '*' -> a * b
        '/' -> if (b == 0.0) Double.NaN else a / b
        else -> b
    }
}

private fun formatNumber(n: Double): String {
    if (n.isNaN()) return "Error"
    return if (kotlin.math.abs(n - n.toLong()) < 1e-10) n.toLong().toString() else n.toString()
}
