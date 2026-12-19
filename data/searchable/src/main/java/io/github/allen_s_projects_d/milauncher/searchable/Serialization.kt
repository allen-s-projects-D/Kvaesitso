package io.github.allen_s_projects_d.milauncher.searchable

import io.github.allen_s_projects_d.milauncher.search.SavableSearchable

internal fun SavableSearchable.serialize(): String? {
    val serializer = getSerializer()
    return serializer.serialize(this)
}
