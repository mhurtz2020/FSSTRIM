package com.draco.mfstrim.data

import com.draco.mfstrim.data.TrimInterval.Custom
import com.draco.mfstrim.data.TrimInterval.Preset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TrimIntervalTest {
    @Test
    fun everyPresetSurvivesARoundTrip() {
        Preset.entries.forEach { assertEquals(it, TrimInterval.parse(it.rawValue)) }
    }

    @Test
    fun presetsMatchTheValuesUsedByVersion1() {
        val expected = listOf(
            null, "0", "1", "86400000", "172800000", "259200000", "604800000", "2592000000",
        )
        assertEquals(expected, Preset.entries.map { it.rawValue })
    }

    @Test
    fun missingOrMalformedMeansSystemDefault() {
        // Version 1 wrote the text "null" for this choice.
        listOf(null, "", "null", "3 days").forEach {
            assertEquals(Preset.SystemDefault, TrimInterval.parse(it))
        }
        assertNull(Preset.SystemDefault.rawValue)
    }

    @Test
    fun negativeMeansNever() {
        assertEquals(Preset.Never, TrimInterval.parse("-1"))
    }

    @Test
    fun unknownValuesAreKeptAsCustom() {
        assertEquals(Custom(43_200_000), TrimInterval.parse("43200000"))
        assertEquals("43200000", Custom(43_200_000).rawValue)
    }
}
