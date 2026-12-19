package io.github.allen_s_projects_d.milauncher.data

import io.github.allen_s_projects_d.milauncher.ktx.isAtLeastApiLevel
import io.github.allen_s_projects_d.milauncher.search.StringNormalizer
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val i18nDataModule = module {
    single<StringNormalizer> {
        if (isAtLeastApiLevel(29)) IcuStringNormalizer(androidContext(), get())
        else CompatStringNormalizer()
    }
}