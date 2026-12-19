package io.github.allen_s_projects_d.milauncher.locations

import io.github.allen_s_projects_d.milauncher.locations.providers.PluginLocation
import io.github.allen_s_projects_d.milauncher.locations.providers.openstreetmaps.OsmLocation
import io.github.allen_s_projects_d.milauncher.locations.providers.openstreetmaps.OsmLocationProvider
import io.github.allen_s_projects_d.milauncher.search.Location
import io.github.allen_s_projects_d.milauncher.search.SearchableDeserializer
import io.github.allen_s_projects_d.milauncher.search.SearchableRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module

val locationsModule = module {
    single<OsmLocationProvider> { OsmLocationProvider(androidContext(), get()) }
    single<LocationsRepository> { LocationsRepository(androidContext(), get(), get(), get()) }
    factory<SearchableRepository<Location>>(named<Location>()) { get<LocationsRepository>() }
    factory<SearchableDeserializer>(named(OsmLocation.DOMAIN)) { OsmLocationDeserializer(get()) }
    factory<SearchableDeserializer>(named(PluginLocation.DOMAIN)) { PluginLocationDeserializer(androidContext(), get()) }
}