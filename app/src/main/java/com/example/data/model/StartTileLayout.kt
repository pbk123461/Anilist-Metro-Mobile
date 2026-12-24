package com.example.data.model

import kotlin.math.max

enum class StartTileSize(
  val label: String,
  val colSpan: Int,
  val rowSpan: Int,
) {
  COMPACT(label = "compact", colSpan = 1, rowSpan = 1),
  NORMAL(label = "normal", colSpan = 2, rowSpan = 2),
  WIDE(label = "wide", colSpan = 4, rowSpan = 2),
  LARGE(label = "large", colSpan = 4, rowSpan = 3);

  companion object {
    fun fromName(raw: String?): StartTileSize =
      entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NORMAL
  }
}

enum class StartTileType(
  val label: String,
  val defaultSize: StartTileSize,
  val defaultVisible: Boolean,
) {
  TRENDING("trending", StartTileSize.WIDE, true),
  SEASON("season", StartTileSize.NORMAL, true),
  LIBRARY("library", StartTileSize.NORMAL, true),
  AIRING("airing", StartTileSize.WIDE, true),
  MANGA("manga", StartTileSize.NORMAL, true),
  RANDOM("random", StartTileSize.COMPACT, true),
  TOP_RATED("top", StartTileSize.COMPACT, true),
  ACTIVITY("activity", StartTileSize.COMPACT, true),
  SYNC("sync", StartTileSize.COMPACT, true),
  CONTINUE("continue", StartTileSize.WIDE, false),
  STATS("stats", StartTileSize.NORMAL, false),
  COMPLETION("progress", StartTileSize.NORMAL, false),
  FAVORITES("favorites", StartTileSize.NORMAL, false),
  PLANNING("planning", StartTileSize.NORMAL, false),
  SPOTLIGHT("spotlight", StartTileSize.WIDE, false),
  TODAY_AIRING("agenda", StartTileSize.WIDE, false),
  WATCHING("watching", StartTileSize.COMPACT, false),
  READING("reading", StartTileSize.COMPACT, false),
  COMPLETED("done", StartTileSize.COMPACT, false),
  SCHEDULE("schedule", StartTileSize.NORMAL, false),
  SEARCH("search", StartTileSize.NORMAL, false),
  SETTINGS("settings", StartTileSize.COMPACT, false);

  companion object {
    fun fromName(raw: String?): StartTileType? =
      entries.firstOrNull { it.name.equals(raw, ignoreCase = true) }
  }
}

data class StartTileConfig(
  val type: StartTileType,
  val size: StartTileSize,
  val visible: Boolean = true,
)

data class PlacedStartTile(
  val config: StartTileConfig,
  val col: Int,
  val row: Int,
  val colSpan: Int,
  val rowSpan: Int,
)

data class PackedStartGrid(
  val placed: List<PlacedStartTile>,
  val totalRows: Int,
)

object StartTileDefaults {
  /**
   * Slim notification-style wide strips stay 4x1 rather than tall 4x2 boxes.
   */
  fun rowSpanFor(type: StartTileType, size: StartTileSize): Int =
    if ((type == StartTileType.AIRING || type == StartTileType.CONTINUE) && size == StartTileSize.WIDE) {
      1
    } else {
      size.rowSpan
    }

  fun defaultLayout(): List<StartTileConfig> = StartTileType.entries.map {
    StartTileConfig(
      type = it,
      size = it.defaultSize,
      visible = it.defaultVisible,
    )
  }

  /**
   * Compact format stored in DataStore: "TRENDING:WIDE:1,SEASON:NORMAL:1,..."
   */
  fun serialize(items: List<StartTileConfig>): String =
    items.joinToString(",") { "${it.type.name}:${it.size.name}:${if (it.visible) 1 else 0}" }

  fun deserialize(raw: String?): List<StartTileConfig> {
    if (raw.isNullOrBlank()) return defaultLayout()
    val parsed = raw.split(",").mapNotNull { token ->
      val parts = token.split(":")
      if (parts.size < 2) return@mapNotNull null
      val type = StartTileType.fromName(parts[0]) ?: return@mapNotNull null
      val size = StartTileSize.fromName(parts[1])
      val visible = parts.getOrNull(2)?.let { it != "0" } ?: true
      StartTileConfig(type = type, size = size, visible = visible)
    }.distinctBy { it.type }

    if (parsed.isEmpty()) return defaultLayout()

    val existing = parsed.map { it.type }.toSet()
    val missing = StartTileType.entries
      .filterNot { it in existing }
      .map { StartTileConfig(it, it.defaultSize, visible = false) }
    return parsed + missing
  }

  /**
   * Deterministic 4-column Windows Phone Start grid packer.
   */
  fun pack(items: List<StartTileConfig>, columns: Int = 4): PackedStartGrid {
    val visible = items.filter { it.visible }
    val occupied = mutableListOf<BooleanArray>()

    fun ensureRows(count: Int) {
      while (occupied.size < count) occupied.add(BooleanArray(columns))
    }

    fun fits(r: Int, c: Int, cSpan: Int, rSpan: Int): Boolean {
      if (c + cSpan > columns) return false
      ensureRows(r + rSpan)
      for (rr in r until r + rSpan) {
        for (cc in c until c + cSpan) {
          if (occupied[rr][cc]) return false
        }
      }
      return true
    }

    fun occupy(r: Int, c: Int, cSpan: Int, rSpan: Int) {
      ensureRows(r + rSpan)
      for (rr in r until r + rSpan) {
        for (cc in c until c + cSpan) {
          occupied[rr][cc] = true
        }
      }
    }

    val placed = mutableListOf<PlacedStartTile>()
    var maxRow = 0
    for (item in visible) {
      val cSpan = item.size.colSpan.coerceAtMost(columns)
      val rSpan = rowSpanFor(item.type, item.size)
      var r = 0
      var placedHere = false
      while (!placedHere) {
        for (c in 0..(columns - cSpan)) {
          if (fits(r, c, cSpan, rSpan)) {
            occupy(r, c, cSpan, rSpan)
            placed.add(PlacedStartTile(item, col = c, row = r, colSpan = cSpan, rowSpan = rSpan))
            maxRow = max(maxRow, r + rSpan)
            placedHere = true
            break
          }
        }
        if (!placedHere) r++
      }
    }
    return PackedStartGrid(placed = placed, totalRows = maxRow)
  }
}
