package io.github.allen_s_projects_d.milauncher.calculator

import org.junit.Assert
import org.junit.Test

class CalculatorExpressionEvaluatorTest {

    private fun assertEvaluates(query: String, expected: Double) {
        val actual = CalculatorExpressionEvaluator.evaluate(query)
        Assert.assertNotNull("Expected '$query' to evaluate", actual)
        Assert.assertEquals(expected, actual!!, 0.0000001)
    }

    @Test
    fun arithmeticRespectsOperatorPrecedence() {
        assertEvaluates("2 + 3 * 4", 14.0)
        assertEvaluates("(2 + 3) * 4", 20.0)
    }

    @Test
    fun supportsExplicitRadixInputs() {
        assertEvaluates("0x2A", 42.0)
        assertEvaluates("0b101010", 42.0)
        assertEvaluates("052", 42.0)
    }

    @Test
    fun hexadecimalParsingSupportsUnsigned32BitValues() {
        assertEvaluates("0xFFFFFFFF", 4294967295.0)
    }

    @Test
    fun localizedDecimalFallbackParsesCommaDecimals() {
        assertEvaluates("2,5+1,5", 4.0)
    }

    @Test
    fun rejectsBlankMalformedAndOverflowingInputs() {
        Assert.assertNull(CalculatorExpressionEvaluator.evaluate(""))
        Assert.assertNull(CalculatorExpressionEvaluator.evaluate("   "))
        Assert.assertNull(CalculatorExpressionEvaluator.evaluate("2+*3"))
        Assert.assertNull(CalculatorExpressionEvaluator.evaluate("0xFFFFFFFFFFFFFFFF"))
        Assert.assertNull(CalculatorExpressionEvaluator.evaluate("not an expression"))
    }

    @Test
    fun rejectsNonFiniteResults() {
        Assert.assertNull(CalculatorExpressionEvaluator.evaluate("1/0"))
    }
}