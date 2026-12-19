package io.github.allen_s_projects_d.milauncher.calculator

import org.koin.dsl.module

val calculatorModule = module {
    single<CalculatorRepository> { CalculatorRepositoryImpl(get()) }
}