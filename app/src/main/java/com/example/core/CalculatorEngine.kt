package com.example.core

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Full arithmetic expression evaluator supporting:
 * +, -, *, /, parentheses ( ), unary +/-, decimal numbers, and percentage (%).
 */
object CalculatorEngine {

    fun evaluate(rawExpression: String): Result<String> {
        val cleaned = rawExpression
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace(",", ".")
            .replace("\\s+".toRegex(), "")

        if (cleaned.isEmpty()) {
            return Result.failure(IllegalArgumentException("Пустое выражение"))
        }

        return try {
            val parser = Parser(cleaned)
            val value = parser.parseExpression()
            if (!parser.isAtEnd()) {
                throw IllegalArgumentException("Неожиданный символ")
            }
            if (value.isNaN() || value.isInfinite()) {
                throw ArithmeticException("Деление на ноль")
            }
            Result.success(formatNumber(value))
        } catch (e: ArithmeticException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("Проверьте выражение"))
        }
    }

    private fun formatNumber(value: Double): String {
        val bd = BigDecimal.valueOf(value)
            .setScale(10, RoundingMode.HALF_UP)
            .stripTrailingZeros()
        val plain = bd.toPlainString()
        return if (plain == "-0") "0" else plain
    }

    private class Parser(private val input: String) {
        private var pos = 0

        fun isAtEnd(): Boolean = pos >= input.length

        private fun peek(): Char? = if (pos < input.length) input[pos] else null

        private fun eat(expected: Char): Boolean {
            if (peek() == expected) {
                pos++
                return true
            }
            return false
        }

        fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                when {
                    eat('+') -> x += parseTerm()
                    eat('-') -> x -= parseTerm()
                    else -> return x
                }
            }
        }

        private fun parseTerm(): Double {
            var x = parsePostfix()
            while (true) {
                when {
                    eat('*') -> x *= parsePostfix()
                    eat('/') -> {
                        val denom = parsePostfix()
                        if (denom == 0.0) throw ArithmeticException("Деление на ноль")
                        x /= denom
                    }
                    else -> return x
                }
            }
        }

        private fun parsePostfix(): Double {
            var x = parseFactor()
            while (eat('%')) {
                x /= 100.0
            }
            return x
        }

        private fun parseFactor(): Double {
            if (eat('+')) return parseFactor()
            if (eat('-')) return -parseFactor()

            val startPos = pos
            if (eat('(')) {
                val x = parseExpression()
                if (!eat(')')) throw IllegalArgumentException("Нет закрывающей скобки")
                return x
            }

            while (peek()?.let { it.isDigit() || it == '.' } == true) {
                pos++
            }
            if (pos == startPos) {
                throw IllegalArgumentException("Ожидалось число")
            }
            return input.substring(startPos, pos).toDouble()
        }
    }
}
