package com.nuvio.app.standalone

import com.nuvio.app.core.auth.AuthStorage
import com.nuvio.app.core.network.ServerConfigurationStorage
import com.nuvio.app.core.poster.CustomPosterUrlStorage
import com.nuvio.app.core.storage.PlatformLocalAccountDataCleaner
import com.nuvio.app.core.sync.SyncClientIdentityStorage
import com.nuvio.app.core.ui.CardDepthStyleStorage
import com.nuvio.app.core.ui.PosterCardStyleStorage
import com.nuvio.app.features.addons.AddonHttpClientProvider
import com.nuvio.app.features.addons.AddonStorage
import com.nuvio.app.features.collection.CollectionMobileSettingsStorage
import com.nuvio.app.features.collection.CollectionStorage
import com.nuvio.app.features.debrid.DebridSettingsStorage
import com.nuvio.app.features.discord.DiscordRpcStorage
import com.nuvio.app.features.library.LibraryDisplaySettingsStorage
import com.nuvio.app.features.library.LibraryReleaseScheduleStorage
import com.nuvio.app.features.membership.MemberAssetStorage
import com.nuvio.app.features.library.LibraryStorage
import com.nuvio.app.core.storage.AppFileCache
import com.nuvio.app.features.livetv.LiveTvStorage
import com.nuvio.app.features.details.MetaScreenSettingsStorage
import com.nuvio.app.features.details.OmdbEpisodeRatingsStorage
import com.nuvio.app.features.details.OmdbSettingsStorage
import com.nuvio.app.features.details.SeasonViewModeStorage
import com.nuvio.app.features.ratings.UserRatingsStorage
import com.nuvio.app.features.home.HomeCatalogSettingsStorage
import com.nuvio.app.features.mdblist.MdbListSettingsStorage
import com.nuvio.app.features.notifications.EpisodeReleaseNotificationsStorage
import com.nuvio.app.features.player.PlayerSettingsStorage
import com.nuvio.app.features.player.PlayerTrackPreferenceStorage
import com.nuvio.app.features.player.ExternalPlayerPlatform
import com.nuvio.app.features.player.SubtitleFileCache
import com.nuvio.app.features.p2p.P2pSettingsStorage
import com.nuvio.app.features.p2p.P2pStreamingEngine
import com.nuvio.app.features.plugins.PluginStorage
import com.nuvio.app.features.profiles.AvatarStorage
import com.nuvio.app.features.profiles.ProfilePinCacheStorage
import com.nuvio.app.features.profiles.ProfileStorage
import com.nuvio.app.features.search.DiscoverSelectionStorage
import com.nuvio.app.features.search.SearchHistoryStorage
import com.nuvio.app.features.servers.ServerStorage
import com.nuvio.app.features.settings.ProfileTitleFactsStorage
import com.nuvio.app.features.settings.ThemeSettingsStorage
import com.nuvio.app.features.trakt.TraktAuthStorage
import com.nuvio.app.features.trakt.TraktCommentsStorage
import com.nuvio.app.features.trakt.TraktLibraryStorage
import com.nuvio.app.features.trakt.TraktSettingsStorage
import com.nuvio.app.features.mdblist.PlatformMdbListAuthPersistence
import com.nuvio.app.features.mdblist.PlatformMdbListSyncStorage
import com.nuvio.app.features.anilist.PlatformAniListAuthPersistence
import com.nuvio.app.features.anilist.PlatformAniListSyncStorage
import com.nuvio.app.features.wetrakr.PlatformWeTrakrAuthPersistence
import com.nuvio.app.features.wetrakr.PlatformWeTrakrSyncStorage
import com.nuvio.app.features.simkl.SimklAuthStorage
import com.nuvio.app.features.simkl.SimklSyncStorage
import com.nuvio.app.features.tmdb.TmdbSettingsStorage
import com.nuvio.app.features.watched.WatchedStorage
import com.nuvio.app.features.streams.StreamLinkCacheStorage
import com.nuvio.app.features.streams.StreamBadgeSettingsStorage
import com.nuvio.app.features.streams.BingeGroupCacheStorage
import com.nuvio.app.features.watchprogress.ContinueWatchingEnrichmentStorage
import com.nuvio.app.features.watchprogress.ContinueWatchingPreferencesStorage
import com.nuvio.app.features.watchprogress.ResumePromptStorage
import com.nuvio.app.features.watchprogress.WatchProgressStorage

internal fun initializeStandalonePlayerStorage(context: android.content.Context) {
    ThemeSettingsStorage.initialize(context)
    com.nuvio.app.features.luxo.LuxoPrefsStorage.initialize(context)
    SyncClientIdentityStorage.initialize(context)
    AddonHttpClientProvider.initialize(context)
    AddonStorage.initialize(context)
    AuthStorage.initialize(context)
    ServerConfigurationStorage.initialize(context)
    LibraryStorage.initialize(context)
    LiveTvStorage.initialize(context)
    AppFileCache.initialize(context)
    WatchedStorage.initialize(context)
    MetaScreenSettingsStorage.initialize(context)
    com.nuvio.app.features.shuffle.EpisodeShuffleStorage.initialize(context)
    HomeCatalogSettingsStorage.initialize(context)
    com.nuvio.app.features.autosync.AutoSyncPreferencesAndroid.initialize(context)
    PlayerSettingsStorage.initialize(context)
    com.nuvio.app.features.player.SubtitleFontFiles.initialize(context)
    com.nuvio.app.features.player.seekpreview.SeekPreviewAndroid.initialize(context)
    PlayerTrackPreferenceStorage.initialize(context)
    P2pSettingsStorage.initialize(context)
    P2pStreamingEngine.initialize(context)
    ExternalPlayerPlatform.initialize(context)
    SubtitleFileCache.initialize(context)
    ProfileStorage.initialize(context)
    AvatarStorage.initialize(context)
    ProfilePinCacheStorage.initialize(context)
    MemberAssetStorage.initialize(context)
    DiscoverSelectionStorage.initialize(context)
    SearchHistoryStorage.initialize(context)
    SeasonViewModeStorage.initialize(context)
    PosterCardStyleStorage.initialize(context)
    CustomPosterUrlStorage.initialize(context)
    CardDepthStyleStorage.initialize(context)
    DebridSettingsStorage.initialize(context)
    TmdbSettingsStorage.initialize(context)
    OmdbEpisodeRatingsStorage.initialize(context)
    OmdbSettingsStorage.initialize(context)
    UserRatingsStorage.initialize(context)
    MdbListSettingsStorage.initialize(context)
    TraktAuthStorage.initialize(context)
    TraktCommentsStorage.initialize(context)
    TraktLibraryStorage.initialize(context)
    TraktSettingsStorage.initialize(context)
    PlatformMdbListAuthPersistence.initialize(context)
    ServerStorage.initialize(context)
    PlatformMdbListSyncStorage.initialize(context)
    PlatformAniListAuthPersistence.initialize(context)
    PlatformAniListSyncStorage.initialize(context)
    PlatformWeTrakrAuthPersistence.initialize(context)
    PlatformWeTrakrSyncStorage.initialize(context)
    DiscordRpcStorage.initialize(context)
    SimklAuthStorage.initialize(context)
    SimklSyncStorage.initialize(context)
    LibraryDisplaySettingsStorage.initialize(context)
    LibraryReleaseScheduleStorage.initialize(context)
    ContinueWatchingPreferencesStorage.initialize(context)
    ResumePromptStorage.initialize(context)
    ContinueWatchingEnrichmentStorage.initialize(context)
    EpisodeReleaseNotificationsStorage.initialize(context)
    WatchProgressStorage.initialize(context)
    StreamLinkCacheStorage.initialize(context)
    StreamBadgeSettingsStorage.initialize(context)
    BingeGroupCacheStorage.initialize(context)
    ProfileTitleFactsStorage.initialize(context)
    PluginStorage.initialize(context)
    CollectionMobileSettingsStorage.initialize(context)
    CollectionStorage.initialize(context)
    PlatformLocalAccountDataCleaner.initialize(context)
}
