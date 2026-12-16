package de.mm20.launcher2.calculator

import de.mm20.launcher2.preferences.search.CalculatorSearchSettings
import de.mm20.launcher2.search.data.Calculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent

interface CalculatorRepository {
    fun search(query: String): Flow<Calculator?>
}

class CalculatorRepositoryImpl(
    private val settings: CalculatorSearchSettings
) : CalculatorRepository, KoinComponent {


    override fun search(query: String): Flow<Calculator?> {
        return settings.enabled.map {
            if (it && query.isNotBlank()) {
                queryCalculator(query)
            } else {
                null
            }
        }
    }

    private suspend fun queryCalculator(query: String): Calculator? {
        return withContext(Dispatchers.Default) {
            CalculatorExpressionEvaluator.evaluate(query)?.let { solution ->
                Calculator(term = query, solution = solution)
            }
        }
    }
}