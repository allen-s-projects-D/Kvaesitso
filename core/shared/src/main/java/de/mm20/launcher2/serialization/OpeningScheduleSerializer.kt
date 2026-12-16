package de.mm20.launcher2.serialization

import android.util.Log
import de.mm20.launcher2.search.location.OpeningSchedule
import kotlinx.serialization.KSerializer
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonEncoder
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject

object OpeningScheduleSerializer : KSerializer<OpeningSchedule> {
    override val descriptor = PolymorphicSerializer(OpeningSchedule::class).descriptor

    override fun serialize(encoder: Encoder, value: OpeningSchedule) {
        when (value) {
            is OpeningSchedule.TwentyFourSeven -> encoder.encodeString("twentyFourSeven")

            is OpeningSchedule.Hours -> {
                if (value.openingHours.isEmpty() && encoder is JsonEncoder) {
                    // Keep an explicitly empty schedule distinct from legacy empty payloads.
                    // Older backups used an empty openingHours array to mean 24/7.
                    encoder.encodeJsonElement(
                        buildJsonObject {
                            put("openingHours", JsonArray(emptyList()))
                            put("__emptyHoursSchedule", true)
                        }
                    )
                } else {
                    encoder.encodeSerializableValue(
                        OpeningSchedule.Hours.serializer(),
                        value
                    )
                }
            }
        }
    }

    override fun deserialize(decoder: Decoder): OpeningSchedule {
        decoder as JsonDecoder
        val jsonElement = decoder.decodeJsonElement()

        if ((jsonElement as? JsonPrimitive)?.content == "twentyFourSeven") {
            return OpeningSchedule.TwentyFourSeven
        }

        val objectElement = jsonElement as? kotlinx.serialization.json.JsonObject
            ?: return OpeningSchedule.TwentyFourSeven
        val openingHours = objectElement["openingHours"] as? kotlinx.serialization.json.JsonArray

        if (openingHours != null) {
            if (openingHours.isEmpty()) {
                return if (objectElement["__emptyHoursSchedule"] == JsonPrimitive(true)) {
                    OpeningSchedule.Hours(openingHours = emptySet())
                } else {
                    // Backwards compatibility: an empty legacy payload represents 24/7.
                    OpeningSchedule.TwentyFourSeven
                }
            }

            return try {
                decoder.json.decodeFromJsonElement<OpeningSchedule.Hours>(jsonElement)
            } catch (e: SerializationException) {
                Log.e("MM20", "Failed to deserialize OpeningSchedule.Hours", e)
                OpeningSchedule.Hours(openingHours = emptySet())
            }
        }

        // Older backups may contain the pre-discriminator empty representation for 24/7.
        return OpeningSchedule.TwentyFourSeven
    }
}