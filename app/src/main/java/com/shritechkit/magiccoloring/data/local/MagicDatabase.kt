package com.shritechkit.magiccoloring.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.shritechkit.magiccoloring.data.model.ArtworkEntity
import com.shritechkit.magiccoloring.data.model.ChildProfileEntity
import com.shritechkit.magiccoloring.data.model.CompletedChallengeEntity
import com.shritechkit.magiccoloring.data.model.DownloadedPackEntity
import com.shritechkit.magiccoloring.data.model.FavoritePageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChildProfileDao {
    @Query("SELECT * FROM child_profiles ORDER BY createdAt ASC")
    fun observeAllProfiles(): Flow<List<ChildProfileEntity>>

    @Query("SELECT * FROM child_profiles WHERE isActive = 1 LIMIT 1")
    fun observeActiveProfile(): Flow<ChildProfileEntity?>

    @Query("SELECT * FROM child_profiles WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveProfileOnce(): ChildProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: ChildProfileEntity)

    @Query("UPDATE child_profiles SET isActive = CASE WHEN id = :profileId THEN 1 ELSE 0 END")
    suspend fun setActiveProfile(profileId: String)

    @Query("DELETE FROM child_profiles WHERE id = :profileId")
    suspend fun deleteProfile(profileId: String)

    @Query("DELETE FROM child_profiles")
    suspend fun deleteAll()
}

@Dao
interface ArtworkDao {
    @Query("SELECT * FROM artworks WHERE profileId = :profileId ORDER BY updatedAt DESC")
    fun observeArtworksForProfile(profileId: String): Flow<List<ArtworkEntity>>

    @Query("SELECT * FROM artworks ORDER BY updatedAt DESC")
    fun observeAllArtworks(): Flow<List<ArtworkEntity>>

    @Query("SELECT * FROM artworks WHERE id = :artworkId LIMIT 1")
    suspend fun getArtworkById(artworkId: String): ArtworkEntity?

    @Query("SELECT * FROM artworks WHERE profileId = :profileId AND coloringPageId = :pageId ORDER BY updatedAt DESC LIMIT 1")
    suspend fun getLatestArtworkForPage(profileId: String, pageId: String): ArtworkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertArtwork(artwork: ArtworkEntity)

    @Query("UPDATE artworks SET title = :title, updatedAt = :updatedAt WHERE id = :artworkId")
    suspend fun renameArtwork(artworkId: String, title: String, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE artworks SET isFavorite = :isFavorite WHERE id = :artworkId")
    suspend fun setFavorite(artworkId: String, isFavorite: Boolean)

    @Query("UPDATE artworks SET magicEffectName = :effectName, updatedAt = :updatedAt WHERE id = :artworkId")
    suspend fun updateMagicEffect(artworkId: String, effectName: String, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM artworks WHERE id = :artworkId")
    suspend fun deleteArtwork(artworkId: String)

    @Query("DELETE FROM artworks WHERE profileId = :profileId")
    suspend fun deleteAllForProfile(profileId: String)

    @Query("DELETE FROM artworks")
    suspend fun deleteAll()
}

@Dao
interface FavoritePageDao {
    @Query("SELECT coloringPageId FROM favorite_pages WHERE profileId = :profileId")
    fun observeFavoritePageIds(profileId: String): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(entry: FavoritePageEntity)

    @Query("DELETE FROM favorite_pages WHERE profileId = :profileId AND coloringPageId = :pageId")
    suspend fun removeFavorite(profileId: String, pageId: String)

    @Query("DELETE FROM favorite_pages")
    suspend fun deleteAll()
}

@Dao
interface ChallengeDao {
    @Query("SELECT * FROM completed_challenges WHERE profileId = :profileId")
    fun observeCompletedChallenges(profileId: String): Flow<List<CompletedChallengeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markCompleted(entry: CompletedChallengeEntity)

    @Query("DELETE FROM completed_challenges")
    suspend fun deleteAll()
}

@Dao
interface DownloadedPackDao {
    @Query("SELECT packId FROM downloaded_packs")
    fun observeDownloadedPackIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markDownloaded(pack: DownloadedPackEntity)

    @Query("DELETE FROM downloaded_packs WHERE packId = :packId")
    suspend fun removePack(packId: String)

    @Query("DELETE FROM downloaded_packs")
    suspend fun deleteAll()
}

@Database(
    entities = [
        ChildProfileEntity::class,
        ArtworkEntity::class,
        FavoritePageEntity::class,
        CompletedChallengeEntity::class,
        DownloadedPackEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MagicDatabase : RoomDatabase() {
    abstract fun childProfileDao(): ChildProfileDao
    abstract fun artworkDao(): ArtworkDao
    abstract fun favoritePageDao(): FavoritePageDao
    abstract fun challengeDao(): ChallengeDao
    abstract fun downloadedPackDao(): DownloadedPackDao

    companion object {
        @Volatile
        private var INSTANCE: MagicDatabase? = null

        fun getInstance(context: Context): MagicDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MagicDatabase::class.java,
                    "magic_coloring.db"
                ).fallbackToDestructiveMigration(true).build().also { INSTANCE = it }
            }
        }
    }
}
