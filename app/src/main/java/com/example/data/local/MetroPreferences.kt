package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.OfflineCustomListsCodec
import com.example.data.model.OfflineFollowUser
import com.example.data.model.SavedAccount
import com.example.data.model.StreamingService
import com.example.ui.theme.MetroAccent
import com.example.ui.theme.MetroTitleLanguage
import com.example.ui.theme.MetroWallpaper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.metroDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "anilist_metro_prefs",
)

enum class MediaViewMode(val label: String) {
  GRID("grid"),
  LIST("list"),
  CARDS("cards");

  companion object {
    fun fromName(value: String?, fallback: MediaViewMode): MediaViewMode =
      entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: fallback
  }
}

enum class HapticsMode(val label: String, val description: String) {
  OFF("off", "No vibration feedback"),
  NORMAL("normal", "Subtle taps, pivots, and saves"),
  FULL("full", "Stronger localized feedback and scroll ticks");

  companion object {
    fun fromName(value: String?, fallback: HapticsMode): HapticsMode =
      entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: fallback
  }
}

data class MetroUserPrefs(
  val darkTheme: Boolean = true,
  val useMonetTheme: Boolean = false,
  val monetAmoledBlack: Boolean = false,
  val accent: MetroAccent = MetroAccent.CYAN,
  val wallpaper: MetroWallpaper = MetroWallpaper.SOLID,
  val titleLanguage: MetroTitleLanguage = MetroTitleLanguage.ENGLISH,
  val soundEffectsEnabled: Boolean = true,
  val hapticsMode: HapticsMode = HapticsMode.NORMAL,
  val liveTileAnimations: Boolean = true,
  val compactTiles: Boolean = false,
  val onboardingCompleted: Boolean = false,
  val anilistClientId: String = "",
  val anilistUsername: String = "",
  val anilistAccessToken: String = "",
  val anilistAvatarUrl: String = "",
  val savedAccountsJson: String = "",
  val offlineFollowsJson: String = "",
  val offlineCustomListsJson: String = "",
  val startTilesLayout: String = "",
  val libraryViewMode: MediaViewMode = MediaViewMode.LIST,
  val searchViewMode: MediaViewMode = MediaViewMode.GRID,
  val scheduleViewMode: MediaViewMode = MediaViewMode.LIST,
  val streamingServicesCsv: String = StreamingService.serialize(StreamingService.defaultFreeServices),
) {
  val isSignedIn: Boolean
    get() = anilistAccessToken.isNotBlank()

  val hapticsEnabled: Boolean
    get() = hapticsMode != HapticsMode.OFF

  val streamingServices: Set<StreamingService>
    get() = StreamingService.deserialize(streamingServicesCsv)

  val savedAccounts: List<SavedAccount>
    get() = SavedAccount.deserialize(savedAccountsJson)

  val offlineFollows: List<OfflineFollowUser>
    get() = OfflineFollowUser.deserialize(offlineFollowsJson)

  val offlineCustomLists: List<String>
    get() = OfflineCustomListsCodec.deserialize(offlineCustomListsJson)
}

class MetroPreferences(private val context: Context) {
  private object Keys {
    val DARK_THEME = booleanPreferencesKey("dark_theme")
    val USE_MONET_THEME = booleanPreferencesKey("use_monet_theme")
    val MONET_AMOLED_BLACK = booleanPreferencesKey("monet_amoled_black")
    val ACCENT = stringPreferencesKey("accent")
    val WALLPAPER = stringPreferencesKey("wallpaper")
    val TITLE_LANGUAGE = stringPreferencesKey("title_language")
    val SOUND_EFFECTS = booleanPreferencesKey("sound_effects")
    val HAPTICS = booleanPreferencesKey("haptics")
    val HAPTICS_MODE = stringPreferencesKey("haptics_mode")
    val LIVE_TILES = booleanPreferencesKey("live_tiles")
    val COMPACT_TILES = booleanPreferencesKey("compact_tiles")
    val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    val CLIENT_ID = stringPreferencesKey("anilist_client_id")
    val USERNAME = stringPreferencesKey("anilist_username")
    val ACCESS_TOKEN = stringPreferencesKey("anilist_access_token")
    val AVATAR_URL = stringPreferencesKey("anilist_avatar_url")
    val SAVED_ACCOUNTS = stringPreferencesKey("saved_accounts_json")
    val OFFLINE_FOLLOWS = stringPreferencesKey("offline_follows_json")
    val OFFLINE_CUSTOM_LISTS = stringPreferencesKey("offline_custom_lists_json")
    val START_TILES_LAYOUT = stringPreferencesKey("start_tiles_layout_v3")
    val LIBRARY_VIEW_MODE = stringPreferencesKey("library_view_mode")
    val SEARCH_VIEW_MODE = stringPreferencesKey("search_view_mode")
    val SCHEDULE_VIEW_MODE = stringPreferencesKey("schedule_view_mode")
    val STREAMING_SERVICES = stringPreferencesKey("streaming_services")
  }

  val prefsFlow: Flow<MetroUserPrefs> = context.metroDataStore.data.map { prefs ->
    val legacyHaptics = prefs[Keys.HAPTICS] ?: true
    val resolvedHapticsMode = prefs[Keys.HAPTICS_MODE]?.let {
      HapticsMode.fromName(it, HapticsMode.NORMAL)
    } ?: if (legacyHaptics) HapticsMode.NORMAL else HapticsMode.OFF

    MetroUserPrefs(
      darkTheme = prefs[Keys.DARK_THEME] ?: true,
      useMonetTheme = prefs[Keys.USE_MONET_THEME] ?: false,
      monetAmoledBlack = prefs[Keys.MONET_AMOLED_BLACK] ?: false,
      accent = MetroAccent.fromName(prefs[Keys.ACCENT]),
      wallpaper = prefs[Keys.WALLPAPER]?.let { MetroWallpaper.fromName(it) } ?: MetroWallpaper.SOLID,
      titleLanguage = MetroTitleLanguage.fromName(prefs[Keys.TITLE_LANGUAGE]),
      soundEffectsEnabled = prefs[Keys.SOUND_EFFECTS] ?: true,
      hapticsMode = resolvedHapticsMode,
      liveTileAnimations = prefs[Keys.LIVE_TILES] ?: true,
      compactTiles = prefs[Keys.COMPACT_TILES] ?: false,
      onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
      anilistClientId = prefs[Keys.CLIENT_ID] ?: "",
      anilistUsername = prefs[Keys.USERNAME] ?: "",
      anilistAccessToken = prefs[Keys.ACCESS_TOKEN] ?: "",
      anilistAvatarUrl = prefs[Keys.AVATAR_URL] ?: "",
      savedAccountsJson = prefs[Keys.SAVED_ACCOUNTS] ?: "",
      offlineFollowsJson = prefs[Keys.OFFLINE_FOLLOWS] ?: "",
      offlineCustomListsJson = prefs[Keys.OFFLINE_CUSTOM_LISTS] ?: "",
      startTilesLayout = prefs[Keys.START_TILES_LAYOUT] ?: "",
      libraryViewMode = MediaViewMode.fromName(prefs[Keys.LIBRARY_VIEW_MODE], MediaViewMode.LIST),
      searchViewMode = MediaViewMode.fromName(prefs[Keys.SEARCH_VIEW_MODE], MediaViewMode.GRID),
      scheduleViewMode = MediaViewMode.fromName(prefs[Keys.SCHEDULE_VIEW_MODE], MediaViewMode.LIST),
      streamingServicesCsv = prefs[Keys.STREAMING_SERVICES]
        ?: StreamingService.serialize(StreamingService.defaultFreeServices),
    )
  }

  suspend fun setDarkTheme(enabled: Boolean) {
    context.metroDataStore.edit { it[Keys.DARK_THEME] = enabled }
  }

  suspend fun setUseMonetTheme(enabled: Boolean) {
    context.metroDataStore.edit { it[Keys.USE_MONET_THEME] = enabled }
  }

  suspend fun setMonetAmoledBlack(enabled: Boolean) {
    context.metroDataStore.edit { it[Keys.MONET_AMOLED_BLACK] = enabled }
  }

  suspend fun setAccent(accent: MetroAccent) {
    context.metroDataStore.edit { it[Keys.ACCENT] = accent.name }
  }

  suspend fun setWallpaper(wallpaper: MetroWallpaper) {
    context.metroDataStore.edit { it[Keys.WALLPAPER] = wallpaper.name }
  }

  suspend fun setTitleLanguage(language: MetroTitleLanguage) {
    context.metroDataStore.edit { it[Keys.TITLE_LANGUAGE] = language.name }
  }

  suspend fun setSoundEffects(enabled: Boolean) {
    context.metroDataStore.edit { it[Keys.SOUND_EFFECTS] = enabled }
  }

  suspend fun setHapticsMode(mode: HapticsMode) {
    context.metroDataStore.edit {
      it[Keys.HAPTICS_MODE] = mode.name
      it[Keys.HAPTICS] = mode != HapticsMode.OFF
    }
  }

  suspend fun setLiveTileAnimations(enabled: Boolean) {
    context.metroDataStore.edit { it[Keys.LIVE_TILES] = enabled }
  }

  suspend fun setCompactTiles(enabled: Boolean) {
    context.metroDataStore.edit { it[Keys.COMPACT_TILES] = enabled }
  }

  suspend fun setOnboardingCompleted(completed: Boolean) {
    context.metroDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
  }

  suspend fun setAnilistClientId(clientId: String) {
    context.metroDataStore.edit { it[Keys.CLIENT_ID] = clientId.trim() }
  }

  suspend fun setAnilistUsername(username: String) {
    context.metroDataStore.edit { it[Keys.USERNAME] = username.trim() }
  }

  suspend fun setAnilistAccessToken(token: String) {
    context.metroDataStore.edit { it[Keys.ACCESS_TOKEN] = token.trim() }
  }

  suspend fun setAnilistAvatarUrl(url: String?) {
    context.metroDataStore.edit { it[Keys.AVATAR_URL] = url?.trim().orEmpty() }
  }

  suspend fun setSavedAccounts(accounts: List<SavedAccount>) {
    context.metroDataStore.edit { it[Keys.SAVED_ACCOUNTS] = SavedAccount.serialize(accounts) }
  }

  suspend fun setOfflineFollows(follows: List<OfflineFollowUser>) {
    context.metroDataStore.edit { it[Keys.OFFLINE_FOLLOWS] = OfflineFollowUser.serialize(follows) }
  }

  suspend fun setOfflineCustomLists(names: List<String>) {
    context.metroDataStore.edit { it[Keys.OFFLINE_CUSTOM_LISTS] = OfflineCustomListsCodec.serialize(names) }
  }

  suspend fun setStartTilesLayout(layout: String) {
    context.metroDataStore.edit { it[Keys.START_TILES_LAYOUT] = layout }
  }

  suspend fun setLibraryViewMode(mode: MediaViewMode) {
    context.metroDataStore.edit { it[Keys.LIBRARY_VIEW_MODE] = mode.name }
  }

  suspend fun setSearchViewMode(mode: MediaViewMode) {
    context.metroDataStore.edit { it[Keys.SEARCH_VIEW_MODE] = mode.name }
  }

  suspend fun setScheduleViewMode(mode: MediaViewMode) {
    context.metroDataStore.edit { it[Keys.SCHEDULE_VIEW_MODE] = mode.name }
  }

  suspend fun setStreamingServices(services: Set<StreamingService>) {
    context.metroDataStore.edit { it[Keys.STREAMING_SERVICES] = StreamingService.serialize(services) }
  }

  suspend fun signOutAccount() {
    context.metroDataStore.edit {
      it[Keys.USERNAME] = ""
      it[Keys.ACCESS_TOKEN] = ""
      it[Keys.AVATAR_URL] = ""
    }
  }
}
