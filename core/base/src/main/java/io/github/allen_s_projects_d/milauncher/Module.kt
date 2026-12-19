package io.github.allen_s_projects_d.milauncher

import android.content.pm.PackageManager
import io.github.allen_s_projects_d.milauncher.events.SystemEventBus
import io.github.allen_s_projects_d.milauncher.search.SearchableDeserializer
import io.github.allen_s_projects_d.milauncher.search.Tag
import io.github.allen_s_projects_d.milauncher.search.TagDeserializer
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module

val baseModule = module {
    factory<PackageManager> { androidContext().packageManager }
    factory<SearchableDeserializer>(named(Tag.Domain)) { TagDeserializer() }
    single { SystemEventBus(androidContext()) }
}