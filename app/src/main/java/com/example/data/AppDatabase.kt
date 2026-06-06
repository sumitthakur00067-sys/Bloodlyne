package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// --- 1. Entities ---

@Entity(tableName = "user_character")
data class UserEntity(
    @PrimaryKey val id: Int = 1,
    val username: String = "",
    val age: Int = 18,
    val gender: String = "Male",
    val height: Double = 175.0,
    val weight: Double = 70.0,
    val fitnessGoal: String = "Strength", // Strength, Hypertrophy, Endurance
    val level: Int = 1,
    val rankIndex: Int = 0, // 0 to 9 representing Rookie, Athlete, Elite, etc.
    val xp: Int = 0,
    val xpNeeded: Int = 150,
    val statStrength: Double = 10.0,
    val statSpeed: Double = 10.0,
    val statEndurance: Double = 10.0,
    val statVitality: Double = 10.0,
    val skillPoints: Int = 0,
    val unlockedSkillsJson: String = "[]", // Stores skill nodes unlocked
    val badgesJson: String = "[\"Rookie Badge\"]", // Badges collected
    val currentTitle: String = "Recruit",
    val currentAura: String = "None", // Basic, Enhanced, Aura, Animated, Immortal
    val currentFrame: String = "Bronze Border",
    val streakCount: Int = 0,
    val lastLoginTimestamp: Long = 0,
    val dailyWaterMl: Int = 0,
    val dailyCalories: Int = 0,
    val dailyProtein: Int = 0,
    val dailyCarbs: Int = 0,
    val dailyFats: Int = 0,
    val lastResetDate: String = "", // "YYYY-MM-DD" used for daily triggers
    
    // Social Integrations
    val bloodId: String = "BLD-48392",
    val trainingPartnerId: String = "",
    val trainingPartnerSharedStreak: Int = 0,
    val weeklyXp: Int = 0,
    val completedChallengesCount: Int = 0,
    val workoutsWithPartnerCount: Int = 0,
    
    // Social Privacy Settings
    val privacyStats: String = "Public", // Public, Friends Only, Private
    val privacyStreak: String = "Public",
    val privacyOnlineStatus: String = "Public",
    val privacyGuild: String = "Public",
    val privacyActivityFeed: String = "Public"
)

@Entity(tableName = "food_log")
data class FoodLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fats: Int,
    val amount: Double,
    val unit: String, // g, ml, pieces, tbsp
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "workout_log")
data class WorkoutLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val workoutType: String, // e.g. "Strength & Hypertrophy Day 1"
    val exercisesPerformedJson: String, // [{name, sets, reps, weight}]
    val xpGained: Int,
    val statStrengthened: String, // "Strength", "Speed", "Endurance"
    val statGainedValue: Double,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "quests")
data class QuestEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val category: String, // "Daily", "Weekly", "Seasonal", "Ascension"
    val targetType: String, // "Water", "Protein", "Calories", "Workout", "Boss", "Steps"
    val targetValue: Int,
    val currentValue: Int,
    val xpReward: Int,
    val statRewardName: String, // "Strength", "Speed", etc.
    val statRewardValue: Double,
    val isCompleted: Boolean = false,
    val isClaimed: Boolean = false
)

@Entity(tableName = "guild_state")
data class GuildEntity(
    @PrimaryKey val id: Int = 1,
    val guildName: String = "Crimson Syndicate",
    val level: Int = 1,
    val gloryPoints: Int = 120,
    val activeMembersCount: Int = 14,
    val guildAvatar: String = "Blood Emblem",
    val guildFrame: String = "Neon Border",
    val guildEffect: String = "Blood Aura",
    val lastActiveTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "boss_raid")
data class BossEntity(
    @PrimaryKey val id: Int = 1,
    val bossName: String = "Shadow Monarch",
    val maxHp: Int = 100000,
    val currentHp: Int = 67500,
    val playerContributedDamage: Int = 0,
    val totalTeamDamage: Int = 32500,
    val status: String = "ACTIVE" // ACTIVE, SLAIN
)

@Entity(tableName = "friends")
data class FriendEntity(
    @PrimaryKey val friendId: String, // unique ID e.g., "cyber_titan"
    val displayName: String,
    val level: Int,
    val rankIndex: Int,
    val xp: Int,
    val fitnessGoal: String,
    val statStrength: Double = 15.0,
    val statSpeed: Double = 12.0,
    val statEndurance: Double = 14.0,
    val statVitality: Double = 11.0,
    val currentTitle: String = "Sovereign Catalyst",
    val currentAura: String = "Ruby Spark",
    val currentFrame: String = "Steel Grate",
    val isInGuild: Boolean = false, // If they are added to player's guild
    
    // Social RPG variables
    val currentStreak: Int = 3,
    val weeklyXp: Int = 120,
    val bossDamage: Int = 3000,
    val guildContribution: Int = 100,
    val avatarEmoji: String = "🦁",
    val onlineStatus: String = "🟢 Online", // "🟢 Online", "🌙 Offline"
    val lastActiveTime: String = "Just Now", // e.g. "Just Now", "2 hours ago"
    val badgesJson: String = "[\"Scribe Link\"]",
    
    val status: String // "PENDING_SENT", "PENDING_RECEIVED", "FRIEND"
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val friendId: String,
    val isFromPlayer: Boolean,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "friend_activities")
data class FriendActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val friendId: String,
    val displayName: String,
    val avatarEmoji: String = "🦁",
    val actionText: String, // e.g., "completed Chest Day."
    val timestamp: Long = System.currentTimeMillis(),
    val respectCount: Int = 0,
    val beastCount: Int = 0,
    val insaneCount: Int = 0,
    val monarchCount: Int = 0,
    val userReactedRespect: Boolean = false,
    val userReactedBeast: Boolean = false,
    val userReactedInsane: Boolean = false,
    val userReactedMonarch: Boolean = false
)

@Entity(tableName = "friend_challenges")
data class FriendChallengeEntity(
    @PrimaryKey val challengeId: String,
    val challengeName: String,
    val challengeType: String, // "Push-Up", "Workout Set", "Streak Speed", "Boss Combat", "Step Count"
    val durationDays: Int, // 1, 3, 7, 30
    val targetGoal: Int,
    val playerProgress: Int = 0,
    val opponentProgress: Int = 0,
    val opponentId: String,
    val opponentName: String,
    val rewardXp: Int,
    val rewardGp: Int,
    val status: String, // "PENDING", "ACTIVE", "PLAYER_WON", "OPPONENT_WON", "DECLINED"
    val startTimestamp: Long = System.currentTimeMillis(),
    val endTimestamp: Long
)

@Entity(tableName = "social_notifications")
data class SocialNotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

// --- 2. Data Access Object (DAO) ---

@Dao
interface BloodlyneDao {
    @Query("SELECT * FROM user_character WHERE id = 1 LIMIT 1")
    fun getUserCharacter(): Flow<UserEntity?>

    @Query("SELECT * FROM user_character WHERE id = 1 LIMIT 1")
    suspend fun getUserCharacterSync(): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserCharacter(user: UserEntity)

    @Update
    suspend fun updateUserCharacter(user: UserEntity)

    @Query("SELECT * FROM food_log ORDER BY timestamp DESC")
    fun getAllFoodLogs(): Flow<List<FoodLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodLog(food: FoodLogEntity)

    @Query("DELETE FROM food_log WHERE id = :id")
    suspend fun deleteFoodLog(id: Int)

    @Query("DELETE FROM food_log")
    suspend fun clearDailyFoodLogs()

    @Query("SELECT * FROM workout_log ORDER BY timestamp DESC")
    fun getAllWorkoutLogs(): Flow<List<WorkoutLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutLog(workout: WorkoutLogEntity)

    @Query("SELECT * FROM quests")
    fun getAllQuests(): Flow<List<QuestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuest(quest: QuestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuests(quests: List<QuestEntity>)

    @Query("UPDATE quests SET currentValue = :value, isCompleted = :completed WHERE id = :id")
    suspend fun updateQuestProgress(id: Int, value: Int, completed: Boolean)

    @Query("UPDATE quests SET isClaimed = 1 WHERE id = :id")
    suspend fun claimQuestReward(id: Int)

    @Query("DELETE FROM quests WHERE category = :category")
    suspend fun deleteQuestsByCategory(category: String)

    @Query("SELECT * FROM guild_state WHERE id = 1 LIMIT 1")
    fun getGuildState(): Flow<GuildEntity?>

    @Query("SELECT * FROM guild_state WHERE id = 1 LIMIT 1")
    suspend fun getGuildStateSync(): GuildEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuildState(guild: GuildEntity)

    @Query("SELECT * FROM boss_raid WHERE id = 1 LIMIT 1")
    fun getBossState(): Flow<BossEntity?>

    @Query("SELECT * FROM boss_raid WHERE id = 1 LIMIT 1")
    suspend fun getBossStateSync(): BossEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBossState(boss: BossEntity)

    // --- Friend and Messaging Operations ---
    @Query("SELECT * FROM friends")
    fun getAllFriendsFlow(): Flow<List<FriendEntity>>

    @Query("SELECT * FROM friends")
    suspend fun getAllFriends(): List<FriendEntity>

    @Query("SELECT * FROM friends WHERE friendId = :id LIMIT 1")
    suspend fun getFriendById(id: String): FriendEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFriend(friend: FriendEntity)

    @Update
    suspend fun updateFriend(friend: FriendEntity)

    @Query("DELETE FROM friends WHERE friendId = :id")
    suspend fun deleteFriend(id: String)

    @Query("SELECT * FROM chat_messages WHERE friendId = :friendId ORDER BY timestamp ASC")
    fun getMessagesForFriendFlow(friendId: String): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessageEntity)

    @Query("DELETE FROM chat_messages WHERE friendId = :friendId")
    suspend fun deleteMessagesForFriend(friendId: String)

    // --- Social Activity Database Queries ---
    @Query("SELECT * FROM friend_activities ORDER BY timestamp DESC")
    fun getAllActivitiesFlow(): Flow<List<FriendActivityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(activity: FriendActivityEntity)

    @Update
    suspend fun updateActivity(activity: FriendActivityEntity)

    @Query("SELECT * FROM friend_activities WHERE id = :activityId LIMIT 1")
    suspend fun getActivityById(activityId: Int): FriendActivityEntity?

    // --- Friend RPG Challenge Queries ---
    @Query("SELECT * FROM friend_challenges ORDER BY startTimestamp DESC")
    fun getAllChallengesFlow(): Flow<List<FriendChallengeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenge(challenge: FriendChallengeEntity)

    @Update
    suspend fun updateChallenge(challenge: FriendChallengeEntity)

    @Query("SELECT * FROM friend_challenges WHERE challengeId = :challengeId LIMIT 1")
    suspend fun getChallengeById(challengeId: String): FriendChallengeEntity?

    // --- Social Alerts & Notifications ---
    @Query("SELECT * FROM social_notifications ORDER BY timestamp DESC")
    fun getAllNotificationsFlow(): Flow<List<SocialNotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: SocialNotificationEntity)

    @Query("UPDATE social_notifications SET isRead = 1")
    suspend fun markAllNotificationsAsRead()

    @Query("DELETE FROM social_notifications WHERE id = :id")
    suspend fun deleteNotification(id: Int)
}


// --- 3. Database ---

@Database(
    entities = [
        UserEntity::class,
        FoodLogEntity::class,
        WorkoutLogEntity::class,
        QuestEntity::class,
        GuildEntity::class,
        BossEntity::class,
        FriendEntity::class,
        ChatMessageEntity::class,
        FriendActivityEntity::class,
        FriendChallengeEntity::class,
        SocialNotificationEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class BloodlyneDatabase : RoomDatabase() {
    abstract fun dao(): BloodlyneDao

    companion object {
        @Volatile
        private var INSTANCE: BloodlyneDatabase? = null

        fun getDatabase(context: Context): BloodlyneDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BloodlyneDatabase::class.java,
                    "bloodlyne_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
