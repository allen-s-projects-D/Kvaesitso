package io.github.allen_s_projects_d.milauncher.search

import android.util.Log
import io.github.allen_s_projects_d.milauncher.calculator.CalculatorRepository
import io.github.allen_s_projects_d.milauncher.data.customattrs.CustomAttributesRepository
import io.github.allen_s_projects_d.milauncher.data.customattrs.utils.withCustomLabels
import io.github.allen_s_projects_d.milauncher.profiles.Profile
import io.github.allen_s_projects_d.milauncher.search.data.Calculator
import io.github.allen_s_projects_d.milauncher.search.data.UnitConverter
import io.github.allen_s_projects_d.milauncher.searchactions.SearchActionService
import io.github.allen_s_projects_d.milauncher.searchactions.actions.SearchAction
import io.github.allen_s_projects_d.milauncher.unitconverter.UnitConverterRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.collections.immutable.persistentListOf

interface SearchService {
    fun search(
        query: String,
        filters: SearchFilters,
        initialResults: SearchResults? = null,
        includeSearchActions: Boolean = true,
    ): Flow<SearchResults>

    fun getAllApps(): Flow<AllAppsResults>
}

internal class SearchServiceImpl(
    private val appRepository: SearchableRepository<Application>,
    private val appShortcutRepository: SearchableRepository<AppShortcut>,
    private val calendarRepository: SearchableRepository<CalendarEvent>,
    private val contactRepository: SearchableRepository<Contact>,
    private val fileRepository: SearchableRepository<File>,
    private val articleRepository: SearchableRepository<Article>,
    private val locationRepository: SearchableRepository<Location>,
    private val unitConverterRepository: UnitConverterRepository,
    private val calculatorRepository: CalculatorRepository,
    private val websiteRepository: SearchableRepository<Website>,
    private val searchActionService: SearchActionService,
    private val customAttributesRepository: CustomAttributesRepository,
    private val profileFlow: Flow<List<Profile>>,
    private val providerFailureLogger: (String, Exception) -> Unit = { provider, error ->
        Log.w("SearchService", "Search provider '$provider' failed", error)
    },
) : SearchService {

    /**
     * A failed provider must not cancel sibling category searches. Handle both a failure thrown
     * while creating the Flow and one emitted later while collecting it.
     */
    private fun <T> CoroutineScope.launchProvider(
        providerName: String,
        provider: suspend () -> Flow<T>,
        onResult: suspend (T) -> Unit,
    ): Job = launch {
        try {
            provider().collectLatest { onResult(it) }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            providerFailureLogger(providerName, error)
        }
    }

    override fun search(
        query: String,
        filters: SearchFilters,
        initialResults: SearchResults?,
        includeSearchActions: Boolean,
    ): Flow<SearchResults> = flow {
        supervisorScope {
            val results = MutableStateFlow(
                initialResults?.let {
                    it.copy(
                        apps = if (filters.apps) it.apps else null,
                        shortcuts = if (filters.shortcuts) it.shortcuts else null,
                        contacts = if (filters.contacts) it.contacts else null,
                        calendars = if (filters.events) it.calendars else null,
                        files = if (filters.files) it.files else null,
                        calculators = if (filters.tools) it.calculators else null,
                        unitConverters = if (filters.tools) it.unitConverters else null,
                        websites = if (filters.websites) it.websites else null,
                        wikipedia = if (filters.articles) it.wikipedia else null,
                        locations = if (filters.places) it.locations else null,
                        searchActions = if (includeSearchActions) it.searchActions else null,
                    )
                }
                    ?: SearchResults())

            val customAttrResults = customAttributesRepository.search(query)
                .catch { error ->
                    if (error is CancellationException) throw error
                    providerFailureLogger("custom attributes", error as? Exception ?: RuntimeException(error))
                    emit(persistentListOf())
                }
                .map { items ->
                    val apps = mutableListOf<Application>()
                    val shortcuts = mutableListOf<AppShortcut>()
                    val contacts = mutableListOf<Contact>()
                    val events = mutableListOf<CalendarEvent>()
                    val files = mutableListOf<File>()
                    val unitConverters = mutableListOf<UnitConverter>()
                    val websites = mutableListOf<Website>()
                    val wikipedia = mutableListOf<Article>()
                    val locations = mutableListOf<Location>()
                    val searchActions = mutableListOf<SearchAction>()
                    for (it in items) {
                        when (it) {
                            is Application -> if (filters.apps) apps.add(it)
                            is AppShortcut -> if (filters.shortcuts) shortcuts.add(it)
                            is Contact -> if (filters.contacts) contacts.add(it)
                            is CalendarEvent -> if (filters.events) events.add(it)
                            is File -> if (filters.files) files.add(it)
                            is UnitConverter -> if (filters.tools) unitConverters.add(it)
                            is Website -> if (filters.websites) websites.add(it)
                            is Article -> if (filters.articles) wikipedia.add(it)
                            is Location -> if (filters.places) locations.add(it)
                            is SearchAction -> if (includeSearchActions) searchActions.add(it)
                        }
                    }
                    SearchResults(
                        apps = apps,
                        shortcuts = shortcuts,
                        contacts = contacts,
                        calendars = events,
                        files = files,
                        unitConverters = unitConverters,
                        websites = websites,
                        wikipedia = wikipedia,
                        locations = locations,
                        searchActions = searchActions,
                    )
                }.shareIn(this, SharingStarted.WhileSubscribed(), 1)

            if (includeSearchActions) {
                launchProvider(
                    providerName = "search actions",
                    provider = { searchActionService.search(query) },
                ) { actions ->
                    results.update { it.copy(searchActions = actions) }
                }
            }
            if (filters.apps) {
                launchProvider(
                    providerName = "applications",
                    provider = {
                        appRepository.search(query, filters.allowNetwork)
                            .combine(customAttrResults) { apps, customAttrs ->
                                if (customAttrs.apps != null) apps + customAttrs.apps else apps
                            }
                            .withCustomLabels(customAttributesRepository) {
                                providerFailureLogger("application custom labels", it)
                            }
                    },
                ) { apps ->
                    results.update { it.copy(apps = apps) }
                }
            }
            if (filters.shortcuts) {
                launchProvider(
                    providerName = "app shortcuts",
                    provider = {
                        appShortcutRepository.search(query, filters.allowNetwork)
                            .combine(customAttrResults) { shortcuts, customAttrs ->
                                if (customAttrs.shortcuts != null) shortcuts + customAttrs.shortcuts else shortcuts
                            }
                            .withCustomLabels(customAttributesRepository) {
                                providerFailureLogger("shortcut custom labels", it)
                            }
                    },
                ) { shortcuts ->
                    results.update { it.copy(shortcuts = shortcuts) }
                }
            }
            if (filters.contacts) {
                launchProvider(
                    providerName = "contacts",
                    provider = {
                        contactRepository.search(query, filters.allowNetwork)
                            .combine(customAttrResults) { contacts, customAttrs ->
                                if (customAttrs.contacts != null) contacts + customAttrs.contacts else contacts
                            }
                            .withCustomLabels(customAttributesRepository) {
                                providerFailureLogger("contact custom labels", it)
                            }
                    },
                ) { contacts ->
                    results.update { it.copy(contacts = contacts) }
                }
            }
            if (filters.events) {
                launchProvider(
                    providerName = "calendar",
                    provider = {
                        calendarRepository.search(query, filters.allowNetwork)
                            .combine(customAttrResults) { calendars, customAttrs ->
                                if (customAttrs.calendars != null) calendars + customAttrs.calendars else calendars
                            }
                            .withCustomLabels(customAttributesRepository) {
                                providerFailureLogger("calendar custom labels", it)
                            }
                    },
                ) { calendars ->
                    results.update { it.copy(calendars = calendars) }
                }
            }
            if (filters.tools) {
                launchProvider("calculator", { calculatorRepository.search(query) }) { calculator ->
                    results.update {
                        it.copy(calculators = if (calculator == null) emptyList() else listOf(calculator))
                    }
                }
                launchProvider("unit converter", { unitConverterRepository.search(query) }) { converter ->
                    results.update {
                        it.copy(unitConverters = if (converter == null) emptyList() else listOf(converter))
                    }
                }
            }
            if (filters.websites) {
                launchProvider(
                    providerName = "websites",
                    provider = {
                        websiteRepository.search(query, filters.allowNetwork)
                            .combine(customAttrResults) { websites, customAttrs ->
                                if (customAttrs.websites != null) websites + customAttrs.websites else websites
                            }
                            .withCustomLabels(customAttributesRepository) {
                                providerFailureLogger("website custom labels", it)
                            }
                    },
                ) { websites ->
                    results.update { it.copy(websites = websites) }
                }
            }
            if (filters.articles) {
                launchProvider(
                    providerName = "articles",
                    provider = {
                        flow {
                            delay(750)
                            emitAll(
                                articleRepository.search(query, filters.allowNetwork)
                                    .combine(customAttrResults) { articles, customAttrs ->
                                        if (customAttrs.wikipedia != null) articles + customAttrs.wikipedia else articles
                                    }
                                    .withCustomLabels(customAttributesRepository) {
                                        providerFailureLogger("article custom labels", it)
                                    }
                            )
                        }
                    },
                ) { articles ->
                    results.update { it.copy(wikipedia = articles) }
                }
            }
            if (filters.places) {
                launchProvider(
                    providerName = "places",
                    provider = {
                        flow {
                            delay(250)
                            emitAll(
                                locationRepository.search(query, filters.allowNetwork)
                                    .combine(customAttrResults) { locations, customAttrs ->
                                        if (customAttrs.locations != null) locations + customAttrs.locations else locations
                                    }
                                    .withCustomLabels(customAttributesRepository) {
                                        providerFailureLogger("place custom labels", it)
                                    }
                            )
                        }
                    },
                ) { locations ->
                    results.update { it.copy(locations = locations) }
                }
            }
            if (filters.files) {
                launchProvider(
                    providerName = "files",
                    provider = {
                        fileRepository.search(query, filters.allowNetwork)
                            .combine(customAttrResults) { files, customAttrs ->
                                if (customAttrs.files != null) files + customAttrs.files else files
                            }
                            .withCustomLabels(customAttributesRepository) {
                                providerFailureLogger("file custom labels", it)
                            }
                    },
                ) { files ->
                    results.update { it.copy(files = files) }
                }
            }
            emitAll(results)
        }
    }

    override fun getAllApps(): Flow<AllAppsResults> {
        return profileFlow.flatMapLatest { profiles ->
            val standardProfile = profiles.find { it.type == Profile.Type.Personal }
            val workProfile = profiles.find { it.type == Profile.Type.Work }
            val privateSpace = profiles.find { it.type == Profile.Type.Private }
            flow {
                emitAll(
                    appRepository.search("", false)
                        .withCustomLabels(customAttributesRepository) {
                            providerFailureLogger("application custom labels", it)
                        }
                )
            }.catch { error ->
                if (error is CancellationException) throw error
                providerFailureLogger("applications", error as? Exception ?: RuntimeException(error))
                emit(emptyList())
            }.map { apps ->
                    val standardProfileApps = mutableListOf<Application>()
                    val workProfileApps = mutableListOf<Application>()
                    val privateSpaceApps = mutableListOf<Application>()
                    for (app in apps) {
                        when {
                            standardProfile != null && app.user == standardProfile.userHandle -> standardProfileApps.add(
                                app
                            )

                            workProfile != null && app.user == workProfile.userHandle -> workProfileApps.add(
                                app
                            )

                            privateSpace != null && app.user == privateSpace.userHandle -> privateSpaceApps.add(
                                app
                            )

                            else -> {
                                Log.w(
                                    "miLauncher",
                                    "App ${app.label} does not belong to any known profile. Ignoring."
                                )
                            }
                        }
                    }

                    AllAppsResults(
                        standardProfileApps = standardProfileApps.sorted(),
                        workProfileApps = workProfileApps.sorted(),
                        privateSpaceApps = privateSpaceApps.sorted(),
                    )
                }
        }
    }
}

data class SearchResults(
    val apps: List<Application>? = null,
    val shortcuts: List<AppShortcut>? = null,
    val contacts: List<Contact>? = null,
    val calendars: List<CalendarEvent>? = null,
    val files: List<File>? = null,
    val calculators: List<Calculator>? = null,
    val unitConverters: List<UnitConverter>? = null,
    val websites: List<Website>? = null,
    val wikipedia: List<Article>? = null,
    val locations: List<Location>? = null,
    val searchActions: List<SearchAction>? = null,
)

data class AllAppsResults(
    val standardProfileApps: List<Application>,
    val workProfileApps: List<Application>,
    val privateSpaceApps: List<Application>,
)

fun SearchResults.toList(): List<Searchable> {
    return listOfNotNull(
        apps,
        shortcuts,
        contacts,
        calendars,
        files,
        calculators,
        unitConverters,
        websites,
        wikipedia,
        searchActions,
        locations,
    ).flatten()
}