package com.example.data.model

import org.json.JSONArray
import org.json.JSONObject

/**
 * Saved AniList account profile for multi-user switching on this device.
 */
data class SavedAccount(
  val username: String,
  val accessToken: String = "",
  val avatarUrl: String? = null,
  val lastUsedAt: Long = System.currentTimeMillis(),
) {
  val isSignedIn: Boolean get() = accessToken.isNotBlank()

  companion object {
    fun serialize(list: List<SavedAccount>): String {
      val arr = JSONArray()
      list.forEach { acc ->
        arr.put(
          JSONObject()
            .put("username", acc.username)
            .put("accessToken", acc.accessToken)
            .put("avatarUrl", acc.avatarUrl ?: "")
            .put("lastUsedAt", acc.lastUsedAt),
        )
      }
      return arr.toString()
    }

    fun deserialize(raw: String): List<SavedAccount> {
      if (raw.isBlank()) return emptyList()
      return runCatching {
        val arr = JSONArray(raw)
        buildList {
          for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val name = obj.optString("username").trim()
            if (name.isEmpty()) continue
            add(
              SavedAccount(
                username = name,
                accessToken = obj.optString("accessToken").trim(),
                avatarUrl = obj.optString("avatarUrl").trim().ifEmpty { null },
                lastUsedAt = obj.optLong("lastUsedAt", 0L),
              ),
            )
          }
        }
      }.getOrDefault(emptyList())
    }
  }
}

/**
 * Locally followed AniList user for offline follow feeds without needing an account.
 */
data class OfflineFollowUser(
  val userId: Int,
  val username: String,
  val avatarUrl: String? = null,
  val addedAt: Long = System.currentTimeMillis(),
) {
  companion object {
    fun serialize(list: List<OfflineFollowUser>): String {
      val arr = JSONArray()
      list.forEach { u ->
        arr.put(
          JSONObject()
            .put("userId", u.userId)
            .put("username", u.username)
            .put("avatarUrl", u.avatarUrl ?: "")
            .put("addedAt", u.addedAt),
        )
      }
      return arr.toString()
    }

    fun deserialize(raw: String): List<OfflineFollowUser> {
      if (raw.isBlank()) return emptyList()
      return runCatching {
        val arr = JSONArray(raw)
        buildList {
          for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optInt("userId", 0)
            val name = obj.optString("username").trim()
            if (id <= 0 || name.isEmpty()) continue
            add(
              OfflineFollowUser(
                userId = id,
                username = name,
                avatarUrl = obj.optString("avatarUrl").trim().ifEmpty { null },
                addedAt = obj.optLong("addedAt", 0L),
              ),
            )
          }
        }
      }.getOrDefault(emptyList())
    }
  }
}

/**
 * Helper for serializing user-created offline custom list names.
 */
object OfflineCustomListsCodec {
  fun serialize(names: List<String>): String {
    val arr = JSONArray()
    names.map { it.trim() }.filter { it.isNotEmpty() }.distinct().forEach { arr.put(it) }
    return arr.toString()
  }

  fun deserialize(raw: String): List<String> {
    if (raw.isBlank()) return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val n = arr.optString(i).trim()
          if (n.isNotEmpty()) add(n)
        }
      }.distinct()
    }.getOrDefault(emptyList())
  }
}
