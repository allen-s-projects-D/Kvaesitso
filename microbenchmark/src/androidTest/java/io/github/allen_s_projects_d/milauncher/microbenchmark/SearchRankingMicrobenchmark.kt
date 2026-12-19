package io.github.allen_s_projects_d.milauncher.microbenchmark

import androidx.benchmark.junit4.BenchmarkRule
import androidx.benchmark.junit4.measureRepeated
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.allen_s_projects_d.milauncher.search.ResultScore
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Measures the real ResultScore implementation over deterministic synthetic app catalogs.
 *
 * Catalog construction happens outside the measured block. Each iteration scores every entry and
 * selects the strongest match, approximating the ranking hot path without depending on the
 * installed applications on the benchmark device.
 */
@RunWith(AndroidJUnit4::class)
class SearchRankingMicrobenchmark {

    @get:Rule
    val benchmarkRule = BenchmarkRule()

    @Test
    fun rankingLatencyCatalog100() = benchmarkCatalog(size = 100)

    @Test
    fun rankingLatencyCatalog1000() = benchmarkCatalog(size = 1_000)

    @Test
    fun rankingLatencyCatalog10000() = benchmarkCatalog(size = 10_000)

    private fun benchmarkCatalog(size: Int) {
        val query = "settings"
        val catalog = createCatalog(size)

        benchmarkRule.measureRepeated {
            var bestScore = Float.NEGATIVE_INFINITY
            for (entry in catalog) {
                val score = ResultScore.from(
                    query = query,
                    primaryFields = entry.primaryFields,
                    secondaryFields = entry.secondaryFields,
                ).score
                if (score > bestScore) {
                    bestScore = score
                }
            }

            check(bestScore.isFinite() && bestScore > 0f)
        }
    }

    private fun createCatalog(size: Int): List<SearchCatalogEntry> = List(size) { index ->
        when (index % 5) {
            0 -> SearchCatalogEntry(
                primaryFields = listOf("system utility " + index),
                secondaryFields = listOf("tools and preferences"),
            )
            1 -> SearchCatalogEntry(
                primaryFields = listOf("settings shortcut " + index),
                secondaryFields = listOf("configuration"),
            )
            2 -> SearchCatalogEntry(
                primaryFields = listOf("settimgs profile " + index),
                secondaryFields = listOf("personalization"),
            )
            3 -> SearchCatalogEntry(
                primaryFields = listOf("settings " + index),
                secondaryFields = listOf("system"),
            )
            else -> SearchCatalogEntry(
                primaryFields = listOf("application " + index),
                secondaryFields = listOf("settings"),
            )
        }
    }.toMutableList().apply {
        // Keep an exact result in every catalog, independent of the generated entry count.
        this[lastIndex] = SearchCatalogEntry(
            primaryFields = listOf("settings"),
            secondaryFields = listOf("preferences"),
        )
    }

    private data class SearchCatalogEntry(
        val primaryFields: List<String>,
        val secondaryFields: List<String>,
    )
}
