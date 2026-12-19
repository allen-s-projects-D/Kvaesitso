package io.github.allen_s_projects_d.milauncher.currencies

import io.github.allen_s_projects_d.milauncher.database.entities.CurrencyEntity

data class Currency(
        val symbol: String,
        /**
         * The value of 1 EUR in this currency
         */
        val value: Double,
        val lastUpdate: Long
) {
    constructor(entity: CurrencyEntity) : this(
            symbol = entity.symbol,
            value = entity.value,
            lastUpdate = entity.lastUpdate
    )

    fun toDatabaseEntity(): CurrencyEntity {
        return CurrencyEntity(symbol, value, lastUpdate)
    }
}