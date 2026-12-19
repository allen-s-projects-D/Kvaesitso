package io.github.allen_s_projects_d.milauncher.calculator

import org.mariuszgromada.math.mxparser.Expression

/**
 * Evaluates calculator input without touching Android or coroutine state.
 *
 * The explicit radix forms are handled before mXparser so their meaning is stable. Decimal
 * separator fallback mirrors the launcher's existing localized-input behavior.
 */
internal object CalculatorExpressionEvaluator {
    private val hexadecimal = Regex("0x[0-9a-fA-F]+")
    private val binary = Regex("0b[01]+")
    private val octal = Regex("0[0-7]+")

    fun evaluate(query: String): Double? {
        if (query.isBlank()) return null

        val result = when {
            hexadecimal.matches(query) -> query.drop(2).toLongOrNull(16)?.toDouble()
            binary.matches(query) -> query.drop(2).toLongOrNull(2)?.toDouble()
            octal.matches(query) -> query.drop(1).toLongOrNull(8)?.toDouble()
            else -> evaluateExpression(query)
        }

        return result?.takeIf { it.isFinite() }
    }

    private fun evaluateExpression(query: String): Double? {
        calculate(query)?.let { return it }

        val localizedQuery = query.replace(',', '.').replace(';', ',')
        if (localizedQuery == query) return null
        return calculate(localizedQuery)
    }

    private fun calculate(query: String): Double? {
        return try {
            val expression = Expression(query)
            if (!expression.checkSyntax()) {
                null
            } else {
                expression.calculate().takeIf { it.isFinite() }
            }
        } catch (_: ArithmeticException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
    }
}