package io.github.allen_s_projects_d.milauncher.searchable

import io.github.allen_s_projects_d.milauncher.database.entities.SavedSearchableEntity
import io.github.allen_s_projects_d.milauncher.search.SavableSearchable

data class SavedSearchable(
    val key: String,
    /**
     * null if searchable could not be deserialized (i.e. the app has been uninstalled)
     */
    val searchable: SavableSearchable?,
    var launchCount: Int,
    var pinPosition: Int,
    var visibility: VisibilityLevel,
    var weight: Double
) {
    fun toDatabaseEntity(): SavedSearchableEntity? {
        val data = searchable?.serialize() ?: return null

        return SavedSearchableEntity(
            key = key,
            type = searchable.domain,
            serializedSearchable = data,
            visibility = visibility.value,
            pinPosition = pinPosition,
            launchCount = launchCount,
            weight = weight
        )
    }
}