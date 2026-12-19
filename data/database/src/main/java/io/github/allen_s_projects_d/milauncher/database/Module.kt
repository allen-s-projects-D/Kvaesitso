package io.github.allen_s_projects_d.milauncher.database
import org.koin.dsl.module

val databaseModule = module {
    single { AppDatabase.getInstance(get()) }
}