package com.sonarrtv.androidtv.data.api

import com.sonarrtv.androidtv.data.api.model.*
import com.sonarrtv.androidtv.data.api.model.Tag
import retrofit2.http.*

interface SonarrApiService {

    // ── Series ───────────────────────────────────────────────────────────────
    @GET("series")
    suspend fun getSeries(): List<Series>

    @GET("series/{id}")
    suspend fun getSeries(@Path("id") id: Int): Series

    @POST("series")
    suspend fun addSeries(@Body request: AddSeriesRequest): Series

    @PUT("series/{id}")
    suspend fun editSeries(@Path("id") id: Int, @Body series: Series): Series

    @DELETE("series/{id}")
    suspend fun deleteSeries(
        @Path("id") id: Int,
        @Query("deleteFiles") deleteFiles: Boolean = false,
        @Query("addImportExclusion") addImportExclusion: Boolean = false
    )

    // ── Series Lookup ─────────────────────────────────────────────────────────
    @GET("series/lookup")
    suspend fun lookupSeries(@Query("term") term: String): List<Series>

    // ── Episodes ──────────────────────────────────────────────────────────────
    @GET("episode")
    suspend fun getEpisodes(
        @Query("seriesId") seriesId: Int,
        @Query("seasonNumber") seasonNumber: Int? = null
    ): List<Episode>

    @GET("episode/{id}")
    suspend fun getEpisode(@Path("id") id: Int): Episode

    @PUT("episode/{id}")
    suspend fun updateEpisode(@Path("id") id: Int, @Body episode: Episode): Episode

    @PUT("episode/monitor")
    suspend fun updateEpisodeMonitor(@Body body: Map<String, Any>)

    // ── Episode Files ─────────────────────────────────────────────────────────
    @GET("episodefile")
    suspend fun getEpisodeFiles(@Query("seriesId") seriesId: Int): List<EpisodeFile>

    @DELETE("episodefile/{id}")
    suspend fun deleteEpisodeFile(@Path("id") id: Int)

    // ── Season Pass ───────────────────────────────────────────────────────────
    @POST("seasonpass")
    suspend fun updateSeasonMonitoring(@Body body: Map<String, Any>)

    // ── Queue ────────────────────────────────────────────────────────────────
    @GET("queue")
    suspend fun getQueue(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 100,
        @Query("includeSeries") includeSeries: Boolean = true,
        @Query("includeEpisode") includeEpisode: Boolean = true
    ): QueueResponse

    @DELETE("queue/{id}")
    suspend fun removeFromQueue(
        @Path("id") id: Int,
        @Query("removeFromClient") removeFromClient: Boolean = false,
        @Query("blocklist") blocklist: Boolean = false
    )

    // ── History ──────────────────────────────────────────────────────────────
    @GET("history")
    suspend fun getHistory(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 50,
        @Query("sortKey") sortKey: String = "date",
        @Query("sortDirection") sortDirection: String = "descending",
        @Query("includeSeries") includeSeries: Boolean = true,
        @Query("includeEpisode") includeEpisode: Boolean = true
    ): HistoryResponse

    @GET("history/series")
    suspend fun getSeriesHistory(
        @Query("seriesId") seriesId: Int,
        @Query("includeSeries") includeSeries: Boolean = true,
        @Query("includeEpisode") includeEpisode: Boolean = true
    ): List<HistoryItem>

    // ── Releases ─────────────────────────────────────────────────────────────
    @GET("release")
    suspend fun searchReleases(@Query("episodeId") episodeId: Int): List<Release>

    @POST("release")
    suspend fun grabRelease(@Body request: GrabReleaseRequest): Release

    // ── Calendar ─────────────────────────────────────────────────────────────
    @GET("calendar")
    suspend fun getCalendar(
        @Query("start") start: String,
        @Query("end") end: String,
        @Query("unmonitored") unmonitored: Boolean = false,
        @Query("includeSeries") includeSeries: Boolean = true
    ): List<Episode>

    // ── Wanted ───────────────────────────────────────────────────────────────
    @GET("wanted/missing")
    suspend fun getWantedMissing(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 50,
        @Query("sortKey") sortKey: String = "airDateUtc",
        @Query("sortDirection") sortDirection: String = "descending",
        @Query("monitored") monitored: Boolean = true,
        @Query("includeSeries") includeSeries: Boolean = true
    ): WantedResponse

    @GET("wanted/cutoff")
    suspend fun getWantedCutoff(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 50,
        @Query("monitored") monitored: Boolean = true,
        @Query("includeSeries") includeSeries: Boolean = true
    ): WantedResponse

    // ── Blocklist ────────────────────────────────────────────────────────────
    @GET("blocklist")
    suspend fun getBlocklist(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 50
    ): BlocklistResponse

    @DELETE("blocklist/{id}")
    suspend fun deleteBlocklistItem(@Path("id") id: Int)

    // ── Quality Profiles ─────────────────────────────────────────────────────
    @GET("qualityprofile")
    suspend fun getQualityProfiles(): List<QualityProfile>

    @GET("qualityprofile/{id}")
    suspend fun getQualityProfile(@Path("id") id: Int): QualityProfile

    @POST("qualityprofile")
    suspend fun createQualityProfile(@Body profile: QualityProfile): QualityProfile

    @PUT("qualityprofile/{id}")
    suspend fun updateQualityProfile(@Path("id") id: Int, @Body profile: QualityProfile): QualityProfile

    @DELETE("qualityprofile/{id}")
    suspend fun deleteQualityProfile(@Path("id") id: Int)

    // ── Indexers ─────────────────────────────────────────────────────────────
    @GET("indexer")
    suspend fun getIndexers(): List<Indexer>

    @GET("indexer/schema")
    suspend fun getIndexerSchema(): List<Indexer>

    @GET("indexer/{id}")
    suspend fun getIndexer(@Path("id") id: Int): Indexer

    @POST("indexer")
    suspend fun createIndexer(@Body indexer: Indexer): Indexer

    @PUT("indexer/{id}")
    suspend fun updateIndexer(@Path("id") id: Int, @Body indexer: Indexer): Indexer

    @DELETE("indexer/{id}")
    suspend fun deleteIndexer(@Path("id") id: Int)

    @POST("indexer/testall")
    suspend fun testAllIndexers()

    // ── Download Clients ─────────────────────────────────────────────────────
    @GET("downloadclient")
    suspend fun getDownloadClients(): List<DownloadClient>

    @GET("downloadclient/schema")
    suspend fun getDownloadClientSchema(): List<DownloadClient>

    @GET("downloadclient/{id}")
    suspend fun getDownloadClient(@Path("id") id: Int): DownloadClient

    @POST("downloadclient")
    suspend fun createDownloadClient(@Body client: DownloadClient): DownloadClient

    @PUT("downloadclient/{id}")
    suspend fun updateDownloadClient(@Path("id") id: Int, @Body client: DownloadClient): DownloadClient

    @DELETE("downloadclient/{id}")
    suspend fun deleteDownloadClient(@Path("id") id: Int)

    // ── Notifications ─────────────────────────────────────────────────────────
    @GET("notification")
    suspend fun getNotifications(): List<Notification>

    @GET("notification/schema")
    suspend fun getNotificationSchema(): List<Notification>

    @POST("notification")
    suspend fun createNotification(@Body notification: Notification): Notification

    @PUT("notification/{id}")
    suspend fun updateNotification(@Path("id") id: Int, @Body notification: Notification): Notification

    @DELETE("notification/{id}")
    suspend fun deleteNotification(@Path("id") id: Int)

    // ── Custom Formats ────────────────────────────────────────────────────────
    @GET("customformat")
    suspend fun getCustomFormats(): List<CustomFormat>

    @POST("customformat")
    suspend fun createCustomFormat(@Body format: CustomFormat): CustomFormat

    @PUT("customformat/{id}")
    suspend fun updateCustomFormat(@Path("id") id: Int, @Body format: CustomFormat): CustomFormat

    @DELETE("customformat/{id}")
    suspend fun deleteCustomFormat(@Path("id") id: Int)

    // ── Tags ──────────────────────────────────────────────────────────────────
    @GET("tag")
    suspend fun getTags(): List<Tag>

    @POST("tag")
    suspend fun createTag(@Body tag: Tag): Tag

    @PUT("tag/{id}")
    suspend fun updateTag(@Path("id") id: Int, @Body tag: Tag): Tag

    @DELETE("tag/{id}")
    suspend fun deleteTag(@Path("id") id: Int)

    // ── Root Folders ─────────────────────────────────────────────────────────
    @GET("rootfolder")
    suspend fun getRootFolders(): List<RootFolder>

    @POST("rootfolder")
    suspend fun addRootFolder(@Body body: Map<String, String>): RootFolder

    @DELETE("rootfolder/{id}")
    suspend fun deleteRootFolder(@Path("id") id: Int)

    // ── Config ────────────────────────────────────────────────────────────────
    @GET("config/host")
    suspend fun getHostConfig(): HostConfig

    @PUT("config/host/{id}")
    suspend fun updateHostConfig(@Path("id") id: Int, @Body config: HostConfig): HostConfig

    @GET("config/naming")
    suspend fun getNamingConfig(): NamingConfig

    @PUT("config/naming/{id}")
    suspend fun updateNamingConfig(@Path("id") id: Int, @Body config: NamingConfig): NamingConfig

    @GET("config/mediamanagement")
    suspend fun getMediaManagement(): MediaManagementConfig

    @PUT("config/mediamanagement/{id}")
    suspend fun updateMediaManagement(
        @Path("id") id: Int,
        @Body config: MediaManagementConfig
    ): MediaManagementConfig

    // ── System ────────────────────────────────────────────────────────────────
    @GET("system/status")
    suspend fun getSystemStatus(): SystemStatus

    @POST("system/restart")
    suspend fun restartSystem()

    @GET("health")
    suspend fun getHealthChecks(): List<HealthCheck>

    @GET("diskspace")
    suspend fun getDiskSpace(): List<DiskSpace>

    @GET("system/task")
    suspend fun getScheduledTasks(): List<ScheduledTask>

    @GET("log")
    suspend fun getLogs(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 50,
        @Query("level") level: String? = null
    ): LogResponse

    // ── Commands ──────────────────────────────────────────────────────────────
    @GET("command")
    suspend fun getCommands(): List<Command>

    @POST("command")
    suspend fun postCommand(@Body request: CommandRequest): Command
}
