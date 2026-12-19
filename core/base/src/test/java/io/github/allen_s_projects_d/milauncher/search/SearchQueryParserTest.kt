package io.github.allen_s_projects_d.milauncher.search

import org.junit.Assert
import org.junit.Test

class SearchQueryParserTest {

    @Test
    fun parsesSimpleAndCaseInsensitiveOperators() {
        val parsed = SearchQueryParser.parse("APP:calendar")

        Assert.assertEquals("calendar", parsed.query)
        Assert.assertEquals(setOf(SearchQueryScope.Apps), parsed.scopes)
    }

    @Test
    fun parsesQuotedPhrasesAttachedToOperators() {
        val parsed = SearchQueryParser.parse("contact:\"Alex Morgan\"")

        Assert.assertEquals("Alex Morgan", parsed.query)
        Assert.assertEquals(setOf(SearchQueryScope.Contacts), parsed.scopes)
    }

    @Test
    fun parsesOperatorsSeparatedFromQuotedPhrases() {
        val parsed = SearchQueryParser.parse("file: \"tax return\"")

        Assert.assertEquals("tax return", parsed.query)
        Assert.assertEquals(setOf(SearchQueryScope.Files), parsed.scopes)
    }

    @Test
    fun supportsMultipleScopesAndTypeAlias() {
        val parsed = SearchQueryParser.parse("app:camera shortcut:camera")

        Assert.assertEquals("camera", parsed.query)
        Assert.assertEquals(
            setOf(SearchQueryScope.Apps, SearchQueryScope.Shortcuts),
            parsed.scopes,
        )
        Assert.assertEquals(
            SearchQueryScope.Apps,
            SearchQueryParser.parse("type:app calendar").scopes.single(),
        )
    }

    @Test
    fun supportsScopeOnlyQueries() {
        val parsed = SearchQueryParser.parse("app:")

        Assert.assertEquals("", parsed.query)
        Assert.assertEquals(setOf(SearchQueryScope.Apps), parsed.scopes)
    }

    @Test
    fun preservesUnknownOperatorsAndQuotedLiteralText() {
        Assert.assertEquals(
            ParsedSearchQuery("tag:important", emptySet()),
            SearchQueryParser.parse("tag:important"),
        )
        Assert.assertEquals(
            ParsedSearchQuery("app: calendar", emptySet()),
            SearchQueryParser.parse("\"app: calendar\""),
        )
    }

    @Test
    fun normalizesWhitespaceAndRetainsUnqualifiedTerms() {
        val parsed = SearchQueryParser.parse("  app:camera   in the drawer ")

        Assert.assertEquals("camera in the drawer", parsed.query)
        Assert.assertEquals(setOf(SearchQueryScope.Apps), parsed.scopes)
    }

    @Test
    fun repeatedOrdinaryTermsArePreserved() {
        Assert.assertEquals(
            "calendar calendar",
            SearchQueryParser.parse("calendar calendar").query,
        )
    }

    @Test
    fun scopedFiltersOnlyNarrowEnabledCategories() {
        val filters = SearchFilters(
            allowNetwork = true,
            hiddenItems = true,
            apps = true,
            files = false,
            contacts = true,
        )

        val scoped = filters.scopedTo(setOf(SearchQueryScope.Files, SearchQueryScope.Contacts))

        Assert.assertFalse(scoped.apps)
        Assert.assertFalse(scoped.files)
        Assert.assertTrue(scoped.contacts)
        Assert.assertTrue(scoped.allowNetwork)
        Assert.assertTrue(scoped.hiddenItems)
    }

    @Test
    fun unscopedQueryLeavesFiltersUnchanged() {
        val filters = SearchFilters(allowNetwork = true, apps = false)
        Assert.assertEquals(filters, filters.scopedTo(emptySet()))
    }
}
