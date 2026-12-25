package com.example.data

import com.example.data.local.LibraryDao
import com.example.data.local.MetroPreferences
import com.example.data.local.MetroUserPrefs
import com.example.data.model.ActivityDto
import com.example.data.model.AiringScheduleDto
import com.example.data.model.AniListUserDto
import com.example.data.model.CharacterDetailDto
import com.example.data.model.FriendMediaEntryDto
import com.example.data.model.GraphQLRequest
import com.example.data.model.HomeDataResponse
import com.example.data.model.LibraryStatus
import com.example.data.model.LocalLibraryEntry
import com.example.data.model.MediaDto
import com.example.data.model.MediaListEntryDto
import com.example.data.model.OfflineFollowUser
import com.example.data.model.SocialUserDto
import com.example.data.model.StaffDetailDto
import com.example.data.model.StudioDetailDto
import com.example.data.model.ThreadDto
import com.example.data.model.bestCoverUrl
import com.example.data.model.toComparableDateInt
import com.example.data.model.totalUnits
import com.example.data.remote.AnilistApi
import com.example.data.remote.AnilistQueries
import com.example.data.remote.AnilistRateLimitException
import java.util.Calendar
import java.util.TimeZone
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException

data class SeasonInfo(val season: String, val year: Int) {
  val label: String
    get() = "${season.lowercase().replaceFirstChar { it.uppercase() }} $year"
}

class AnilistRepository(
  private val api: AnilistApi,
  private val libraryDao: LibraryDao,
  val preferences: MetroPreferences,
) {
  private data class CacheEntry<T>(val value: T, val expiresAtMs: Long)

  private val cache = ConcurrentHashMap<String, CacheEntry<Any>>()
  private val inFlightMutex = Mutex()
  private val inFlight = mutableMapOf<String, Deferred<Any>>()

  private suspend fun <T : Any> cachedApiCall(
    key: String,
    ttlMs: Long,
    forceRefresh: Boolean = false,
    fetcher: suspend () -> T,
  ): Result<T> = try {
    if (!forceRefresh) {
      @Suppress("UNCHECKED_CAST")
      val hit = cache[key] as? CacheEntry<T>
      if (hit != null && System.currentTimeMillis() < hit.expiresAtMs) {
        return Result.success(hit.value)
      }
    }

    val value = coroutineScope {
      val existing = inFlightMutex.withLock { inFlight[key] }
      if (existing != null) {
        @Suppress("UNCHECKED_CAST")
        existing.await() as T
      } else {
        val created = async {
          val fetched = fetcher()
          cache[key] = CacheEntry(fetched, System.currentTimeMillis() + ttlMs)
          trimCacheIfNeeded()
          fetched
        }
        inFlightMutex.withLock { inFlight[key] = created }
        try {
          @Suppress("UNCHECKED_CAST")
          created.await() as T
        } finally {
          inFlightMutex.withLock {
            if (inFlight[key] === created) inFlight.remove(key)
          }
        }
      }
    }
    Result.success(value)
  } catch (ce: CancellationException) {
    throw ce
  } catch (t: Throwable) {
    Result.failure(mapFriendlyError(t))
  }

  private fun trimCacheIfNeeded(maxEntries: Int = 120) {
    if (cache.size <= maxEntries) return
    val now = System.currentTimeMillis()
    cache.entries.removeIf { now >= it.value.expiresAtMs }
    if (cache.size > maxEntries) {
      val overflow = cache.size - maxEntries
      cache.entries
        .sortedBy { it.value.expiresAtMs }
        .take(overflow)
        .forEach { cache.remove(it.key) }
    }
  }

  private fun invalidateCachePrefix(prefix: String) {
    cache.keys.removeIf { it.startsWith(prefix) }
  }

  private fun mapFriendlyError(t: Throwable): Throwable = when (t) {
    is AnilistRateLimitException -> t
    is HttpException -> {
      if (t.code() == 429) {
        val retryAfter = t.response()?.headers()?.get("Retry-After")?.toLongOrNull() ?: 30L
        AnilistRateLimitException(retryAfter)
      } else {
        t
      }
    }
    else -> t
  }

  val libraryFlow: Flow<List<LocalLibraryEntry>> = libraryDao.observeAll()
  val prefsFlow: Flow<MetroUserPrefs> = preferences.prefsFlow

  fun observeLibraryEntry(mediaId: Int): Flow<LocalLibraryEntry?> = libraryDao.observeById(mediaId)

  fun currentSeason(): SeasonInfo {
    val cal = Calendar.getInstance()
    val month = cal.get(Calendar.MONTH) // 0-indexed
    val year = cal.get(Calendar.YEAR)
    val season = when (month) {
      in 0..2 -> "WINTER"
      in 3..5 -> "SPRING"
      in 6..8 -> "SUMMER"
      else -> "FALL"
    }
    return SeasonInfo(season, year)
  }

  suspend fun fetchHomeDiscovery(forceRefresh: Boolean = false): Result<HomeDataResponse> {
    val season = currentSeason()
    return cachedApiCall(
      key = "home:${season.season}:${season.year}",
      ttlMs = 5 * 60_000L,
      forceRefresh = forceRefresh,
    ) {
      val response = api.homeDiscovery(
        GraphQLRequest(
          query = AnilistQueries.HOME_DISCOVERY,
          variables = mapOf("season" to season.season, "seasonYear" to season.year),
        ),
      )
      response.errors?.firstOrNull()?.message?.let { throw IllegalStateException(it) }
      val data = response.data ?: throw IllegalStateException("Empty response from AniList.")
      data.copy(
        trendingAnime = data.trendingAnime?.copy(media = data.trendingAnime.media?.filter(::isSafeMedia)),
        seasonalAnime = data.seasonalAnime?.copy(media = data.seasonalAnime.media?.filter(::isSafeMedia)),
        topAnime = data.topAnime?.copy(media = data.topAnime.media?.filter(::isSafeMedia)),
        trendingManga = data.trendingManga?.copy(media = data.trendingManga.media?.filter(::isSafeMedia)),
      )
    }
  }

  suspend fun searchMedia(
    query: String,
    mediaType: String?,
    genre: String?,
    sort: String,
    page: Int = 1,
    tag: String? = null,
    forceRefresh: Boolean = false,
  ): Result<Pair<List<MediaDto>, Boolean>> {
    val normQuery = query.trim().lowercase()
    val normGenre = if (!genre.isNullOrBlank() && genre != "All") genre else ""
    val normTag = tag?.trim().orEmpty()
    val cacheKey = "search:$normQuery:${mediaType.orEmpty()}:$normGenre:$normTag:$sort:$page"
    return cachedApiCall(
      key = cacheKey,
      ttlMs = 2 * 60_000L,
      forceRefresh = forceRefresh,
    ) {
      val variables = mutableMapOf<String, Any?>(
        "sort" to listOf(sort),
        "page" to page,
      )
      if (query.isNotBlank()) variables["search"] = query.trim()
      if (!mediaType.isNullOrBlank()) variables["type"] = mediaType
      if (!genre.isNullOrBlank() && genre != "All") variables["genre"] = genre
      if (!tag.isNullOrBlank()) variables["tag"] = tag.trim()

      val response = api.searchMedia(
        GraphQLRequest(query = AnilistQueries.SEARCH_MEDIA, variables = variables),
      )
      response.errors?.firstOrNull()?.message?.let { throw IllegalStateException(it) }
      val pageObj = response.data?.Page ?: throw IllegalStateException("No results returned.")
      (pageObj.media?.filter(::isSafeMedia) ?: emptyList()) to (pageObj.pageInfo?.hasNextPage ?: false)
    }
  }

  suspend fun fetchMediaDetail(mediaId: Int, forceRefresh: Boolean = false): Result<MediaDto> =
    cachedApiCall(
      key = "media:$mediaId",
      ttlMs = 5 * 60_000L,
      forceRefresh = forceRefresh,
    ) {
      val response = api.mediaDetail(
        GraphQLRequest(
          query = AnilistQueries.MEDIA_DETAIL,
          variables = mapOf("id" to mediaId),
        ),
      )
      response.errors?.firstOrNull()?.message?.let { throw IllegalStateException(it) }
      val raw = response.data?.Media ?: throw IllegalStateException("Media item not found.")
      if (!isSafeMedia(raw)) {
        throw IllegalStateException("This title is hidden by the safe content filter.")
      }
      val safeGenres = raw.genres?.filterNot { g ->
        g.equals("Ecchi", true) || g.equals("Hentai", true)
      }
      val safeTags = raw.tags?.filter { t ->
        t.isAdult != true && !t.name.isNullOrBlank() &&
          !t.name.equals("Ecchi", true) && !t.name.equals("Hentai", true)
      }?.sortedByDescending { it.rank ?: 0 }
      val safeRelations = raw.relations?.copy(
        edges = raw.relations.edges?.filter { isSafeMedia(it.node) },
      )
      val safeRecs = raw.recommendations?.copy(
        nodes = raw.recommendations.nodes?.filter { isSafeMedia(it.mediaRecommendation) },
      )
      raw.copy(
        genres = safeGenres,
        tags = safeTags,
        relations = safeRelations,
        recommendations = safeRecs,
      )
    }

  suspend fun fetchCharacterDetail(characterId: Int): Result<CharacterDetailDto> =
    cachedApiCall(
      key = "character:$characterId",
      ttlMs = 10 * 60_000L,
    ) {
      val response = api.characterDetail(
        GraphQLRequest(
          query = AnilistQueries.CHARACTER_DETAIL,
          variables = mapOf("id" to characterId),
        ),
      )
      response.errors?.firstOrNull()?.message?.let { throw IllegalStateException(it) }
      val raw = response.data?.Character ?: throw IllegalStateException("Character not found.")
      raw.copy(
        media = raw.media?.copy(
          edges = raw.media.edges?.filter { it.node?.isAdult != true },
        ),
      )
    }

  suspend fun fetchStaffDetail(staffId: Int): Result<StaffDetailDto> =
    cachedApiCall(
      key = "staff:$staffId",
      ttlMs = 10 * 60_000L,
    ) {
      val response = api.staffDetail(
        GraphQLRequest(
          query = AnilistQueries.STAFF_DETAIL,
          variables = mapOf("id" to staffId),
        ),
      )
      response.errors?.firstOrNull()?.message?.let { throw IllegalStateException(it) }
      val raw = response.data?.Staff ?: throw IllegalStateException("Voice actor not found.")
      raw.copy(
        characterMedia = raw.characterMedia?.copy(
          edges = raw.characterMedia.edges?.filter { it.node?.isAdult != true },
        ),
      )
    }

  suspend fun fetchStudioDetail(studioId: Int): Result<StudioDetailDto> =
    cachedApiCall(
      key = "studio:$studioId",
      ttlMs = 10 * 60_000L,
    ) {
      val response = api.studioDetail(
        GraphQLRequest(
          query = AnilistQueries.STUDIO_DETAIL,
          variables = mapOf("id" to studioId),
        ),
      )
      response.errors?.firstOrNull()?.message?.let { throw IllegalStateException(it) }
      val raw = response.data?.Studio ?: throw IllegalStateException("Studio not found.")
      raw.copy(
        media = raw.media?.copy(
          nodes = raw.media.nodes?.filter { it.isAdult != true },
        ),
      )
    }

  suspend fun fetchAiringScheduleForDay(
    dayOffset: Int,
    forceRefresh: Boolean = false,
  ): Result<List<AiringScheduleDto>> {
    val cal = Calendar.getInstance(TimeZone.getDefault())
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    cal.add(Calendar.DAY_OF_YEAR, dayOffset)
    val startSec = (cal.timeInMillis / 1000L).toInt()
    cal.add(Calendar.DAY_OF_YEAR, 1)
    val endSec = (cal.timeInMillis / 1000L).toInt()

    return cachedApiCall(
      key = "schedule:$startSec",
      ttlMs = 5 * 60_000L,
      forceRefresh = forceRefresh,
    ) {
      val response = api.airingSchedule(
        GraphQLRequest(
          query = AnilistQueries.AIRING_SCHEDULE,
          variables = mapOf("start" to startSec, "end" to endSec),
        ),
      )
      response.errors?.firstOrNull()?.message?.let { throw IllegalStateException(it) }
      response.data?.Page?.airingSchedules
        ?.filter { isSafeMedia(it.media) }
        ?: emptyList()
    }
  }

  suspend fun fetchNextAiringForMediaIds(mediaIds: List<Int>): Result<AiringScheduleDto?> {
    if (mediaIds.isEmpty()) return Result.success(null)
    val idsKey = mediaIds.take(100).sorted().joinToString(",").hashCode()
    return cachedApiCall(
      key = "nextAiring:$idsKey",
      ttlMs = 3 * 60_000L,
    ) {
      val nowSec = (System.currentTimeMillis() / 1000L).toInt()
      val response = api.airingSchedule(
        GraphQLRequest(
          query = AnilistQueries.NEXT_AIRING_FOR_MEDIA,
          variables = mapOf("mediaIds" to mediaIds.take(100), "now" to nowSec),
        ),
      )
      response.errors?.firstOrNull()?.message?.let { throw IllegalStateException(it) }
      response.data?.Page?.airingSchedules
        ?.filter { isSafeMedia(it.media) && it.airingAt > nowSec }
        ?.minByOrNull { it.airingAt }
        ?: return@cachedApiCall EMPTY_AIRING_SENTINEL
    }.map { if (it === EMPTY_AIRING_SENTINEL) null else it }
  }

  suspend fun fetchCommunityActivity(forceRefresh: Boolean = false): Result<List<ActivityDto>> =
    cachedApiCall(
      key = "activity:community",
      ttlMs = 2 * 60_000L,
      forceRefresh = forceRefresh,
    ) {
      val response = api.communityActivity(
        GraphQLRequest(query = AnilistQueries.COMMUNITY_ACTIVITY),
      )
      response.errors?.firstOrNull()?.message?.let { throw IllegalStateException(it) }
      response.data?.Page?.activities
        ?.filter { act ->
          !act.user?.name.isNullOrBlank() && (act.media == null || isSafeMedia(act.media))
        }
        ?: emptyList()
    }

  suspend fun fetchFriendsActivity(token: String, forceRefresh: Boolean = false): Result<List<ActivityDto>> {
    val cleanToken = token.trim().removePrefix("Bearer ").trim()
    return cachedApiCall(
      key = "activity:friends:${cleanToken.hashCode()}",
      ttlMs = 2 * 60_000L,
      forceRefresh = forceRefresh,
    ) {
      val response = api.friendsActivity(
        authorization = "Bearer $cleanToken",
        request = GraphQLRequest(query = AnilistQueries.FRIENDS_ACTIVITY),
      )
      response.errors?.firstOrNull()?.message?.let { throw IllegalStateException(it) }
      response.data?.Page?.activities
        ?.filter { act ->
          !act.user?.name.isNullOrBlank() && (act.media == null || isSafeMedia(act.media))
        }
        ?: emptyList()
    }
  }

  suspend fun fetchOfflineFollowsActivity(
    follows: List<OfflineFollowUser>,
    forceRefresh: Boolean = false,
  ): Result<List<ActivityDto>> = runCatching {
    if (follows.isEmpty()) return@runCatching emptyList()
    val combined = mutableListOf<ActivityDto>()
    for (u in follows.take(10)) {
      val res = fetchUserActivity(userId = u.userId, token = null, forceRefresh = forceRefresh)
      res.getOrNull()?.let { combined.addAll(it) }
    }
    combined
      .distinctBy { it.id }
      .filter { act ->
        !act.user?.name.isNullOrBlank() && (act.media == null || isSafeMedia(act.media))
      }
      .sortedByDescending { it.createdAt }
  }.recoverCatching { throw mapFriendlyError(it) }

  suspend fun fetchForumThreads(forceRefresh: Boolean = false): Result<List<ThreadDto>> =
    cachedApiCall(
      key = "threads:global",
      ttlMs = 3 * 60_000L,
      forceRefresh = forceRefresh,
    ) {
      val response = api.forumThreads(
        GraphQLRequest(query = AnilistQueries.FORUM_THREADS),
      )
      response.errors?.firstOrNull()?.message?.let { throw IllegalStateException(it) }
      response.data?.Page?.threads
        ?.filter { thread ->
          val title = thread.title.orEmpty()
          val cats = thread.categories.orEmpty().map { it.name.orEmpty().lowercase() }
          title.isNotBlank() && cats.none { it.contains("nsfw") || it.contains("hentai") || it.contains("adult") }
        }
        ?: emptyList()
    }

  suspend fun fetchMediaFriends(
    mediaId: Int,
    token: String,
    forceRefresh: Boolean = false,
  ): Result<List<FriendMediaEntryDto>> {
    val cleanToken = token.trim().removePrefix("Bearer ").trim()
    return cachedApiCall(
      key = "mediaFriends:$mediaId:${cleanToken.hashCode()}",
      ttlMs = 3 * 60_000L,
      forceRefresh = forceRefresh,
    ) {
      val response = api.mediaFriends(
        authorization = "Bearer $cleanToken",
        request = GraphQLRequest(
          query = AnilistQueries.MEDIA_FRIENDS,
          variables = mapOf("mediaId" to mediaId),
        ),
      )
      response.errors?.firstOrNull()?.message?.let { throw IllegalStateException(it) }
      response.data?.Page?.mediaList
        ?.filter { !it.user?.name.isNullOrBlank() }
        ?: emptyList()
    }
  }

  suspend fun fetchMediaThreads(
    mediaId: Int,
    forceRefresh: Boolean = false,
  ): Result<List<ThreadDto>> =
    cachedApiCall(
      key = "mediaThreads:$mediaId",
      ttlMs = 3 * 60_000L,
      forceRefresh = forceRefresh,
    ) {
      val response = api.forumThreads(
        GraphQLRequest(
          query = AnilistQueries.MEDIA_THREADS,
          variables = mapOf("mediaId" to mediaId),
        ),
      )
      response.errors?.firstOrNull()?.message?.let { throw IllegalStateException(it) }
      response.data?.Page?.threads
        ?.filter { thread ->
          val title = thread.title.orEmpty()
          val cats = thread.categories.orEmpty().map { it.name.orEmpty().lowercase() }
          title.isNotBlank() && cats.none { it.contains("nsfw") || it.contains("hentai") || it.contains("adult") }
        }
        ?: emptyList()
    }

  suspend fun fetchViewerProfile(token: String, forceRefresh: Boolean = false): Result<AniListUserDto> {
    val cleanToken = token.trim().removePrefix("Bearer ").trim()
    return cachedApiCall(
      key = "viewer:${cleanToken.hashCode()}",
      ttlMs = 5 * 60_000L,
      forceRefresh = forceRefresh,
    ) {
      val response = api.viewerProfile(
        authorization = "Bearer $cleanToken",
        request = GraphQLRequest(query = AnilistQueries.VIEWER_PROFILE),
      )
      response.errors?.firstOrNull()?.message?.let { throw IllegalStateException(it) }
      response.data?.Viewer ?: throw IllegalStateException("Invalid AniList access token.")
    }
  }

  suspend fun updateUserSettings(
    token: String,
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
  ): Result<AniListUserDto> = runCatching {
    val cleanToken = token.trim().removePrefix("Bearer ").trim()
    val vars = buildMap<String, Any?> {
      about?.let { put("about", it) }
      titleLanguage?.let { put("titleLanguage", it) }
      airingNotifications?.let { put("airingNotifications", it) }
      profileColor?.let { put("profileColor", it) }
      activityMergeTime?.let { put("activityMergeTime", it) }
      staffNameLanguage?.let { put("staffNameLanguage", it) }
      restrictMessagesToFollowing?.let { put("restrictMessagesToFollowing", it) }
      timezone?.let { put("timezone", it) }
      scoreFormat?.let { put("scoreFormat", it) }
      rowOrder?.let { put("rowOrder", it) }
      val animeOpts = buildMap<String, Any?> {
        animeCustomLists?.let { put("customLists", it) }
        animeSplitCompletedByFormat?.let { put("splitCompletedSectionByFormat", it) }
      }
      if (animeOpts.isNotEmpty()) put("animeListOptions", animeOpts)
      val mangaOpts = buildMap<String, Any?> {
        mangaCustomLists?.let { put("customLists", it) }
        mangaSplitCompletedByFormat?.let { put("splitCompletedSectionByFormat", it) }
      }
      if (mangaOpts.isNotEmpty()) put("mangaListOptions", mangaOpts)
    }
    val response = api.updateUser(
      authorization = "Bearer $cleanToken",
      request = GraphQLRequest(
        query = AnilistQueries.UPDATE_USER,
        variables = vars,
      ),
    )
    response.errors?.firstOrNull()?.message?.let { throw IllegalStateException(it) }
    val updated = response.data?.UpdateUser ?: throw IllegalStateException("Could not update AniList settings.")
    invalidateCachePrefix("viewer:")
    invalidateCachePrefix("userDetail:${updated.name.lowercase()}")
    updated
  }.recoverCatching { throw mapFriendlyError(it) }

  suspend fun fetchPublicUserProfile(username: String): Result<AniListUserDto> {
    val clean = username.trim()
    return cachedApiCall(
      key = "userPublic:${clean.lowercase()}",
      ttlMs = 3 * 60_000L,
    ) {
      val response = api.publicUserProfile(
        GraphQLRequest(
          query = AnilistQueries.PUBLIC_USER_PROFILE,
          variables = mapOf("name" to clean),
        ),
      )
      response.errors?.firstOrNull()?.message?.let { throw IllegalStateException(it) }
      response.data?.User ?: throw IllegalStateException("AniList user '$username' not found.")
    }
  }

  private fun authHeaderOrNull(token: String?): String? =
    token?.trim()?.takeIf { it.isNotEmpty() }?.let { "Bearer ${it.removePrefix("Bearer ").trim()}" }

  private fun isSafeGenre(name: String?): Boolean =
    !name.isNullOrBlank() && !name.equals("Ecchi", true) && !name.equals("Hentai", true)

  private fun isSafeMedia(media: MediaDto?): Boolean {
    if (media == null) return false
    if (media.isAdult == true) return false
    if (media.format.equals("HENTAI", ignoreCase = true)) return false
    if (media.genres.orEmpty().any { it.equals("Hentai", true) || it.equals("Ecchi", true) }) return false
    return true
  }

  suspend fun fetchUserProfileDetail(
    username: String,
    token: String? = null,
    forceRefresh: Boolean = false,
  ): Result<AniListUserDto> {
    val clean = username.trim()
    val auth = authHeaderOrNull(token)
    return cachedApiCall(
      key = "userDetail:${clean.lowercase()}:${auth?.hashCode() ?: 0}",
      ttlMs = 3 * 60_000L,
      forceRefresh = forceRefresh,
    ) {
      val response = api.publicUserProfile(
        request = GraphQLRequest(
          query = AnilistQueries.USER_PROFILE_DETAIL,
          variables = mapOf("name" to clean),
        ),
        authorization = auth,
      )
      response.errors?.firstOrNull()?.message?.let { throw IllegalStateException(it) }
      val raw = response.data?.User ?: throw IllegalStateException("AniList user '$username' not found.")
      raw.copy(
        statistics = raw.statistics?.copy(
          anime = raw.statistics.anime?.copy(
            genres = raw.statistics.anime.genres?.filter { isSafeGenre(it.genre) },
          ),
          manga = raw.statistics.manga?.copy(
            genres = raw.statistics.manga.genres?.filter { isSafeGenre(it.genre) },
          ),
        ),
        favourites = raw.favourites?.copy(
          anime = raw.favourites.anime?.copy(
            nodes = raw.favourites.anime.nodes?.filter { it.isAdult != true },
          ),
          manga = raw.favourites.manga?.copy(
            nodes = raw.favourites.manga.nodes?.filter { it.isAdult != true },
          ),
        ),
      )
    }
  }

  suspend fun fetchUserActivity(
    userId: Int,
    token: String? = null,
    forceRefresh: Boolean = false,
  ): Result<List<ActivityDto>> {
    val auth = authHeaderOrNull(token)
    return cachedApiCall(
      key = "userActivity:$userId:${auth?.hashCode() ?: 0}",
      ttlMs = 2 * 60_000L,
      forceRefresh = forceRefresh,
    ) {
      val response = api.userActivity(
        request = GraphQLRequest(
          query = AnilistQueries.USER_ACTIVITY,
          variables = mapOf("userId" to userId),
        ),
        authorization = auth,
      )
      response.errors?.firstOrNull()?.message?.let { throw IllegalStateException(it) }
      response.data?.Page?.activities
        ?.filter { act ->
          act.id > 0 && act.media?.isAdult != true && !act.user?.name.isNullOrBlank()
        }
        ?: emptyList()
    }
  }

  suspend fun fetchUserFollowing(
    userId: Int,
    token: String? = null,
    forceRefresh: Boolean = false,
  ): Result<List<SocialUserDto>> {
    val auth = authHeaderOrNull(token)
    return cachedApiCall(
      key = "userFollowing:$userId:${auth?.hashCode() ?: 0}",
      ttlMs = 3 * 60_000L,
      forceRefresh = forceRefresh,
    ) {
      val response = api.userFollowing(
        request = GraphQLRequest(
          query = AnilistQueries.USER_FOLLOWING,
          variables = mapOf("userId" to userId),
        ),
        authorization = auth,
      )
      response.errors?.firstOrNull()?.message?.let { throw IllegalStateException(it) }
      response.data?.Page?.following
        ?.filter { it.name.isNotBlank() }
        ?: emptyList()
    }
  }

  suspend fun fetchUserFollowers(
    userId: Int,
    token: String? = null,
    forceRefresh: Boolean = false,
  ): Result<List<SocialUserDto>> {
    val auth = authHeaderOrNull(token)
    return cachedApiCall(
      key = "userFollowers:$userId:${auth?.hashCode() ?: 0}",
      ttlMs = 3 * 60_000L,
      forceRefresh = forceRefresh,
    ) {
      val response = api.userFollowers(
        request = GraphQLRequest(
          query = AnilistQueries.USER_FOLLOWERS,
          variables = mapOf("userId" to userId),
        ),
        authorization = auth,
      )
      response.errors?.firstOrNull()?.message?.let { throw IllegalStateException(it) }
      response.data?.Page?.followers
        ?.filter { it.name.isNotBlank() }
        ?: emptyList()
    }
  }

  suspend fun fetchUserPublicMediaList(
    username: String,
    mediaType: String,
    token: String? = null,
    forceRefresh: Boolean = false,
  ): Result<List<MediaListEntryDto>> {
    val clean = username.trim()
    val type = mediaType.uppercase()
    val auth = authHeaderOrNull(token)
    return cachedApiCall(
      key = "userList:${clean.lowercase()}:$type:${auth?.hashCode() ?: 0}",
      ttlMs = 2 * 60_000L,
      forceRefresh = forceRefresh,
    ) {
      val response = api.userMediaList(
        request = GraphQLRequest(
          query = AnilistQueries.USER_MEDIA_LIST,
          variables = mapOf("userName" to clean, "type" to type),
        ),
        authorization = auth,
      )
      response.errors?.firstOrNull()?.message?.let { throw IllegalStateException(it) }
      val allEntries = response.data?.MediaListCollection?.lists
        .orEmpty()
        .flatMap { it.entries.orEmpty() }
        .filter { entry -> isSafeMedia(entry.media) }
      // Deduplicate entries that appear in both default and custom lists
      allEntries.distinctBy { it.mediaId }
    }
  }

  suspend fun searchUsers(query: String): Result<List<AniListUserDto>> {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return Result.success(emptyList())
    return cachedApiCall(
      key = "userSearch:${trimmed.lowercase()}",
      ttlMs = 2 * 60_000L,
    ) {
      val response = api.searchUsers(
        GraphQLRequest(
          query = AnilistQueries.SEARCH_USERS,
          variables = mapOf("search" to trimmed),
        ),
      )
      response.errors?.firstOrNull()?.message?.let { throw IllegalStateException(it) }
      response.data?.Page?.users?.filter { it.name.isNotBlank() } ?: emptyList()
    }
  }

  suspend fun toggleFollowUser(userId: Int, token: String): Result<Boolean> = runCatching {
    val cleanToken = token.trim().removePrefix("Bearer ").trim()
    if (cleanToken.isEmpty()) throw IllegalStateException("Sign in with AniList to follow users.")
    val response = api.toggleFollow(
      authorization = "Bearer $cleanToken",
      request = GraphQLRequest(
        query = AnilistQueries.TOGGLE_FOLLOW,
        variables = mapOf("userId" to userId),
      ),
    )
    response.errors?.firstOrNull()?.message?.let { throw IllegalStateException(it) }
    val follow = response.data?.ToggleFollow?.isFollowing ?: throw IllegalStateException("Could not update follow status.")
    invalidateCachePrefix("userDetail:")
    invalidateCachePrefix("userFollowing:")
    invalidateCachePrefix("userFollowers:")
    follow
  }.recoverCatching { throw mapFriendlyError(it) }

  /**
   * Syncs the user's AniList library while auto-merging any offline/local entries.
   * Returns Pair(totalSyncedCount, mergedOfflineEntriesCount).
   */
  suspend fun syncRemoteLibrary(username: String, token: String?): Result<Pair<Int, Int>> = runCatching {
    val cleanName = username.trim()
    if (cleanName.isEmpty()) throw IllegalArgumentException("Enter an AniList username first.")
    val cleanToken = token?.trim()?.removePrefix("Bearer ")?.trim().orEmpty()
    val authHeader = cleanToken.takeIf { it.isNotEmpty() }?.let { "Bearer $it" }

    val existingLocalEntries = libraryDao.getAll()
    val existingByMediaId = existingLocalEntries.associateBy { it.mediaId }

    val animeResp = api.userMediaList(
      request = GraphQLRequest(
        query = AnilistQueries.USER_MEDIA_LIST,
        variables = mapOf("userName" to cleanName, "type" to "ANIME"),
      ),
      authorization = authHeader,
    )
    animeResp.errors?.firstOrNull()?.message?.let { throw IllegalStateException(it) }

    val mangaResp = api.userMediaList(
      request = GraphQLRequest(
        query = AnilistQueries.USER_MEDIA_LIST,
        variables = mapOf("userName" to cleanName, "type" to "MANGA"),
      ),
      authorization = authHeader,
    )
    mangaResp.errors?.firstOrNull()?.message?.let { throw IllegalStateException(it) }

    val mergedByMediaId = linkedMapOf<Int, LocalLibraryEntry>()
    val customListsByMediaId = mutableMapOf<Int, MutableSet<String>>()
    val allLists = (animeResp.data?.MediaListCollection?.lists.orEmpty()) +
      (mangaResp.data?.MediaListCollection?.lists.orEmpty())

    for (group in allLists) {
      val groupName = group.name?.trim().orEmpty()
      val isCustom = group.isCustomList == true
      for (entry in group.entries.orEmpty()) {
        val m = entry.media ?: continue
        if (!isSafeMedia(m)) continue
        if (isCustom && groupName.isNotEmpty()) {
          customListsByMediaId.getOrPut(m.id) { linkedSetOf() }.add(groupName)
        }
        val existing = mergedByMediaId[m.id] ?: existingByMediaId[m.id]
        // Union any offline custom lists attached to this entry
        existing?.customLists()?.forEach { localListName ->
          customListsByMediaId.getOrPut(m.id) { linkedSetOf() }.add(localListName)
        }
        val isUnsyncedLocalNewer = existing != null &&
          existing.aniListEntryId == null &&
          existing.progress > entry.progress
        val finalProgress = if (isUnsyncedLocalNewer) existing!!.progress else entry.progress
        val finalStatus = if (isUnsyncedLocalNewer) existing!!.status else (entry.status ?: existing?.status ?: LibraryStatus.PLANNING.apiValue)
        val finalScore = if (isUnsyncedLocalNewer && existing!!.score > 0f) existing.score else (entry.score ?: 0.0).toFloat()

        mergedByMediaId[m.id] = LocalLibraryEntry(
          mediaId = m.id,
          aniListEntryId = entry.id,
          mediaType = m.type ?: "ANIME",
          format = m.format ?: "",
          titleEnglish = m.title?.english,
          titleRomaji = m.title?.romaji,
          titleNative = m.title?.native,
          coverUrl = m.bestCoverUrl(),
          bannerUrl = m.bannerImage,
          accentHex = m.coverImage?.color,
          status = finalStatus,
          progress = finalProgress,
          totalCount = m.totalUnits(),
          score = finalScore,
          averageScore = m.averageScore,
          isFavorite = existing?.isFavorite ?: false,
          isPrivate = entry.isPrivate ?: existing?.isPrivate ?: false,
          notes = entry.notes?.takeIf { it.isNotBlank() } ?: existing?.notes.orEmpty(),
          updatedAt = (entry.updatedAt ?: (System.currentTimeMillis() / 1000L)) * 1000L,
          mediaStatus = m.status.orEmpty(),
          countryOfOrigin = m.countryOfOrigin.orEmpty(),
          genresCsv = m.genres.orEmpty().joinToString(","),
          seasonYear = m.seasonYear ?: m.startDate?.year,
          popularity = m.popularity,
          customListNames = customListsByMediaId[m.id]?.joinToString("|").orEmpty(),
          createdAt = (entry.createdAt ?: entry.updatedAt ?: 0L) * 1000L,
          startedAtDate = entry.startedAt.toComparableDateInt(),
          completedAtDate = entry.completedAt.toComparableDateInt(),
          releaseDateInt = m.startDate.toComparableDateInt(),
        )
      }
    }

    // Auto-merge offline-only entries (never synced to an AniList account yet)
    var mergedOfflineCount = 0
    val offlineOnlyEntries = existingLocalEntries.filter { local ->
      local.aniListEntryId == null && local.mediaId !in mergedByMediaId
    }
    for (local in offlineOnlyEntries) {
      var syncedRemoteId: Int? = null
      if (cleanToken.isNotEmpty()) {
        val pushResp = runCatching {
          api.saveMediaListEntry(
            authorization = "Bearer $cleanToken",
            request = GraphQLRequest(
              query = AnilistQueries.SAVE_MEDIA_LIST_ENTRY,
              variables = mapOf(
                "mediaId" to local.mediaId,
                "status" to local.status,
                "progress" to local.progress,
                "score" to local.score.toDouble(),
                "notes" to local.notes,
                "private" to local.isPrivate,
              ),
            ),
          )
        }.getOrNull()
        syncedRemoteId = pushResp?.data?.SaveMediaListEntry?.id
      }
      mergedByMediaId[local.mediaId] = if (syncedRemoteId != null) {
        local.copy(aniListEntryId = syncedRemoteId)
      } else {
        local
      }
      mergedOfflineCount++
    }

    val finalEntries = mergedByMediaId.values.map { item ->
      val customs = customListsByMediaId[item.mediaId]
      if (!customs.isNullOrEmpty()) item.copy(customListNames = customs.joinToString("|")) else item
    }
    libraryDao.upsertAll(finalEntries)
    invalidateCachePrefix("userList:${cleanName.lowercase()}:")
    finalEntries.size to mergedOfflineCount
  }.recoverCatching { throw mapFriendlyError(it) }

  suspend fun toggleEntryCustomList(mediaId: Int, listName: String): Result<LocalLibraryEntry?> = runCatching {
    val trimmed = listName.trim()
    val existing = libraryDao.getById(mediaId) ?: return@runCatching null
    if (trimmed.isEmpty()) return@runCatching existing
    val set = existing.customLists().toMutableSet()
    if (!set.add(trimmed)) {
      set.remove(trimmed)
    }
    val nextLists = set.toList()
    val updated = existing.copy(
      customListNames = nextLists.joinToString("|"),
      updatedAt = System.currentTimeMillis(),
    )
    libraryDao.upsert(updated)
    val prefs = preferences.prefsFlow.first()
    if (prefs.anilistAccessToken.isNotBlank()) {
      val cleanToken = prefs.anilistAccessToken.removePrefix("Bearer ").trim()
      runCatching {
        api.saveMediaListEntry(
          authorization = "Bearer $cleanToken",
          request = GraphQLRequest(
            query = AnilistQueries.SAVE_MEDIA_LIST_ENTRY,
            variables = mapOf(
              "mediaId" to updated.mediaId,
              "status" to updated.status,
              "progress" to updated.progress,
              "score" to updated.score.toDouble(),
              "notes" to updated.notes,
              "private" to updated.isPrivate,
              "customLists" to nextLists,
            ),
          ),
        )
      }.onSuccess { resp ->
        if (resp.errors.isNullOrEmpty() && resp.data?.SaveMediaListEntry != null) {
          invalidateCachePrefix("userList:")
        }
      }
    }
    updated
  }.recoverCatching { throw mapFriendlyError(it) }

  suspend fun renameCustomListEverywhere(oldName: String, newName: String) {
    val cleanOld = oldName.trim()
    val cleanNew = newName.trim()
    if (cleanOld.isEmpty() || cleanNew.isEmpty() || cleanOld == cleanNew) return
    val changed = libraryDao.getAll().mapNotNull { entry ->
      val list = entry.customLists()
      if (cleanOld !in list) return@mapNotNull null
      val updated = list.map { if (it == cleanOld) cleanNew else it }.distinct()
      entry.copy(customListNames = updated.joinToString("|"))
    }
    if (changed.isNotEmpty()) libraryDao.upsertAll(changed)
  }

  suspend fun removeCustomListEverywhere(name: String) {
    val clean = name.trim()
    if (clean.isEmpty()) return
    val changed = libraryDao.getAll().mapNotNull { entry ->
      val list = entry.customLists()
      if (clean !in list) return@mapNotNull null
      val updated = list.filterNot { it == clean }
      entry.copy(customListNames = updated.joinToString("|"))
    }
    if (changed.isNotEmpty()) libraryDao.upsertAll(changed)
  }

  suspend fun saveOrUpdateEntry(
    media: MediaDto,
    status: LibraryStatus,
    progress: Int,
    score: Float,
    notes: String,
    isFavorite: Boolean,
    isPrivate: Boolean = false,
  ): Result<Boolean> = runCatching {
    val existing = libraryDao.getById(media.id)
    val clampedProgress = progress.coerceAtLeast(0).let { p ->
      val max = media.totalUnits()
      if (max != null && max > 0) p.coerceAtMost(max) else p
    }
    val prefs = preferences.prefsFlow.first()
    var syncedRemote = false
    var remoteEntryId = existing?.aniListEntryId

    if (prefs.anilistAccessToken.isNotBlank()) {
      val cleanToken = prefs.anilistAccessToken.removePrefix("Bearer ").trim()
      val response = api.saveMediaListEntry(
        authorization = "Bearer $cleanToken",
        request = GraphQLRequest(
          query = AnilistQueries.SAVE_MEDIA_LIST_ENTRY,
          variables = buildMap<String, Any?> {
            put("mediaId", media.id)
            put("status", status.apiValue)
            put("progress", clampedProgress)
            put("score", score.toDouble())
            put("notes", notes)
            put("private", isPrivate)
            val currentLists = existing?.customLists().orEmpty()
            if (currentLists.isNotEmpty()) put("customLists", currentLists)
          },
        ),
      )
      if (response.errors.isNullOrEmpty() && response.data?.SaveMediaListEntry != null) {
        remoteEntryId = response.data.SaveMediaListEntry.id
        syncedRemote = true
        invalidateCachePrefix("userList:")
        invalidateCachePrefix("mediaFriends:${media.id}:")
      }
    }

    libraryDao.upsert(
      LocalLibraryEntry(
        mediaId = media.id,
        aniListEntryId = remoteEntryId,
        mediaType = media.type ?: "ANIME",
        format = media.format ?: "",
        titleEnglish = media.title?.english,
        titleRomaji = media.title?.romaji,
        titleNative = media.title?.native,
        coverUrl = media.bestCoverUrl(),
        bannerUrl = media.bannerImage,
        accentHex = media.coverImage?.color,
        status = status.apiValue,
        progress = clampedProgress,
        totalCount = media.totalUnits(),
        score = score,
        averageScore = media.averageScore,
        isFavorite = isFavorite,
        isPrivate = isPrivate,
        notes = notes,
        updatedAt = System.currentTimeMillis(),
        mediaStatus = media.status ?: existing?.mediaStatus.orEmpty(),
        countryOfOrigin = media.countryOfOrigin ?: existing?.countryOfOrigin.orEmpty(),
        genresCsv = media.genres?.takeIf { it.isNotEmpty() }?.joinToString(",") ?: existing?.genresCsv.orEmpty(),
        seasonYear = media.seasonYear ?: media.startDate?.year ?: existing?.seasonYear,
        popularity = media.popularity ?: existing?.popularity,
        customListNames = existing?.customListNames.orEmpty(),
        createdAt = existing?.createdAt?.takeIf { it > 0L } ?: System.currentTimeMillis(),
        startedAtDate = existing?.startedAtDate ?: 0,
        completedAtDate = existing?.completedAtDate ?: 0,
        releaseDateInt = media.startDate.toComparableDateInt().takeIf { it > 0 } ?: (existing?.releaseDateInt ?: 0),
      ),
    )
    syncedRemote
  }.recoverCatching { throw mapFriendlyError(it) }

  suspend fun stepProgress(entry: LocalLibraryEntry, delta: Int): Result<Pair<LocalLibraryEntry, Boolean>> = runCatching {
    val max = entry.totalCount
    val rawNext = (entry.progress + delta).coerceAtLeast(0)
    val nextProgress = if (max != null && max > 0) rawNext.coerceAtMost(max) else rawNext
    val nextStatus = when {
      delta > 0 && max != null && max > 0 && nextProgress >= max -> LibraryStatus.COMPLETED.apiValue
      delta < 0 && entry.status == LibraryStatus.COMPLETED.apiValue && (max == null || nextProgress < max) -> LibraryStatus.CURRENT.apiValue
      delta > 0 && entry.status == LibraryStatus.PLANNING.apiValue -> LibraryStatus.CURRENT.apiValue
      else -> entry.status
    }
    val updated = entry.copy(
      progress = nextProgress,
      status = nextStatus,
      updatedAt = System.currentTimeMillis(),
    )
    libraryDao.upsert(updated)

    var syncedRemote = false
    val prefs = preferences.prefsFlow.first()
    if (prefs.anilistAccessToken.isNotBlank()) {
      val cleanToken = prefs.anilistAccessToken.removePrefix("Bearer ").trim()
      val remoteResult = runCatching {
        api.saveMediaListEntry(
          authorization = "Bearer $cleanToken",
          request = GraphQLRequest(
            query = AnilistQueries.SAVE_MEDIA_LIST_ENTRY,
            variables = mapOf(
              "mediaId" to updated.mediaId,
              "status" to updated.status,
              "progress" to updated.progress,
              "score" to updated.score.toDouble(),
              "notes" to updated.notes,
              "private" to updated.isPrivate,
            ),
          ),
        )
      }
      val resp = remoteResult.getOrNull()
      if (resp != null && resp.errors.isNullOrEmpty() && resp.data?.SaveMediaListEntry != null) {
        syncedRemote = true
        val savedId = resp.data.SaveMediaListEntry.id
        if (savedId != updated.aniListEntryId) {
          libraryDao.upsert(updated.copy(aniListEntryId = savedId))
        }
        invalidateCachePrefix("userList:")
      }
    }
    updated to syncedRemote
  }.recoverCatching { throw mapFriendlyError(it) }

  suspend fun removeEntry(entry: LocalLibraryEntry): Result<Unit> = runCatching {
    val prefs = preferences.prefsFlow.first()
    if (prefs.anilistAccessToken.isNotBlank() && entry.aniListEntryId != null) {
      val cleanToken = prefs.anilistAccessToken.removePrefix("Bearer ").trim()
      runCatching {
        api.deleteMediaListEntry(
          authorization = "Bearer $cleanToken",
          request = GraphQLRequest(
            query = AnilistQueries.DELETE_MEDIA_LIST_ENTRY,
            variables = mapOf("id" to entry.aniListEntryId),
          ),
        )
      }
      invalidateCachePrefix("userList:")
    }
    libraryDao.deleteById(entry.mediaId)
  }.recoverCatching { throw mapFriendlyError(it) }

  suspend fun clearLocalLibrary() {
    libraryDao.clearAll()
  }

  private companion object {
    val EMPTY_AIRING_SENTINEL = AiringScheduleDto(
      id = -1,
      airingAt = 0,
      timeUntilAiring = 0,
      episode = 0,
      media = null,
    )
  }
}
