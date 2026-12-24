package com.example.data.remote

import com.example.data.model.ActivityPageWrapper
import com.example.data.model.AiringPageWrapper
import com.example.data.model.CharacterDetailWrapper
import com.example.data.model.DeleteEntryWrapper
import com.example.data.model.GraphQLRequest
import com.example.data.model.GraphQLResponse
import com.example.data.model.HomeDataResponse
import com.example.data.model.MediaDetailWrapper
import com.example.data.model.MediaFriendsPageWrapper
import com.example.data.model.MediaListCollectionWrapper
import com.example.data.model.PageWrapper
import com.example.data.model.SaveEntryWrapper
import com.example.data.model.StaffDetailWrapper
import com.example.data.model.StudioDetailWrapper
import com.example.data.model.ThreadPageWrapper
import com.example.data.model.FollowersPageWrapper
import com.example.data.model.FollowingPageWrapper
import com.example.data.model.ToggleFollowWrapper
import com.example.data.model.UpdateUserWrapper
import com.example.data.model.UserSearchPageWrapper
import com.example.data.model.UserWrapper
import com.example.data.model.ViewerWrapper
import com.squareup.moshi.Moshi
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST

interface AnilistApi {
  @Headers("Content-Type: application/json", "Accept: application/json")
  @POST("/")
  suspend fun homeDiscovery(
    @Body request: GraphQLRequest,
  ): GraphQLResponse<HomeDataResponse>

  @Headers("Content-Type: application/json", "Accept: application/json")
  @POST("/")
  suspend fun searchMedia(
    @Body request: GraphQLRequest,
  ): GraphQLResponse<PageWrapper>

  @Headers("Content-Type: application/json", "Accept: application/json")
  @POST("/")
  suspend fun mediaDetail(
    @Body request: GraphQLRequest,
  ): GraphQLResponse<MediaDetailWrapper>

  @Headers("Content-Type: application/json", "Accept: application/json")
  @POST("/")
  suspend fun characterDetail(
    @Body request: GraphQLRequest,
  ): GraphQLResponse<CharacterDetailWrapper>

  @Headers("Content-Type: application/json", "Accept: application/json")
  @POST("/")
  suspend fun staffDetail(
    @Body request: GraphQLRequest,
  ): GraphQLResponse<StaffDetailWrapper>

  @Headers("Content-Type: application/json", "Accept: application/json")
  @POST("/")
  suspend fun studioDetail(
    @Body request: GraphQLRequest,
  ): GraphQLResponse<StudioDetailWrapper>

  @Headers("Content-Type: application/json", "Accept: application/json")
  @POST("/")
  suspend fun airingSchedule(
    @Body request: GraphQLRequest,
  ): GraphQLResponse<AiringPageWrapper>

  @Headers("Content-Type: application/json", "Accept: application/json")
  @POST("/")
  suspend fun communityActivity(
    @Body request: GraphQLRequest,
  ): GraphQLResponse<ActivityPageWrapper>

  @Headers("Content-Type: application/json", "Accept: application/json")
  @POST("/")
  suspend fun friendsActivity(
    @Header("Authorization") authorization: String,
    @Body request: GraphQLRequest,
  ): GraphQLResponse<ActivityPageWrapper>

  @Headers("Content-Type: application/json", "Accept: application/json")
  @POST("/")
  suspend fun forumThreads(
    @Body request: GraphQLRequest,
  ): GraphQLResponse<ThreadPageWrapper>

  @Headers("Content-Type: application/json", "Accept: application/json")
  @POST("/")
  suspend fun mediaFriends(
    @Header("Authorization") authorization: String,
    @Body request: GraphQLRequest,
  ): GraphQLResponse<MediaFriendsPageWrapper>

  @Headers("Content-Type: application/json", "Accept: application/json")
  @POST("/")
  suspend fun viewerProfile(
    @Header("Authorization") authorization: String,
    @Body request: GraphQLRequest,
  ): GraphQLResponse<ViewerWrapper>

  @Headers("Content-Type: application/json", "Accept: application/json")
  @POST("/")
  suspend fun updateUser(
    @Header("Authorization") authorization: String,
    @Body request: GraphQLRequest,
  ): GraphQLResponse<UpdateUserWrapper>

  @Headers("Content-Type: application/json", "Accept: application/json")
  @POST("/")
  suspend fun publicUserProfile(
    @Body request: GraphQLRequest,
    @Header("Authorization") authorization: String? = null,
  ): GraphQLResponse<UserWrapper>

  @Headers("Content-Type: application/json", "Accept: application/json")
  @POST("/")
  suspend fun userActivity(
    @Body request: GraphQLRequest,
    @Header("Authorization") authorization: String? = null,
  ): GraphQLResponse<ActivityPageWrapper>

  @Headers("Content-Type: application/json", "Accept: application/json")
  @POST("/")
  suspend fun userFollowing(
    @Body request: GraphQLRequest,
    @Header("Authorization") authorization: String? = null,
  ): GraphQLResponse<FollowingPageWrapper>

  @Headers("Content-Type: application/json", "Accept: application/json")
  @POST("/")
  suspend fun userFollowers(
    @Body request: GraphQLRequest,
    @Header("Authorization") authorization: String? = null,
  ): GraphQLResponse<FollowersPageWrapper>

  @Headers("Content-Type: application/json", "Accept: application/json")
  @POST("/")
  suspend fun searchUsers(
    @Body request: GraphQLRequest,
  ): GraphQLResponse<UserSearchPageWrapper>

  @Headers("Content-Type: application/json", "Accept: application/json")
  @POST("/")
  suspend fun toggleFollow(
    @Header("Authorization") authorization: String,
    @Body request: GraphQLRequest,
  ): GraphQLResponse<ToggleFollowWrapper>

  @Headers("Content-Type: application/json", "Accept: application/json")
  @POST("/")
  suspend fun userMediaList(
    @Body request: GraphQLRequest,
    @Header("Authorization") authorization: String? = null,
  ): GraphQLResponse<MediaListCollectionWrapper>

  @Headers("Content-Type: application/json", "Accept: application/json")
  @POST("/")
  suspend fun saveMediaListEntry(
    @Header("Authorization") authorization: String,
    @Body request: GraphQLRequest,
  ): GraphQLResponse<SaveEntryWrapper>

  @Headers("Content-Type: application/json", "Accept: application/json")
  @POST("/")
  suspend fun deleteMediaListEntry(
    @Header("Authorization") authorization: String,
    @Body request: GraphQLRequest,
  ): GraphQLResponse<DeleteEntryWrapper>

  companion object {
    const val BASE_URL = "https://graphql.anilist.co/"

    fun create(): AnilistApi {
      val okHttp = OkHttpClient.Builder()
        .addInterceptor(AnilistRateLimitInterceptor())
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()
      val moshi = Moshi.Builder().build()
      return Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(AnilistApi::class.java)
    }
  }
}
