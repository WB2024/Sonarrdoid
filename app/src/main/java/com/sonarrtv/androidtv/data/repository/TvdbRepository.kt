package com.sonarrtv.androidtv.data.repository

import com.sonarrtv.androidtv.data.api.TvdbApiClient
import com.sonarrtv.androidtv.data.api.TvdbApiService
import com.sonarrtv.androidtv.data.api.model.TvdbLoginRequest

class TvdbRepository(private val apiKey: String) {
    private var token: String? = null
    private var _api: TvdbApiService? = null

    private suspend fun api(): TvdbApiService {
        if (_api == null) {
            val loginApi = TvdbApiClient.createUnauthenticated()
            val resp = loginApi.login(TvdbLoginRequest(apikey = apiKey))
            token = resp.data?.token ?: error("TVDB login failed: ${resp.status}")
            _api = TvdbApiClient.create(token!!)
        }
        return _api!!
    }

    suspend fun search(query: String) = api().searchSeries(query = query).data

    suspend fun getGenres() = api().getGenres().data

    private val englishCountries = setOf("usa", "gbr", "aus", "can", "irl", "nzl")

    suspend fun getNetworks() = api().getNetworks().data
        .filter { it.country?.lowercase() in englishCountries }
        .sortedBy { it.name }

    suspend fun filterSeries(
        status: String? = null,
        genre: Int? = null,
        network: Int? = null,
        orderBy: String = "score",
        sort: String = "desc",
        page: Int = 0
    ) = api().filterSeries(
        status = status,
        genre = genre,
        network = network,
        orderBy = orderBy,
        sort = sort,
        page = page
    )
}
