package com.sonarrtv.androidtv.data.api.model

data class Episode(
    val id: Int = 0,
    val seriesId: Int = 0,
    val tvdbId: Int = 0,
    val episodeFileId: Int = 0,
    val seasonNumber: Int = 0,
    val episodeNumber: Int = 0,
    val title: String? = null,
    val airDate: String? = null,
    val airDateUtc: String? = null,
    val runtime: Int = 0,
    val finaleType: String? = null,
    val overview: String? = null,
    val episodeFile: EpisodeFile? = null,
    val hasFile: Boolean = false,
    val monitored: Boolean = false,
    val absoluteEpisodeNumber: Int? = null,
    val sceneAbsoluteEpisodeNumber: Int? = null,
    val sceneEpisodeNumber: Int? = null,
    val sceneSeasonNumber: Int? = null,
    val unverifiedSceneNumbering: Boolean = false,
    val lastSearchTime: String? = null,
    val series: Series? = null
)

data class EpisodeFile(
    val id: Int = 0,
    val seriesId: Int = 0,
    val seasonNumber: Int = 0,
    val relativePath: String = "",
    val path: String = "",
    val size: Long = 0,
    val dateAdded: String = "",
    val sceneName: String? = null,
    val releaseGroup: String? = null,
    val languages: List<Language> = emptyList(),
    val quality: QualityModel? = null,
    val customFormats: List<CustomFormatRef> = emptyList(),
    val customFormatScore: Int = 0,
    val indexerFlags: Int? = null,
    val mediaInfo: MediaInfo? = null,
    val qualityCutoffNotMet: Boolean = false
)

data class QualityModel(
    val quality: Quality? = null,
    val revision: Revision? = null
)

data class Quality(
    val id: Int = 0,
    val name: String = "",
    val source: String = "",
    val resolution: Int = 0,
    val modifier: String = ""
)

data class Revision(
    val version: Int = 1,
    val real: Int = 0,
    val isRepack: Boolean = false
)

data class Language(
    val id: Int = 0,
    val name: String = ""
)

data class MediaInfo(
    val audioBitrate: Long? = null,
    val audioChannels: Double? = null,
    val audioCodec: String? = null,
    val audioLanguages: String? = null,
    val audioStreamCount: Int? = null,
    val videoBitDepth: Int? = null,
    val videoBitrate: Long? = null,
    val videoCodec: String? = null,
    val videoFps: Double? = null,
    val videoDynamicRange: String? = null,
    val videoDynamicRangeType: String? = null,
    val resolution: String? = null,
    val runTime: String? = null,
    val scanType: String? = null,
    val subtitles: String? = null
)

data class CustomFormatRef(
    val id: Int = 0,
    val name: String = ""
)
