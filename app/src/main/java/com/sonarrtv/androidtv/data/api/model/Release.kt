package com.sonarrtv.androidtv.data.api.model

data class Release(
    val guid: String = "",
    val quality: QualityModel? = null,
    val qualityWeight: Int = 0,
    val age: Int = 0,
    val ageHours: Double = 0.0,
    val ageMinutes: Double = 0.0,
    val size: Long = 0,
    val indexerId: Int = 0,
    val indexer: String = "",
    val releaseGroup: String? = null,
    val subGroup: String? = null,
    val releaseHash: String? = null,
    val title: String = "",
    val fullSeason: Boolean = false,
    val sceneSource: Boolean = false,
    val seasonNumber: Int = 0,
    val languages: List<Language> = emptyList(),
    val languageWeight: Int = 0,
    val airDate: String? = null,
    val seriesTitle: String? = null,
    val episodeNumbers: List<Int>? = null,
    val absoluteEpisodeNumbers: List<Int>? = null,
    val mappedSeasonNumber: Int? = null,
    val mappedEpisodeNumbers: List<Int>? = null,
    val mappedSeriesId: Int? = null,
    val approved: Boolean = false,
    val temporarilyRejected: Boolean = false,
    val rejected: Boolean = false,
    val tvdbId: Int = 0,
    val tvRageId: Int = 0,
    val imdbId: String? = null,
    val rejections: List<String> = emptyList(),
    val publishDate: String = "",
    val commentUrl: String? = null,
    val downloadUrl: String? = null,
    val infoUrl: String? = null,
    val episodeRequested: Boolean = false,
    val downloadAllowed: Boolean = true,
    val releaseWeight: Int = 0,
    val customFormats: List<CustomFormatRef> = emptyList(),
    val customFormatScore: Int = 0,
    val magnetUrl: String? = null,
    val infoHash: String? = null,
    val seeders: Int? = null,
    val leechers: Int? = null,
    val protocol: String = "",
    val indexerFlags: Int = 0,
    val isDaily: Boolean = false,
    val isAbsoluteNumbering: Boolean = false,
    val isPossibleSpecialEpisode: Boolean = false,
    val special: Boolean = false,
    val seriesId: Int? = null,
    val episodeId: Int? = null,
    val episodeIds: List<Int>? = null
) {
    val qualityName: String
        get() = quality?.quality?.name ?: "Unknown"

    val formattedAge: String
        get() {
            if (ageHours < 24) return "${ageHours.toInt()}h"
            val days = (ageHours / 24).toInt()
            if (days < 7) return "${days}d"
            return "${(days / 7)}w"
        }
}

data class GrabReleaseRequest(
    val guid: String,
    val indexerId: Int,
    val seriesId: Int? = null,
    val episodeId: Int? = null
)
