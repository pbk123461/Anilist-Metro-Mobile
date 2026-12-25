package com.example.data.remote

object AnilistQueries {
  private const val MEDIA_CARD_FIELDS = """
    id
    type
    format
    status
    title {
      romaji
      english
      native
    }
    coverImage {
      extraLarge
      large
      medium
      color
    }
    bannerImage
    averageScore
    popularity
    episodes
    chapters
    season
    seasonYear
    countryOfOrigin
    isAdult
    startDate { year month day }
    genres
    nextAiringEpisode {
      episode
      timeUntilAiring
      airingAt
    }
  """

  const val HOME_DISCOVERY = """
    query HomeDiscovery(${'$'}season: MediaSeason, ${'$'}seasonYear: Int) {
      trendingAnime: Page(page: 1, perPage: 16) {
        media(type: ANIME, sort: TRENDING_DESC, isAdult: false) {
          $MEDIA_CARD_FIELDS
        }
      }
      seasonalAnime: Page(page: 1, perPage: 18) {
        media(type: ANIME, season: ${'$'}season, seasonYear: ${'$'}seasonYear, sort: POPULARITY_DESC, isAdult: false) {
          $MEDIA_CARD_FIELDS
        }
      }
      topAnime: Page(page: 1, perPage: 18) {
        media(type: ANIME, sort: SCORE_DESC, isAdult: false) {
          $MEDIA_CARD_FIELDS
        }
      }
      trendingManga: Page(page: 1, perPage: 18) {
        media(type: MANGA, sort: TRENDING_DESC, isAdult: false) {
          $MEDIA_CARD_FIELDS
        }
      }
    }
  """

  const val SEARCH_MEDIA = """
    query SearchMedia(
      ${'$'}search: String,
      ${'$'}type: MediaType,
      ${'$'}genre: String,
      ${'$'}tag: String,
      ${'$'}sort: [MediaSort],
      ${'$'}page: Int
    ) {
      Page(page: ${'$'}page, perPage: 24) {
        pageInfo {
          total
          currentPage
          hasNextPage
        }
        media(
          search: ${'$'}search,
          type: ${'$'}type,
          genre: ${'$'}genre,
          tag: ${'$'}tag,
          sort: ${'$'}sort,
          isAdult: false
        ) {
          $MEDIA_CARD_FIELDS
        }
      }
    }
  """

  const val MEDIA_DETAIL = """
    query MediaDetail(${'$'}id: Int!) {
      Media(id: ${'$'}id, isAdult: false) {
        $MEDIA_CARD_FIELDS
        description(asHtml: false)
        favourites
        volumes
        duration
        source
        siteUrl
        endDate { year month day }
        trailer { id site }
        externalLinks {
          id
          url
          site
          type
          color
          language
        }
        studios(isMain: true) {
          nodes { id name }
        }
        tags {
          id
          name
          description
          category
          rank
          isGeneralSpoiler
          isMediaSpoiler
          isAdult
        }
        characters(sort: [ROLE, FAVOURITES_DESC], page: 1, perPage: 12) {
          edges {
            role
            voiceActors(sort: [RELEVANCE, ID]) {
              id
              name { full }
              languageV2
              image { large medium }
            }
            node {
              id
              name { full }
              image { large medium }
            }
          }
        }
        relations {
          edges {
            relationType
            node {
              id
              type
              format
              isAdult
              genres
              title { romaji english native }
              coverImage { large medium color }
              averageScore
            }
          }
        }
        recommendations(sort: [RATING_DESC], page: 1, perPage: 10) {
          nodes {
            mediaRecommendation {
              id
              type
              format
              isAdult
              genres
              title { romaji english native }
              coverImage { large medium color }
              averageScore
            }
          }
        }
      }
    }
  """

  const val AIRING_SCHEDULE = """
    query AiringSchedule(${'$'}start: Int!, ${'$'}end: Int!) {
      Page(page: 1, perPage: 50) {
        airingSchedules(airingAt_greater: ${'$'}start, airingAt_lesser: ${'$'}end, sort: TIME) {
          id
          airingAt
          timeUntilAiring
          episode
          media {
            $MEDIA_CARD_FIELDS
          }
        }
      }
    }
  """

  const val NEXT_AIRING_FOR_MEDIA = """
    query NextAiringForMedia(${'$'}mediaIds: [Int!], ${'$'}now: Int!) {
      Page(page: 1, perPage: 10) {
        airingSchedules(mediaId_in: ${'$'}mediaIds, airingAt_greater: ${'$'}now, sort: TIME) {
          id
          airingAt
          timeUntilAiring
          episode
          media {
            $MEDIA_CARD_FIELDS
          }
        }
      }
    }
  """

  const val COMMUNITY_ACTIVITY = """
    query CommunityActivity {
      Page(page: 1, perPage: 25) {
        activities(sort: ID_DESC, isFollowing: false) {
          ... on ListActivity {
            id
            type
            status
            progress
            createdAt
            likeCount
            replyCount
            user {
              name
              avatar { large medium }
            }
            media {
              id
              type
              format
              isAdult
              genres
              title { romaji english native }
              coverImage { large medium color }
              averageScore
            }
          }
          ... on TextActivity {
            id
            type
            text(asHtml: false)
            createdAt
            likeCount
            replyCount
            user {
              name
              avatar { large medium }
            }
          }
        }
      }
    }
  """

  const val FRIENDS_ACTIVITY = """
    query FriendsActivity {
      Page(page: 1, perPage: 25) {
        activities(sort: ID_DESC, isFollowing: true) {
          ... on ListActivity {
            id
            type
            status
            progress
            createdAt
            likeCount
            replyCount
            user {
              name
              avatar { large medium }
            }
            media {
              id
              type
              format
              isAdult
              genres
              title { romaji english native }
              coverImage { large medium color }
              averageScore
            }
          }
          ... on TextActivity {
            id
            type
            text(asHtml: false)
            createdAt
            likeCount
            replyCount
            user {
              name
              avatar { large medium }
            }
          }
        }
      }
    }
  """

  const val MEDIA_FRIENDS = """
    query MediaFriends(${'$'}mediaId: Int!) {
      Page(page: 1, perPage: 30) {
        mediaList(mediaId: ${'$'}mediaId, isFollowing: true, sort: UPDATED_TIME_DESC) {
          id
          status
          progress
          score(format: POINT_10_DECIMAL)
          user {
            name
            avatar { large medium }
          }
        }
      }
    }
  """

  const val MEDIA_THREADS = """
    query MediaThreads(${'$'}mediaId: Int!) {
      Page(page: 1, perPage: 20) {
        threads(mediaCategoryId: ${'$'}mediaId, sort: REPLIED_AT_DESC) {
          id
          title
          viewCount
          replyCount
          repliedAt
          createdAt
          siteUrl
          user {
            name
            avatar { large medium }
          }
          categories {
            name
          }
        }
      }
    }
  """

  const val FORUM_THREADS = """
    query ForumThreads {
      Page(page: 1, perPage: 25) {
        threads(sort: REPLIED_AT_DESC) {
          id
          title
          viewCount
          replyCount
          repliedAt
          createdAt
          siteUrl
          user {
            name
            avatar { large medium }
          }
          categories {
            name
          }
        }
      }
    }
  """

  const val VIEWER_PROFILE = """
    query ViewerProfile {
      Viewer {
        id
        name
        about(asHtml: false)
        avatar { large medium }
        bannerImage
        options {
          titleLanguage
          airingNotifications
          profileColor
          activityMergeTime
          staffNameLanguage
          restrictMessagesToFollowing
          timezone
        }
        mediaListOptions {
          scoreFormat
          rowOrder
          animeList { sectionOrder splitCompletedSectionByFormat customLists }
          mangaList { sectionOrder splitCompletedSectionByFormat customLists }
        }
        statistics {
          anime { count episodesWatched meanScore minutesWatched }
          manga { count chaptersRead meanScore }
        }
      }
    }
  """

  const val UPDATE_USER = """
    mutation UpdateUser(
      ${'$'}about: String,
      ${'$'}titleLanguage: UserTitleLanguage,
      ${'$'}airingNotifications: Boolean,
      ${'$'}profileColor: String,
      ${'$'}activityMergeTime: Int,
      ${'$'}staffNameLanguage: UserStaffNameLanguage,
      ${'$'}restrictMessagesToFollowing: Boolean,
      ${'$'}timezone: String,
      ${'$'}scoreFormat: ScoreFormat,
      ${'$'}rowOrder: String,
      ${'$'}animeListOptions: MediaListOptionsInput,
      ${'$'}mangaListOptions: MediaListOptionsInput
    ) {
      UpdateUser(
        about: ${'$'}about,
        titleLanguage: ${'$'}titleLanguage,
        airingNotifications: ${'$'}airingNotifications,
        profileColor: ${'$'}profileColor,
        activityMergeTime: ${'$'}activityMergeTime,
        staffNameLanguage: ${'$'}staffNameLanguage,
        restrictMessagesToFollowing: ${'$'}restrictMessagesToFollowing,
        timezone: ${'$'}timezone,
        scoreFormat: ${'$'}scoreFormat,
        rowOrder: ${'$'}rowOrder,
        animeListOptions: ${'$'}animeListOptions,
        mangaListOptions: ${'$'}mangaListOptions
      ) {
        id
        name
        about(asHtml: false)
        avatar { large medium }
        bannerImage
        options {
          titleLanguage
          airingNotifications
          profileColor
          activityMergeTime
          staffNameLanguage
          restrictMessagesToFollowing
          timezone
        }
        mediaListOptions {
          scoreFormat
          rowOrder
          animeList { sectionOrder splitCompletedSectionByFormat customLists }
          mangaList { sectionOrder splitCompletedSectionByFormat customLists }
        }
        statistics {
          anime { count episodesWatched meanScore minutesWatched }
          manga { count chaptersRead meanScore }
        }
      }
    }
  """

  const val PUBLIC_USER_PROFILE = """
    query PublicUserProfile(${'$'}name: String!) {
      User(name: ${'$'}name) {
        id
        name
        about(asHtml: false)
        avatar { large medium }
        bannerImage
        siteUrl
        statistics {
          anime { count episodesWatched meanScore minutesWatched }
          manga { count chaptersRead meanScore }
        }
      }
    }
  """

  const val USER_PROFILE_DETAIL = """
    query UserProfileDetail(${'$'}name: String!) {
      User(name: ${'$'}name) {
        id
        name
        about(asHtml: false)
        avatar { large medium }
        bannerImage
        siteUrl
        isFollowing
        isFollower
        createdAt
        options {
          profileColor
        }
        statistics {
          anime {
            count
            episodesWatched
            meanScore
            minutesWatched
            genres(limit: 6, sort: COUNT_DESC) {
              genre
              count
              meanScore
            }
            statuses {
              status
              count
            }
          }
          manga {
            count
            chaptersRead
            volumesRead
            meanScore
            genres(limit: 6, sort: COUNT_DESC) {
              genre
              count
              meanScore
            }
            statuses {
              status
              count
            }
          }
        }
        favourites {
          anime(perPage: 12) {
            nodes {
              id
              type
              format
              isAdult
              title { romaji english native }
              coverImage { large medium color }
              averageScore
            }
          }
          manga(perPage: 12) {
            nodes {
              id
              type
              format
              isAdult
              title { romaji english native }
              coverImage { large medium color }
              averageScore
            }
          }
          characters(perPage: 12) {
            nodes {
              id
              name { full }
              image { large medium }
            }
          }
          staff(perPage: 12) {
            nodes {
              id
              name { full }
              image { large medium }
            }
          }
          studios(perPage: 12) {
            nodes {
              id
              name
            }
          }
        }
      }
    }
  """

  const val USER_ACTIVITY = """
    query UserActivity(${'$'}userId: Int!) {
      Page(page: 1, perPage: 20) {
        activities(userId: ${'$'}userId, sort: ID_DESC) {
          ... on ListActivity {
            id
            type
            status
            progress
            createdAt
            likeCount
            replyCount
            user {
              name
              avatar { large medium }
            }
            media {
              id
              type
              format
              isAdult
              title { romaji english native }
              coverImage { large medium color }
              averageScore
            }
          }
          ... on TextActivity {
            id
            type
            text(asHtml: false)
            createdAt
            likeCount
            replyCount
            user {
              name
              avatar { large medium }
            }
          }
        }
      }
    }
  """

  const val USER_FOLLOWING = """
    query UserFollowing(${'$'}userId: Int!) {
      Page(page: 1, perPage: 30) {
        following(userId: ${'$'}userId, sort: USERNAME) {
          id
          name
          avatar { large medium }
        }
      }
    }
  """

  const val USER_FOLLOWERS = """
    query UserFollowers(${'$'}userId: Int!) {
      Page(page: 1, perPage: 30) {
        followers(userId: ${'$'}userId, sort: USERNAME) {
          id
          name
          avatar { large medium }
        }
      }
    }
  """

  const val SEARCH_USERS = """
    query SearchUsers(${'$'}search: String!) {
      Page(page: 1, perPage: 20) {
        users(search: ${'$'}search, sort: SEARCH_MATCH) {
          id
          name
          about(asHtml: false)
          avatar { large medium }
          bannerImage
          statistics {
            anime { count episodesWatched }
            manga { count chaptersRead }
          }
        }
      }
    }
  """

  const val TOGGLE_FOLLOW = """
    mutation ToggleFollow(${'$'}userId: Int!) {
      ToggleFollow(userId: ${'$'}userId) {
        id
        name
        isFollowing
      }
    }
  """

  const val USER_MEDIA_LIST = """
    query UserMediaList(${'$'}userName: String!, ${'$'}type: MediaType!) {
      MediaListCollection(userName: ${'$'}userName, type: ${'$'}type) {
        lists {
          name
          isCustomList
          entries {
            id
            mediaId
            status
            score(format: POINT_10_DECIMAL)
            progress
            notes
            updatedAt
            createdAt
            repeat
            private
            startedAt { year month day }
            completedAt { year month day }
            media {
              $MEDIA_CARD_FIELDS
            }
          }
        }
      }
    }
  """

  const val SAVE_MEDIA_LIST_ENTRY = """
    mutation SaveMediaListEntry(
      ${'$'}mediaId: Int!,
      ${'$'}status: MediaListStatus,
      ${'$'}progress: Int,
      ${'$'}score: Float,
      ${'$'}notes: String,
      ${'$'}private: Boolean,
      ${'$'}customLists: [String]
    ) {
      SaveMediaListEntry(
        mediaId: ${'$'}mediaId,
        status: ${'$'}status,
        progress: ${'$'}progress,
        score: ${'$'}score,
        notes: ${'$'}notes,
        private: ${'$'}private,
        customLists: ${'$'}customLists
      ) {
        id
        mediaId
        status
        progress
        score(format: POINT_10_DECIMAL)
        notes
        private
        updatedAt
      }
    }
  """

  const val DELETE_MEDIA_LIST_ENTRY = """
    mutation DeleteMediaListEntry(${'$'}id: Int!) {
      DeleteMediaListEntry(id: ${'$'}id) {
        deleted
      }
    }
  """

  const val CHARACTER_DETAIL = """
    query CharacterDetail(${'$'}id: Int!) {
      Character(id: ${'$'}id) {
        id
        name { full native }
        image { large medium }
        description(asHtml: false)
        siteUrl
        media(sort: [POPULARITY_DESC], page: 1, perPage: 12) {
          edges {
            characterRole
            voiceActors(sort: [RELEVANCE, ID]) {
              id
              name { full }
              languageV2
              image { large medium }
            }
            node {
              id
              type
              format
              isAdult
              title { romaji english native }
              coverImage { large medium color }
              averageScore
            }
          }
        }
      }
    }
  """

  const val STAFF_DETAIL = """
    query StaffDetail(${'$'}id: Int!) {
      Staff(id: ${'$'}id) {
        id
        name { full native }
        languageV2
        image { large medium }
        description(asHtml: false)
        siteUrl
        characterMedia(sort: [POPULARITY_DESC], page: 1, perPage: 12) {
          edges {
            node {
              id
              type
              format
              isAdult
              title { romaji english native }
              coverImage { large medium color }
              averageScore
            }
            characters {
              id
              name { full }
              image { large medium }
            }
          }
        }
      }
    }
  """

  const val STUDIO_DETAIL = """
    query StudioDetail(${'$'}id: Int!) {
      Studio(id: ${'$'}id) {
        id
        name
        isAnimationStudio
        siteUrl
        media(sort: [POPULARITY_DESC], page: 1, perPage: 18, isMain: true) {
          nodes {
            id
            type
            format
            isAdult
            title { romaji english native }
            coverImage { large medium color }
            averageScore
          }
        }
      }
    }
  """
}
