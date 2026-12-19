package io.github.allen_s_projects_d.milauncher.locations.providers.openstreetmaps

import io.github.allen_s_projects_d.milauncher.locations.OsmLocationSerializer
import io.github.allen_s_projects_d.milauncher.locations.SerializedLocation
import io.github.allen_s_projects_d.milauncher.serialization.Json
import kotlinx.serialization.decodeFromString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PhotonLocationMappingTest {

    @Test
    fun mapsCityGeoJsonIntoAnOsmLocationWithAddressAndAttribution() {
        val response = Json.Lenient.decodeFromString<PhotonResponse>(
            """
                {
                  "type": "FeatureCollection",
                  "features": [
                    {
                      "type": "Feature",
                      "properties": {
                        "osm_id": 175905,
                        "osm_type": "R",
                        "osm_key": "place",
                        "osm_value": "city",
                        "type": "city",
                        "name": "New York",
                        "city": "New York",
                        "state": "New York",
                        "country": "United States"
                      },
                      "geometry": {
                        "type": "Point",
                        "coordinates": [-74.0060, 40.7128]
                      }
                    }
                  ]
                }
            """.trimIndent()
        )

        val location = OsmLocation.fromPhotonResponse(response).single()

        assertEquals("New York", location.label)
        assertEquals("City • New York, United States", location.category)
        assertEquals(40.7128, location.latitude, 0.000001)
        assertEquals(-74.0060, location.longitude, 0.000001)
        assertEquals("New York", location.address?.city)
        assertEquals("New York", location.address?.state)
        assertEquals("United States", location.address?.country)
        assertTrue(location.id < 0)
        assertNull(location.updatedSelf)
        assertEquals("© OpenStreetMap contributors", location.attribution?.text)
        assertEquals(
            "https://www.openstreetmap.org/copyright",
            location.attribution?.url,
        )
    }

    @Test
    fun ignoresResultsWithoutStableOpenStreetMapIdentifiersOrValidCoordinates() {
        val response = Json.Lenient.decodeFromString<PhotonResponse>(
            """
                {
                  "features": [
                    {
                      "properties": { "name": "Missing OSM identity" },
                      "geometry": { "type": "Point", "coordinates": [10.0, 52.0] }
                    },
                    {
                      "properties": {
                        "osm_id": 42,
                        "osm_type": "N",
                        "name": "Invalid coordinate"
                      },
                      "geometry": { "type": "Point", "coordinates": [190.0, 95.0] }
                    }
                  ]
                }
            """.trimIndent()
        )

        assertTrue(OsmLocation.fromPhotonResponse(response).isEmpty())
    }
    @Test
    fun namedPlaceSerializationRetainsCoordinatesAddressAndAttribution() {
        val response = Json.Lenient.decodeFromString<PhotonResponse>(
            """
                {
                  "features": [
                    {
                      "properties": {
                        "osm_id": 175905,
                        "osm_type": "R",
                        "type": "city",
                        "name": "New York",
                        "city": "New York",
                        "state": "New York",
                        "country": "United States"
                      },
                      "geometry": {
                        "type": "Point",
                        "coordinates": [-74.0060, 40.7128]
                      }
                    }
                  ]
                }
            """.trimIndent()
        )
        val location = OsmLocation.fromPhotonResponse(response).single()

        val decoded = Json.Lenient.decodeFromString<SerializedLocation>(
            OsmLocationSerializer().serialize(location)
        )

        assertEquals(location.id.toString(), decoded.id)
        assertEquals(location.latitude, decoded.lat!!, 0.000001)
        assertEquals(location.longitude, decoded.lon!!, 0.000001)
        assertEquals(location.address, decoded.address)
        assertEquals(location.attribution, decoded.attribution)
    }

}
