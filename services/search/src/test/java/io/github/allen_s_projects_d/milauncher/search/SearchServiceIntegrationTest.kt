package io.github.allen_s_projects_d.milauncher.search

import android.content.Context
import android.os.Bundle
import io.github.allen_s_projects_d.milauncher.calculator.CalculatorRepository
import io.github.allen_s_projects_d.milauncher.data.customattrs.CustomAttributesRepository
import io.github.allen_s_projects_d.milauncher.data.customattrs.CustomIcon
import io.github.allen_s_projects_d.milauncher.data.customattrs.CustomLabel
import io.github.allen_s_projects_d.milauncher.icons.StaticLauncherIcon
import io.github.allen_s_projects_d.milauncher.profiles.Profile
import io.github.allen_s_projects_d.milauncher.search.contact.CustomContactAction
import io.github.allen_s_projects_d.milauncher.search.contact.EmailAddress
import io.github.allen_s_projects_d.milauncher.search.contact.PhoneNumber
import io.github.allen_s_projects_d.milauncher.search.contact.PostalAddress
import io.github.allen_s_projects_d.milauncher.searchactions.SearchActionService
import io.github.allen_s_projects_d.milauncher.searchactions.actions.SearchAction
import io.github.allen_s_projects_d.milauncher.searchactions.builders.CustomWebsearchActionBuilder
import io.github.allen_s_projects_d.milauncher.searchactions.builders.SearchActionBuilder
import io.github.allen_s_projects_d.milauncher.unitconverter.UnitConverterRepository
import io.github.allen_s_projects_d.milauncher.unitconverter.converters.Converter
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert
import org.junit.Test
import java.io.File
import java.io.IOException

class SearchServiceIntegrationTest {

    @Test
    fun failedApplicationProviderDoesNotPreventContactResults() = runBlocking {
        val failures = mutableListOf<String>()
        val contact = TestContact(key = "contact:alex", name = "Alex Morgan")
        val service = createService(
            appRepository = TestRepository { _, _ ->
                flow { throw IOException("application provider unavailable") }
            },
            contactRepository = TestRepository { _, _ -> flowOf(listOf(contact)) },
            providerFailureLogger = { provider, _ -> failures += provider },
        )

        val result = withTimeout(5_000) {
            service.search(
                query = "alex",
                filters = appAndContactFilters(),
                includeSearchActions = false,
            ).first { !it.contacts.isNullOrEmpty() }
        }

        Assert.assertEquals(listOf(contact), result.contacts)
        Assert.assertTrue(failures.contains("applications"))
    }

    @Test
    fun customAttributeSearchFailureFallsBackToProviderResults() = runBlocking {
        val failures = mutableListOf<String>()
        val contact = TestContact(key = "contact:sam", name = "Sam Rivera")
        val service = createService(
            contactRepository = TestRepository { _, _ -> flowOf(listOf(contact)) },
            customAttributesRepository = FakeCustomAttributesRepository(
                searchFlow = { flow { throw IOException("custom attributes unavailable") } },
            ),
            providerFailureLogger = { provider, _ -> failures += provider },
        )

        val result = withTimeout(5_000) {
            service.search(
                query = "sam",
                filters = appAndContactFilters().copy(apps = false),
                includeSearchActions = false,
            ).first { !it.contacts.isNullOrEmpty() }
        }

        Assert.assertEquals(listOf(contact), result.contacts)
        Assert.assertTrue(failures.contains("custom attributes"))
    }

    @Test
    fun customLabelFailureKeepsTheUnlabelledSearchResult() = runBlocking {
        val failures = mutableListOf<String>()
        val contact = TestContact(key = "contact:casey", name = "Casey Lee")
        val service = createService(
            contactRepository = TestRepository { _, _ -> flowOf(listOf(contact)) },
            customAttributesRepository = FakeCustomAttributesRepository(
                getLabelsFlow = { throw IOException("custom label database unavailable") },
            ),
            providerFailureLogger = { provider, _ -> failures += provider },
        )

        val result = withTimeout(5_000) {
            service.search(
                query = "casey",
                filters = appAndContactFilters().copy(apps = false),
                includeSearchActions = false,
            ).first { !it.contacts.isNullOrEmpty() }
        }

        Assert.assertEquals(listOf(contact), result.contacts)
        Assert.assertTrue(failures.contains("contact custom labels"))
    }

    private fun appAndContactFilters() = SearchFilters(
        allowNetwork = false,
        hiddenItems = false,
        apps = true,
        websites = false,
        articles = false,
        places = false,
        files = false,
        shortcuts = false,
        contacts = true,
        events = false,
        tools = false,
    )

    private fun createService(
        appRepository: SearchableRepository<Application> = emptyRepository(),
        contactRepository: SearchableRepository<Contact> = emptyRepository(),
        customAttributesRepository: CustomAttributesRepository = FakeCustomAttributesRepository(),
        providerFailureLogger: (String, Exception) -> Unit = { _, _ -> },
    ): SearchService = SearchServiceImpl(
        appRepository = appRepository,
        appShortcutRepository = emptyRepository(),
        calendarRepository = emptyRepository(),
        contactRepository = contactRepository,
        fileRepository = emptyRepository(),
        articleRepository = emptyRepository(),
        locationRepository = emptyRepository(),
        unitConverterRepository = EmptyUnitConverterRepository,
        calculatorRepository = EmptyCalculatorRepository,
        websiteRepository = emptyRepository(),
        searchActionService = EmptySearchActionService,
        customAttributesRepository = customAttributesRepository,
        profileFlow = flowOf(emptyList<Profile>()),
        providerFailureLogger = providerFailureLogger,
    )

    private fun <T : Searchable> emptyRepository(): SearchableRepository<T> =
        TestRepository { _, _ -> flowOf(emptyList()) }

    private class TestRepository<T : Searchable>(
        private val searchBlock: (String, Boolean) -> Flow<List<T>>,
    ) : SearchableRepository<T> {
        override fun search(query: String, allowNetwork: Boolean): Flow<List<T>> =
            searchBlock(query, allowNetwork)
    }

    private data class TestContact(
        override val key: String,
        override val name: String,
    ) : Contact {
        override val phoneNumbers: List<PhoneNumber> = emptyList()
        override val emailAddresses: List<EmailAddress> = emptyList()
        override val postalAddresses: List<PostalAddress> = emptyList()
        override val customActions: List<CustomContactAction> = emptyList()
        override val domain: String = "test-contact"

        override fun overrideLabel(label: String): SavableSearchable = this
        override fun launch(context: Context, options: Bundle?): Boolean = false
        override fun getPlaceholderIcon(context: Context): StaticLauncherIcon =
            error("Icons are not loaded by search integration tests")
        override fun getSerializer(): SearchableSerializer =
            error("Serialization is not used by search integration tests")
    }

    private class FakeCustomAttributesRepository(
        private val searchFlow: (String) -> Flow<ImmutableList<SavableSearchable>> = {
            flowOf(persistentListOf())
        },
        private val getLabelsFlow: (List<SavableSearchable>) -> Flow<List<CustomLabel>> = {
            flowOf(emptyList())
        },
    ) : CustomAttributesRepository {
        override fun search(query: String): Flow<ImmutableList<SavableSearchable>> = searchFlow(query)
        override fun getCustomLabels(items: List<SavableSearchable>): Flow<List<CustomLabel>> =
            getLabelsFlow(items)
        override fun getCustomIcon(searchable: SavableSearchable): Flow<CustomIcon?> = flowOf(null)
        override fun setCustomIcon(searchable: SavableSearchable, icon: CustomIcon?) = Unit
        override fun setCustomLabel(searchable: SavableSearchable, label: String) = Unit
        override fun clearCustomLabel(searchable: SavableSearchable) = Unit
        override fun setTags(searchable: SavableSearchable, tags: List<String>) = Unit
        override fun getTags(searchable: SavableSearchable): Flow<List<String>> = flowOf(emptyList())
        override fun getAllTags(startsWith: String?): Flow<List<String>> = flowOf(emptyList())
        override fun getItemsForTag(tag: String): Flow<List<SavableSearchable>> = flowOf(emptyList())
        override fun setItemsForTag(tag: String, items: List<SavableSearchable>): Job = Job()
        override fun addTag(item: SavableSearchable, tag: String) = Unit
        override fun renameTag(oldName: String, newName: String): Job = Job()
        override fun deleteTag(tag: String): Job = Job()
        override suspend fun cleanupDatabase(): Int = 0
        override suspend fun backup(toDir: File) = Unit
        override suspend fun restore(fromDir: File) = Unit
    }

    private object EmptyCalculatorRepository : CalculatorRepository {
        override fun search(query: String) = flowOf(null)
    }

    private object EmptyUnitConverterRepository : UnitConverterRepository {
        override fun search(query: String) = flowOf(null)
        override suspend fun getAvailableConverters(includeCurrencies: Boolean): List<Converter> = emptyList()
    }

    private object EmptySearchActionService : SearchActionService {
        override suspend fun search(query: String): Flow<ImmutableList<SearchAction>> =
            flowOf(persistentListOf())
        override fun getSearchActionBuilders(): Flow<List<SearchActionBuilder>> = flowOf(emptyList())
        override fun getDisabledActionBuilders(): Flow<List<SearchActionBuilder>> = flowOf(emptyList())
        override fun saveSearchActionBuilders(builders: List<SearchActionBuilder>) = Unit
        override suspend fun importWebsearch(url: String, iconSize: Int): CustomWebsearchActionBuilder? = null
        override suspend fun getSearchActivities(): List<android.content.ComponentName> = emptyList()
        override suspend fun createIcon(uri: android.net.Uri, size: Int): String? = null
    }
}
