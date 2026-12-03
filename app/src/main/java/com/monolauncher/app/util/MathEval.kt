package com.monolauncher.app.util

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Avaliador de expressões matemáticas simples, sem dependências externas.
 * Suporta + - * / % ^, parênteses, decimais com ponto ou vírgula.
 */
object MathEval {

    fun evaluate(input: String): Double? {
        return try {
            val normalized = input
                .replace(',', '.')
                .replace('×', '*')
                .replace('÷', '/')
            val parser = Parser(normalized)
            val value = parser.parseExpression()
            parser.skipSpaces()
            if (parser.pos != normalized.length || value.isNaN() || value.isInfinite()) null else value
        } catch (_: Exception) {
            null
        }
    }

    fun format(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "erro"
        return BigDecimal(value)
            .setScale(10, RoundingMode.HALF_UP)
            .stripTrailingZeros()
            .toPlainString()
    }

    private class Parser(val source: String) {
        var pos: Int = 0

        fun skipSpaces() {
            while (pos < source.length && source[pos].isWhitespace()) pos++
        }

        fun peek(): Char? {
            skipSpaces()
            return if (pos < source.length) source[pos] else null
        }

        fun parseExpression(): Double {
            var value = parseTerm()
            while (true) {
                when (peek()) {
                    '+' -> {
                        pos++
                        value += parseTerm()
                    }

                    '-' -> {
                        pos++
                        value -= parseTerm()
                    }

                    else -> return value
                }
            }
        }

        fun parseTerm(): Double {
            var value = parsePower()
            while (true) {
                when (peek()) {
                    '*' -> {
                        pos++
                        value *= parsePower()
                    }

                    '/' -> {
                        pos++
                        value /= parsePower()
                    }

                    '%' -> {
                        pos++
                        value %= parsePower()
                    }

                    else -> return value
                }
            }
        }

        fun parsePower(): Double {
            var value = parseUnary()
            if (peek() == '^') {
                pos++
                value = Math.pow(value, parsePower())
            }
            return value
        }

        fun parseUnary(): Double {
            return when (peek()) {
                '-' -> {
                    pos++
                    -parseUnary()
                }

                '+' -> {
                    pos++
                    parseUnary()
                }

                else -> parseAtom()
            }
        }

        fun parseAtom(): Double {
            if (peek() == '(') {
                pos++
                val value = parseExpression()
                if (peek() == ')') pos++
                return value
            }
            val start = pos
            while (pos < source.length && (source[pos].isDigit() || source[pos] == '.')) pos++
            if (start == pos) throw NumberFormatException("número esperado")
            return source.substring(start, pos).toDouble()
        }
    }
}
