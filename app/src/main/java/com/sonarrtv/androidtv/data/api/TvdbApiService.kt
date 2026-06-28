package com.sonarrtv.androidtv.data.api

import com.sonarrtv.androidtv.data.api.model.TvdbGenresResponse
import com.sonarrtv.androidtv.data.api.model.TvdbLoginRequest
import com.sonarrtv.androidtv.data.api.model.TvdbLoginResponse
import com.sonarrtv.androidtv.data.api.model.TvdbNetworkListResponse
import com.sonarrtv.androidtv.data.api.model.TvdbSearchResponse
import com.sonarrtv.androidtv.data.api.model.TvdbSeriesListResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface TvdbApiService {
    @POST("login")
    suspend fun login(@Body req: TvdbLoginRequest): TvdbLoginResponse

    @GET("search")
    suspend fun searchSeries(
        @Query("query") query: String,
        @Query("type") type: String = "series",
        @Query("limit") limit: Int = 20
    ): TvdbSearchResponse

    @GET("series/filter")
    suspend fun filterSeries(
        @Query("status") status: String? = null,
        @Query("lang") lang: String = "eng",
        @Query("country") country: String? = null,
        @Query("genre") genre: Int? = null,
        @Query("network") network: Int? = null,
        @Query("orderBy") orderBy: String = "score",
        @Query("sort") sort: String = "desc",
        @Query("page") page: Int = 0
    ): TvdbSeriesListResponse

    @GET("genres")
    suspend fun getGenres(): TvdbGenresResponse

    @GET("companies?companyType=network")
    suspend fun getNetworks(): TvdbNetworkListResponse
}
