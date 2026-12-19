package io.github.allen_s_projects_d.milauncher.wikipedia

import android.content.Context
import io.github.allen_s_projects_d.milauncher.search.SavableSearchable
import io.github.allen_s_projects_d.milauncher.search.SearchableDeserializer
import io.github.allen_s_projects_d.milauncher.search.SearchableSerializer
import org.json.JSONObject

class WikipediaSerializer : SearchableSerializer {
    override fun serialize(searchable: SavableSearchable): String {
        searchable as Wikipedia
        val json = JSONObject()
        json.put("label", searchable.label)
        json.put("text", searchable.text)
        json.put("id", searchable.id)
        json.put("image", searchable.imageUrl)
        json.put("wikipedia_url", searchable.wikipediaUrl)
        json.put("url", searchable.sourceUrl)
        return json.toString()
    }

    override val typePrefix: String
        get() = "wikipedia"
}

class WikipediaDeserializer(val context: Context) : SearchableDeserializer {
    override suspend fun deserialize(serialized: String): SavableSearchable? {
        val json = JSONObject(serialized)
        val wikipediaUrl = json.optString("wikipedia_url").takeIf { !it.isNullOrBlank() } ?: return null
        val id = json.getLong("id")
        return Wikipedia(
            label = json.getString("label"),
            text = json.getString("text"),
            id = id,
            imageUrl = json.optString("image"),
            sourceUrl = json.optString("url").takeIf { !it.isNullOrBlank() } ?: "${wikipediaUrl.padEnd(1, '/')}wiki?curid=$id",
            wikipediaUrl = wikipediaUrl,
            sourceName = context.getString(R.string.wikipedia_source),
        )
    }
}