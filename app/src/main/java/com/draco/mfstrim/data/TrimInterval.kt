package com.draco.mfstrim.data

/**
 * How old the last trim must be before Android forces one at startup.
 *
 * Mirrors how the system reads `fstrim_mandatory_interval`: a missing or malformed value means
 * the built-in default, and anything that isn't positive turns the startup trim off.
 */
sealed interface TrimInterval {
    /** The text to store, or null to clear the setting. */
    val rawValue: String?

    enum class Preset(val millis: Long?) : TrimInterval {
        SystemDefault(null),
        Never(0),
        EveryBoot(1),
        OneDay(1 * DAY_MILLIS),
        TwoDays(2 * DAY_MILLIS),
        ThreeDays(3 * DAY_MILLIS),
        OneWeek(7 * DAY_MILLIS),
        ThirtyDays(30 * DAY_MILLIS);

        override val rawValue: String? get() = millis?.toString()
    }

    /** A valid value that was set by something other than this app. */
    data class Custom(val millis: Long) : TrimInterval {
        override val rawValue: String get() = millis.toString()
    }

    companion object {
        fun parse(raw: String?): TrimInterval {
            val millis = raw?.toLongOrNull() ?: return Preset.SystemDefault
            if (millis <= 0) return Preset.Never
            return Preset.entries.firstOrNull { it.millis == millis } ?: Custom(millis)
        }
    }
}

private const val DAY_MILLIS = 24L * 60 * 60 * 1000
