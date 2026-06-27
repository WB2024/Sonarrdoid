package com.sonarrtv.androidtv.data.repository

import com.sonarrtv.androidtv.data.api.ApiClient
import com.sonarrtv.androidtv.data.api.SonarrApiService
import com.sonarrtv.androidtv.data.api.model.*
import com.sonarrtv.androidtv.data.preferences.UserPreferences

class SonarrRepository(prefs: UserPreferences) {
    private val api: SonarrApiService = ApiClient.create(prefs.serverUrl, prefs.apiKey)
    val serverUrl: String = prefs.serverUrl
    val apiKey: String = prefs.apiKey

    fun posterUrl(seriesId: Int) =
        "${serverUrl.trimEnd('/')}/api/v3/mediacover/$seriesId/poster.jpg?apikey=$apiKey"

    fun bannerUrl(seriesId: Int) =
        "${serverUrl.trimEnd('/')}/api/v3/mediacover/$seriesId/banner.jpg?apikey=$apiKey"

    // Series
    suspend fun getAllSeries() = api.getSeries()
    suspend fun getSeries(id: Int) = api.getSeries(id)
    suspend fun addSeries(req: AddSeriesRequest) = api.addSeries(req)
    suspend fun editSeries(series: Series) = api.editSeries(series.id, series)
    suspend fun deleteSeries(id: Int, deleteFiles: Boolean = false) =
        api.deleteSeries(id, deleteFiles)

    // Lookup
    suspend fun lookupSeries(term: String) = api.lookupSeries(term)

    // Episodes
    suspend fun getEpisodes(seriesId: Int, seasonNumber: Int? = null) =
        api.getEpisodes(seriesId, seasonNumber)
    suspend fun getEpisode(id: Int) = api.getEpisode(id)
    suspend fun updateEpisode(episode: Episode) = api.updateEpisode(episode.id, episode)

    // Episode Files
    suspend fun getEpisodeFiles(seriesId: Int) = api.getEpisodeFiles(seriesId)
    suspend fun deleteEpisodeFile(fileId: Int) = api.deleteEpisodeFile(fileId)

    // Queue
    suspend fun getQueue() = api.getQueue()
    suspend fun removeFromQueue(id: Int, removeFromClient: Boolean = false, blocklist: Boolean = false) =
        api.removeFromQueue(id, removeFromClient, blocklist)

    // History
    suspend fun getHistory(page: Int = 1, pageSize: Int = 50) = api.getHistory(page, pageSize)
    suspend fun getSeriesHistory(seriesId: Int) = api.getSeriesHistory(seriesId)

    // Releases
    suspend fun searchReleases(episodeId: Int) = api.searchReleases(episodeId)
    suspend fun grabRelease(req: GrabReleaseRequest) = api.grabRelease(req)

    // Calendar
    suspend fun getCalendar(start: String, end: String) = api.getCalendar(start, end)

    // Wanted
    suspend fun getWantedMissing(page: Int = 1, pageSize: Int = 50) =
        api.getWantedMissing(page, pageSize)
    suspend fun getWantedCutoff(page: Int = 1, pageSize: Int = 50) =
        api.getWantedCutoff(page, pageSize)

    // Blocklist
    suspend fun getBlocklist(page: Int = 1) = api.getBlocklist(page)
    suspend fun deleteBlocklistItem(id: Int) = api.deleteBlocklistItem(id)

    // Quality Profiles
    suspend fun getQualityProfiles() = api.getQualityProfiles()
    suspend fun getQualityProfile(id: Int) = api.getQualityProfile(id)
    suspend fun createQualityProfile(profile: QualityProfile) = api.createQualityProfile(profile)
    suspend fun updateQualityProfile(profile: QualityProfile) =
        api.updateQualityProfile(profile.id, profile)
    suspend fun deleteQualityProfile(id: Int) = api.deleteQualityProfile(id)

    // Indexers
    suspend fun getIndexers() = api.getIndexers()
    suspend fun getIndexerSchema() = api.getIndexerSchema()
    suspend fun createIndexer(indexer: Indexer) = api.createIndexer(indexer)
    suspend fun updateIndexer(indexer: Indexer) = api.updateIndexer(indexer.id, indexer)
    suspend fun deleteIndexer(id: Int) = api.deleteIndexer(id)
    suspend fun testAllIndexers() = api.testAllIndexers()

    // Download Clients
    suspend fun getDownloadClients() = api.getDownloadClients()
    suspend fun getDownloadClientSchema() = api.getDownloadClientSchema()
    suspend fun createDownloadClient(client: DownloadClient) = api.createDownloadClient(client)
    suspend fun updateDownloadClient(client: DownloadClient) =
        api.updateDownloadClient(client.id, client)
    suspend fun deleteDownloadClient(id: Int) = api.deleteDownloadClient(id)

    // Notifications
    suspend fun getNotifications() = api.getNotifications()
    suspend fun getNotificationSchema() = api.getNotificationSchema()
    suspend fun createNotification(n: Notification) = api.createNotification(n)
    suspend fun updateNotification(n: Notification) = api.updateNotification(n.id, n)
    suspend fun deleteNotification(id: Int) = api.deleteNotification(id)

    // Custom Formats
    suspend fun getCustomFormats() = api.getCustomFormats()
    suspend fun createCustomFormat(fmt: CustomFormat) = api.createCustomFormat(fmt)
    suspend fun updateCustomFormat(fmt: CustomFormat) = api.updateCustomFormat(fmt.id, fmt)
    suspend fun deleteCustomFormat(id: Int) = api.deleteCustomFormat(id)

    // Tags
    suspend fun getTags() = api.getTags()
    suspend fun createTag(label: String) = api.createTag(Tag(label = label))
    suspend fun deleteTag(id: Int) = api.deleteTag(id)

    // Root Folders
    suspend fun getRootFolders() = api.getRootFolders()
    suspend fun addRootFolder(path: String) = api.addRootFolder(mapOf("path" to path))
    suspend fun deleteRootFolder(id: Int) = api.deleteRootFolder(id)

    // Config
    suspend fun getHostConfig() = api.getHostConfig()
    suspend fun updateHostConfig(config: HostConfig) = api.updateHostConfig(config.id, config)
    suspend fun getNamingConfig() = api.getNamingConfig()
    suspend fun updateNamingConfig(config: NamingConfig) = api.updateNamingConfig(config.id, config)
    suspend fun getMediaManagement() = api.getMediaManagement()
    suspend fun updateMediaManagement(config: MediaManagementConfig) =
        api.updateMediaManagement(config.id, config)

    // System
    suspend fun getSystemStatus() = api.getSystemStatus()
    suspend fun restartSystem() = api.restartSystem()
    suspend fun getHealthChecks() = api.getHealthChecks()
    suspend fun getHealth() = api.getHealthChecks()
    suspend fun getDiskSpace() = api.getDiskSpace()
    suspend fun getScheduledTasks() = api.getScheduledTasks()
    suspend fun getTasks() = api.getScheduledTasks()
    suspend fun getLogs(page: Int = 1, pageSize: Int = 50, level: String? = null) =
        api.getLogs(page, pageSize, level)
    suspend fun getCommands() = api.getCommands()
    suspend fun postCommand(req: CommandRequest) = api.postCommand(req)
    suspend fun sendCommand(name: String, seriesId: Int? = null) =
        api.postCommand(CommandRequest(name = name, seriesId = seriesId))
}
