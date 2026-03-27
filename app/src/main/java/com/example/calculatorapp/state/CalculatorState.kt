package com.example.calculatorapp.state

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import java.util.Stack
import kotlin.math.pow

class CalculatorState {

    private val _expression = mutableStateOf("")
    val expression: State<String> = _expression

    // Callbacks for sound
    var onResult: (() -> Unit)? = null
    var onError: (() -> Unit)? = null

    fun onButtonClick(value: String) {
        when (value) {
            "C" -> _expression.value = ""
            "⌫" -> removeLast()
            "=" -> {
                val result = evaluate(_expression.value)
                _expression.value = result
                if (result == "Error") onError?.invoke()
                else onResult?.invoke()
            }
            else -> _expression.value += value
        }
    }

    private fun removeLast() {
        if (_expression.value.isNotEmpty()) {
            _expression.value = _expression.value.dropLast(1)
        }
    }

    private fun evaluate(expr: String): String {
        return try {
            val result = evaluateExpression(expr)
            if (result % 1 == 0.0) result.toInt().toString()
            else result.toString()
        } catch (e: Exception) {
            "Error"
        }
    }

    // 🔥 Stack-based evaluator with + - * / % ^
    private fun evaluateExpression(expression: String): Double {

        val values = Stack<Double>()
        val ops = Stack<Char>()

        var i = 0
        while (i < expression.length) {
            val ch = expression[i]

            if (ch.isDigit() || ch == '.') {
                val sb = StringBuilder()
                while (i < expression.length && (expression[i].isDigit() || expression[i] == '.')) {
                    sb.append(expression[i])
                    i++
                }
                values.push(sb.toString().toDouble())
                i--
            } else if (isOperator(ch)) {
                while (ops.isNotEmpty() && hasPrecedence(ch, ops.peek())) {
                    values.push(applyOp(ops.pop(), values.pop(), values.pop()))
                }
                ops.push(ch)
            }
            i++
        }

        while (ops.isNotEmpty()) {
            values.push(applyOp(ops.pop(), values.pop(), values.pop()))
        }

        return values.pop()
    }

    private fun isOperator(c: Char) = c in listOf('+', '-', '*', '/', '%', '^')

    private fun precedence(op: Char) = when(op) {
        '+','-' -> 1
        '*','/','%' -> 2
        '^' -> 3
        else -> -1
    }

    private fun hasPrecedence(op1: Char, op2: Char): Boolean {
        if (op1 == '^' && op2 == '^') return false
        return precedence(op2) >= precedence(op1)
    }

    private fun applyOp(op: Char, b: Double, a: Double) = when(op) {
        '+' -> a + b
        '-' -> a - b
        '*' -> a * b
        '/' -> if (b == 0.0) throw ArithmeticException("Divide by zero") else a / b
        '%' -> a % b
        '^' -> a.pow(b)
        else -> 0.0
    }
}