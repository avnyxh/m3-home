package com.fenyx.jtv

/** Stable contract between the Java launcher cards and the embedded navigation stack. */
enum class LiveDestination(val key: String) {
    CHANNELS("channels"), GUIDE("guide"), SEARCH("search"), FAVOURITES("favourites");

    val allowsAutoplay: Boolean get() = this == CHANNELS

    companion object {
        const val EXTRA = "m3_live_destination"

        fun from(key: String?): LiveDestination = entries.firstOrNull { it.key == key } ?: CHANNELS
    }
}
