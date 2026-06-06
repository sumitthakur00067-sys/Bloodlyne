package com.example.data

import android.content.Context
import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.*

class BloodlyneRepository(private val dao: BloodlyneDao) {

    val userCharacter: Flow<UserEntity?> = dao.getUserCharacter()
    val foodLogs: Flow<List<FoodLogEntity>> = dao.getAllFoodLogs()
    val workoutLogs: Flow<List<WorkoutLogEntity>> = dao.getAllWorkoutLogs()
    val quests: Flow<List<QuestEntity>> = dao.getAllQuests()
    val guildState: Flow<GuildEntity?> = dao.getGuildState()
    val bossState: Flow<BossEntity?> = dao.getBossState()

    /**
     * Initializes a fresh database with default content if needed.
     */
    suspend fun initializeIfEmpty() {
        // 1. Preseed Guild
        val guild = dao.getGuildStateSync()
        if (guild == null) {
            dao.insertGuildState(
                GuildEntity(
                    id = 1,
                    guildName = "Crimson Syndicate",
                    level = 3,
                    gloryPoints = 350,
                    activeMembersCount = 14,
                    guildAvatar = "Blood Skull",
                    guildFrame = "Neon Red Band",
                    guildEffect = "Flickering embers",
                    lastActiveTimestamp = System.currentTimeMillis()
                )
            )
        }

        // 2. Preseed Boss Raid State
        val boss = dao.getBossStateSync()
        if (boss == null) {
            dao.insertBossState(
                BossEntity(
                    id = 1,
                    bossName = "Shadow Monarch",
                    maxHp = 100000,
                    currentHp = 67500,
                    playerContributedDamage = 1350,
                    totalTeamDamage = 32500,
                    status = "ACTIVE"
                )
            )
        }

        // 3. Preseed Quests if empty
        val existingQuests = dao.getAllQuests().firstOrNull()?.size ?: 0
        if (existingQuests == 0) {
            seedQuests()
        }

        // 4. Preseed Friends
        val existingFriends = dao.getAllFriends()
        if (existingFriends.isEmpty()) {
            val defaultFriends = listOf(
                FriendEntity("cyber_titan", "Saber Titan", 24, 4, 1400, "Strength", 18.0, 11.5, 14.5, 12.0, "Titan Overlord", "Ruby Spark", "Neon Blood Line", false, 5, 320, 8500, 150, "🤖", "🟢 Online", "Just Now", "[\"Heavy Hitter\"]", "FRIEND"),
                FriendEntity("shadow_stalker", "Shadow Stalker", 15, 2, 800, "Endurance", 11.0, 17.5, 15.0, 13.0, "Ghost Assassin", "Infinite Void", "Steel Grate", false, 2, 120, 4000, 80, "🐙", "🌙 Offline", "2 hours ago", "[\"Infiltrator\"]", "FRIEND"),
                FriendEntity("blood_phoenix", "Crimson Phoenix", 42, 7, 2500, "Hypertrophy", 16.5, 14.0, 13.5, 16.0, "Ascended Phoenix", "Divine Bloodline", "Aether Aura", false, 12, 650, 15000, 300, "🔥", "🟢 Online", "Just Now", "[\"Colossus Heart\"]", "FRIEND"),
                FriendEntity("gladiator_x", "Gladiator X", 8, 1, 350, "Strength", 12.0, 11.0, 11.0, 11.5, "Rookie Gladiator", "None", "Bronze Border", false, 1, 50, 800, 30, "🦁", "🟢 Online", "Just Now", "[\"Squire Shield\"]", "PENDING_RECEIVED"),
                FriendEntity("iron_fist", "Iron Fist", 9, 1, 450, "Hypertrophy", 13.0, 11.0, 11.5, 11.0, "Heavy Pugilist", "None", "Steel Grate", false, 4, 180, 2500, 95, "🥊", "🟢 Online", "Just Now", "[\"Iron Fist Badge\"]", "FRIEND")
            )
            defaultFriends.forEach { dao.insertFriend(it) }
        }

        // 5. Preseed Activities
        val testFetch = dao.getAllActivitiesFlow().firstOrNull() ?: emptyList()
        if (testFetch.isEmpty()) {
            val initialActivities = listOf(
                FriendActivityEntity(0, "sumit_thakur", "Sumit", "👑", "completed Epic Chest Day & reached Level 35!", System.currentTimeMillis() - 10 * 60000, 12, 8, 4, 5, true, false, false, false),
                FriendActivityEntity(0, "cyber_titan", "Saber Titan", "🤖", "defeated Iron Titan Boss [Damage: 5400]!", System.currentTimeMillis() - 30 * 60000, 5, 12, 0, 2, false, true, false, false),
                FriendActivityEntity(0, "blood_phoenix", "Crimson Phoenix", "🔥", "reached Level 42 [Rank: Ascended Sovereign]!", System.currentTimeMillis() - 60 * 60000, 8, 4, 3, 1, false, false, false, false),
                FriendActivityEntity(0, "rahul_elite", "Rahul", "⚡", "reached Elite Rank in Blood Battlegrounds!", System.currentTimeMillis() - 120 * 60000, 3, 1, 8, 0, false, false, true, false),
                FriendActivityEntity(0, "aman_warrior", "Aman", "🐙", "defeated Iron Dragon Solo boss!", System.currentTimeMillis() - 200 * 60000, 4, 2, 1, 1, false, false, false, false)
            )
            initialActivities.forEach { dao.insertActivity(it) }
        }

        // 6. Preseed Notifications
        val testNotes = dao.getAllNotificationsFlow().firstOrNull() ?: emptyList()
        if (testNotes.isEmpty()) {
            val initialNotifications = listOf(
                SocialNotificationEntity(0, "Friend Request", "Gladiator X sent you a Link Request. Link Status: PENDING.", System.currentTimeMillis() - 15 * 60000),
                SocialNotificationEntity(0, "Raid Cleared", "Saber Titan completed Boss Raid of Iron Titan with your joint contribution!", System.currentTimeMillis() - 31 * 60000),
                SocialNotificationEntity(0, "Training Partner Active", "Crimson Phoenix completed today's target. Set up partner link to claim 50 XP!", System.currentTimeMillis() - 60 * 60000)
            )
            initialNotifications.forEach { dao.insertNotification(it) }
        }

        // 7. Preseed Friend Challenges
        val testChallenges = dao.getAllChallengesFlow().firstOrNull() ?: emptyList()
        if (testChallenges.isEmpty()) {
            val initialChallenges = listOf(
                FriendChallengeEntity("chal_1", "Push-up Blitz", "Push-Up", 3, 150, 45, 60, "cyber_titan", "Saber Titan", 250, 50, "ACTIVE", System.currentTimeMillis() - 120000, System.currentTimeMillis() + 3 * 24 * 3600 * 1000L),
                FriendChallengeEntity("chal_2", "Daily Workout Rally", "Workout Set", 7, 5, 1, 2, "blood_phoenix", "Crimson Phoenix", 450, 75, "ACTIVE", System.currentTimeMillis() - 360000, System.currentTimeMillis() + 7 * 24 * 3600 * 1000L),
                FriendChallengeEntity("chal_3", "Heavy Streak Battle", "Streak Speed", 30, 10, 4, 7, "shadow_stalker", "Shadow Stalker", 1000, 150, "ACTIVE", System.currentTimeMillis() - 60000, System.currentTimeMillis() + 30 * 24 * 3600 * 1000L)
            )
            initialChallenges.forEach { dao.insertChallenge(it) }
        }
    }

    suspend fun seedQuests() {
        val defaultQuests = listOf(
            // Dailies
            QuestEntity(
                name = "Blood Reps",
                description = "Complete today's dedicated workout containing 3 exercises",
                category = "Daily",
                targetType = "Workout",
                targetValue = 1,
                currentValue = 0,
                xpReward = 60,
                statRewardName = "Strength",
                statRewardValue = 0.5
            ),
            QuestEntity(
                name = "Monarch's Hydration",
                description = "Drink 3 Liters (3000 ml) of water",
                category = "Daily",
                targetType = "Water",
                targetValue = 3000,
                currentValue = 0,
                xpReward = 40,
                statRewardName = "Vitality",
                statRewardValue = 0.2
            ),
            QuestEntity(
                name = "Divine Protein Intake",
                description = "Consume at least 120 grams of high-quality protein",
                category = "Daily",
                targetType = "Protein",
                targetValue = 120,
                currentValue = 0,
                xpReward = 50,
                statRewardName = "Vitality",
                statRewardValue = 0.3
            ),
            // Weeklies
            QuestEntity(
                name = "Path of the Gladiator",
                description = "Complete 4 intense workouts this week",
                category = "Weekly",
                targetType = "Workout",
                targetValue = 4,
                currentValue = 0,
                xpReward = 200,
                statRewardName = "Strength",
                statRewardValue = 1.5
            ),
            QuestEntity(
                name = "Cardio Pacing",
                description = "Run 2 Kilometers once per week (simulate cardio)",
                category = "Weekly",
                targetType = "Steps",
                targetValue = 2,
                currentValue = 0,
                xpReward = 150,
                statRewardName = "Speed",
                statRewardValue = 1.0
            ),
            // Seasonals
            QuestEntity(
                name = "Slayer of Iron",
                description = "Perform 12 complete strength workouts this season",
                category = "Seasonal",
                targetType = "Workout",
                targetValue = 12,
                currentValue = 0,
                xpReward = 600,
                statRewardName = "Strength",
                statRewardValue = 3.0
            ),
            QuestEntity(
                name = "Boss Slayer Synergy",
                description = "Contribute over 15,000 damage points to World Boss",
                category = "Seasonal",
                targetType = "Boss",
                targetValue = 15000,
                currentValue = 0,
                xpReward = 800,
                statRewardName = "Endurance",
                statRewardValue = 4.0
            )
        )
        dao.insertQuests(defaultQuests)
    }

    /**
     * Create profile and save
     */
    suspend fun createUserProfile(
        username: String,
        age: Int,
        gender: String,
        height: Double,
        weight: Double,
        goal: String
    ) {
        val user = UserEntity(
            id = 1,
            username = username,
            age = age,
            gender = gender,
            height = height,
            weight = weight,
            fitnessGoal = goal,
            level = 1,
            rankIndex = 0, // Rookie
            xp = 0,
            xpNeeded = 150,
            statStrength = 10.0,
            statSpeed = 10.0,
            statEndurance = 10.0,
            statVitality = 10.0,
            skillPoints = 0,
            streakCount = 1,
            lastLoginTimestamp = System.currentTimeMillis(),
            lastResetDate = getFormattedToday()
        )
        dao.insertUserCharacter(user)
        initializeIfEmpty()
    }

    /**
     * Resets Daily trackers (water, calories, progress, decay) if date has changed
     */
    suspend fun checkDailyReset(user: UserEntity): UserEntity {
        val today = getFormattedToday()
        if (user.lastResetDate != today) {
            Log.d("BloodlyneRepository", "Daily reset triggered from ${user.lastResetDate} to $today")
            
            // 1. Reset user food/water logs
            dao.clearDailyFoodLogs()
            
            // 2. Generate daily quests fresh
            dao.deleteQuestsByCategory("Daily")
            val freshDailies = listOf(
                QuestEntity(
                    name = "Blood Reps",
                    description = "Complete today's dedicated workout containing 3 exercises",
                    category = "Daily",
                    targetType = "Workout",
                    targetValue = 1,
                    currentValue = 0,
                    xpReward = 60,
                    statRewardName = "Strength",
                    statRewardValue = 0.5
                ),
                QuestEntity(
                    name = "Monarch's Hydration",
                    description = "Drink 3 Liters (3000 ml) of water",
                    category = "Daily",
                    targetType = "Water",
                    targetValue = 3000,
                    currentValue = 0,
                    xpReward = 40,
                    statRewardName = "Vitality",
                    statRewardValue = 0.2
                ),
                QuestEntity(
                    name = "Divine Protein Intake",
                    description = "Consume at least 120 grams of high-quality protein",
                    category = "Daily",
                    targetType = "Protein",
                    targetValue = 120,
                    currentValue = 0,
                    xpReward = 50,
                    statRewardName = "Vitality",
                    statRewardValue = 0.3
                )
            )
            dao.insertQuests(freshDailies)

            // 3. Keep streak or increment
            val isDaysConsecutive = (System.currentTimeMillis() - user.lastLoginTimestamp) <= 172800000L // 48Hrs
            val newStreak = if (isDaysConsecutive) user.streakCount + 1 else 1
            
            // 4. Update user daily metrics
            val updatedUser = user.copy(
                dailyWaterMl = 0,
                dailyCalories = 0,
                dailyProtein = 0,
                dailyCarbs = 0,
                dailyFats = 0,
                streakCount = newStreak,
                lastLoginTimestamp = System.currentTimeMillis(),
                lastResetDate = today
            )
            
            // Guild level decay simulation if inactive for multiple days
            simulateGuildDecay()

            dao.insertUserCharacter(updatedUser)
            return updatedUser
        }
        return user
    }

    /**
     * Simulations of Guild Level Decay
     */
    private suspend fun simulateGuildDecay() {
        val guild = dao.getGuildStateSync() ?: return
        val now = System.currentTimeMillis()
        val daysInactivity = (now - guild.lastActiveTimestamp) / 86400000L
        if (daysInactivity >= 3) { // Decay starts after 3 days of inactive guild log
            val rawGlory = guild.gloryPoints - 50
            var newLevel = guild.level
            var finalGlory = rawGlory
            if (rawGlory < 0) {
                if (newLevel > 1) {
                    newLevel -= 1
                    finalGlory = 500 // resets back
                } else {
                    finalGlory = 0
                }
            }
            dao.insertGuildState(
                guild.copy(
                    level = newLevel,
                    gloryPoints = finalGlory,
                    lastActiveTimestamp = now // resets checkpoint
                )
            )
        }
    }

    /**
     * Adds Water to character
     */
    suspend fun addWater(amountMl: Int) {
        val user = dao.getUserCharacterSync() ?: return
        val newWater = user.dailyWaterMl + amountMl
        val updated = user.copy(dailyWaterMl = newWater)
        dao.insertUserCharacter(updated)
        
        // Update Water quests
        updateQuestsWithTrigger("Water", amountMl)
        
        // If daily goal hit (3L or 3000ml) first time today, reward bonus
        if (user.dailyWaterMl < 3000 && newWater >= 3000) {
            awardXPAndStats(50, "Vitality", 0.5)
            addBadge("Hydration King")
        }
    }

    /**
     * Adds Food macro values
     */
    suspend fun addFoodLog(name: String, calories: Int, protein: Int, carbs: Int, fats: Int, amount: Double, unit: String) {
        val foodLog = FoodLogEntity(
            name = name,
            calories = calories,
            protein = protein,
            carbs = carbs,
            fats = fats,
            amount = amount,
            unit = unit
        )
        dao.insertFoodLog(foodLog)

        val user = dao.getUserCharacterSync() ?: return
        val newCal = user.dailyCalories + calories
        val newProt = user.dailyProtein + protein
        val newCarb = user.dailyCarbs + carbs
        val newFat = user.dailyFats + fats

        val updated = user.copy(
            dailyCalories = newCal,
            dailyProtein = newProt,
            dailyCarbs = newCarb,
            dailyFats = newFat
        )
        dao.insertUserCharacter(updated)

        // Trigger updates on daily protein quest
        updateQuestsWithTrigger("Protein", protein)
        updateQuestsWithTrigger("Calories", calories)

        // If high protein goal hit (120g) first time, reward
        if (user.dailyProtein < 120 && newProt >= 120) {
            awardXPAndStats(60, "Vitality", 0.6)
            addBadge("Protein Hunter")
        }
    }

    suspend fun deleteFoodLog(food: FoodLogEntity) {
        dao.deleteFoodLog(food.id)
        val user = dao.getUserCharacterSync() ?: return
        val updated = user.copy(
            dailyCalories = (user.dailyCalories - food.calories).coerceAtLeast(0),
            dailyProtein = (user.dailyProtein - food.protein).coerceAtLeast(0),
            dailyCarbs = (user.dailyCarbs - food.carbs).coerceAtLeast(0),
            dailyFats = (user.dailyFats - food.fats).coerceAtLeast(0)
        )
        dao.insertUserCharacter(updated)
    }

    /**
     * Completing workout log
     */
    suspend fun completeWorkout(workoutType: String, exercisesJson: String, focusStat: String) {
        val xpGained = 150
        val statValue = 1.2

        // Insert log
        dao.insertWorkoutLog(
            WorkoutLogEntity(
                workoutType = workoutType,
                exercisesPerformedJson = exercisesJson,
                xpGained = xpGained,
                statStrengthened = focusStat,
                statGainedValue = statValue
            )
        )

        // Update Quest triggers
        updateQuestsWithTrigger("Workout", 1)

        // Upgrade character
        awardXPAndStats(xpGained, focusStat, statValue)
        addBadge("Iron Will")

        // Progress World Boss contribution! Completing workout inflicts 1500 raid dmg!
        attackWorldBoss(1500)
    }

    /**
     * Attack Boss
     */
    suspend fun attackWorldBoss(damage: Int) {
        val boss = dao.getBossStateSync() ?: return
        if (boss.status == "SLAIN") return

        val newHp = (boss.currentHp - damage).coerceAtLeast(0)
        val newCont = boss.playerContributedDamage + damage
        val newTeam = boss.totalTeamDamage + damage
        val status = if (newHp == 0) "SLAIN" else "ACTIVE"

        val updatedBoss = boss.copy(
            currentHp = newHp,
            playerContributedDamage = newCont,
            totalTeamDamage = newTeam,
            status = status
        )
        dao.insertBossState(updatedBoss)

        // Update quest triggers
        updateQuestsWithTrigger("Boss", damage)

        // Reward player with instant 30 XP and 20 Guild Glory
        awardXPOnly(30)
        
        // Add Glory to guild
        val guild = dao.getGuildStateSync() ?: return
        val gloryAdded = damage / 50
        val newGlory = guild.gloryPoints + gloryAdded
        
        // Level up guild if glory hits milestones
        var currentLevel = guild.level
        var remainingGlory = newGlory
        while (remainingGlory >= 500 && currentLevel < 10) {
            currentLevel += 1
            remainingGlory -= 500
        }

        dao.insertGuildState(
            guild.copy(
                level = currentLevel,
                gloryPoints = remainingGlory,
                lastActiveTimestamp = System.currentTimeMillis()
            )
        )

        if (status == "SLAIN") {
            // Slayer of dragons rewards
            awardXPAndStats(500, "Strength", 3.0)
            addBadge("Dragon Slayer")
        }
    }

    /**
     * Upgrades character variables, controls Level boundaries
     */
    suspend fun awardXPAndStats(xpEarned: Int, statName: String, statValue: Double) {
        val user = dao.getUserCharacterSync() ?: return
        var currentXp = user.xp + xpEarned
        var level = user.level
        var xpNeeded = user.xpNeeded
        var skillPoints = user.skillPoints

        // Standard Hard Leveling curve: LevelUp!
        while (currentXp >= xpNeeded) {
            currentXp -= xpNeeded
            level += 1
            xpNeeded = (level * 150 * 1.2).toInt() // hard progression scaling
            if (level % 5 == 0) {
                skillPoints += 1
            }
        }

        // Apply Stat increase
        var str = user.statStrength
        var spd = user.statSpeed
        var end = user.statEndurance
        var vit = user.statVitality

        when (statName) {
            "Strength" -> str += statValue
            "Speed" -> spd += statValue
            "Endurance" -> end += statValue
            "Vitality" -> vit += statValue
        }

        val updatedUser = user.copy(
            level = level,
            xp = currentXp,
            xpNeeded = xpNeeded,
            skillPoints = skillPoints,
            statStrength = str,
            statSpeed = spd,
            statEndurance = end,
            statVitality = vit
        )
        dao.insertUserCharacter(updatedUser)
    }

    private suspend fun awardXPOnly(xpEarned: Int) {
        awardXPAndStats(xpEarned, "Vitality", 0.0)
    }

    /**
     * Rank trial ascension: Complete Ascension
     */
    suspend fun ascendRank() {
        val user = dao.getUserCharacterSync() ?: return
        val nextRankIdx = user.rankIndex + 1
        if (nextRankIdx >= ExerciseDatabase.Ranks.size) return

        val updatedUser = user.copy(
            rankIndex = nextRankIdx,
            currentTitle = ExerciseDatabase.Ranks[nextRankIdx] + " Elite",
            badgesJson = appendJsonList(user.badgesJson, "${ExerciseDatabase.Ranks[nextRankIdx]} Badge")
        )
        dao.insertUserCharacter(updatedUser)
    }

    /**
     * Unlocks/Locks Skill nodes
     */
    suspend fun unlockSkill(skillId: String): Boolean {
        val user = dao.getUserCharacterSync() ?: return false
        if (user.skillPoints <= 0) return false

        val currentSkills = parseJsonList(user.unlockedSkillsJson)
        if (skillId in currentSkills) return false

        val node = ExerciseDatabase.skillTrees.find { it.id == skillId } ?: return false
        if (user.level < node.levelRequired) return false

        val updatedSkills = currentSkills + skillId
        
        // Add passive stats if matched
        var str = user.statStrength
        var spd = user.statSpeed
        var end = user.statEndurance
        var vit = user.statVitality

        when (node.tree) {
            "Strength" -> str += 5.0
            "Speed" -> spd += 5.0
            "Endurance" -> end += 5.0
            "Vitality" -> vit += 5.0
        }

        val updated = user.copy(
            skillPoints = user.skillPoints - 1,
            unlockedSkillsJson = jsonHelperEncode(updatedSkills),
            statStrength = str,
            statSpeed = spd,
            statEndurance = end,
            statVitality = vit
        )
        dao.insertUserCharacter(updated)
        return true
    }

    suspend fun resetSkills() {
        val user = dao.getUserCharacterSync() ?: return
        val currentSkills = parseJsonList(user.unlockedSkillsJson)
        val pointsToRefund = currentSkills.size

        // Deduct passive bonuses granted by skills
        var str = user.statStrength
        var spd = user.statSpeed
        var end = user.statEndurance
        var vit = user.statVitality

        currentSkills.forEach { skillId ->
            val node = ExerciseDatabase.skillTrees.find { it.id == skillId }
            if (node != null) {
                when (node.tree) {
                    "Strength" -> str -= 5.0
                    "Speed" -> spd -= 5.0
                    "Endurance" -> end -= 5.0
                    "Vitality" -> vit -= 5.0
                }
            }
        }

        val updated = user.copy(
            skillPoints = user.skillPoints + pointsToRefund,
            unlockedSkillsJson = "[]",
            statStrength = str.coerceAtLeast(10.0),
            statSpeed = spd.coerceAtLeast(10.0),
            statEndurance = end.coerceAtLeast(10.0),
            statVitality = vit.coerceAtLeast(10.0)
        )
        dao.insertUserCharacter(updated)
    }

    /**
     * Add Custom Badge to user
     */
    suspend fun addBadge(badgeName: String) {
        val user = dao.getUserCharacterSync() ?: return
        val list = parseJsonList(user.badgesJson)
        if (badgeName !in list) {
            val updated = user.copy(
                badgesJson = appendJsonList(user.badgesJson, badgeName)
            )
            dao.insertUserCharacter(updated)
        }
    }

    /**
     * Customize Profile Frames
     */
    suspend fun selectProfileAesthetics(title: String, frame: String, aura: String) {
        val user = dao.getUserCharacterSync() ?: return
        val updated = user.copy(
            currentTitle = title,
            currentFrame = frame,
            currentAura = aura
        )
        dao.insertUserCharacter(updated)
    }

    /**
     * Update Quest achievements
     */
    suspend fun completeQuest(questId: Int) {
        val list = dao.getAllQuests().firstOrNull() ?: return
        val q = list.find { it.id == questId } ?: return
        if (q.isCompleted && !q.isClaimed) {
            dao.claimQuestReward(questId)
            awardXPAndStats(q.xpReward, q.statRewardName, q.statRewardValue)
        }
    }

    // --- Friend and Chat Operations ---
    val friendsFlow: Flow<List<FriendEntity>> = dao.getAllFriendsFlow()
    val activitiesFlow: Flow<List<FriendActivityEntity>> = dao.getAllActivitiesFlow()
    val challengesFlow: Flow<List<FriendChallengeEntity>> = dao.getAllChallengesFlow()
    val notificationsFlow: Flow<List<SocialNotificationEntity>> = dao.getAllNotificationsFlow()

    fun messagesForFriendFlow(friendId: String): Flow<List<ChatMessageEntity>> {
        return dao.getMessagesForFriendFlow(friendId)
    }

    suspend fun searchFriendById(id: String): FriendEntity? {
        val templates = listOf(
            FriendEntity("cyber_titan", "Saber Titan", 24, 4, 1400, "Strength", 18.0, 11.5, 14.5, 12.0, "Titan Overlord", "Ruby Spark", "Neon Blood Line", false, 5, 320, 8500, 150, "🤖", "🟢 Online", "Just Now", "[\"Heavy Hitter\"]", "FRIEND"),
            FriendEntity("shadow_stalker", "Shadow Stalker", 15, 2, 800, "Endurance", 11.0, 17.5, 15.0, 13.0, "Ghost Assassin", "Infinite Void", "Steel Grate", false, 2, 120, 4000, 80, "🐙", "🌙 Offline", "2 hours ago", "[\"Infiltrator\"]", "FRIEND"),
            FriendEntity("blood_phoenix", "Crimson Phoenix", 42, 7, 2500, "Hypertrophy", 16.5, 14.0, 13.5, 16.0, "Ascended Phoenix", "Divine Bloodline", "Aether Aura", false, 12, 650, 15000, 300, "🔥", "🟢 Online", "Just Now", "[\"Colossus Heart\"]", "FRIEND"),
            FriendEntity("gladiator_x", "Gladiator X", 8, 1, 350, "Strength", 12.0, 11.0, 11.0, 11.5, "Rookie Gladiator", "None", "Bronze Border", false, 1, 50, 800, 30, "🦁", "🟢 Online", "Just Now", "[\"Squire Shield\"]", "PENDING_RECEIVED"),
            FriendEntity("iron_fist", "Iron Fist", 9, 1, 450, "Hypertrophy", 13.0, 11.0, 11.5, 11.0, "Heavy Pugilist", "None", "Steel Grate", false, 4, 180, 2500, 95, "🥊", "🟢 Online", "Just Now", "[\"Iron Fist Badge\"]", "FRIEND"),
            FriendEntity("sumit_thakur", "Sumit Aura", 35, 6, 2100, "Strength", 17.0, 15.0, 14.0, 16.0, "Crimson Knight", "Basic Glow", "Gold Border", false, 8, 480, 10000, 210, "👑", "🟢 Online", "Just Now", "[\"Chest Master\"]", "FRIEND"),
            FriendEntity("aman_warrior", "Aman Slayer", 19, 3, 1050, "Hypertrophy", 14.5, 13.0, 12.0, 13.5, "Vessel Striker", "None", "Steel Grate", false, 3, 220, 5100, 110, "🐙", "🌙 Offline", "45m ago", "[\"Dragon Bane\"]", "PENDING_RECEIVED"),
            FriendEntity("rahul_elite", "Rahul Elite", 28, 5, 1650, "Endurance", 15.0, 14.5, 16.0, 14.0, "Pace Master", "Aether Aura", "Steel Grate", false, 6, 390, 7200, 175, "⚡", "🟢 Online", "Just Now", "[\"Elite Pace\"]", "FRIEND")
        )

        // Try local database lookup first.
        val local = dao.getFriendById(id)
        if (local != null) return local

        // Fallback to searching template data.
        // Support searching case-insensitively by Friend ID (cyber_titan), Display Name (Saber Titan), or BLOOD ID (BLD-12345 virtual maps for Sumit)
        return templates.find {
            it.friendId.equals(id, ignoreCase = true) ||
            it.displayName.contains(id, ignoreCase = true) ||
            (it.friendId == "sumit_thakur" && id.equals("BLD-12345", ignoreCase = true))
        }
    }

    suspend fun sendFriendRequest(friend: FriendEntity) {
        val copy = friend.copy(status = "PENDING_SENT")
        dao.insertFriend(copy)
        
        // Push activity feedback
        dao.insertNotification(
            SocialNotificationEntity(
                title = "Link Sent",
                message = "Initiated Sovereign Link requested to @${friend.friendId}. Status: PENDING."
            )
        )
    }

    suspend fun acceptFriendRequest(friendId: String) {
        val existing = dao.getFriendById(friendId) ?: searchFriendById(friendId)
        if (existing != null) {
            val updated = existing.copy(status = "FRIEND")
            dao.insertFriend(updated)
            
            // Add notification check
            dao.insertNotification(
                SocialNotificationEntity(
                    title = "Link Established",
                    message = "${existing.displayName} has accepted your Sovereign Link requirement. You are now official Allies!"
                )
            )
            
            // Auto add established chat link message setup
            dao.insertChatMessage(
                ChatMessageEntity(
                    friendId = friendId,
                    isFromPlayer = false,
                    content = "Sovereign Link Established! Let's conquer the physical parameters together."
                )
            )

            // Trigger activity feed entry
            dao.insertActivity(
                FriendActivityEntity(
                    friendId = friendId,
                    displayName = existing.displayName,
                    avatarEmoji = existing.avatarEmoji,
                    actionText = "established a Sovereign Link with you. Welcome them to the battlefield!"
                )
            )

            // Award XP for expanding alliance network (Friend Achievement Tracker trigger)
            val user = dao.getUserCharacterSync()
            if (user != null) {
                val updatedCount = user.completedChallengesCount // placeholder for friend achievements
                val currentFriends = dao.getAllFriends().filter { it.status == "FRIEND" }.size
                var xpAward = 50
                var newBadges = user.badgesJson
                if (currentFriends == 1) {
                    xpAward += 100
                    newBadges = appendJsonList(user.badgesJson, "First Ally Badge")
                }
                
                dao.insertUserCharacter(user.copy(
                    xp = user.xp + xpAward,
                    badgesJson = newBadges
                ))
            }
        }
    }

    suspend fun rejectFriendRequest(friendId: String) {
        dao.deleteFriend(friendId)
        dao.insertNotification(
            SocialNotificationEntity(
                title = "Link Rejected",
                message = "Sovereign request with $friendId was disconnected."
            )
        )
    }

    suspend fun cancelFriendRequest(friendId: String) {
        dao.deleteFriend(friendId)
    }

    suspend fun removeFriend(id: String) {
        dao.deleteFriend(id)
        dao.deleteMessagesForFriend(id)
        
        // Reset training partner link if they were selected
        val user = dao.getUserCharacterSync()
        if (user != null && user.trainingPartnerId == id) {
            dao.insertUserCharacter(user.copy(trainingPartnerId = "", trainingPartnerSharedStreak = 0))
        }
    }

    suspend fun generateBotReply(friendId: String): ChatMessageEntity {
        val replies = when (friendId) {
            "cyber_titan" -> listOf(
                "My load configurations have hit peak stats. Let's benchmark the compound lifts!",
                "Heavy iron breeds absolute dominance. Push past the barrier!",
                "Did you satisfy your Daily Workout sequence? Excellent."
            )
            "shadow_stalker" -> listOf(
                "I walk in silence. Fluid intake is mandatory to bypass cramps.",
                "Endurance is built of repetition. Do not lose your streak count.",
                "Fast, precise, quiet. That is how we conquer the boss raid nodes."
            )
            "blood_phoenix" -> listOf(
                "Can you feel the high-protein nourishment flowing? Incredible!",
                "I am aiming for standard hypertrophy sets today. Join me!",
                "15 members max in our guild roster. We are shaping up to be an invincible node!"
            )
            "valkyrie_7" -> listOf(
                "True ascendance demands daily compliance. Did you drink your 3 liters of water? do it now.",
                "I am monitoring our guild glory indices. Compete with me, cyber warrior!",
                "The midnight rollover resets our parameters. Complete your daily tasks now!"
            )
            "iron_fist" -> listOf(
                "One clean set at a time. The muscles do not lie.",
                "Good, the core is tightening. Keep tracking your active target!",
                "I've added my strength vectors to the Crimson Syndicate. Let's crash the boss!"
            )
            "sumit_thakur" -> listOf(
                "Keep smashing those reps! Hypertrophy parameters are looking optimal.",
                "Consistency is key. Chest day complete - let's stay on top!",
                "Let's beat this World Boss Raid! We are climbing fast."
            )
            else -> listOf(
                "Transmissions clear. Continue logging your parameters, friend!",
                "We compete daily to sharpen our physical bodies.",
                "I see you active on the leaderboard. Keep scaling!"
            )
        }
        val randomReply = replies.random()
        val botMessage = ChatMessageEntity(
            friendId = friendId,
            isFromPlayer = false,
            content = randomReply
        )
        dao.insertChatMessage(botMessage)
        return botMessage
    }

    suspend fun insertChatMessage(message: ChatMessageEntity) {
        dao.insertChatMessage(message)
    }

    suspend fun addFriendToOwnGuild(friendId: String): Boolean {
        val guild = dao.getGuildStateSync() ?: return false
        if (guild.activeMembersCount >= 15) {
            return false
        }
        val friend = dao.getFriendById(friendId) ?: return false
        if (!friend.isInGuild && friend.status == "FRIEND") {
            dao.insertFriend(friend.copy(isInGuild = true))
            dao.insertGuildState(guild.copy(activeMembersCount = guild.activeMembersCount + 1))
            
            dao.insertNotification(
                SocialNotificationEntity(
                    title = "Guild Member Add",
                    message = "${friend.displayName} was added to ${guild.guildName} roster!"
                )
            )
            return true
        }
        return false
    }

    // --- Social Hub Settings & Operations ---

    suspend fun updatePrivacySettings(
        stats: String,
        streak: String,
        online: String,
        guild: String,
        feed: String
    ) {
        val user = dao.getUserCharacterSync()
        if (user != null) {
            dao.updateUserCharacter(user.copy(
                privacyStats = stats,
                privacyStreak = streak,
                privacyOnlineStatus = online,
                privacyGuild = guild,
                privacyActivityFeed = feed
            ))
        }
    }

    suspend fun setTrainingPartner(friendId: String) {
        val user = dao.getUserCharacterSync()
        if (user != null) {
            val friendName = dao.getFriendById(friendId)?.displayName ?: "Ally"
            dao.updateUserCharacter(user.copy(
                trainingPartnerId = friendId,
                trainingPartnerSharedStreak = 1
            ))
            // Insert alerts
            dao.insertNotification(
                SocialNotificationEntity(
                    title = "Training Partner Linked",
                    message = "You have established a battle agreement with $friendName. Complete workouts together to gain +50 XP and +10 Glory bonus multipliers!"
                )
            )
        }
    }

    suspend fun reactToActivity(activityId: Int, type: String) {
        val activity = dao.getActivityById(activityId) ?: return
        val updated = when (type) {
            "respect" -> {
                val toggled = !activity.userReactedRespect
                activity.copy(
                    userReactedRespect = toggled,
                    respectCount = activity.respectCount + if (toggled) 1 else -1
                )
            }
            "beast" -> {
                val toggled = !activity.userReactedBeast
                activity.copy(
                    userReactedBeast = toggled,
                    beastCount = activity.beastCount + if (toggled) 1 else -1
                )
            }
            "insane" -> {
                val toggled = !activity.userReactedInsane
                activity.copy(
                    userReactedInsane = toggled,
                    insaneCount = activity.insaneCount + if (toggled) 1 else -1
                )
            }
            "monarch" -> {
                val toggled = !activity.userReactedMonarch
                activity.copy(
                    userReactedMonarch = toggled,
                    monarchCount = activity.monarchCount + if (toggled) 1 else -1
                )
            }
            else -> activity
        }
        dao.updateActivity(updated)
    }

    suspend fun insertActivity(activity: FriendActivityEntity) {
        dao.insertActivity(activity)
    }

    suspend fun createFriendChallenge(
        opponentId: String,
        name: String,
        type: String,
        durationDays: Int,
        goal: Int,
        rewardXp: Int,
        rewardGp: Int
    ) {
        val friend = dao.getFriendById(opponentId) ?: return
        val challengeId = "chal_" + UUID.randomUUID().toString().take(6)
        
        val newChallenge = FriendChallengeEntity(
            challengeId = challengeId,
            challengeName = name,
            challengeType = type,
            durationDays = durationDays,
            targetGoal = goal,
            playerProgress = 0,
            opponentProgress = (1..15).random(), // Give opponent a bit of starting progress
            opponentId = opponentId,
            opponentName = friend.displayName,
            rewardXp = rewardXp,
            rewardGp = rewardGp,
            status = "ACTIVE",
            startTimestamp = System.currentTimeMillis(),
            endTimestamp = System.currentTimeMillis() + (durationDays * 24L * 3600 * 1000)
        )
        dao.insertChallenge(newChallenge)
        
        dao.insertNotification(
            SocialNotificationEntity(
                title = "Challenge Live",
                message = "New $name Battle is authorized against ${friend.displayName}. Win to gain +$rewardXp XP!"
            )
        )
    }

    suspend fun submitChallengeProgress(challengeId: String, amount: Int) {
        val ch = dao.getChallengeById(challengeId) ?: return
        if (ch.status != "ACTIVE") return
        
        val newPlayerProg = (ch.playerProgress + amount).coerceAtMost(ch.targetGoal)
        
        // Simulate opponent active progress too to make it feel real
        val newOppProg = (ch.opponentProgress + (1..15).random()).coerceAtMost(ch.targetGoal)
        
        var finalStatus = "ACTIVE"
        val user = dao.getUserCharacterSync()
        
        if (newPlayerProg >= ch.targetGoal && newOppProg < ch.targetGoal) {
            finalStatus = "PLAYER_WON"
            if (user != null) {
                // Award rewards
                dao.insertUserCharacter(user.copy(
                    xp = user.xp + ch.rewardXp,
                    completedChallengesCount = user.completedChallengesCount + 1
                ))
                val guild = dao.getGuildStateSync()
                if (guild != null) {
                    dao.insertGuildState(guild.copy(gloryPoints = guild.gloryPoints + ch.rewardGp))
                }
                dao.insertNotification(
                    SocialNotificationEntity(
                        title = "Challenge Victory!",
                        message = "DEFEATED ${ch.opponentName} in the ${ch.challengeName} Battle! Logged +${ch.rewardXp} XP and +${ch.rewardGp} Guild Glory."
                    )
                )
            }
        } else if (newOppProg >= ch.targetGoal && newPlayerProg < ch.targetGoal) {
            finalStatus = "OPPONENT_WON"
            dao.insertNotification(
                SocialNotificationEntity(
                    title = "Challenge Defeat",
                    message = "${ch.opponentName} claimed victory in the ${ch.challengeName} Battle. Focus your vectors!"
                )
            )
        } else if (newPlayerProg >= ch.targetGoal && newOppProg >= ch.targetGoal) {
            finalStatus = "PLAYER_WON" // tie goes to player
            if (user != null) {
                dao.insertUserCharacter(user.copy(
                    xp = user.xp + ch.rewardXp,
                    completedChallengesCount = user.completedChallengesCount + 1
                ))
                val guild = dao.getGuildStateSync()
                if (guild != null) {
                    dao.insertGuildState(guild.copy(gloryPoints = guild.gloryPoints + ch.rewardGp))
                }
            }
        }

        dao.insertChallenge(ch.copy(
            playerProgress = newPlayerProg,
            opponentProgress = newOppProg,
            status = finalStatus
        ))
    }

    // --- Private Helper Utilities ---

    private fun getFormattedToday(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return dateFormat.format(Date())
    }

    private suspend fun updateQuestsWithTrigger(targetType: String, amountAdded: Int) {
        val list = dao.getAllQuests().firstOrNull() ?: return
        list.forEach { q ->
            if (q.targetType == targetType && !q.isCompleted) {
                val newVal = q.currentValue + amountAdded
                val isDone = newVal >= q.targetValue
                dao.updateQuestProgress(q.id, newVal.coerceAtMost(q.targetValue), isDone)
            }
        }
    }

    private fun parseJsonList(json: String?): List<String> {
        if (json.isNullOrBlank() || json == "[]") return emptyList()
        return try {
            json.removeSurrounding("[", "]").split(",").map { it.trim().removeSurrounding("\"") }.filter { it.isNotBlank() }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun appendJsonList(json: String, item: String): String {
        val current = parseJsonList(json)
        if (item in current) return json
        return jsonHelperEncode(current + item)
    }

    private fun jsonHelperEncode(list: List<String>): String {
        return "[" + list.joinToString(",") { "\"$it\"" } + "]"
    }
}
