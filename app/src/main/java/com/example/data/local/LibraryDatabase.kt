package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.LocalLibraryEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface LibraryDao {
  @Query("SELECT * FROM library_entries ORDER BY updatedAt DESC")
  fun observeAll(): Flow<List<LocalLibraryEntry>>

  @Query("SELECT * FROM library_entries WHERE mediaId = :mediaId LIMIT 1")
  fun observeById(mediaId: Int): Flow<LocalLibraryEntry?>

  @Query("SELECT * FROM library_entries ORDER BY updatedAt DESC")
  suspend fun getAll(): List<LocalLibraryEntry>

  @Query("SELECT * FROM library_entries WHERE mediaId = :mediaId LIMIT 1")
  suspend fun getById(mediaId: Int): LocalLibraryEntry?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(entry: LocalLibraryEntry)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAll(entries: List<LocalLibraryEntry>)

  @Query("DELETE FROM library_entries WHERE mediaId = :mediaId")
  suspend fun deleteById(mediaId: Int)

  @Query("DELETE FROM library_entries")
  suspend fun clearAll()
}

@Database(
  entities = [LocalLibraryEntry::class],
  version = 3,
  exportSchema = false,
)
abstract class LibraryDatabase : RoomDatabase() {
  abstract fun libraryDao(): LibraryDao

  companion object {
    @Volatile
    private var INSTANCE: LibraryDatabase? = null

    private val MIGRATION_1_2 = object : Migration(1, 2) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE library_entries ADD COLUMN mediaStatus TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE library_entries ADD COLUMN countryOfOrigin TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE library_entries ADD COLUMN genresCsv TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE library_entries ADD COLUMN seasonYear INTEGER")
        db.execSQL("ALTER TABLE library_entries ADD COLUMN popularity INTEGER")
        db.execSQL("ALTER TABLE library_entries ADD COLUMN customListNames TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE library_entries ADD COLUMN createdAt INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE library_entries ADD COLUMN startedAtDate INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE library_entries ADD COLUMN completedAtDate INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE library_entries ADD COLUMN releaseDateInt INTEGER NOT NULL DEFAULT 0")
      }
    }

    private val MIGRATION_2_3 = object : Migration(2, 3) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE library_entries ADD COLUMN isPrivate INTEGER NOT NULL DEFAULT 0")
      }
    }

    fun getInstance(context: Context): LibraryDatabase =
      INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          LibraryDatabase::class.java,
          "anilist_metro.db",
        )
          .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
          .fallbackToDestructiveMigration(true)
          .build()
          .also { INSTANCE = it }
      }
  }
}
