package io.github.allen_s_projects_d.milauncher.search

/**
 * Result categories that can be selected with a search query operator.
 *
 * Scopes are intersected with the user's enabled search filters; they never enable a provider or
 * override the Online results privacy setting.
 */
enum class SearchQueryScope {
    Apps,
    Shortcuts,
    Files,
    Contacts,
    Events,
    Places,
    Websites,
    Articles,
    Tools,
}

data class ParsedSearchQuery(
    val query: String,
    val scopes: Set<SearchQueryScope>,
) {
    val hasScopes: Boolean
        get() = scopes.isNotEmpty()
}

/**
 * Parses category qualifiers such as `app:calendar` or `contact:"Alex Morgan"`.
 *
 * Tokenization is quote-aware, so qualifiers may be attached to a quoted value (`file:"tax
 * return"`) or separated from it (`file: "tax return"`). Unknown colon-prefixed terms are
 * preserved as ordinary search text.
 */
object SearchQueryParser {
    private val operators = mapOf(
        "app" to SearchQueryScope.Apps,
        "apps" to SearchQueryScope.Apps,
        "application" to SearchQueryScope.Apps,
        "applications" to SearchQueryScope.Apps,
        "shortcut" to SearchQueryScope.Shortcuts,
        "shortcuts" to SearchQueryScope.Shortcuts,
        "file" to SearchQueryScope.Files,
        "files" to SearchQueryScope.Files,
        "contact" to SearchQueryScope.Contacts,
        "contacts" to SearchQueryScope.Contacts,
        "event" to SearchQueryScope.Events,
        "events" to SearchQueryScope.Events,
        "calendar" to SearchQueryScope.Events,
        "place" to SearchQueryScope.Places,
        "places" to SearchQueryScope.Places,
        "location" to SearchQueryScope.Places,
        "locations" to SearchQueryScope.Places,
        "website" to SearchQueryScope.Websites,
        "websites" to SearchQueryScope.Websites,
        "site" to SearchQueryScope.Websites,
        "sites" to SearchQueryScope.Websites,
        "article" to SearchQueryScope.Articles,
        "articles" to SearchQueryScope.Articles,
        "wiki" to SearchQueryScope.Articles,
        "wikipedia" to SearchQueryScope.Articles,
        "tool" to SearchQueryScope.Tools,
        "tools" to SearchQueryScope.Tools,
        "calculator" to SearchQueryScope.Tools,
        "calc" to SearchQueryScope.Tools,
        "unit" to SearchQueryScope.Tools,
        "units" to SearchQueryScope.Tools,
        "converter" to SearchQueryScope.Tools,
        "converters" to SearchQueryScope.Tools,
    )

    private data class Token(
        val value: String,
        val beginsQuoted: Boolean,
    )

    fun parse(input: String): ParsedSearchQuery {
        if (input.isBlank()) return ParsedSearchQuery(query = "", scopes = emptySet())

        val scopes = linkedSetOf<SearchQueryScope>()
        val terms = mutableListOf<String>()

        fun addTerm(value: String, deduplicate: Boolean = false) {
            val normalized = value.trim()
            if (normalized.isNotEmpty() &&
                (!deduplicate || terms.none { it.equals(normalized, ignoreCase = true) })
            ) {
                terms += normalized
            }
        }

        for (token in tokenize(input)) {
            if (token.beginsQuoted) {
                addTerm(token.value)
                continue
            }

            val separator = token.value.indexOf(':')
            if (separator <= 0) {
                addTerm(token.value)
                continue
            }

            val operator = token.value.substring(0, separator).lowercase()
            val argument = token.value.substring(separator + 1)
            val scope = when (operator) {
                "type" -> operators[argument.lowercase()]
                else -> operators[operator]
            }

            if (scope == null) {
                addTerm(token.value)
                continue
            }

            scopes += scope
            if (argument.isNotBlank() && operator != "type") {
                addTerm(argument, deduplicate = true)
            }
        }

        return ParsedSearchQuery(
            query = terms.joinToString(" ").trim().replace(Regex("\\s+"), " "),
            scopes = scopes,
        )
    }

    private fun tokenize(input: String): List<Token> {
        val tokens = mutableListOf<Token>()
        val value = StringBuilder()
        var quote: Char? = null
        var tokenStarted = false
        var beginsQuoted = false

        fun flush() {
            if (tokenStarted) {
                tokens += Token(value.toString(), beginsQuoted)
                value.clear()
                tokenStarted = false
                beginsQuoted = false
            }
        }

        for (char in input) {
            if (quote != null) {
                if (char == quote) {
                    quote = null
                } else {
                    value.append(char)
                }
            } else {
                when {
                    char.isWhitespace() -> flush()
                    char == '"' -> {
                        if (!tokenStarted) beginsQuoted = true
                        tokenStarted = true
                        quote = char
                    }
                    else -> {
                        tokenStarted = true
                        value.append(char)
                    }
                }
            }
        }
        flush()
        return tokens
    }
}

/**
 * Applies parsed scopes without changing the user's provider preferences or network setting.
 */
fun SearchFilters.scopedTo(scopes: Set<SearchQueryScope>): SearchFilters {
    if (scopes.isEmpty()) return this

    return copy(
        apps = apps && SearchQueryScope.Apps in scopes,
        shortcuts = shortcuts && SearchQueryScope.Shortcuts in scopes,
        files = files && SearchQueryScope.Files in scopes,
        contacts = contacts && SearchQueryScope.Contacts in scopes,
        events = events && SearchQueryScope.Events in scopes,
        places = places && SearchQueryScope.Places in scopes,
        websites = websites && SearchQueryScope.Websites in scopes,
        articles = articles && SearchQueryScope.Articles in scopes,
        tools = tools && SearchQueryScope.Tools in scopes,
    )
}
