package com.sonarrtv.androidtv.data.api.model

data class Series(
    val id: Int = 0,
    val title: String = "",
    val sortTitle: String = "",
    val status: String = "",
    val ended: Boolean = false,
    val overview: String? = null,
    val network: String? = null,
    val airTime: String? = null,
    val images: List<MediaCover> = emptyList(),
    val seasons: List<Season> = emptyList(),
    val year: Int = 0,
    val path: String = "",
    val qualityProfileId: Int = 1,
    val seasonFolder: Boolean = true,
    val monitored: Boolean = false,
    val monitorNewItems: String = "all",
    val useSceneNumbering: Boolean = false,
    val runtime: Int = 0,
    val tvdbId: Int = 0,
    val tvRageId: Int = 0,
    val tvMazeId: Int = 0,
    val tmdbId: Int = 0,
    val firstAired: String? = null,
    val lastAired: String? = null,
    val seriesType: String = "standard",
    val cleanTitle: String = "",
    val imdbId: String? = null,
    val titleSlug: String = "",
    val rootFolderPath: String? = null,
    val certification: String? = null,
    val genres: List<String> = emptyList(),
    val tags: List<Int> = emptyList(),
    val added: String = "",
    val ratings: Ratings? = null,
    val statistics: SeriesStatistics? = null,
    val nextAiring: String? = null,
    val previousAiring: String? = null,
    val remotePoster: String? = null
) {
    fun posterUrl(baseUrl: String, apiKey: String): String {
        val base = baseUrl.trimEnd('/')
        return "$base/api/v3/mediacover/$id/poster.jpg?apikey=$apiKey"
    }
}

data class Season(
    val seasonNumber: Int = 0,
    val monitored: Boolean = false,
    val statistics: SeasonStatistics? = null
)

data class SeasonStatistics(
    val nextAiring: String? = null,
    val previousAiring: String? = null,
    val episodeFileCount: Int = 0,
    val episodeCount: Int = 0,
    val totalEpisodeCount: Int = 0,
    val sizeOnDisk: Long = 0,
    val releaseGroups: List<String> = emptyList(),
    val percentOfEpisodes: Double = 0.0
)

data class SeriesStatistics(
    val seasonCount: Int = 0,
    val episodeFileCount: Int = 0,
    val episodeCount: Int = 0,
    val totalEpisodeCount: Int = 0,
    val sizeOnDisk: Long = 0,
    val releaseGroups: List<String> = emptyList(),
    val percentOfEpisodes: Double = 0.0
)

data class Ratings(
    val votes: Int = 0,
    val value: Double = 0.0
)

data class MediaCover(
    val coverType: String = "",
    val url: String = "",
    val remoteUrl: String? = null
)

data class AddSeriesRequest(
    val title: String,
    val tvdbId: Int,
    val qualityProfileId: Int,
    val rootFolderPath: String,
    val monitored: Boolean = true,
    val seasons: List<Season> = emptyList(),
    val addOptions: AddSeriesOptions = AddSeriesOptions(),
    val images: List<MediaCover> = emptyList()
)

data class AddSeriesOptions(
    val monitor: String = "all",
    val searchForMissingEpisodes: Boolean = true
)
