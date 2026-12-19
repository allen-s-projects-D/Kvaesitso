package io.github.allen_s_projects_d.milauncher.unitconverter

import io.github.allen_s_projects_d.milauncher.currencies.CurrencyRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val unitConverterModule = module {
    single { CurrencyRepository(androidContext()) }
    single<UnitConverterRepository> { UnitConverterRepositoryImpl(androidContext(), get(), get()) }
}