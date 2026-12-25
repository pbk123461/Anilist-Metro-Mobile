package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.ui.theme.MetroTitleLanguage
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GraphQLRequest(
  val query: String,
  val variables: Map<String, @JvmSuppressWildcards Any?> = emptyMap(),
)

@JsonClass(generateAdapter = true)
data class GraphQLError(val message: String?)

@JsonClass(generateAdapter = true)
data class GraphQLResponse<T>(
  val data: T? = null,
  val errors: List<GraphQLError>? = null,
)

@JsonClass(generateAdapter = true)
data class HomeDataResponse(
  val trendingAnime: MediaPage? = null,
  val seasonalAnime: MediaPage? = null,
  val topAnime: MediaPage? = null,
  val trendingManga: MediaPage? = null,
)

@JsonClass(generateAdapter = true)
data class PageWrapper(val Page: MediaPage? = null)

@JsonClass(generateAdapter = true)
data class AiringPageWrapper(val Page: AiringPage? = null)

@JsonClass(generateAdapter = true)
data class ActivityPageWrapper(val Page: ActivityPage? = null)

@JsonClass(generateAdapter = true)
data class ThreadPageWrapper(val Page: ThreadPage? = null)

@JsonClass(generateAdapter = true)
data class MediaFriendsPageWrapper(val Page: MediaFriendsPage? = null)

@JsonClass(generateAdapter = true)
data class MediaFriendsPage(val mediaList: List<FriendMediaEntryDto>? = null)

@JsonClass(generateAdapter = true)
data class FriendMediaEntryDto(
  val id: Int = 0,
  val status: String? = null,
  val progress: Int = 0,
  val score: Double? = null,
  val user: ActivityUserDto? = null,
)

@JsonClass(generateAdapter = true)
data class MediaDetailWrapper(val Media: MediaDto? = null)

@JsonClass(generateAdapter = true)
data class CharacterDetailWrapper(val Character: CharacterDetailDto? = null)

@JsonClass(generateAdapter = true)
data class StaffDetailWrapper(val Staff: StaffDetailDto? = null)

@JsonClass(generateAdapter = true)
data class StudioDetailWrapper(val Studio: StudioDetailDto? = null)

@JsonClass(generateAdapter = true)
data class ViewerWrapper(val Viewer: AniListUserDto? = null)

@JsonClass(generateAdapter = true)
data class UpdateUserWrapper(val UpdateUser: AniListUserDto? = null)

@JsonClass(generateAdapter = true)
data class UserWrapper(val User: AniListUserDto? = null)

@JsonClass(generateAdapter = true)
data class ToggleFollowWrapper(val ToggleFollow: ToggleFollowDto? = null)

@JsonClass(generateAdapter = true)
data class ToggleFollowDto(
  val id: Int = 0,
  val name: String = "",
  val isFollowing: Boolean? = null,
)

@JsonClass(generateAdapter = true)
data class UserSearchPageWrapper(val Page: UserSearchPage? = null)

@JsonClass(generateAdapter = true)
data class UserSearchPage(val users: List<AniListUserDto>? = null)

@JsonClass(generateAdapter = true)
data class FollowingPageWrapper(val Page: FollowingPage? = null)

@JsonClass(generateAdapter = true)
data class FollowingPage(val following: List<SocialUserDto>? = null)

@JsonClass(generateAdapter = true)
data class FollowersPageWrapper(val Page: FollowersPage? = null)

@JsonClass(generateAdapter = true)
data class FollowersPage(val followers: List<SocialUserDto>? = null)

@JsonClass(generateAdapter = true)
data class SocialUserDto(
  val id: Int = 0,
  val name: String = "",
  val avatar: PersonImageDto? = null,
)

@JsonClass(generateAdapter = true)
data class MediaListCollectionWrapper(val MediaListCollection: MediaListCollectionDto? = null)

@JsonClass(generateAdapter = true)
data class SaveEntryWrapper(val SaveMediaListEntry: MediaListEntryDto? = null)

@JsonClass(generateAdapter = true)
data class DeleteEntryWrapper(val DeleteMediaListEntry: DeleteResultDto? = null)

@JsonClass(generateAdapter = true)
data class DeleteResultDto(val deleted: Boolean? = null)

@JsonClass(generateAdapter = true)
data class MediaPage(
  val pageInfo: PageInfoDto? = null,
  val media: List<MediaDto>? = null,
)

@JsonClass(generateAdapter = true)
data class AiringPage(val airingSchedules: List<AiringScheduleDto>? = null)

@JsonClass(generateAdapter = true)
data class ActivityPage(val activities: List<ActivityDto>? = null)

@JsonClass(generateAdapter = true)
data class ThreadPage(val threads: List<ThreadDto>? = null)

@JsonClass(generateAdapter = true)
data class PageInfoDto(
  val total: Int? = null,
  val currentPage: Int? = null,
  val hasNextPage: Boolean? = null,
)

@JsonClass(generateAdapter = true)
data class MediaTitleDto(
  val romaji: String? = null,
  val english: String? = null,
  val native: String? = null,
)

@JsonClass(generateAdapter = true)
data class MediaCoverImageDto(
  val extraLarge: String? = null,
  val large: String? = null,
  val medium: String? = null,
  val color: String? = null,
)

@JsonClass(generateAdapter = true)
data class NextAiringEpisodeDto(
  val episode: Int? = null,
  val timeUntilAiring: Long? = null,
  val airingAt: Long? = null,
)

@JsonClass(generateAdapter = true)
data class FuzzyDateDto(
  val year: Int? = null,
  val month: Int? = null,
  val day: Int? = null,
)

@JsonClass(generateAdapter = true)
data class StudioConnectionDto(val nodes: List<StudioNodeDto>? = null)

@JsonClass(generateAdapter = true)
data class StudioNodeDto(
  val id: Int? = null,
  val name: String? = null,
)

@JsonClass(generateAdapter = true)
data class CharacterConnectionDto(val edges: List<CharacterEdgeDto>? = null)

@JsonClass(generateAdapter = true)
data class CharacterEdgeDto(
  val role: String? = null,
  val voiceActors: List<VoiceActorDto>? = null,
  val node: CharacterNodeDto? = null,
)

@JsonClass(generateAdapter = true)
data class VoiceActorDto(
  val id: Int? = null,
  val name: PersonNameDto? = null,
  val languageV2: String? = null,
  val image: PersonImageDto? = null,
)

@JsonClass(generateAdapter = true)
data class CharacterNodeDto(
  val id: Int? = null,
  val name: PersonNameDto? = null,
  val image: PersonImageDto? = null,
)

@JsonClass(generateAdapter = true)
data class PersonNameDto(val full: String? = null, val native: String? = null)

@JsonClass(generateAdapter = true)
data class PersonImageDto(val large: String? = null, val medium: String? = null)

@JsonClass(generateAdapter = true)
data class CharacterMediaConnectionDto(val edges: List<CharacterMediaEdgeDto>? = null)

@JsonClass(generateAdapter = true)
data class CharacterMediaEdgeDto(
  val characterRole: String? = null,
  val voiceActors: List<VoiceActorDto>? = null,
  val node: MediaDto? = null,
)

@JsonClass(generateAdapter = true)
data class CharacterDetailDto(
  val id: Int = 0,
  val name: PersonNameDto? = null,
  val image: PersonImageDto? = null,
  val description: String? = null,
  val siteUrl: String? = null,
  val media: CharacterMediaConnectionDto? = null,
)

@JsonClass(generateAdapter = true)
data class StaffCharacterMediaConnectionDto(val edges: List<StaffCharacterMediaEdgeDto>? = null)

@JsonClass(generateAdapter = true)
data class StaffCharacterMediaEdgeDto(
  val node: MediaDto? = null,
  val characters: List<CharacterNodeDto>? = null,
)

@JsonClass(generateAdapter = true)
data class StaffDetailDto(
  val id: Int = 0,
  val name: PersonNameDto? = null,
  val languageV2: String? = null,
  val image: PersonImageDto? = null,
  val description: String? = null,
  val siteUrl: String? = null,
  val characterMedia: StaffCharacterMediaConnectionDto? = null,
)

@JsonClass(generateAdapter = true)
data class StudioMediaConnectionDto(val nodes: List<MediaDto>? = null)

@JsonClass(generateAdapter = true)
data class StudioDetailDto(
  val id: Int = 0,
  val name: String = "",
  val isAnimationStudio: Boolean? = null,
  val siteUrl: String? = null,
  val media: StudioMediaConnectionDto? = null,
)

@JsonClass(generateAdapter = true)
data class RelationConnectionDto(val edges: List<RelationEdgeDto>? = null)

@JsonClass(generateAdapter = true)
data class RelationEdgeDto(
  val relationType: String? = null,
  val node: MediaDto? = null,
)

@JsonClass(generateAdapter = true)
data class RecommendationConnectionDto(val nodes: List<RecommendationNodeDto>? = null)

@JsonClass(generateAdapter = true)
data class RecommendationNodeDto(val mediaRecommendation: MediaDto? = null)

@JsonClass(generateAdapter = true)
data class TrailerDto(
  val id: String? = null,
  val site: String? = null,
)

@JsonClass(generateAdapter = true)
data class MediaTagDto(
  val id: Int? = null,
  val name: String? = null,
  val description: String? = null,
  val category: String? = null,
  val rank: Int? = null,
  val isGeneralSpoiler: Boolean? = null,
  val isMediaSpoiler: Boolean? = null,
  val isAdult: Boolean? = null,
)

@JsonClass(generateAdapter = true)
data class MediaDto(
  val id: Int = 0,
  val type: String? = null,
  val format: String? = null,
  val status: String? = null,
  val title: MediaTitleDto? = null,
  val description: String? = null,
  val coverImage: MediaCoverImageDto? = null,
  val bannerImage: String? = null,
  val averageScore: Int? = null,
  val popularity: Int? = null,
  val favourites: Int? = null,
  val episodes: Int? = null,
  val chapters: Int? = null,
  val volumes: Int? = null,
  val duration: Int? = null,
  val season: String? = null,
  val seasonYear: Int? = null,
  val genres: List<String>? = null,
  val tags: List<MediaTagDto>? = null,
  val source: String? = null,
  val nextAiringEpisode: NextAiringEpisodeDto? = null,
  val startDate: FuzzyDateDto? = null,
  val endDate: FuzzyDateDto? = null,
  val studios: StudioConnectionDto? = null,
  val characters: CharacterConnectionDto? = null,
  val relations: RelationConnectionDto? = null,
  val recommendations: RecommendationConnectionDto? = null,
  val trailer: TrailerDto? = null,
  val siteUrl: String? = null,
  val countryOfOrigin: String? = null,
  val isAdult: Boolean? = null,
  val externalLinks: List<ExternalLinkDto>? = null,
)

@JsonClass(generateAdapter = true)
data class ExternalLinkDto(
  val id: Int = 0,
  val url: String? = null,
  val site: String? = null,
  val type: String? = null,
  val color: String? = null,
  val language: String? = null,
)

@JsonClass(generateAdapter = true)
data class AiringScheduleDto(
  val id: Int = 0,
  val airingAt: Long = 0L,
  val timeUntilAiring: Long = 0L,
  val episode: Int = 0,
  val media: MediaDto? = null,
)

@JsonClass(generateAdapter = true)
data class ActivityUserDto(
  val name: String? = null,
  val avatar: PersonImageDto? = null,
)

@JsonClass(generateAdapter = true)
data class ActivityDto(
  val id: Int = 0,
  val type: String? = null,
  val status: String? = null,
  val progress: String? = null,
  val text: String? = null,
  val createdAt: Long = 0L,
  val likeCount: Int? = null,
  val replyCount: Int? = null,
  val user: ActivityUserDto? = null,
  val media: MediaDto? = null,
)

@JsonClass(generateAdapter = true)
data class ThreadCategoryDto(
  val name: String? = null,
)

@JsonClass(generateAdapter = true)
data class ThreadDto(
  val id: Int = 0,
  val title: String? = null,
  val viewCount: Int? = null,
  val replyCount: Int? = null,
  val repliedAt: Long? = null,
  val createdAt: Long? = null,
  val siteUrl: String? = null,
  val user: ActivityUserDto? = null,
  val categories: List<ThreadCategoryDto>? = null,
)

@JsonClass(generateAdapter = true)
data class UserOptionsDto(
  val titleLanguage: String? = null,
  val airingNotifications: Boolean? = null,
  val profileColor: String? = null,
  val activityMergeTime: Int? = null,
  val staffNameLanguage: String? = null,
  val restrictMessagesToFollowing: Boolean? = null,
  val timezone: String? = null,
)

@JsonClass(generateAdapter = true)
data class MediaListTypeOptionsDto(
  val sectionOrder: List<String>? = null,
  val splitCompletedSectionByFormat: Boolean? = null,
  val customLists: List<String>? = null,
)

@JsonClass(generateAdapter = true)
data class MediaListOptionsDto(
  val scoreFormat: String? = null,
  val rowOrder: String? = null,
  val animeList: MediaListTypeOptionsDto? = null,
  val mangaList: MediaListTypeOptionsDto? = null,
)

@JsonClass(generateAdapter = true)
data class AniListUserDto(
  val id: Int = 0,
  val name: String = "",
  val about: String? = null,
  val avatar: PersonImageDto? = null,
  val bannerImage: String? = null,
  val siteUrl: String? = null,
  val isFollowing: Boolean? = null,
  val isFollower: Boolean? = null,
  val createdAt: Long? = null,
  val options: UserOptionsDto? = null,
  val mediaListOptions: MediaListOptionsDto? = null,
  val statistics: UserStatisticsDto? = null,
  val favourites: UserFavouritesDto? = null,
)

@JsonClass(generateAdapter = true)
data class UserFavouritesDto(
  val anime: UserFavouriteMediaConnectionDto? = null,
  val manga: UserFavouriteMediaConnectionDto? = null,
  val characters: UserFavouriteCharactersConnectionDto? = null,
  val staff: UserFavouriteStaffConnectionDto? = null,
  val studios: StudioConnectionDto? = null,
)

@JsonClass(generateAdapter = true)
data class UserFavouriteMediaConnectionDto(val nodes: List<MediaDto>? = null)

@JsonClass(generateAdapter = true)
data class UserFavouriteCharactersConnectionDto(val nodes: List<CharacterNodeDto>? = null)

@JsonClass(generateAdapter = true)
data class UserFavouriteStaffConnectionDto(val nodes: List<VoiceActorDto>? = null)

@JsonClass(generateAdapter = true)
data class UserStatisticsDto(
  val anime: UserFormatStatsDto? = null,
  val manga: UserFormatStatsDto? = null,
)

@JsonClass(generateAdapter = true)
data class UserFormatStatsDto(
  val count: Int? = null,
  val episodesWatched: Int? = null,
  val chaptersRead: Int? = null,
  val volumesRead: Int? = null,
  val meanScore: Double? = null,
  val minutesWatched: Int? = null,
  val genres: List<UserGenreStatDto>? = null,
  val statuses: List<UserStatusStatDto>? = null,
)

@JsonClass(generateAdapter = true)
data class UserGenreStatDto(
  val genre: String? = null,
  val count: Int? = null,
  val meanScore: Double? = null,
)

@JsonClass(generateAdapter = true)
data class UserStatusStatDto(
  val status: String? = null,
  val count: Int? = null,
)

@JsonClass(generateAdapter = true)
data class MediaListCollectionDto(val lists: List<MediaListGroupDto>? = null)

@JsonClass(generateAdapter = true)
data class MediaListGroupDto(
  val name: String? = null,
  val isCustomList: Boolean? = null,
  val entries: List<MediaListEntryDto>? = null,
)

@JsonClass(generateAdapter = true)
data class MediaListEntryDto(
  val id: Int = 0,
  val mediaId: Int = 0,
  val status: String? = null,
  val score: Double? = null,
  val progress: Int = 0,
  val notes: String? = null,
  val updatedAt: Long? = null,
  val createdAt: Long? = null,
  val repeat: Int? = null,
  @Json(name = "private") val isPrivate: Boolean? = null,
  val startedAt: FuzzyDateDto? = null,
  val completedAt: FuzzyDateDto? = null,
  val media: MediaDto? = null,
)

// Domain models

enum class LibraryStatus(val apiValue: String, val label: String) {
  CURRENT("CURRENT", "Current"),
  REPEATING("REPEATING", "Rewatching"),
  PLANNING("PLANNING", "Planning"),
  COMPLETED("COMPLETED", "Completed"),
  PAUSED("PAUSED", "Paused"),
  DROPPED("DROPPED", "Dropped");

  fun displayLabel(mediaType: String): String = when (this) {
    CURRENT -> if (mediaType.equals("MANGA", ignoreCase = true)) "Reading" else "Watching"
    REPEATING -> if (mediaType.equals("MANGA", ignoreCase = true)) "Rereading" else "Rewatching"
    PLANNING -> "Plan to ${if (mediaType.equals("MANGA", ignoreCase = true)) "read" else "watch"}"
    COMPLETED -> "Completed"
    PAUSED -> "Paused"
    DROPPED -> "Dropped"
  }

  companion object {
    fun fromApi(value: String?): LibraryStatus =
      entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) } ?: PLANNING
  }
}

@Entity(tableName = "library_entries")
data class LocalLibraryEntry(
  @PrimaryKey val mediaId: Int,
  val aniListEntryId: Int? = null,
  val mediaType: String = "ANIME",
  val format: String = "",
  val titleEnglish: String? = null,
  val titleRomaji: String? = null,
  val titleNative: String? = null,
  val coverUrl: String? = null,
  val bannerUrl: String? = null,
  val accentHex: String? = null,
  val status: String = LibraryStatus.PLANNING.apiValue,
  val progress: Int = 0,
  val totalCount: Int? = null,
  val score: Float = 0f,
  val averageScore: Int? = null,
  val isFavorite: Boolean = false,
  val isPrivate: Boolean = false,
  val notes: String = "",
  val updatedAt: Long = System.currentTimeMillis(),
  val mediaStatus: String = "",
  val countryOfOrigin: String = "",
  val genresCsv: String = "",
  val seasonYear: Int? = null,
  val popularity: Int? = null,
  val customListNames: String = "",
  val createdAt: Long = 0L,
  val startedAtDate: Int = 0,
  val completedAtDate: Int = 0,
  val releaseDateInt: Int = 0,
) {
  fun displayTitle(language: MetroTitleLanguage): String = resolveMediaTitle(
    english = titleEnglish,
    romaji = titleRomaji,
    native = titleNative,
    language = language,
  )

  fun statusEnum(): LibraryStatus = LibraryStatus.fromApi(status)

  fun genresList(): List<String> = genresCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

  fun customLists(): List<String> = customListNames.split("|").map { it.trim() }.filter { it.isNotEmpty() }
}

fun FuzzyDateDto?.toComparableDateInt(): Int {
  if (this == null) return 0
  val y = year ?: 0
  if (y <= 0) return 0
  val m = (month ?: 0).coerceIn(0, 12)
  val d = (day ?: 0).coerceIn(0, 31)
  return y * 10000 + m * 100 + d
}

fun resolveMediaTitle(
  english: String?,
  romaji: String?,
  native: String?,
  language: MetroTitleLanguage,
): String = when (language) {
  MetroTitleLanguage.ENGLISH -> english?.takeIf { it.isNotBlank() }
    ?: romaji?.takeIf { it.isNotBlank() }
    ?: native?.takeIf { it.isNotBlank() }
    ?: "Untitled"
  MetroTitleLanguage.ROMAJI -> romaji?.takeIf { it.isNotBlank() }
    ?: english?.takeIf { it.isNotBlank() }
    ?: native?.takeIf { it.isNotBlank() }
    ?: "Untitled"
  MetroTitleLanguage.NATIVE -> native?.takeIf { it.isNotBlank() }
    ?: romaji?.takeIf { it.isNotBlank() }
    ?: english?.takeIf { it.isNotBlank() }
    ?: "Untitled"
}

fun MediaDto.displayTitle(language: MetroTitleLanguage): String = resolveMediaTitle(
  english = title?.english,
  romaji = title?.romaji,
  native = title?.native,
  language = language,
)

fun MediaDto.bestCoverUrl(): String? = coverImage?.extraLarge ?: coverImage?.large ?: coverImage?.medium

fun MediaDto.totalUnits(): Int? = if (type.equals("MANGA", ignoreCase = true)) chapters else episodes

fun stripHtml(raw: String?, keepSpoilers: Boolean = true): String {
  if (raw.isNullOrBlank()) return "No synopsis available."
  var text = raw
  if (!keepSpoilers) {
    text = text.replace(Regex("~![\\s\\S]*?!~"), "")
  }
  return text
    .replace(Regex("~!\\s*"), "")
    .replace(Regex("\\s*!~"), "")
    .replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
    .replace(Regex("</p>", RegexOption.IGNORE_CASE), "\n\n")
    .replace(Regex("<[^>]+>"), "")
    // AniList media embeds
    .replace(Regex("img\\d*\\([^)]*\\)", RegexOption.IGNORE_CASE), "")
    .replace(Regex("youtube\\([^)]*\\)", RegexOption.IGNORE_CASE), "")
    .replace(Regex("webm\\([^)]*\\)", RegexOption.IGNORE_CASE), "")
    // Markdown links: [label](url) -> label (supports nested newlines inside URLs/text)
    .replace(Regex("\\[([^\\]]+)]\\(\\s*https?://[^)\\s]+(?:\\s+[^)]*)?\\)"), "$1")
    .replace(Regex("\\[([^\\]]+)]\\(([^)]+)\\)"), "$1")
    // Markdown headings, bold, italic, strikethrough
    .replace(Regex("(?m)^#{1,6}\\s+"), "")
    .replace(Regex("\\*\\*([^*]+)\\*\\*"), "$1")
    .replace(Regex("__([^_]+)__"), "$1")
    .replace(Regex("~~([^~]+)~~"), "$1")
    .replace(Regex("(?<!\\w)\\*([^*\n]+)\\*(?!\\w)"), "$1")
    .replace(Regex("(?<!\\w)_([^_\n]+)_(?!\\w)"), "$1")
    // Clean stray markdown bullets into typographic dot
    .replace(Regex("(?m)^\\s*-\\s+"), "• ")
    // HTML entities
    .replace("&amp;", "&")
    .replace("&quot;", "\"")
    .replace("&#039;", "'")
    .replace("&rsquo;", "’")
    .replace("&lsquo;", "‘")
    .replace("&mdash;", "—")
    .replace("&ndash;", "–")
    .replace("&hellip;", "…")
    .replace(Regex("[ \t]+"), " ")
    .replace(Regex("(?m)^ +"), "")
    .replace(Regex("(?m) +$"), "")
    .replace(Regex("\n{3,}"), "\n\n")
    .trim()
}

fun hasAniListSpoilers(raw: String?): Boolean =
  raw != null && Regex("~![\\s\\S]*?!~").containsMatchIn(raw)

fun splitAniListBio(raw: String?): Pair<String, List<String>> {
  if (raw.isNullOrBlank()) return "" to emptyList()
  val spoilerRegex = Regex("~!(.*?)!~", RegexOption.DOT_MATCHES_ALL)
  val spoilers = spoilerRegex.findAll(raw)
    .map { stripHtml(it.groupValues[1], keepSpoilers = true) }
    .filter { it.isNotBlank() }
    .toList()
  val main = stripHtml(raw.replace(spoilerRegex, ""), keepSpoilers = false)
  return main to spoilers
}

fun formatCountdown(seconds: Long): String {
  if (seconds <= 0L) return "aired"
  val days = seconds / 86400
  val hours = (seconds % 86400) / 3600
  val minutes = (seconds % 3600) / 60
  return when {
    days > 0 -> "${days}d ${hours}h"
    hours > 0 -> "${hours}h ${minutes}m"
    else -> "${minutes.coerceAtLeast(1)}m"
  }
}

fun formatEnumLabel(value: String?): String {
  if (value.isNullOrBlank()) return ""
  return when (value.uppercase()) {
    "TV" -> "TV"
    "TV_SHORT" -> "TV Short"
    "OVA" -> "OVA"
    "ONA" -> "ONA"
    "MOVIE" -> "Movie"
    "SPECIAL" -> "Special"
    "LIGHT_NOVEL" -> "Light Novel"
    "ONE_SHOT" -> "One-shot"
    "NOT_YET_RELEASED" -> "Upcoming"
    "RELEASING" -> "Airing"
    else -> value.lowercase().replace("_", " ").replaceFirstChar { it.uppercase() }
  }
}
