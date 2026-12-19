package io.github.allen_s_projects_d.milauncher.locations.providers.openstreetmaps

import android.util.Log
import io.github.allen_s_projects_d.milauncher.serialization.Json
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import io.ktor.http.path
import io.ktor.http.takeFrom
import io.ktor.serialization.kotlinx.json.json
import kotlinx.io.IOException
import kotlinx.serialization.SerialName
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.Serializable
import kotlin.math.cos

internal sealed interface OverpassQuery {
    fun toQueryString(): String
}

/**
 * Overpass API query builder
 * Searches for nodes and ways that at least:
 * - match the query string in their name or brand tag
 * - match one of the given tag groups
 */
internal data class OverpassFuzzyRadiusQuery(
    /**
     * Free text query to search for.
     */
    val query: String,
    /**
     * Tags groups to search for. Each item represents a group of tags, separated by commas.
     * The query matches if all tags in a group are present in the element.
     * For example:
     * ["amenity=restaurant,cuisine=italian", "amenity=cafe"]
     * This query will match elements that are either a restaurant with italian cuisine or a cafe.
     */
    val tagGroups: List<String>,
    val radius: Int,
    val latitude: Double,
    val longitude: Double,
) : OverpassQuery {
    override fun toQueryString(): String {
        val encodedQuery = query.split(' ')
            .joinToString(
                separator = ".*",
                prefix = "\"",
                postfix = "\""
            ) { Regex.escapeReplacement(it) }

        val overpassQlBuilder = StringBuilder()
        val latDegreeChange = radius * 0.00001 / 1.11
        val lonDegreeChange = latDegreeChange / cos(Math.toRadians(latitude))
        val boundingBox = arrayOf(
            latitude - latDegreeChange, longitude - lonDegreeChange,
            latitude + latDegreeChange, longitude + lonDegreeChange
        )
        overpassQlBuilder.append("[out:json][timeout:10][bbox:" + boundingBox.joinToString(",") + "];")

        overpassQlBuilder.append("(")
        overpassQlBuilder.append("nw[name~$encodedQuery,i];")
        overpassQlBuilder.append("nw[brand~$encodedQuery,i];")
        for (tag in tagGroups) {
            val tags = tag.split(',')

            if (tags.isEmpty()) continue

            overpassQlBuilder.append("nw[${tags.joinToString("][")}];")
        }
        overpassQlBuilder.append(");")
        // center to add the center coordinate of a way to the result, if applicable
        overpassQlBuilder.append("out center;")

        return overpassQlBuilder.toString()
    }
}

internal data class OverpassIdQuery(
    val id: Long,
) : OverpassQuery {
    override fun toQueryString(): String {
        return """
            [out:json];
            nw($id);
            out center;
        """.trimIndent()
    }
}

@Serializable
internal data class PhotonResponse(
    val features: List<PhotonFeature> = emptyList(),
)

@Serializable
internal data class PhotonFeature(
    val properties: PhotonProperties,
    val geometry: PhotonGeometry,
)

@Serializable
internal data class PhotonGeometry(
    val coordinates: List<Double>,
)

@Serializable
internal data class PhotonProperties(
    @SerialName("osm_id") val osmId: Long? = null,
    @SerialName("osm_type") val osmType: String? = null,
    @SerialName("osm_value") val osmValue: String? = null,
    @SerialName("osm_key") val osmKey: String? = null,
    @SerialName("postcode") val postalCode: String? = null,
    @SerialName("housenumber") val houseNumber: String? = null,
    val type: String? = null,
    val name: String? = null,
    val city: String? = null,
    val locality: String? = null,
    val district: String? = null,
    val county: String? = null,
    val state: String? = null,
    val country: String? = null,
    val street: String? = null,
)

@Serializable
internal data class OverpassResponse(
    val elements: List<OverpassResponseElement>,
)

@Serializable
internal data class OverpassResponseElementCenter(
    val lat: Double,
    val lon: Double,
)

@Serializable
internal data class OverpassResponseElement(
    val type: String,
    val id: Long,
    val lat: Double?,
    val lon: Double?,
    val center: OverpassResponseElementCenter?,
    val tags: Map<String, String>?,
)

internal class OverpassApi(
    private val userAgent: String,
) {

    private val httpClient by lazy {
        HttpClient {
            install(ContentNegotiation) {
                json(Json.Lenient)
            }
        }
    }

    suspend fun geocode(
        baseUrl: String,
        query: String,
        limit: Int = 8,
    ): PhotonResponse {
        val response = httpClient.get {
            url {
                takeFrom(baseUrl)
                parameters.append("q", query)
                parameters.append("limit", limit.toString())
                parameters.append("lang", java.util.Locale.getDefault().toLanguageTag())
                listOf("city", "locality", "county", "state", "country").forEach {
                    parameters.append("layer", it)
                }
            }
            header("user-agent", userAgent)
            header("accept-language", java.util.Locale.getDefault().toLanguageTag())
            header("accept", "application/geo+json, application/json")
        }

        if (!response.status.isSuccess()) {
            throw IOException("Photon returned error: ${response.status} ${response.bodyAsText()}")
        }

        return Json.Lenient.decodeFromString<PhotonResponse>(response.bodyAsText())
    }

    suspend fun interpreter(
        baseUrl: String,
        query: OverpassQuery,
    ): OverpassResponse {
        Log.d("miLauncher", query.toQueryString())
        val response = httpClient.post {
            url {
                takeFrom(baseUrl)
                if (pathSegments.isEmpty()) {
                    path("api", "interpreter")
                }
            }
            header("user-agent", userAgent)
            setBody(query.toQueryString())
        }

        if (!response.status.isSuccess()) {
            throw IOException("Overpass returned error: ${response.status} ${response.bodyAsText()}")
        }

        return response.body()
    }
}


