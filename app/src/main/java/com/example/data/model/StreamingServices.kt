package com.example.data.model

import androidx.compose.ui.graphics.Color

/**
 * Official legal streaming services supported on AniList.
 */
enum class StreamingService(
  val displayName: String,
  val monogram: String,
  val brandColorHex: Long,
  private val matchTokens: List<String>,
  val isFree: Boolean = false,
) {
  CRUNCHYROLL(
    displayName = "Crunchyroll",
    monogram = "CR",
    brandColorHex = 0xFFF47521,
    matchTokens = listOf("crunchyroll"),
  ),
  NETFLIX(
    displayName = "Netflix",
    monogram = "NF",
    brandColorHex = 0xFFE50914,
    matchTokens = listOf("netflix"),
  ),
  HIDIVE(
    displayName = "HIDIVE",
    monogram = "HD",
    brandColorHex = 0xFF00AEF0,
    matchTokens = listOf("hidive"),
  ),
  HULU(
    displayName = "Hulu",
    monogram = "HU",
    brandColorHex = 0xFF1CE783,
    matchTokens = listOf("hulu"),
  ),
  DISNEY_PLUS(
    displayName = "Disney+",
    monogram = "D+",
    brandColorHex = 0xFF113CCF,
    matchTokens = listOf("disney plus", "disney+"),
  ),
  PRIME_VIDEO(
    displayName = "Prime Video",
    monogram = "PV",
    brandColorHex = 0xFF00A8E1,
    matchTokens = listOf("amazon prime video", "prime video", "amazon"),
  ),
  MAX(
    displayName = "Max",
    monogram = "MX",
    brandColorHex = 0xFF002BE7,
    matchTokens = listOf("hbo max", "max"),
  ),
  BILIBILI(
    displayName = "Bilibili",
    monogram = "BL",
    brandColorHex = 0xFF00A1D6,
    matchTokens = listOf("bilibili"),
    isFree = true,
  ),
  YOUTUBE(
    displayName = "YouTube",
    monogram = "YT",
    brandColorHex = 0xFFFF0000,
    matchTokens = listOf("youtube", "muse asia", "ani-one"),
    isFree = true,
  ),
  APPLE_TV(
    displayName = "Apple TV",
    monogram = "TV",
    brandColorHex = 0xFF6E6E73,
    matchTokens = listOf("apple tv"),
  ),
  TUBI(
    displayName = "Tubi",
    monogram = "TB",
    brandColorHex = 0xFFFA382F,
    matchTokens = listOf("tubi"),
    isFree = true,
  ),
  PLUTO_TV(
    displayName = "Pluto TV",
    monogram = "PL",
    brandColorHex = 0xFFFFE200,
    matchTokens = listOf("pluto tv", "pluto"),
    isFree = true,
  );

  val brandColor: Color
    get() = Color(brandColorHex)

  companion object {
    val defaultFreeServices: Set<StreamingService>
      get() = entries.filter { it.isFree }.toSet()
    fun matchSite(siteName: String?): StreamingService? {
      val norm = siteName?.trim()?.lowercase().orEmpty()
      if (norm.isEmpty()) return null
      return entries.firstOrNull { service ->
        service.matchTokens.any { token ->
          if (token == "max") {
            norm == "max" || norm == "hbo max"
          } else {
            norm.contains(token)
          }
        }
      }
    }

    fun serialize(services: Set<StreamingService>): String =
      entries.filter { it in services }.joinToString(",") { it.name }

    fun deserialize(raw: String?): Set<StreamingService> {
      if (raw.isNullOrBlank()) return emptySet()
      val byName = entries.associateBy { it.name }
      return raw.split(",")
        .mapNotNull { byName[it.trim().uppercase()] }
        .toSet()
    }
  }
}
