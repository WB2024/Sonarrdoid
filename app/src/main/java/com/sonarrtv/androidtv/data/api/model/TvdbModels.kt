package com.sonarrtv.androidtv.data.api.model

import com.google.gson.annotations.SerializedName

data class TvdbLoginRequest(val apikey: String)
data class TvdbLoginData(val token: String = "")
data class TvdbLoginResponse(val data: TvdbLoginData? = null, val status: String = "")

data class TvdbLinks(
    val prev: String? = null,
    val self: String? = null,
    val next: String? = null,
    val totalItems: Int = 0,
    val pageSize: Int = 0
)

data class TvdbSearchResult(
    val objectID: String = "",
    val name: String = "",
    @SerializedName("tvdb_id") val tvdbId: String = "",
    val type: String = "",
    val year: String? = null,
    val network: String? = null,
    @SerializedName("image_url") val imageUrl: String? = null,
    val overview: String? = null,
    val status: String? = null,
    val country: String? = null,
    @SerializedName("primary_language") val primaryLanguage: String? = null,
    val genres: List<String>? = null
) {
    val tvdbIdInt: Int get() = tvdbId.toIntOrNull() ?: 0
}

data class TvdbSearchResponse(val data: List<TvdbSearchResult> = emptyList(), val status: String = "")

data class TvdbStatus(val id: Int = 0, val name: String = "", val recordType: String = "")

data class TvdbGenre(val id: Int = 0, val name: String = "", val slug: String = "")

data class TvdbNetwork(
    val id: Int = 0,
    val name: String = "",
    val slug: String = "",
    val abbreviation: String = "",
    val country: String? = null
)

data class TvdbSeriesSummary(
    val id: Int = 0,
    val name: String = "",
    val slug: String? = null,
    val image: String? = null,
    @SerializedName("firstAired") val firstAired: String? = null,
    @SerializedName("lastAired") val lastAired: String? = null,
    @SerializedName("nextAired") val nextAired: String? = null,
    val score: Int = 0,
    val status: TvdbStatus? = null,
    val overview: String? = null,
    val runtime: Int? = null,
    @SerializedName("originalCountry") val originalCountry: String? = null,
    @SerializedName("originalLanguage") val originalLanguage: String? = null
) {
    val year: String get() = firstAired?.take(4) ?: ""
}

data class TvdbSeriesListResponse(
    val data: List<TvdbSeriesSummary> = emptyList(),
    val status: String = "",
    val links: TvdbLinks? = null
)

data class TvdbGenresResponse(val data: List<TvdbGenre> = emptyList(), val status: String = "")
data class TvdbNetworkListResponse(val data: List<TvdbNetwork> = emptyList(), val status: String = "")
