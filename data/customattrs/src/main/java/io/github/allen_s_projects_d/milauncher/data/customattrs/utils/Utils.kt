package io.github.allen_s_projects_d.milauncher.data.customattrs.utils

import io.github.allen_s_projects_d.milauncher.data.customattrs.CustomAttributesRepository
import io.github.allen_s_projects_d.milauncher.search.SavableSearchable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.collectLatest

fun <T : SavableSearchable> Flow<List<T>>.withCustomLabels(
    customAttributesRepository: CustomAttributesRepository,
    onFailure: (Exception) -> Unit = {},
): Flow<List<T>> = channelFlow {
    this@withCustomLabels.collectLatest { items ->
        try {
            customAttributesRepository.getCustomLabels(items).collectLatest { labels ->
                send(items.map { item ->
                    val customLabel = labels.find { it.key == item.key }
                    if (customLabel != null) {
                        item.overrideLabel(customLabel.label) as T
                    } else {
                        item
                    }
                })
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            onFailure(error)
            // Custom labels are optional presentation metadata; keep the search results available.
            send(items)
        }
    }
}
