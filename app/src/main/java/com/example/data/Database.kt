package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "characters")
data class CharacterEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val className: String,
    val strength: Int,
    val intelligence: Int,
    val agility: Int,
    val charisma: Int,
    val awakenedTraits: String // Comma separated list of traits
)

@Entity(tableName = "inventory")
data class InventoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String, // weapon, armor, consumable, quest, misc
    val description: String,
    val rarity: String // common, uncommon, rare, epic, legendary
)

@Entity(tableName = "spells")
data class SpellEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val color: String
)

@Entity(tableName = "game_results")
data class GameResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val gameType: String, // "Memory", "Trivia"
    val score: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "story_progress")
data class StoryProgressEntity(
    @PrimaryKey val id: Int = 1,
    val currentNodeId: String
)

@Entity(tableName = "quests")
data class QuestEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val objective: String,
    val isCompleted: Boolean,
    val rewardText: String
)

@Dao
interface GameDao {
    @Query("SELECT * FROM characters WHERE id = 1 LIMIT 1")
    fun getCharacter(): Flow<CharacterEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCharacter(character: CharacterEntity)

    @Query("DELETE FROM characters")
    suspend fun deleteCharacter()

    @Query("SELECT * FROM inventory")
    fun getInventory(): Flow<List<InventoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventoryItem(item: InventoryEntity)

    @Query("DELETE FROM inventory")
    suspend fun clearInventory()

    @Query("SELECT * FROM spells")
    fun getSpells(): Flow<List<SpellEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpell(spell: SpellEntity)

    @Query("DELETE FROM spells")
    suspend fun clearSpells()

    @Query("SELECT * FROM game_results ORDER BY timestamp DESC")
    fun getScores(): Flow<List<GameResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveGameResult(result: GameResultEntity)

    @Query("SELECT * FROM story_progress WHERE id = 1 LIMIT 1")
    fun getProgress(): Flow<StoryProgressEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProgress(progress: StoryProgressEntity)

    @Query("DELETE FROM story_progress")
    suspend fun clearProgress()

    @Query("SELECT * FROM quests")
    fun getQuests(): Flow<List<QuestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuest(quest: QuestEntity)

    @Query("DELETE FROM quests")
    suspend fun clearQuests()
}

@Database(
    entities = [
        CharacterEntity::class,
        InventoryEntity::class,
        SpellEntity::class,
        GameResultEntity::class,
        StoryProgressEntity::class,
        QuestEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "shadowbound_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
