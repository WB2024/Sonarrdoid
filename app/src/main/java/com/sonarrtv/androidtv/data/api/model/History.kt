package com.sonarrtv.androidtv.data.api.model

data class HistoryResponse(
    val page: Int = 1,
    val pageSize: Int = 20,
    val sortKey: String? = null,
    val sortDirection: String? = null,
    val totalRecords: Int = 0,
    val records: List<HistoryItem> = emptyList()
)

data class HistoryItem(
    val id: Int = 0,
    val episodeId: Int = 0,
    val seriesId: Int = 0,
    val series: Series? = null,
    val episode: Episode? = null,
    val sourceTitle: String = "",
    val quality: QualityModel? = null,
    val qualityCutoffNotMet: Boolean = false,
    val date: String = "",
    val downloadId: String? = null,
    val eventType: String = "",
    val data: Map<String, String?> = emptyMap(),
    val languages: List<Language> = emptyList(),
    val customFormats: List<CustomFormatRef> = emptyList(),
    val customFormatScore: Int = 0
) {
    val eventTypeDisplay: String
        get() = when (eventType) {
            "grabbed" -> "Grabbed"
            "seriesFolderImported" -> "Imported"
            "downloadFolderImported" -> "Imported"
            "downloadFailed" -> "Failed"
            "episodeFileDeleted" -> "Deleted"
            "episodeFileRenamed" -> "Renamed"
            "ignored" -> "Ignored"
            else -> eventType.replaceFirstChar { it.uppercase() }
        }
}

data class BlocklistResponse(
    val page: Int = 1,
    val pageSize: Int = 20,
    val sortKey: String? = null,
    val sortDirection: String? = null,
    val totalRecords: Int = 0,
    val records: List<BlocklistItem> = emptyList()
)

data class BlocklistItem(
    val id: Int = 0,
    val seriesId: Int = 0,
    val episodeIds: List<Int> = emptyList(),
    val series: Series? = null,
    val sourceTitle: String = "",
    val quality: QualityModel? = null,
    val languages: List<Language> = emptyList(),
    val date: String = "",
    val protocol: String = "",
    val indexer: String? = null,
    val message: String? = null
)
