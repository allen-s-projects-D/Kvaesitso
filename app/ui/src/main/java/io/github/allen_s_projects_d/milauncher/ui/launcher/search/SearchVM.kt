package io.github.allen_s_projects_d.milauncher.ui.launcher.search

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.allen_s_projects_d.milauncher.devicepose.DevicePoseProvider
import io.github.allen_s_projects_d.milauncher.ktx.isAtLeastApiLevel
import io.github.allen_s_projects_d.milauncher.permissions.PermissionGroup
import io.github.allen_s_projects_d.milauncher.permissions.PermissionsManager
import io.github.allen_s_projects_d.milauncher.preferences.search.CalendarSearchSettings
import io.github.allen_s_projects_d.milauncher.preferences.search.ContactSearchSettings
import io.github.allen_s_projects_d.milauncher.preferences.search.FileSearchSettings
import io.github.allen_s_projects_d.milauncher.preferences.search.LocationSearchSettings
import io.github.allen_s_projects_d.milauncher.preferences.search.SearchFilterSettings
import io.github.allen_s_projects_d.milauncher.preferences.search.ShortcutSearchSettings
import io.github.allen_s_projects_d.milauncher.preferences.ui.SearchUiSettings
import io.github.allen_s_projects_d.milauncher.profiles.Profile
import io.github.allen_s_projects_d.milauncher.profiles.ProfileManager
import io.github.allen_s_projects_d.milauncher.search.AppShortcut
import io.github.allen_s_projects_d.milauncher.search.Application
import io.github.allen_s_projects_d.milauncher.search.Article
import io.github.allen_s_projects_d.milauncher.search.CalendarEvent
import io.github.allen_s_projects_d.milauncher.search.Contact
import io.github.allen_s_projects_d.milauncher.search.File
import io.github.allen_s_projects_d.milauncher.search.Location
import io.github.allen_s_projects_d.milauncher.search.ResultScore
import io.github.allen_s_projects_d.milauncher.search.SavableSearchable
import io.github.allen_s_projects_d.milauncher.search.SearchFilters
import io.github.allen_s_projects_d.milauncher.search.SearchQueryParser
import io.github.allen_s_projects_d.milauncher.search.SearchQueryScope
import io.github.allen_s_projects_d.milauncher.search.scopedTo
import io.github.allen_s_projects_d.milauncher.search.SearchResults
import io.github.allen_s_projects_d.milauncher.search.SearchService
import io.github.allen_s_projects_d.milauncher.search.Searchable
import io.github.allen_s_projects_d.milauncher.search.Website
import io.github.allen_s_projects_d.milauncher.search.data.Calculator
import io.github.allen_s_projects_d.milauncher.search.data.UnitConverter
import io.github.allen_s_projects_d.milauncher.search.isUnspecified
import io.github.allen_s_projects_d.milauncher.searchable.SavableSearchableRepository
import io.github.allen_s_projects_d.milauncher.searchable.VisibilityLevel
import io.github.allen_s_projects_d.milauncher.searchactions.actions.SearchAction
import io.github.allen_s_projects_d.milauncher.services.favorites.FavoritesService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import kotlin.sequences.distinctBy

class SearchVM : ViewModel(), KoinComponent {

    private val favoritesService: FavoritesService by inject()
    private val searchableRepository: SavableSearchableRepository by inject()
    private val permissionsManager: PermissionsManager by inject()
    private val profileManager: ProfileManager by inject()

    private val fileSearchSettings: FileSearchSettings by inject()
    private val contactSearchSettings: ContactSearchSettings by inject()
    private val calendarSearchSettings: CalendarSearchSettings by inject()
    private val shortcutSearchSettings: ShortcutSearchSettings by inject()
    private val searchUiSettings: SearchUiSettings by inject()
    private val locationSearchSettings: LocationSearchSettings by inject()
    private val devicePoseProvider: DevicePoseProvider by inject()
    private val searchFilterSettings: SearchFilterSettings by inject()

    val launchOnEnter = searchUiSettings.launchOnEnter
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private val instantOpenApps = searchUiSettings.instantOpenApps
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private val searchService: SearchService by inject()

    val searchQuery = mutableStateOf("")
    val isSearchEmpty = mutableStateOf(true)

    val expandedCategory = mutableStateOf<SearchCategory?>(null)

    val profiles = profileManager.profiles
    val profileStates = profileManager.profileStates

    val hasProfilesPermission = permissionsManager.hasPermission(PermissionGroup.ManageProfiles)

    fun setProfileLock(profile: Profile?, locked: Boolean) {
        if (isAtLeastApiLevel(28) && profile != null) {
            if (locked) {
                profileManager.lockProfile(profile)
            } else {
                profileManager.unlockProfile(profile)
            }
        }
    }

    val appResults = mutableStateListOf<Application>()
    val workAppResults = mutableStateListOf<Application>()
    val privateSpaceAppResults = mutableStateListOf<Application>()

    val appShortcutResults = mutableStateListOf<AppShortcut>()
    val fileResults = mutableStateListOf<File>()
    val contactResults = mutableStateListOf<Contact>()
    val calendarResults = mutableStateListOf<CalendarEvent>()
    val articleResults = mutableStateListOf<Article>()
    val websiteResults = mutableStateListOf<Website>()
    val calculatorResults = mutableStateListOf<Calculator>()
    val unitConverterResults = mutableStateListOf<UnitConverter>()
    val searchActionResults = mutableStateListOf<SearchAction>()
    val locationResults = mutableStateListOf<Location>()

    var previousResults: SearchResults? = null
    private var searchGeneration = 0L
    private var previousSearchTerm: String? = null
    private var previousSearchFilters: SearchFilters? = null

    val hiddenResultsButton = searchUiSettings.hiddenItemsButton
    val hiddenResults = mutableStateListOf<SavableSearchable>()

    val favoritesEnabled = searchUiSettings.favorites
    val hideFavorites = mutableStateOf(false)

    val allAppsEnabled = searchUiSettings.allApps

    val showFilters = mutableStateOf(false)

    private val defaultFilters = searchFilterSettings.defaultFilter.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        SearchFilters()
    )
    val filters = mutableStateOf(defaultFilters.value)
    val filterBar = searchFilterSettings.filterBar
    val filterBarItems = searchFilterSettings.filterBarItems

    val bestMatch = mutableStateOf<Searchable?>(null)

    data class InstantOpenCandidate(
        val query: String,
        val searchTerm: String,
        val application: Application,
    )
    val instantOpenCandidate = mutableStateOf<InstantOpenCandidate?>(null)
    private var lastInstantOpenQuery: String? = null

    val selectedAppProfileType = mutableStateOf(Profile.Type.Personal)

    init {
        viewModelScope.launch {
            instantOpenApps.collectLatest { enabled ->
                if (!enabled) {
                    instantOpenCandidate.value = null
                    lastInstantOpenQuery = null
                } else if (searchQuery.value.isNotBlank()) {
                    search(searchQuery.value, forceRestart = true)
                }
            }
        }
        search("", forceRestart = true)
    }

    fun launchInstantOpenCandidate(context: Context, candidate: InstantOpenCandidate) {
        if (instantOpenCandidate.value != candidate) return
        if (searchQuery.value != candidate.query || !instantOpenApps.value) {
            instantOpenCandidate.value = null
            return
        }

        val parsedQuery = SearchQueryParser.parse(candidate.query)
        val instantOpenScopeAllowed = parsedQuery.scopes.isEmpty() ||
            parsedQuery.scopes == setOf(SearchQueryScope.Apps)
        if (!instantOpenScopeAllowed || parsedQuery.query != candidate.searchTerm) {
            instantOpenCandidate.value = null
            return
        }

        val currentMatch = findStillUniqueInstantOpenMatch(
            query = candidate.searchTerm,
            expectedKey = candidate.application.key,
            candidates = appResults,
            keyOf = { it.key },
            searchTermsOf = { app ->
                listOf(
                    app.label,
                    app.labelOverride,
                    app.componentName.packageName,
                    app.componentName.flattenToString(),
                )
            },
            isEligible = { app -> !app.isPrivate && !app.isSuspended },
        )
        instantOpenCandidate.value = null
        lastInstantOpenQuery = candidate.query

        if (currentMatch?.launch(context, null) == true) {
            favoritesService.reportLaunch(currentMatch)
        }
    }

    fun launchBestMatchOrAction(context: Context) {
        val bestMatch = bestMatch.value
        if (bestMatch is SavableSearchable) {
            bestMatch.launch(context, null)
            favoritesService.reportLaunch(bestMatch)
            return
        } else if (bestMatch is SearchAction) {
            bestMatch.start(context)
            return
        }
    }

    fun setFilters(filters: SearchFilters) {
        this.filters.value = filters
        search(searchQuery.value, forceRestart = true)
    }

    fun closeFilters() {
        showFilters.value = false
    }

    fun reset() {
        closeFilters()
        filters.value = defaultFilters.value
        search("")
    }

    private var searchJob: Job? = null

    fun search(query: String, forceRestart: Boolean = false) {
        if (searchQuery.value == query && !forceRestart) return

        val queryChanged = searchQuery.value != query
        if (queryChanged) {
            showFilters.value = false
            instantOpenCandidate.value = null
            lastInstantOpenQuery = null
        }
        if (query.isBlank() && searchQuery.value.isNotBlank()) {
            filters.value = defaultFilters.value
        }

        val parsedQuery = SearchQueryParser.parse(query)
        val searchTerm = parsedQuery.query
        val hasSearchScopes = parsedQuery.scopes.isNotEmpty()
        val filters = filters.value.scopedTo(parsedQuery.scopes)
        val isBrowseAll = searchTerm.isEmpty() && !hasSearchScopes
        val searchInputsChanged =
            previousSearchTerm != searchTerm || previousSearchFilters != filters

        if (searchInputsChanged) {
            instantOpenCandidate.value = null
            lastInstantOpenQuery = null
            bestMatch.value = null
        }

        searchQuery.value = query
        isSearchEmpty.value = isBrowseAll

        if (filters.enabledCategories == 1) {
            expandedCategory.value = when {
                filters.apps -> SearchCategory.Apps
                filters.events -> SearchCategory.Calendar
                filters.contacts -> SearchCategory.Contacts
                filters.files -> SearchCategory.Files
                filters.websites -> SearchCategory.Website
                filters.articles -> SearchCategory.Articles
                filters.places -> SearchCategory.Location
                filters.shortcuts -> SearchCategory.Shortcuts
                filters.tools -> SearchCategory.UnitConverter
                else -> null
            }
        } else {
            expandedCategory.value = null
        }

        if (isBrowseAll) bestMatch.value = null

        searchJob?.cancel()
        val generation = ++searchGeneration
        val initialResults = if (searchInputsChanged) null else previousResults
        previousSearchTerm = searchTerm
        previousSearchFilters = filters
        hideFavorites.value = !isBrowseAll

        searchJob = viewModelScope.launch {
            if (isBrowseAll) {
                val hiddenItemKeys = if (!filters.hiddenItems) {
                    searchableRepository.getKeys(
                        maxVisibility = VisibilityLevel.SearchOnly,
                        includeTypes = listOf("app"),
                    )
                } else {
                    flowOf(emptyList())
                }
                searchService.getAllApps()
                    .combine(hiddenItemKeys) { results, hiddenKeys -> results to hiddenKeys }
                    .collectLatest { (results, hiddenKeys) ->
                        if (generation != searchGeneration || searchQuery.value != query) {
                            return@collectLatest
                        }

                        val hiddenItems = mutableListOf<SavableSearchable>()
                        val (hiddenApps, apps) = results.standardProfileApps.partition {
                            hiddenKeys.contains(it.key)
                        }
                        hiddenItems += hiddenApps

                        val (hiddenWorkApps, workApps) = results.workProfileApps.partition {
                            hiddenKeys.contains(it.key)
                        }
                        hiddenItems += hiddenWorkApps

                        val (hiddenPrivateApps, privateApps) = results.privateSpaceApps.partition {
                            hiddenKeys.contains(it.key)
                        }
                        hiddenItems += hiddenPrivateApps
                        previousResults = SearchResults(apps = apps)

                        searchActionResults.clear()
                        appResults.updateItems(apps.distinctBy { it.key })
                        workAppResults.updateItems(workApps.distinctBy { it.key })
                        privateSpaceAppResults.updateItems(privateApps.distinctBy { it.key })
                        hiddenResults.updateItems(hiddenItems.distinctBy { it.key })
                    }
            } else {
                val hiddenItemKeys = if (!filters.hiddenItems) {
                    searchableRepository.getKeys(maxVisibility = VisibilityLevel.Hidden)
                } else {
                    flowOf(emptyList())
                }

                searchService.search(
                    query = searchTerm,
                    filters = filters,
                    initialResults = initialResults,
                    includeSearchActions = !hasSearchScopes,
                )
                    .combine(hiddenItemKeys) { results, hiddenKeys -> results to hiddenKeys }
                    .collectLatest { (results, hiddenKeys) ->
                        if (generation != searchGeneration || searchQuery.value != query) {
                            return@collectLatest
                        }

                        previousResults = results
                        hiddenResults.clear()
                        workAppResults.clear()
                        privateSpaceAppResults.clear()

                        val apps = results.apps?.filterNot { hiddenKeys.contains(it.key) }
                        val shortcuts = results.shortcuts?.filterNot { hiddenKeys.contains(it.key) }
                        val files = results.files?.filterNot { hiddenKeys.contains(it.key) }
                        val contacts = results.contacts?.filterNot { hiddenKeys.contains(it.key) }
                        val calendars = results.calendars?.filterNot { hiddenKeys.contains(it.key) }
                        val locations = results.locations?.filterNot { hiddenKeys.contains(it.key) }
                        val articles = results.wikipedia?.filterNot { hiddenKeys.contains(it.key) }
                        val websites = results.websites?.filterNot { hiddenKeys.contains(it.key) }
                        val lastLocation = devicePoseProvider.lastCachedLocation
                        val shouldFindBestMatch = launchOnEnter.value && searchTerm.isNotBlank()

                        val rankingCandidates = buildList<SavableSearchable> {
                            if (shouldFindBestMatch || (apps?.size ?: 0) > 1) apps?.let { addAll(it) }
                            if (shouldFindBestMatch || (shortcuts?.size ?: 0) > 1) shortcuts?.let { addAll(it) }
                            if (shouldFindBestMatch || (files?.size ?: 0) > 1) files?.let { addAll(it) }
                            if (shouldFindBestMatch || (contacts?.size ?: 0) > 1) contacts?.let { addAll(it) }
                            if (shouldFindBestMatch || (calendars?.size ?: 0) > 1) calendars?.let { addAll(it) }
                            if ((shouldFindBestMatch || lastLocation == null) &&
                                (shouldFindBestMatch || (locations?.size ?: 0) > 1)
                            ) locations?.let { addAll(it) }
                            if (shouldFindBestMatch || (articles?.size ?: 0) > 1) articles?.let { addAll(it) }
                            if (shouldFindBestMatch || (websites?.size ?: 0) > 1) websites?.let { addAll(it) }
                        }
                        val rankingWeights = mutableMapOf<String, Double>()
                        rankingCandidates.map { it.key }.distinct().chunked(999).forEach { keys ->
                            rankingWeights.putAll(searchableRepository.getWeights(keys).first())
                        }
                        val weights = rankingWeights.toMap()

                        appResults.updateItems(apps?.applyRanking(searchTerm, weights))

                        val instantOpenScopeAllowed = parsedQuery.scopes.isEmpty() ||
                            parsedQuery.scopes == setOf(SearchQueryScope.Apps)
                        if (
                            instantOpenApps.value &&
                            filters.apps &&
                            instantOpenScopeAllowed &&
                            searchTerm.isNotBlank() &&
                            instantOpenCandidate.value == null &&
                            lastInstantOpenQuery != query
                        ) {
                            val exactMatch = findUniqueInstantOpenMatch(
                                query = searchTerm,
                                candidates = appResults,
                                keyOf = { it.key },
                                searchTermsOf = { app ->
                                    listOf(
                                        app.label,
                                        app.labelOverride,
                                        app.componentName.packageName,
                                        app.componentName.flattenToString(),
                                    )
                                },
                            )?.takeIf { app -> !app.isPrivate && !app.isSuspended }

                            exactMatch?.let { app ->
                                instantOpenCandidate.value = InstantOpenCandidate(query, searchTerm, app)
                            }
                        }

                        appShortcutResults.updateItems(shortcuts?.applyRanking(searchTerm, weights))
                        fileResults.updateItems(files?.applyRanking(searchTerm, weights))
                        contactResults.updateItems(contacts?.applyRanking(searchTerm, weights))
                        calendarResults.updateItems(calendars?.applyRanking(searchTerm, weights))
                        locationResults.updateItems(locations?.let { items ->
                            lastLocation?.let { currentLocation ->
                                items.asSequence()
                                    .sortedWith { a, b ->
                                        a.distanceTo(currentLocation).compareTo(b.distanceTo(currentLocation))
                                    }
                                    .distinctBy { it.key }
                                    .toList()
                            } ?: items.applyRanking(searchTerm, weights)
                        })
                        articleResults.updateItems(articles?.applyRanking(searchTerm, weights))
                        websiteResults.updateItems(websites?.applyRanking(searchTerm, weights))
                        calculatorResults.updateItems(results.calculators)
                        unitConverterResults.updateItems(results.unitConverters)
                        searchActionResults.updateItems(results.searchActions)

                        bestMatch.value = if (shouldFindBestMatch) {
                            findBestGlobalMatch(searchTerm, weights)
                        } else {
                            null
                        }

                    }
            }
        }
    }

    private fun findBestGlobalMatch(query: String, weights: Map<String, Double>): Searchable? {
        val candidates = mutableListOf<GlobalSearchRankingCandidate>()

        fun addSearchables(items: Iterable<SavableSearchable>) {
            items.forEach { item ->
                candidates += GlobalSearchRankingCandidate(
                    result = item,
                    key = item.key,
                    label = item.labelOverride ?: item.label,
                )
            }
        }

        addSearchables(appResults)
        addSearchables(appShortcutResults)
        addSearchables(calendarResults)
        addSearchables(contactResults)
        addSearchables(locationResults)
        addSearchables(articleResults)
        addSearchables(websiteResults)
        addSearchables(fileResults)

        searchActionResults.forEach { action ->
            candidates += GlobalSearchRankingCandidate(
                result = action,
                key = null,
                label = action.label,
            )
        }

        return selectGlobalBestMatch(query, candidates, weights)
    }

    val missingCalendarPermission = combine(
        permissionsManager.hasPermission(PermissionGroup.Calendar),
        calendarSearchSettings.providers,
    ) { perm, providers -> !perm && providers.contains("local") }

    fun requestCalendarPermission(context: AppCompatActivity) {
        permissionsManager.requestPermission(context, PermissionGroup.Calendar)
    }

    fun disableCalendarSearch() {
        calendarSearchSettings.setProviderEnabled("local", false)
    }

    val missingContactsPermission = combine(
        permissionsManager.hasPermission(PermissionGroup.Contacts),
        contactSearchSettings.isProviderEnabled("local")
    ) { perm, enabled -> !perm && enabled }

    fun requestContactsPermission(context: AppCompatActivity) {
        permissionsManager.requestPermission(context, PermissionGroup.Contacts)
    }

    fun disableContactsSearch() {
        contactSearchSettings.setProviderEnabled("local", false)
    }

    val missingLocationPermission = combine(
        permissionsManager.hasPermission(PermissionGroup.Location),
        locationSearchSettings.osmLocations.distinctUntilChanged()
    ) { perm, enabled -> !perm && enabled }

    fun requestLocationPermission(context: AppCompatActivity) {
        permissionsManager.requestPermission(context, PermissionGroup.Location)
    }

    fun disableLocationSearch() {
        locationSearchSettings.setOsmLocations(false)
    }

    val missingFilesPermission = combine(
        permissionsManager.hasPermission(PermissionGroup.ExternalStorage),
        fileSearchSettings.localFiles
    ) { perm, enabled -> !perm && enabled }

    fun requestFilesPermission(context: AppCompatActivity) {
        permissionsManager.requestPermission(context, PermissionGroup.ExternalStorage)
    }

    fun disableFilesSearch() {
        fileSearchSettings.setLocalFiles(false)
    }

    val missingAppShortcutPermission = combine(
        permissionsManager.hasPermission(PermissionGroup.AppShortcuts),
        shortcutSearchSettings.enabled,
    ) { perm, enabled -> !perm && enabled }

    fun requestAppShortcutPermission(context: AppCompatActivity) {
        permissionsManager.requestPermission(context, PermissionGroup.AppShortcuts)
    }

    fun disableAppShortcutSearch() {
        shortcutSearchSettings.setEnabled(false)
    }

    fun expandCategory(category: SearchCategory) {
        expandedCategory.value = category
    }

    private fun <T : SavableSearchable> List<T>.applyRanking(
        query: String,
        weights: Map<String, Double>,
    ): List<T> {
        if (size <= 1) return this
        val sequence = asSequence()
        val sorted = sequence.sortedWith { a, b ->
            val aWeight = weights[a.key] ?: 0.0
            val bWeight = weights[b.key] ?: 0.0

            val aScore = if (a.score.isUnspecified) {
                ResultScore.from(query = query, primaryFields = listOf(a.labelOverride ?: a.label)).score
            } else {
                a.score.score
            }

            val bScore = if (b.score.isUnspecified) {
                ResultScore.from(query = query, primaryFields = listOf(b.labelOverride ?: b.label)).score
            } else {
                b.score.score
            }

            val aTotal = aScore * 0.6f + aWeight.toFloat() * 0.4f
            val bTotal = bScore * 0.6f + bWeight.toFloat() * 0.4f

            bTotal.compareTo(aTotal)
        }
        return sorted.distinctBy { it.key }.toList()
    }

    /**
     * Merges a list of new items into the current SnapshotStateList.
     * It removes items that are in the current list but not in the new list.
     * Then, it updates existing items or adds new items from the new list.
     *
     * @param T The type of items in the list.
     * @param newItems The list of new items to merge with. If null, an empty list is used.
     */
    private fun <T> SnapshotStateList<T>.updateItems(newItems: List<T>?) {
        clear()
        addAll(newItems ?: emptyList())
    }
}


enum class SearchCategory {
    Apps,
    Calculator,
    Calendar,
    Contacts,
    Files,
    UnitConverter,
    Articles,
    Website,
    Location,
    Shortcuts,
}