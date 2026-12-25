package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.AnilistRepository
import com.example.data.SeasonInfo
import com.example.data.local.HapticsMode
import com.example.data.local.LibraryDatabase
import com.example.data.local.MediaViewMode
import com.example.data.local.MetroPreferences
import com.example.data.local.MetroUserPrefs
import com.example.data.model.ActivityDto
import com.example.data.model.AiringScheduleDto
import com.example.data.model.AniListUserDto
import com.example.data.model.CharacterDetailDto
import com.example.data.model.FriendMediaEntryDto
import com.example.data.model.HomeDataResponse
import com.example.data.model.LibraryStatus
import com.example.data.model.LocalLibraryEntry
import com.example.data.model.MediaDto
import com.example.data.model.MediaListEntryDto
import com.example.data.model.OfflineFollowUser
import com.example.data.model.SavedAccount
import com.example.data.model.SocialUserDto
import com.example.data.model.StaffDetailDto
import com.example.data.model.StartTileConfig
import com.example.data.model.StartTileDefaults
import com.example.data.model.StartTileSize
import com.example.data.model.StartTileType
import com.example.data.model.StreamingService
import com.example.data.model.StudioDetailDto
import com.example.data.model.ThreadDto
import com.example.data.remote.AnilistApi
import com.example.ui.theme.MetroAccent
import com.example.ui.theme.MetroTitleLanguage
import com.example.ui.theme.MetroWallpaper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

data class SearchUiState(
  val query: String = "",
  val mediaType: String? = "ANIME", // null = All, "ANIME", "MANGA"
  val genre: String = "All",
  val tag: String? = null,
  val sort: String = "POPULARITY_DESC",
  val results: List<MediaDto> = emptyList(),
  val page: Int = 1,
  val hasNextPage: Boolean = false,
  val isLoading: Boolean = false,
  val isLoadingMore: Boolean = false,
  val error: String? = null,
)

data class AccountUiState(
  val isLoading: Boolean = false,
  val isSyncing: Boolean = false,
  val profile: AniListUserDto? = null,
  val error: String? = null,
  val lastSyncCount: Int? = null,
)

data class UserProfileUiState(
  val username: String = "",
  val profileState: UiState<AniListUserDto> = UiState.Loading,
  val activityState: UiState<List<ActivityDto>> = UiState.Loading,
  val animeListState: UiState<List<MediaListEntryDto>> = UiState.Loading,
  val mangaListState: UiState<List<MediaListEntryDto>> = UiState.Loading,
  val followingState: UiState<List<SocialUserDto>> = UiState.Loading,
  val followersState: UiState<List<SocialUserDto>> = UiState.Loading,
  val requestedTabs: Set<Int> = setOf(0),
  val isTogglingFollow: Boolean = false,
)

data class UserSearchUiState(
  val query: String = "",
  val isLoading: Boolean = false,
  val results: List<AniListUserDto> = emptyList(),
  val error: String? = null,
)

class MetroViewModel(application: Application) : AndroidViewModel(application) {
  private val repository: AnilistRepository

  init {
    val db = LibraryDatabase.getInstance(application)
    val prefs = MetroPreferences(application)
    val api = AnilistApi.create()
    repository = AnilistRepository(api, db.libraryDao(), prefs)
  }

  val prefsLoaded: StateFlow<MetroUserPrefs?> = repository.prefsFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = null,
  )

  val prefs: StateFlow<MetroUserPrefs> = repository.prefsFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = MetroUserPrefs(),
  )

  val library: StateFlow<List<LocalLibraryEntry>> = repository.libraryFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = emptyList(),
  )

  val currentSeason: SeasonInfo = repository.currentSeason()

  private val _homeState = MutableStateFlow<UiState<HomeDataResponse>>(UiState.Loading)
  val homeState: StateFlow<UiState<HomeDataResponse>> = _homeState.asStateFlow()

  private val _searchState = MutableStateFlow(SearchUiState())
  val searchState: StateFlow<SearchUiState> = _searchState.asStateFlow()

  private val _selectedDayOffset = MutableStateFlow(0)
  val selectedDayOffset: StateFlow<Int> = _selectedDayOffset.asStateFlow()

  private val _scheduleState = MutableStateFlow<UiState<List<AiringScheduleDto>>>(UiState.Loading)
  val scheduleState: StateFlow<UiState<List<AiringScheduleDto>>> = _scheduleState.asStateFlow()

  private val _nextListAiring = MutableStateFlow<AiringScheduleDto?>(null)
  val nextListAiring: StateFlow<AiringScheduleDto?> = _nextListAiring.asStateFlow()

  private val _activityState = MutableStateFlow<UiState<List<ActivityDto>>>(UiState.Loading)
  val activityState: StateFlow<UiState<List<ActivityDto>>> = _activityState.asStateFlow()

  private val _friendsActivityState = MutableStateFlow<UiState<List<ActivityDto>>>(UiState.Loading)
  val friendsActivityState: StateFlow<UiState<List<ActivityDto>>> = _friendsActivityState.asStateFlow()

  private val _threadsState = MutableStateFlow<UiState<List<ThreadDto>>>(UiState.Loading)
  val threadsState: StateFlow<UiState<List<ThreadDto>>> = _threadsState.asStateFlow()

  private val _pendingMediaRoute = MutableStateFlow<Int?>(null)
  val pendingMediaRoute: StateFlow<Int?> = _pendingMediaRoute.asStateFlow()

  private val _pendingCommunityTab = MutableStateFlow<Int?>(null)
  val pendingCommunityTab: StateFlow<Int?> = _pendingCommunityTab.asStateFlow()

  private val _pendingUserRoute = MutableStateFlow<String?>(null)
  val pendingUserRoute: StateFlow<String?> = _pendingUserRoute.asStateFlow()

  private val _myProfileState = MutableStateFlow(UserProfileUiState())
  val myProfileState: StateFlow<UserProfileUiState> = _myProfileState.asStateFlow()

  private val _viewedProfileState = MutableStateFlow(UserProfileUiState())
  val viewedProfileState: StateFlow<UserProfileUiState> = _viewedProfileState.asStateFlow()

  private val _userSearchState = MutableStateFlow(UserSearchUiState())
  val userSearchState: StateFlow<UserSearchUiState> = _userSearchState.asStateFlow()

  private val _detailState = MutableStateFlow<UiState<MediaDto>>(UiState.Loading)
  val detailState: StateFlow<UiState<MediaDto>> = _detailState.asStateFlow()

  private val _mediaFriendsState = MutableStateFlow<UiState<List<FriendMediaEntryDto>>>(UiState.Loading)
  val mediaFriendsState: StateFlow<UiState<List<FriendMediaEntryDto>>> = _mediaFriendsState.asStateFlow()

  private val _mediaThreadsState = MutableStateFlow<UiState<List<ThreadDto>>>(UiState.Loading)
  val mediaThreadsState: StateFlow<UiState<List<ThreadDto>>> = _mediaThreadsState.asStateFlow()

  private val _characterState = MutableStateFlow<UiState<CharacterDetailDto>?>(null)
  val characterState: StateFlow<UiState<CharacterDetailDto>?> = _characterState.asStateFlow()

  private val _staffState = MutableStateFlow<UiState<StaffDetailDto>?>(null)
  val staffState: StateFlow<UiState<StaffDetailDto>?> = _staffState.asStateFlow()

  private val _studioState = MutableStateFlow<UiState<StudioDetailDto>?>(null)
  val studioState: StateFlow<UiState<StudioDetailDto>?> = _studioState.asStateFlow()

  private val _accountState = MutableStateFlow(AccountUiState())
  val accountState: StateFlow<AccountUiState> = _accountState.asStateFlow()

  private val _toastMessage = MutableStateFlow<String?>(null)
  val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

  private var toastJob: Job? = null
  private var searchJob: Job? = null
  private var loadSearchJob: Job? = null
  private var userSearchJob: Job? = null
  private var nextAiringJob: Job? = null
  private var loadedDetailId: Int? = null
  private var loadedMediaFriendsId: Int? = null
  private var loadedMediaThreadsId: Int? = null
  private var hasAttemptedScheduleWarmup = false
  private var scheduleCache = mutableMapOf<Int, List<AiringScheduleDto>>()

  init {
    // Load only Start screen essentials immediately to avoid cold-start rate limits.
    // Search, Community Activity, Threads, and profile tabs load lazily on demand.
    loadHome()
    observeNextListAiring()
  }

  private fun observeNextListAiring() {
    viewModelScope.launch {
      library
        .map { entries ->
          val currentIds = entries
            .filter { it.mediaType.equals("ANIME", true) && it.status == LibraryStatus.CURRENT.apiValue }
            .map { it.mediaId }
            .distinct()
          val planningIds = entries
            .filter { it.mediaType.equals("ANIME", true) && it.status == LibraryStatus.PLANNING.apiValue }
            .map { it.mediaId }
            .distinct()
          (currentIds + planningIds).distinct().take(100)
        }
        .distinctUntilChanged()
        .collect { animeIds ->
          nextAiringJob?.cancel()
          if (animeIds.isEmpty()) {
            _nextListAiring.value = null
          } else {
            nextAiringJob = viewModelScope.launch {
              // Debounce rapid library changes (sync upserts, quick +1 taps) and avoid cold-start burst
              delay(1_200L)
              repository.fetchNextAiringForMediaIds(animeIds)
                .onSuccess { _nextListAiring.value = it }
            }
          }
        }
    }
  }

  fun ensureViewerProfileLoaded() {
    val token = prefs.value.anilistAccessToken
    if (token.isBlank()) return
    if (_accountState.value.profile?.options != null && prefs.value.anilistAvatarUrl.isNotBlank()) return
    viewModelScope.launch {
      repository.fetchViewerProfile(token)
        .onSuccess { user ->
          _accountState.update { it.copy(profile = user) }
          val avatar = user.avatar?.large ?: user.avatar?.medium
          if (!avatar.isNullOrBlank()) {
            repository.preferences.setAnilistAvatarUrl(avatar)
            upsertSavedAccount(username = user.name, accessToken = token, avatarUrl = avatar)
          }
        }
    }
  }

  fun showToast(message: String) {
    toastJob?.cancel()
    _toastMessage.value = message
    toastJob = viewModelScope.launch {
      delay(2800)
      _toastMessage.value = null
    }
  }

  fun dismissToast() {
    toastJob?.cancel()
    _toastMessage.value = null
  }

  fun loadHome(forceRefresh: Boolean = false) {
    if (!forceRefresh && _homeState.value is UiState.Success) return
    viewModelScope.launch {
      _homeState.value = UiState.Loading
      repository.fetchHomeDiscovery(forceRefresh = forceRefresh)
        .onSuccess {
          _homeState.value = UiState.Success(it)
          if (!hasAttemptedScheduleWarmup && _scheduleState.value is UiState.Loading) {
            hasAttemptedScheduleWarmup = true
            delay(600L)
            if (_scheduleState.value is UiState.Loading) {
              loadSchedule(0)
            }
          }
        }
        .onFailure { _homeState.value = UiState.Error(it.message ?: "Unable to connect to AniList.") }
    }
  }

  fun updateSearchQuery(query: String) {
    _searchState.update { it.copy(query = query) }
    searchJob?.cancel()
    searchJob = viewModelScope.launch {
      delay(500)
      loadSearch(reset = true)
    }
  }

  fun updateSearchType(type: String?) {
    _searchState.update { it.copy(mediaType = type) }
    loadSearch(reset = true)
  }

  fun updateSearchGenre(genre: String) {
    _searchState.update { it.copy(genre = genre) }
    loadSearch(reset = true)
  }

  fun updateSearchTag(tag: String?) {
    _searchState.update { it.copy(tag = tag?.takeIf { t -> t.isNotBlank() }) }
    loadSearch(reset = true)
  }

  fun updateSearchSort(sort: String) {
    _searchState.update { it.copy(sort = sort) }
    loadSearch(reset = true)
  }

  fun applyQuickSearch(
    type: String? = null,
    genre: String = "All",
    sort: String = "TRENDING_DESC",
    tag: String? = null,
  ) {
    searchJob?.cancel()
    _searchState.update {
      it.copy(
        query = "",
        mediaType = type,
        genre = genre,
        tag = tag?.takeIf { t -> t.isNotBlank() },
        sort = sort,
      )
    }
    loadSearch(reset = true)
  }

  fun ensureSearchLoaded() {
    val current = _searchState.value
    if (current.results.isEmpty() && !current.isLoading && !current.isLoadingMore && current.error == null) {
      loadSearch(reset = true)
    }
  }

  fun loadSearch(reset: Boolean, forceRefresh: Boolean = false) {
    val current = _searchState.value
    if (!reset && (current.isLoading || current.isLoadingMore || !current.hasNextPage)) return
    val nextPage = if (reset) 1 else current.page + 1

    if (reset) loadSearchJob?.cancel()
    loadSearchJob = viewModelScope.launch {
      _searchState.update {
        it.copy(
          isLoading = reset,
          isLoadingMore = !reset,
          error = null,
        )
      }
      repository.searchMedia(
        query = current.query,
        mediaType = current.mediaType,
        genre = current.genre,
        sort = current.sort,
        page = nextPage,
        tag = current.tag,
        forceRefresh = forceRefresh,
      )
        .onSuccess { (items, hasNext) ->
          _searchState.update {
            it.copy(
              results = if (reset) items else (it.results + items).distinctBy { m -> m.id },
              page = nextPage,
              hasNextPage = hasNext,
              isLoading = false,
              isLoadingMore = false,
              error = null,
            )
          }
        }
        .onFailure { err ->
          _searchState.update {
            it.copy(
              isLoading = false,
              isLoadingMore = false,
              error = err.message ?: "Search failed.",
            )
          }
        }
    }
  }

  fun loadSchedule(dayOffset: Int, forceRefresh: Boolean = false) {
    _selectedDayOffset.value = dayOffset
    if (!forceRefresh) {
      scheduleCache[dayOffset]?.let { cached ->
        _scheduleState.value = UiState.Success(cached)
        return
      }
    }
    viewModelScope.launch {
      _scheduleState.value = UiState.Loading
      repository.fetchAiringScheduleForDay(dayOffset, forceRefresh = forceRefresh)
        .onSuccess { list ->
          scheduleCache[dayOffset] = list
          if (_selectedDayOffset.value == dayOffset) {
            _scheduleState.value = UiState.Success(list)
          }
        }
        .onFailure {
          if (_selectedDayOffset.value == dayOffset) {
            _scheduleState.value = UiState.Error(it.message ?: "Could not load airing schedule.")
          }
        }
    }
  }

  fun loadActivity(forceRefresh: Boolean = false) {
    if (!forceRefresh && _activityState.value is UiState.Success) return
    viewModelScope.launch {
      _activityState.value = UiState.Loading
      repository.fetchCommunityActivity(forceRefresh = forceRefresh)
        .onSuccess { _activityState.value = UiState.Success(it) }
        .onFailure { _activityState.value = UiState.Error(it.message ?: "Could not load community activity.") }
    }
  }

  fun loadFriendsActivity(forceRefresh: Boolean = false) {
    val token = prefs.value.anilistAccessToken
    if (token.isBlank()) {
      val localFollows = prefs.value.offlineFollows
      if (localFollows.isEmpty()) {
        _friendsActivityState.value = UiState.Success(emptyList())
        return
      }
      if (!forceRefresh && _friendsActivityState.value is UiState.Success && (_friendsActivityState.value as UiState.Success).data.isNotEmpty()) return
      viewModelScope.launch {
        _friendsActivityState.value = UiState.Loading
        repository.fetchOfflineFollowsActivity(localFollows, forceRefresh = forceRefresh)
          .onSuccess { _friendsActivityState.value = UiState.Success(it) }
          .onFailure { _friendsActivityState.value = UiState.Error(it.message ?: "Could not load offline follow feed.") }
      }
      return
    }
    if (!forceRefresh && _friendsActivityState.value is UiState.Success) return
    viewModelScope.launch {
      _friendsActivityState.value = UiState.Loading
      repository.fetchFriendsActivity(token, forceRefresh = forceRefresh)
        .onSuccess { _friendsActivityState.value = UiState.Success(it) }
        .onFailure { _friendsActivityState.value = UiState.Error(it.message ?: "Could not load friends activity.") }
    }
  }

  fun loadThreads(forceRefresh: Boolean = false) {
    if (!forceRefresh && _threadsState.value is UiState.Success) return
    viewModelScope.launch {
      _threadsState.value = UiState.Loading
      repository.fetchForumThreads(forceRefresh = forceRefresh)
        .onSuccess { _threadsState.value = UiState.Success(it) }
        .onFailure { _threadsState.value = UiState.Error(it.message ?: "Could not load forum threads.") }
    }
  }

  fun consumePendingMediaRoute() {
    _pendingMediaRoute.value = null
  }

  fun consumePendingCommunityTab() {
    _pendingCommunityTab.value = null
  }

  fun consumePendingUserRoute() {
    _pendingUserRoute.value = null
  }

  fun handleIncomingUri(uri: Uri) {
    val scheme = uri.scheme?.lowercase().orEmpty()
    val host = uri.host?.lowercase().orEmpty()

    if (scheme == "anilistmetro") {
      if (host == "oauth") {
        handleOAuthRedirect(uri)
        return
      }
      if (host == "anime" || host == "manga") {
        val id = uri.pathSegments.firstOrNull()?.toIntOrNull()
        if (id != null && id > 0) {
          _pendingMediaRoute.value = id
        }
      } else if (host == "user") {
        val name = uri.pathSegments.firstOrNull()?.trim().orEmpty()
        if (name.isNotEmpty()) {
          _pendingUserRoute.value = name
        }
      }
      return
    }

    if ((scheme == "https" || scheme == "http") && (host == "anilist.co" || host == "www.anilist.co")) {
      val segments = uri.pathSegments
      val first = segments.getOrNull(0)?.lowercase().orEmpty()
      when (first) {
        "anime", "manga" -> {
          val id = segments.getOrNull(1)?.toIntOrNull()
          if (id != null && id > 0) {
            _pendingMediaRoute.value = id
            showToast("Opening AniList link...")
          }
        }
        "forum" -> {
          _pendingCommunityTab.value = 2
        }
        "user" -> {
          val name = segments.getOrNull(1)?.trim().orEmpty()
          if (name.isNotEmpty()) {
            _pendingUserRoute.value = name
            showToast("Opening $name's profile...")
          }
        }
      }
    }
  }

  fun loadMediaDetail(mediaId: Int, forceRefresh: Boolean = false) {
    if (!forceRefresh && loadedDetailId == mediaId && _detailState.value is UiState.Success) return
    loadedDetailId = mediaId
    // Reset secondary tabs so they load lazily only when selected by the user
    if (forceRefresh || loadedMediaFriendsId != mediaId) {
      loadedMediaFriendsId = null
      _mediaFriendsState.value = UiState.Loading
    }
    if (forceRefresh || loadedMediaThreadsId != mediaId) {
      loadedMediaThreadsId = null
      _mediaThreadsState.value = UiState.Loading
    }
    viewModelScope.launch {
      _detailState.value = UiState.Loading
      repository.fetchMediaDetail(mediaId, forceRefresh = forceRefresh)
        .onSuccess { _detailState.value = UiState.Success(it) }
        .onFailure { _detailState.value = UiState.Error(it.message ?: "Could not load title details.") }
    }
  }

  fun loadMediaFriends(mediaId: Int, forceRefresh: Boolean = false) {
    val token = prefs.value.anilistAccessToken
    if (token.isBlank()) {
      loadedMediaFriendsId = mediaId
      _mediaFriendsState.value = UiState.Success(emptyList())
      return
    }
    if (!forceRefresh && loadedMediaFriendsId == mediaId && _mediaFriendsState.value is UiState.Success) return
    loadedMediaFriendsId = mediaId
    viewModelScope.launch {
      _mediaFriendsState.value = UiState.Loading
      repository.fetchMediaFriends(mediaId, token, forceRefresh = forceRefresh)
        .onSuccess { _mediaFriendsState.value = UiState.Success(it) }
        .onFailure {
          if (loadedMediaFriendsId == mediaId) loadedMediaFriendsId = null
          _mediaFriendsState.value = UiState.Error(it.message ?: "Could not load friends.")
        }
    }
  }

  fun loadMediaThreads(mediaId: Int, forceRefresh: Boolean = false) {
    if (!forceRefresh && loadedMediaThreadsId == mediaId && _mediaThreadsState.value is UiState.Success) return
    loadedMediaThreadsId = mediaId
    viewModelScope.launch {
      _mediaThreadsState.value = UiState.Loading
      repository.fetchMediaThreads(mediaId, forceRefresh = forceRefresh)
        .onSuccess { _mediaThreadsState.value = UiState.Success(it) }
        .onFailure {
          if (loadedMediaThreadsId == mediaId) loadedMediaThreadsId = null
          _mediaThreadsState.value = UiState.Error(it.message ?: "Could not load threads.")
        }
    }
  }

  fun loadCharacter(characterId: Int) {
    _staffState.value = null
    _studioState.value = null
    viewModelScope.launch {
      _characterState.value = UiState.Loading
      repository.fetchCharacterDetail(characterId)
        .onSuccess { _characterState.value = UiState.Success(it) }
        .onFailure { _characterState.value = UiState.Error(it.message ?: "Could not load character.") }
    }
  }

  fun clearCharacter() {
    _characterState.value = null
  }

  fun loadStaff(staffId: Int) {
    _characterState.value = null
    _studioState.value = null
    viewModelScope.launch {
      _staffState.value = UiState.Loading
      repository.fetchStaffDetail(staffId)
        .onSuccess { _staffState.value = UiState.Success(it) }
        .onFailure { _staffState.value = UiState.Error(it.message ?: "Could not load voice actor.") }
    }
  }

  fun clearStaff() {
    _staffState.value = null
  }

  fun loadStudio(studioId: Int) {
    _characterState.value = null
    _staffState.value = null
    viewModelScope.launch {
      _studioState.value = UiState.Loading
      repository.fetchStudioDetail(studioId)
        .onSuccess { _studioState.value = UiState.Success(it) }
        .onFailure { _studioState.value = UiState.Error(it.message ?: "Could not load studio.") }
    }
  }

  fun clearStudio() {
    _studioState.value = null
  }

  fun clearEntityDialogs() {
    _characterState.value = null
    _staffState.value = null
    _studioState.value = null
  }

  // User Profile ("You" & Other Users) actions
  fun loadMyProfile(forceRefresh: Boolean = false) {
    val username = prefs.value.anilistUsername.trim()
    if (username.isEmpty()) {
      _myProfileState.value = UserProfileUiState(username = "")
      return
    }
    loadProfileInto(_myProfileState, username, forceRefresh)
  }

  fun loadViewedProfile(username: String, forceRefresh: Boolean = false) {
    val trimmed = username.trim()
    if (trimmed.isEmpty()) return
    loadProfileInto(_viewedProfileState, trimmed, forceRefresh)
  }

  private fun loadProfileInto(
    target: MutableStateFlow<UserProfileUiState>,
    username: String,
    forceRefresh: Boolean,
  ) {
    val current = target.value
    val sameUser = current.username.equals(username, ignoreCase = true)
    if (!forceRefresh && sameUser && current.profileState is UiState.Success) return

    val token = prefs.value.anilistAccessToken
    target.value = UserProfileUiState(username = username, profileState = UiState.Loading)

    viewModelScope.launch {
      repository.fetchUserProfileDetail(username, token, forceRefresh = forceRefresh)
        .onSuccess { user ->
          if (!target.value.username.equals(username, ignoreCase = true)) return@onSuccess
          target.update { it.copy(profileState = UiState.Success(user)) }
        }
        .onFailure { err ->
          if (!target.value.username.equals(username, ignoreCase = true)) return@onFailure
          target.update {
            it.copy(profileState = UiState.Error(err.message ?: "Could not load user profile."))
          }
        }
    }
  }

  fun ensureProfileTabLoaded(isMe: Boolean, tabIndex: Int) {
    if (tabIndex == 0) return
    val target = if (isMe) _myProfileState else _viewedProfileState
    val current = target.value
    if (tabIndex in current.requestedTabs) return
    val user = (current.profileState as? UiState.Success)?.data ?: return
    val username = current.username.ifBlank { if (isMe) prefs.value.anilistUsername else "" }.trim()
    if (username.isEmpty()) return
    val token = prefs.value.anilistAccessToken
    target.update { it.copy(requestedTabs = it.requestedTabs + tabIndex) }
    when (tabIndex) {
      1 -> loadProfileActivity(target, user.id, username, token, forceRefresh = false)
      2 -> loadProfileMediaList(target, user.name, "ANIME", token, forceRefresh = false)
      3 -> loadProfileMediaList(target, user.name, "MANGA", token, forceRefresh = false)
      4 -> loadProfileSocial(target, user.id, username, token, forceRefresh = false)
    }
  }

  fun refreshProfileTab(isMe: Boolean, tabIndex: Int) {
    val target = if (isMe) _myProfileState else _viewedProfileState
    val current = target.value
    val username = current.username.ifBlank { if (isMe) prefs.value.anilistUsername else "" }.trim()
    if (username.isEmpty()) return
    val user = (current.profileState as? UiState.Success)?.data
    val token = prefs.value.anilistAccessToken
    target.update { it.copy(requestedTabs = it.requestedTabs + tabIndex) }
    when (tabIndex) {
      0 -> loadProfileInto(target, username, forceRefresh = true)
      1 -> if (user != null) loadProfileActivity(target, user.id, username, token, forceRefresh = true) else loadProfileInto(target, username, forceRefresh = true)
      2 -> loadProfileMediaList(target, user?.name ?: username, "ANIME", token, forceRefresh = true)
      3 -> loadProfileMediaList(target, user?.name ?: username, "MANGA", token, forceRefresh = true)
      4 -> if (user != null) loadProfileSocial(target, user.id, username, token, forceRefresh = true) else loadProfileInto(target, username, forceRefresh = true)
    }
  }

  private fun loadProfileActivity(
    target: MutableStateFlow<UserProfileUiState>,
    userId: Int,
    username: String,
    token: String?,
    forceRefresh: Boolean = false,
  ) {
    viewModelScope.launch {
      target.update { it.copy(activityState = UiState.Loading) }
      repository.fetchUserActivity(userId, token, forceRefresh = forceRefresh)
        .onSuccess { list ->
          if (target.value.username.equals(username, ignoreCase = true)) {
            target.update { it.copy(activityState = UiState.Success(list)) }
          }
        }
        .onFailure { err ->
          if (target.value.username.equals(username, ignoreCase = true)) {
            target.update { it.copy(activityState = UiState.Error(err.message ?: "Could not load activity.")) }
          }
        }
    }
  }

  private fun loadProfileSocial(
    target: MutableStateFlow<UserProfileUiState>,
    userId: Int,
    username: String,
    token: String?,
    forceRefresh: Boolean = false,
  ) {
    viewModelScope.launch {
      target.update { it.copy(followingState = UiState.Loading) }
      repository.fetchUserFollowing(userId, token, forceRefresh = forceRefresh)
        .onSuccess { list ->
          if (target.value.username.equals(username, ignoreCase = true)) {
            target.update { it.copy(followingState = UiState.Success(list)) }
          }
        }
        .onFailure { err ->
          if (target.value.username.equals(username, ignoreCase = true)) {
            target.update { it.copy(followingState = UiState.Error(err.message ?: "Could not load following.")) }
          }
        }
    }
    viewModelScope.launch {
      target.update { it.copy(followersState = UiState.Loading) }
      repository.fetchUserFollowers(userId, token, forceRefresh = forceRefresh)
        .onSuccess { list ->
          if (target.value.username.equals(username, ignoreCase = true)) {
            target.update { it.copy(followersState = UiState.Success(list)) }
          }
        }
        .onFailure { err ->
          if (target.value.username.equals(username, ignoreCase = true)) {
            target.update { it.copy(followersState = UiState.Error(err.message ?: "Could not load followers.")) }
          }
        }
    }
  }

  private fun loadProfileMediaList(
    target: MutableStateFlow<UserProfileUiState>,
    username: String,
    mediaType: String,
    token: String?,
    forceRefresh: Boolean = false,
  ) {
    viewModelScope.launch {
      val isAnime = mediaType.equals("ANIME", true)
      target.update {
        if (isAnime) it.copy(animeListState = UiState.Loading) else it.copy(mangaListState = UiState.Loading)
      }
      repository.fetchUserPublicMediaList(username, mediaType, token, forceRefresh = forceRefresh)
        .onSuccess { entries ->
          if (target.value.username.equals(username, ignoreCase = true)) {
            target.update {
              if (isAnime) it.copy(animeListState = UiState.Success(entries)) else it.copy(mangaListState = UiState.Success(entries))
            }
          }
        }
        .onFailure { err ->
          if (target.value.username.equals(username, ignoreCase = true)) {
            val state = UiState.Error(err.message ?: "Could not load list.")
            target.update {
              if (isAnime) it.copy(animeListState = state) else it.copy(mangaListState = state)
            }
          }
        }
    }
  }

  fun toggleFollowViewedUser() {
    val current = _viewedProfileState.value
    val user = (current.profileState as? UiState.Success)?.data ?: return
    val token = prefs.value.anilistAccessToken
    if (token.isBlank()) {
      // Offline local follow without requiring an account
      val list = prefs.value.offlineFollows.toMutableList()
      val existingIdx = list.indexOfFirst { it.userId == user.id || it.username.equals(user.name, ignoreCase = true) }
      val nowFollowing = if (existingIdx >= 0) {
        list.removeAt(existingIdx)
        false
      } else {
        list.add(
          0,
          OfflineFollowUser(
            userId = user.id,
            username = user.name,
            avatarUrl = user.avatar?.large ?: user.avatar?.medium,
          ),
        )
        true
      }
      viewModelScope.launch {
        repository.preferences.setOfflineFollows(list)
        _friendsActivityState.value = UiState.Loading
        loadFriendsActivity(forceRefresh = true)
      }
      showToast(
        if (nowFollowing) "Followed ${user.name} locally (not backed up)" else "Unfollowed ${user.name}",
      )
      return
    }
    if (current.isTogglingFollow) return
    viewModelScope.launch {
      _viewedProfileState.update { it.copy(isTogglingFollow = true) }
      repository.toggleFollowUser(user.id, token)
        .onSuccess { nowFollowing ->
          _viewedProfileState.update { st ->
            val updatedProfile = (st.profileState as? UiState.Success)?.data?.copy(isFollowing = nowFollowing)
            st.copy(
              isTogglingFollow = false,
              profileState = if (updatedProfile != null) UiState.Success(updatedProfile) else st.profileState,
            )
          }
          showToast(if (nowFollowing) "Following ${user.name}" else "Unfollowed ${user.name}")
        }
        .onFailure { err ->
          _viewedProfileState.update { it.copy(isTogglingFollow = false) }
          showToast(err.message ?: "Could not update follow status")
        }
    }
  }

  fun addOfflineFollowByUsername(username: String, onDone: (Boolean) -> Unit = {}) {
    val trimmed = username.trim()
    if (trimmed.isEmpty()) {
      showToast("Enter an AniList username")
      onDone(false)
      return
    }
    viewModelScope.launch {
      repository.fetchPublicUserProfile(trimmed)
        .onSuccess { user ->
          val list = prefs.value.offlineFollows.toMutableList()
          list.removeAll { it.userId == user.id || it.username.equals(user.name, ignoreCase = true) }
          list.add(
            0,
            OfflineFollowUser(
              userId = user.id,
              username = user.name,
              avatarUrl = user.avatar?.large ?: user.avatar?.medium,
            ),
          )
          repository.preferences.setOfflineFollows(list)
          showToast("Added ${user.name} to offline follow feed")
          loadFriendsActivity(forceRefresh = true)
          onDone(true)
        }
        .onFailure { err ->
          showToast(err.message ?: "User not found")
          onDone(false)
        }
    }
  }

  fun removeOfflineFollow(userId: Int) {
    val list = prefs.value.offlineFollows.filterNot { it.userId == userId }
    viewModelScope.launch {
      repository.preferences.setOfflineFollows(list)
      loadFriendsActivity(forceRefresh = true)
      showToast("Removed from offline follows")
    }
  }

  // Offline custom lists management
  fun createOfflineCustomList(name: String) {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return
    val current = prefs.value.offlineCustomLists.toMutableList()
    if (current.any { it.equals(trimmed, ignoreCase = true) }) {
      showToast("\"$trimmed\" already exists")
      return
    }
    current.add(trimmed)
    viewModelScope.launch {
      repository.preferences.setOfflineCustomLists(current)
      showToast("Created offline list \"$trimmed\"")
    }
  }

  fun deleteOfflineCustomList(name: String) {
    val trimmed = name.trim()
    val updated = prefs.value.offlineCustomLists.filterNot { it.equals(trimmed, ignoreCase = true) }
    viewModelScope.launch {
      repository.preferences.setOfflineCustomLists(updated)
      repository.removeCustomListEverywhere(trimmed)
      showToast("Removed list \"$trimmed\"")
    }
  }

  fun createOnlineCustomList(name: String, forAnime: Boolean, forManga: Boolean) {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return
    val token = prefs.value.anilistAccessToken
    if (token.isBlank()) {
      createOfflineCustomList(trimmed)
      return
    }
    val profile = _accountState.value.profile
    val currentAnime = profile?.mediaListOptions?.animeList?.customLists.orEmpty()
    val currentManga = profile?.mediaListOptions?.mangaList?.customLists.orEmpty()
    val nextAnime = if (forAnime && currentAnime.none { it.equals(trimmed, true) }) currentAnime + trimmed else null
    val nextManga = if (forManga && currentManga.none { it.equals(trimmed, true) }) currentManga + trimmed else null
    if (nextAnime == null && nextManga == null) {
      showToast("\"$trimmed\" already exists on AniList")
      return
    }
    updateAnilistSettings(
      animeCustomLists = nextAnime,
      mangaCustomLists = nextManga,
      onDone = { showToast("Synced new list \"$trimmed\" to AniList") },
    )
  }

  fun deleteOnlineCustomList(name: String, forAnime: Boolean, forManga: Boolean) {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return
    val token = prefs.value.anilistAccessToken
    if (token.isBlank()) {
      deleteOfflineCustomList(trimmed)
      return
    }
    val profile = _accountState.value.profile
    val nextAnime = if (forAnime) profile?.mediaListOptions?.animeList?.customLists.orEmpty().filterNot { it.equals(trimmed, true) } else null
    val nextManga = if (forManga) profile?.mediaListOptions?.mangaList?.customLists.orEmpty().filterNot { it.equals(trimmed, true) } else null
    updateAnilistSettings(
      animeCustomLists = nextAnime,
      mangaCustomLists = nextManga,
      onDone = {
        viewModelScope.launch { repository.removeCustomListEverywhere(trimmed) }
        showToast("Removed \"$trimmed\" from AniList")
      },
    )
  }

  fun toggleEntryCustomList(mediaId: Int, listName: String) {
    viewModelScope.launch {
      repository.toggleEntryCustomList(mediaId, listName)
        .onSuccess { updated ->
          if (updated != null) {
            val added = listName.trim() in updated.customLists()
            val suffix = if (prefs.value.anilistAccessToken.isNotBlank()) " (synced)" else " (local)"
            showToast((if (added) "Added to $listName" else "Removed from $listName") + suffix)
          }
        }
        .onFailure { showToast("Could not update list") }
    }
  }

  fun updateUserSearchQuery(query: String) {
    _userSearchState.update { it.copy(query = query, error = null) }
    userSearchJob?.cancel()
    if (query.trim().isEmpty()) {
      _userSearchState.update { it.copy(isLoading = false, results = emptyList(), error = null) }
      return
    }
    userSearchJob = viewModelScope.launch {
      delay(500)
      runUserSearch(query.trim())
    }
  }

  fun runUserSearch(query: String = _userSearchState.value.query) {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return
    viewModelScope.launch {
      _userSearchState.update { it.copy(isLoading = true, error = null) }
      repository.searchUsers(trimmed)
        .onSuccess { users ->
          _userSearchState.update { it.copy(isLoading = false, results = users, error = null) }
        }
        .onFailure { err ->
          _userSearchState.update { it.copy(isLoading = false, error = err.message ?: "User search failed.") }
        }
    }
  }

  fun clearUserSearch() {
    userSearchJob?.cancel()
    _userSearchState.value = UserSearchUiState()
  }

  fun saveToLibrary(
    media: MediaDto,
    status: LibraryStatus,
    progress: Int,
    score: Float,
    notes: String,
    isFavorite: Boolean,
    isPrivate: Boolean = false,
  ) {
    viewModelScope.launch {
      repository.saveOrUpdateEntry(media, status, progress, score, notes, isFavorite, isPrivate)
        .onSuccess { syncedRemote ->
          val suffix = if (syncedRemote) " (synced to AniList)" else " (saved locally)"
          val privacy = if (isPrivate) " · private" else ""
          showToast("${status.displayLabel(media.type ?: "ANIME")}$privacy$suffix")
        }
        .onFailure { showToast("Save failed: ${it.message ?: "unknown error"}") }
    }
  }

  fun incrementProgress(entry: LocalLibraryEntry) = stepProgress(entry, delta = 1)

  fun decrementProgress(entry: LocalLibraryEntry) = stepProgress(entry, delta = -1)

  private fun stepProgress(entry: LocalLibraryEntry, delta: Int) {
    if (delta < 0 && entry.progress <= 0) return
    val max = entry.totalCount
    if (delta > 0 && max != null && max > 0 && entry.progress >= max) return
    viewModelScope.launch {
      repository.stepProgress(entry, delta)
        .onSuccess { (updated, syncedRemote) ->
          val unit = if (updated.mediaType.equals("MANGA", ignoreCase = true)) "ch." else "ep."
          val suffix = if (syncedRemote) " · synced" else ""
          val msg = if (delta > 0 && updated.status == LibraryStatus.COMPLETED.apiValue && entry.status != updated.status) {
            "Completed! (${updated.progress} $unit)$suffix"
          } else {
            "$unit ${updated.progress}$suffix"
          }
          showToast(msg)
        }
        .onFailure { showToast("Could not update progress") }
    }
  }

  fun resolvedClientId(runtimeClientId: String = prefs.value.anilistClientId): String {
    val runtime = runtimeClientId.trim()
    if (runtime.isNotBlank()) return runtime
    return BuildConfig.ANILIST_CLIENT_ID
      .trim()
      .takeUnless { it.isBlank() || it == "MY_ANILIST_CLIENT_ID" }
      .orEmpty()
  }

  fun buildOAuthUrl(clientId: String): String =
    "https://anilist.co/api/v2/oauth/authorize?client_id=${Uri.encode(clientId.trim())}&response_type=token"

  fun saveAnilistClientId(clientId: String) {
    viewModelScope.launch { repository.preferences.setAnilistClientId(clientId) }
  }

  fun handleOAuthRedirect(uri: Uri) {
    if (uri.scheme != "anilistmetro" || uri.host != "oauth") return
    val fragment = uri.fragment.orEmpty()
    val token = fragment
      .split("&")
      .mapNotNull { part ->
        val kv = part.split("=", limit = 2)
        if (kv.size == 2) kv[0] to Uri.decode(kv[1]) else null
      }
      .firstOrNull { it.first == "access_token" }
      ?.second
    if (!token.isNullOrBlank()) {
      showToast("Signing in with AniList...")
      connectAccountByToken(token)
      completeOnboarding()
    } else {
      val err = uri.getQueryParameter("error_description")
        ?: uri.getQueryParameter("error")
        ?: "AniList sign-in cancelled."
      _accountState.update { it.copy(error = err) }
      showToast(err)
    }
  }

  fun toggleFavorite(entry: LocalLibraryEntry) {
    viewModelScope.launch {
      val updated = entry.copy(isFavorite = !entry.isFavorite, updatedAt = System.currentTimeMillis())
      val fakeDto = MediaDto(
        id = updated.mediaId,
        type = updated.mediaType,
        format = updated.format,
        title = com.example.data.model.MediaTitleDto(updated.titleRomaji, updated.titleEnglish, updated.titleNative),
        coverImage = com.example.data.model.MediaCoverImageDto(large = updated.coverUrl, color = updated.accentHex),
        bannerImage = updated.bannerUrl,
        averageScore = updated.averageScore,
        episodes = if (updated.mediaType.equals("ANIME", true)) updated.totalCount else null,
        chapters = if (updated.mediaType.equals("MANGA", true)) updated.totalCount else null,
      )
      repository.saveOrUpdateEntry(
        media = fakeDto,
        status = updated.statusEnum(),
        progress = updated.progress,
        score = updated.score,
        notes = updated.notes,
        isFavorite = updated.isFavorite,
        isPrivate = updated.isPrivate,
      )
      showToast(if (updated.isFavorite) "Pinned to favorites" else "Removed from favorites")
    }
  }

  fun removeFromLibrary(entry: LocalLibraryEntry) {
    viewModelScope.launch {
      repository.removeEntry(entry)
        .onSuccess { showToast("Removed from library") }
        .onFailure { showToast("Could not remove entry") }
    }
  }

  private suspend fun upsertSavedAccount(
    username: String,
    accessToken: String,
    avatarUrl: String?,
  ) {
    val cleanName = username.trim()
    if (cleanName.isEmpty()) return
    val current = prefs.value.savedAccounts.toMutableList()
    val existing = current.firstOrNull { it.username.equals(cleanName, ignoreCase = true) }
    current.removeAll { it.username.equals(cleanName, ignoreCase = true) }
    current.add(
      0,
      SavedAccount(
        username = cleanName,
        accessToken = accessToken.trim().ifEmpty { existing?.accessToken.orEmpty() },
        avatarUrl = avatarUrl?.trim()?.ifEmpty { null } ?: existing?.avatarUrl,
        lastUsedAt = System.currentTimeMillis(),
      ),
    )
    repository.preferences.setSavedAccounts(current)
  }

  fun switchAccount(account: SavedAccount) {
    viewModelScope.launch {
      repository.preferences.setAnilistUsername(account.username)
      repository.preferences.setAnilistAccessToken(account.accessToken)
      repository.preferences.setAnilistAvatarUrl(account.avatarUrl)
      upsertSavedAccount(account.username, account.accessToken, account.avatarUrl)
      _accountState.value = AccountUiState(isLoading = false)
      _myProfileState.value = UserProfileUiState()
      _friendsActivityState.value = UiState.Loading
      showToast("Switched to ${account.username}")
      syncAccountLibrary(account.username, account.accessToken)
      ensureViewerProfileLoaded()
    }
  }

  fun removeSavedAccount(username: String) {
    val trimmed = username.trim()
    viewModelScope.launch {
      val updated = prefs.value.savedAccounts.filterNot { it.username.equals(trimmed, ignoreCase = true) }
      repository.preferences.setSavedAccounts(updated)
      if (prefs.value.anilistUsername.equals(trimmed, ignoreCase = true)) {
        repository.preferences.signOutAccount()
        _accountState.value = AccountUiState()
        _myProfileState.value = UserProfileUiState()
      }
      showToast("Removed $trimmed")
    }
  }

  fun connectAccountByUsername(username: String) {
    if (username.isBlank()) {
      _accountState.update { it.copy(error = "Enter an AniList username.") }
      return
    }
    viewModelScope.launch {
      _accountState.update { it.copy(isLoading = true, error = null) }
      repository.fetchPublicUserProfile(username)
        .onSuccess { user ->
          val avatar = user.avatar?.large ?: user.avatar?.medium
          repository.preferences.setAnilistUsername(user.name)
          repository.preferences.setAnilistAvatarUrl(avatar)
          upsertSavedAccount(user.name, prefs.value.anilistAccessToken, avatar)
          _accountState.update { it.copy(isLoading = false, profile = user, error = null) }
          syncAccountLibrary(user.name, prefs.value.anilistAccessToken)
        }
        .onFailure { err ->
          _accountState.update { it.copy(isLoading = false, error = err.message ?: "Lookup failed.") }
        }
    }
  }

  fun connectAccountByToken(token: String) {
    if (token.isBlank()) {
      _accountState.update { it.copy(error = "Paste an AniList access token.") }
      return
    }
    viewModelScope.launch {
      _accountState.update { it.copy(isLoading = true, error = null) }
      repository.fetchViewerProfile(token)
        .onSuccess { user ->
          val avatar = user.avatar?.large ?: user.avatar?.medium
          repository.preferences.setAnilistAccessToken(token)
          repository.preferences.setAnilistUsername(user.name)
          repository.preferences.setAnilistAvatarUrl(avatar)
          upsertSavedAccount(user.name, token, avatar)
          _accountState.update { it.copy(isLoading = false, profile = user, error = null) }
          syncAccountLibrary(user.name, token)
        }
        .onFailure { err ->
          _accountState.update { it.copy(isLoading = false, error = err.message ?: "Invalid token.") }
        }
    }
  }

  fun updateAnilistSettings(
    about: String? = null,
    titleLanguage: String? = null,
    airingNotifications: Boolean? = null,
    profileColor: String? = null,
    activityMergeTime: Int? = null,
    staffNameLanguage: String? = null,
    restrictMessagesToFollowing: Boolean? = null,
    timezone: String? = null,
    scoreFormat: String? = null,
    rowOrder: String? = null,
    animeCustomLists: List<String>? = null,
    mangaCustomLists: List<String>? = null,
    animeSplitCompletedByFormat: Boolean? = null,
    mangaSplitCompletedByFormat: Boolean? = null,
    onDone: () -> Unit = {},
  ) {
    val token = prefs.value.anilistAccessToken
    if (token.isBlank()) {
      showToast("Sign in with AniList to save account settings")
      return
    }
    viewModelScope.launch {
      _accountState.update { it.copy(isSyncing = true, error = null) }
      repository.updateUserSettings(
        token = token,
        about = about,
        titleLanguage = titleLanguage,
        airingNotifications = airingNotifications,
        profileColor = profileColor,
        activityMergeTime = activityMergeTime,
        staffNameLanguage = staffNameLanguage,
        restrictMessagesToFollowing = restrictMessagesToFollowing,
        timezone = timezone,
        scoreFormat = scoreFormat,
        rowOrder = rowOrder,
        animeCustomLists = animeCustomLists,
        mangaCustomLists = mangaCustomLists,
        animeSplitCompletedByFormat = animeSplitCompletedByFormat,
        mangaSplitCompletedByFormat = mangaSplitCompletedByFormat,
      )
        .onSuccess { user ->
          _accountState.update { it.copy(isSyncing = false, profile = user, error = null) }
          titleLanguage?.let { lang ->
            repository.preferences.setTitleLanguage(MetroTitleLanguage.fromName(lang))
          }
          showToast("Saved to AniList")
          onDone()
        }
        .onFailure { err ->
          _accountState.update { it.copy(isSyncing = false, error = err.message ?: "Update failed.") }
          showToast("Could not update AniList setting")
        }
    }
  }

  fun syncAccountLibrary(username: String = prefs.value.anilistUsername, token: String = prefs.value.anilistAccessToken) {
    if (username.isBlank()) {
      showToast("Connect an AniList username first")
      return
    }
    viewModelScope.launch {
      _accountState.update { it.copy(isSyncing = true, error = null) }
      repository.syncRemoteLibrary(username, token)
        .onSuccess { (count, mergedOffline) ->
          _accountState.update { it.copy(isSyncing = false, lastSyncCount = count, error = null) }
          val msg = if (mergedOffline > 0) {
            "Synced $count entries (merged $mergedOffline offline)"
          } else {
            "Synced $count entries from AniList"
          }
          showToast(msg)
        }
        .onFailure { err ->
          _accountState.update { it.copy(isSyncing = false, error = err.message ?: "Sync failed.") }
          showToast("Sync failed: ${err.message ?: "error"}")
        }
    }
  }

  fun signOutAccount() {
    viewModelScope.launch {
      repository.preferences.signOutAccount()
      _accountState.value = AccountUiState()
      _myProfileState.value = UserProfileUiState()
      _friendsActivityState.value = UiState.Loading
      showToast("Switched back to Guest Mode")
    }
  }

  fun clearLocalLibrary() {
    viewModelScope.launch {
      repository.clearLocalLibrary()
      showToast("Local library cleared")
    }
  }

  // Metro Theme & Settings actions
  fun setDarkTheme(enabled: Boolean) {
    viewModelScope.launch { repository.preferences.setDarkTheme(enabled) }
  }

  fun setUseMonetTheme(enabled: Boolean) {
    viewModelScope.launch { repository.preferences.setUseMonetTheme(enabled) }
  }

  fun setMonetAmoledBlack(enabled: Boolean) {
    viewModelScope.launch { repository.preferences.setMonetAmoledBlack(enabled) }
  }

  fun setAccent(accent: MetroAccent) {
    viewModelScope.launch {
      repository.preferences.setUseMonetTheme(false)
      repository.preferences.setAccent(accent)
    }
  }

  fun toggleStreamingService(service: StreamingService) {
    val current = prefs.value.streamingServices.toMutableSet()
    if (!current.add(service)) {
      current.remove(service)
    }
    viewModelScope.launch { repository.preferences.setStreamingServices(current) }
  }

  fun selectAllStreamingServices() {
    viewModelScope.launch {
      repository.preferences.setStreamingServices(StreamingService.entries.toSet())
    }
  }

  fun selectFreeStreamingServices() {
    viewModelScope.launch {
      repository.preferences.setStreamingServices(StreamingService.defaultFreeServices)
    }
  }

  fun clearStreamingServices() {
    viewModelScope.launch {
      repository.preferences.setStreamingServices(emptySet())
    }
  }

  fun setWallpaper(wallpaper: MetroWallpaper) {
    viewModelScope.launch { repository.preferences.setWallpaper(wallpaper) }
  }

  fun setTitleLanguage(language: MetroTitleLanguage) {
    viewModelScope.launch { repository.preferences.setTitleLanguage(language) }
  }

  fun setSoundEffects(enabled: Boolean) {
    viewModelScope.launch { repository.preferences.setSoundEffects(enabled) }
  }

  fun setHapticsMode(mode: HapticsMode) {
    viewModelScope.launch { repository.preferences.setHapticsMode(mode) }
  }

  fun setLiveTileAnimations(enabled: Boolean) {
    viewModelScope.launch { repository.preferences.setLiveTileAnimations(enabled) }
  }

  fun setCompactTiles(enabled: Boolean) {
    viewModelScope.launch { repository.preferences.setCompactTiles(enabled) }
  }

  fun setLibraryViewMode(mode: MediaViewMode) {
    viewModelScope.launch { repository.preferences.setLibraryViewMode(mode) }
  }

  fun setSearchViewMode(mode: MediaViewMode) {
    viewModelScope.launch { repository.preferences.setSearchViewMode(mode) }
  }

  fun setScheduleViewMode(mode: MediaViewMode) {
    viewModelScope.launch { repository.preferences.setScheduleViewMode(mode) }
  }

  fun completeOnboarding() {
    viewModelScope.launch { repository.preferences.setOnboardingCompleted(true) }
  }

  fun resetOnboarding() {
    viewModelScope.launch { repository.preferences.setOnboardingCompleted(false) }
  }

  // Customizable Start tile layout actions (in-memory cache prevents stale DataStore reads during rapid drags)
  private var pendingStartTiles: List<StartTileConfig>? = null

  private fun currentStartTiles(): List<StartTileConfig> =
    pendingStartTiles ?: StartTileDefaults.deserialize(prefs.value.startTilesLayout)

  private fun persistStartTiles(updated: List<StartTileConfig>) {
    pendingStartTiles = updated
    val serialized = StartTileDefaults.serialize(updated)
    viewModelScope.launch {
      repository.preferences.setStartTilesLayout(serialized)
    }
  }

  fun setStartTileSize(type: StartTileType, size: StartTileSize) {
    val updated = currentStartTiles().map { if (it.type == type) it.copy(size = size) else it }
    persistStartTiles(updated)
  }

  fun moveStartTile(type: StartTileType, delta: Int) {
    val list = currentStartTiles().toMutableList()
    val visibleIndices = list.indices.filter { list[it].visible }
    val posInVisible = visibleIndices.indexOfFirst { list[it].type == type }
    if (posInVisible == -1) return
    val targetVisiblePos = posInVisible + delta
    if (targetVisiblePos !in visibleIndices.indices) return
    val fromIdx = visibleIndices[posInVisible]
    val toIdx = visibleIndices[targetVisiblePos]
    val item = list.removeAt(fromIdx)
    list.add(toIdx, item)
    persistStartTiles(list)
  }

  fun swapStartTiles(first: StartTileType, second: StartTileType) {
    if (first == second) return
    val list = currentStartTiles().toMutableList()
    val firstIdx = list.indexOfFirst { it.type == first }
    val secondIdx = list.indexOfFirst { it.type == second }
    if (firstIdx == -1 || secondIdx == -1) return
    val tmp = list[firstIdx]
    list[firstIdx] = list[secondIdx]
    list[secondIdx] = tmp
    persistStartTiles(list)
  }

  fun setStartTileVisible(type: StartTileType, visible: Boolean) {
    val list = currentStartTiles().toMutableList()
    val idx = list.indexOfFirst { it.type == type }
    if (idx == -1) return
    if (!visible && list.count { it.visible } <= 1) {
      showToast("Keep at least one tile on Start")
      return
    }
    val updatedItem = list.removeAt(idx).copy(visible = visible)
    if (visible) {
      list.add(updatedItem)
    } else {
      list.add(idx, updatedItem)
    }
    persistStartTiles(list)
  }

  fun resetStartTiles() {
    persistStartTiles(StartTileDefaults.defaultLayout())
    showToast("Start layout reset")
  }

  fun restoreStartTiles(layoutSerialized: String) {
    viewModelScope.launch {
      repository.preferences.setStartTilesLayout(layoutSerialized)
    }
    showToast("Changes discarded")
  }
}
