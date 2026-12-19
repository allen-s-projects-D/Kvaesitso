package io.github.allen_s_projects_d.milauncher.search.location

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert
import org.junit.Test
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalTime

class OpeningScheduleSerializationTest {

    private val json = Json

    @Test
    fun twentyFourSevenScheduleRoundTrips() {
        val encoded = json.encodeToString<OpeningSchedule>(OpeningSchedule.TwentyFourSeven)
        val decoded = json.decodeFromString<OpeningSchedule>(encoded)
        Assert.assertEquals(OpeningSchedule.TwentyFourSeven, decoded)
    }

    @Test
    fun multipleHoursAndOvernightDurationRoundTrip() {
        val schedule = OpeningSchedule.Hours(
            setOf(
                OpeningHours(DayOfWeek.MONDAY, LocalTime.of(9, 30), Duration.ofHours(8)),
                OpeningHours(DayOfWeek.FRIDAY, LocalTime.of(22, 0), Duration.ofHours(4)),
            )
        )

        val decoded = json.decodeFromString<OpeningSchedule>(
            json.encodeToString<OpeningSchedule>(schedule)
        )

        Assert.assertEquals(schedule, decoded)
    }

    @Test
    fun emptyHoursScheduleRoundTrips() {
        val schedule = OpeningSchedule.Hours(emptySet())
        Assert.assertEquals(
            schedule,
            json.decodeFromString<OpeningSchedule>(json.encodeToString<OpeningSchedule>(schedule)),
        )
    }
}