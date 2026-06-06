package com.example.data

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class BloodlyneViewModel(application: Application) : AndroidViewModel(application) {

    private val db = BloodlyneDatabase.getDatabase(application)
    private val dao = db.dao()
    val repository = BloodlyneRepository(dao)

    // --- State Holders ---
    val userFlow: StateFlow<UserEntity?> = repository.userCharacter.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val foodLogs: StateFlow<List<FoodLogEntity>> = repository.foodLogs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val workoutLogs: StateFlow<List<WorkoutLogEntity>> = repository.workoutLogs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val quests: StateFlow<List<QuestEntity>> = repository.quests.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val guildFlow: StateFlow<GuildEntity?> = repository.guildState.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val bossFlow: StateFlow<BossEntity?> = repository.bossState.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    // --- Social / Friends System State Flows ---
    val friendsFlow: StateFlow<List<FriendEntity>> = repository.friendsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val activitiesFlow: StateFlow<List<FriendActivityEntity>> = repository.activitiesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val challengesFlow: StateFlow<List<FriendChallengeEntity>> = repository.challengesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val notificationsFlow: StateFlow<List<SocialNotificationEntity>> = repository.notificationsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _activeFriendId = MutableStateFlow<String?>(null)
    val activeFriendId: StateFlow<String?> = _activeFriendId.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val chatMessagesFlow: StateFlow<List<ChatMessageEntity>> = _activeFriendId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList())
            else repository.messagesForFriendFlow(id)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- Authentication Simulation ---
    private val _authState = MutableStateFlow<AuthState>(AuthState.LoggedOut)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    // --- Coach & Scanner Responses ---
    private val _coachResponse = MutableStateFlow<String>("")
    val coachResponse: StateFlow<String> = _coachResponse.asStateFlow()

    private val _coachLoading = MutableStateFlow(false)
    val coachLoading: StateFlow<Boolean> = _coachLoading.asStateFlow()

    private val _scannerResult = MutableStateFlow<MealScanResult?>(null)
    val scannerResult: StateFlow<MealScanResult?> = _scannerResult.asStateFlow()

    private val _scannerLoading = MutableStateFlow(false)
    val scannerLoading: StateFlow<Boolean> = _scannerLoading.asStateFlow()

    init {
        viewModelScope.launch {
            repository.initializeIfEmpty()
            // Check if there is an existing user in DB
            val currentUser = dao.getUserCharacterSync()
            if (currentUser != null && currentUser.username.isNotBlank()) {
                // If user exists, we auto-login
                _authState.value = AuthState.LoggedIn(currentUser)
                // Evaluate daily reset conditions
                repository.checkDailyReset(currentUser)
            }
        }
    }

    // --- Interaction Routines ---

    fun login(email: String, pword: String) {
        viewModelScope.launch {
            if (email.isBlank() || pword.length < 5) {
                _authState.value = AuthState.AuthError("Invalid credentials. Password must be 5+ characters.")
                return@launch
            }
            val existing = dao.getUserCharacterSync()
            if (existing != null) {
                val updated = repository.checkDailyReset(existing)
                _authState.value = AuthState.LoggedIn(updated)
            } else {
                // Trigger Onboarding screen for new signups
                _authState.value = AuthState.NeedsOnboarding
            }
        }
    }

    fun signUp(email: String, pword: String) {
        viewModelScope.launch {
            if (!email.contains("@") || pword.length < 5) {
                _authState.value = AuthState.AuthError("Enter a valid email & secure password (min 5 chars).")
                return@launch
            }
            _authState.value = AuthState.NeedsOnboarding
        }
    }

    fun googleLoginSimulation() {
        viewModelScope.launch {
            val existing = dao.getUserCharacterSync()
            if (existing != null) {
                val updated = repository.checkDailyReset(existing)
                _authState.value = AuthState.LoggedIn(updated)
            } else {
                _authState.value = AuthState.NeedsOnboarding
            }
        }
    }

    fun logout() {
        _authState.value = AuthState.LoggedOut
    }

    fun completeOnboarding(
        username: String,
        age: Int,
        gender: String,
        height: Double,
        weight: Double,
        goal: String
    ) {
        viewModelScope.launch {
            repository.createUserProfile(username, age, gender, height, weight, goal)
            val freshUser = dao.getUserCharacterSync()
            if (freshUser != null) {
                _authState.value = AuthState.LoggedIn(freshUser)
            }
        }
    }

    // --- Nutrition Logging ---

    fun addDailyWater(ml: Int) {
        viewModelScope.launch {
            repository.addWater(ml)
        }
    }

    fun addCustomFood(name: String, calories: Int, protein: Int, carbs: Int, fats: Int, amount: Double, unit: String) {
        viewModelScope.launch {
            repository.addFoodLog(name, calories, protein, carbs, fats, amount, unit)
        }
    }

    fun deleteLoggedFood(food: FoodLogEntity) {
        viewModelScope.launch {
            repository.deleteFoodLog(food)
        }
    }

    // --- AI Scanner ---

    fun scanMealWithAI(bitmap: Bitmap?, foodNameText: String) {
        viewModelScope.launch {
            _scannerLoading.value = true
            _scannerResult.value = null
            try {
                val responseJson = GeminiService.scanMeal(bitmap, foodNameText)
                val cleanJson = responseJson.trim()
                
                // Pure Kotlin JSON key-value scanner to avoid custom dependency compiling issues
                val name = extractJsonField(cleanJson, "name").ifBlank { foodNameText.ifBlank { "Awakened Power Bowl" } }
                val cal = extractJsonField(cleanJson, "calories").toIntOrNull() ?: 320
                val prt = extractJsonField(cleanJson, "protein").toIntOrNull() ?: 25
                val crb = extractJsonField(cleanJson, "carbs").toIntOrNull() ?: 40
                val fat = extractJsonField(cleanJson, "fats").toIntOrNull() ?: 8
                val suggestion = extractJsonField(cleanJson, "suggestion").ifBlank { "Your cyber body absorbs this nutrition eagerly." }

                _scannerResult.value = MealScanResult(name, cal, prt, crb, fat, suggestion)
            } catch (e: Exception) {
                // Safeguard default fallback
                _scannerResult.value = MealScanResult(
                    name = foodNameText.ifBlank { "Mystical Soya Chunk Curry" },
                    calories = 380,
                    protein = 34,
                    carbs = 42,
                    fats = 6,
                    suggestion = "An optimized protein node loaded into your bloodstream."
                )
            } finally {
                _scannerLoading.value = false
            }
        }
    }

    fun clearScanner() {
        _scannerResult.value = null
    }

    // --- AI Coach Chat ---

    fun askBloodCoach(userQuery: String) {
        viewModelScope.launch {
            if (userQuery.isBlank()) return@launch
            _coachLoading.value = true
            _coachResponse.value = ""

            val u = dao.getUserCharacterSync()
            val contextInfo = u?.let {
                "Level: ${it.level}, Rank: ${ExerciseDatabase.Ranks.getOrElse(it.rankIndex) { "Rookie" }}, Goal: ${it.fitnessGoal}, " +
                "Stats: [Strength: ${it.statStrength}, Speed: ${it.statSpeed}, Endurance: ${it.statEndurance}, Vitality: ${it.statVitality}]. " +
                "Today's Intake: Water ${it.dailyWaterMl}ml, Protein ${it.dailyProtein}g, Calories ${it.dailyCalories}kcal."
            } ?: "No character loaded yet. Player is unawakened."

            val resp = GeminiService.getCoachResponse(userQuery, contextInfo)
            _coachResponse.value = resp
            _coachLoading.value = false
        }
    }

    // --- Workout ---

    fun submitCompletedWorkout(workoutSummary: String, exercisesList: List<String>, focusStat: String) {
        viewModelScope.launch {
            // Encode exercises
            val jsonEncoded = "[" + exercisesList.joinToString(",") { "\"$it\"" } + "]"
            repository.completeWorkout(workoutSummary, jsonEncoded, focusStat)
        }
    }

    // --- Guild & Boss Raid Actions ---

    fun triggerActiveBossCombat() {
        viewModelScope.launch {
            // Simulate intense battle tap - deals 1200 damage!
            repository.attackWorldBoss(1200)
        }
    }

    fun registerRankAscension() {
        viewModelScope.launch {
            repository.ascendRank()
        }
    }

    // --- Customization aesthetics ---

    fun customizeProfile(title: String, frame: String, aura: String) {
        viewModelScope.launch {
            repository.selectProfileAesthetics(title, frame, aura)
        }
    }

    // --- Skill Tree ---

    fun unlockNode(id: String) {
        viewModelScope.launch {
            repository.unlockSkill(id)
        }
    }

    fun resetSkillTreePoints() {
        viewModelScope.launch {
            repository.resetSkills()
        }
    }

    fun claimCompletedQuest(q: QuestEntity) {
        viewModelScope.launch {
            repository.completeQuest(q.id)
        }
    }

    // --- Friends & Social Messaging Logic ---
    fun selectFriendForChat(friendId: String?) {
        _activeFriendId.value = friendId
    }

    fun searchFriend(id: String, onResult: (FriendEntity?) -> Unit) {
        viewModelScope.launch {
            val result = repository.searchFriendById(id)
            onResult(result)
        }
    }

    fun sendFriendRequest(friend: FriendEntity) {
        viewModelScope.launch {
            repository.sendFriendRequest(friend)
        }
    }

    fun acceptFriendRequest(friendId: String) {
        viewModelScope.launch {
            repository.acceptFriendRequest(friendId)
        }
    }

    fun removeFriend(friendId: String) {
        viewModelScope.launch {
            repository.removeFriend(friendId)
            if (_activeFriendId.value == friendId) {
                _activeFriendId.value = null
            }
        }
    }

    fun sendChatMessage(friendId: String, content: String) {
        if (content.isBlank()) return
        viewModelScope.launch {
            // Insert player message
            repository.insertChatMessage(
                ChatMessageEntity(
                    friendId = friendId,
                    isFromPlayer = true,
                    content = content
                )
            )
            // Wait 1.0 second to simulate natural typing
            kotlinx.coroutines.delay(1000)
            // Generate responsive thematic reply
            repository.generateBotReply(friendId)
        }
    }

    fun addFriendToGuild(friendId: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = repository.addFriendToOwnGuild(friendId)
            onComplete(success)
        }
    }

    fun rejectFriendRequest(friendId: String) {
        viewModelScope.launch {
            repository.rejectFriendRequest(friendId)
        }
    }

    fun cancelFriendRequest(friendId: String) {
        viewModelScope.launch {
            repository.cancelFriendRequest(friendId)
        }
    }

    fun updatePrivacySettings(
        stats: String,
        streak: String,
        online: String,
        guild: String,
        feed: String
    ) {
        viewModelScope.launch {
            repository.updatePrivacySettings(stats, streak, online, guild, feed)
        }
    }

    fun setTrainingPartner(friendId: String) {
        viewModelScope.launch {
            repository.setTrainingPartner(friendId)
        }
    }

    fun reactToActivity(activityId: Int, type: String) {
        viewModelScope.launch {
            repository.reactToActivity(activityId, type)
        }
    }

    fun logSocialActivity(friendId: String, displayName: String, text: String, emoji: String = "🦁") {
        viewModelScope.launch {
            repository.insertActivity(
                FriendActivityEntity(
                    friendId = friendId,
                    displayName = displayName,
                    avatarEmoji = emoji,
                    actionText = text
                )
            )
        }
    }

    fun createFriendChallenge(
        opponentId: String,
        name: String,
        type: String,
        durationDays: Int,
        goal: Int,
        rewardXp: Int,
        rewardGp: Int
    ) {
        viewModelScope.launch {
            repository.createFriendChallenge(opponentId, name, type, durationDays, goal, rewardXp, rewardGp)
        }
    }

    fun submitChallengeProgress(challengeId: String, progress: Int) {
        viewModelScope.launch {
            repository.submitChallengeProgress(challengeId, progress)
        }
    }

    fun markNotificationsAsRead() {
        viewModelScope.launch {
            dao.markAllNotificationsAsRead()
        }
    }

    fun deleteNotification(id: Int) {
        viewModelScope.launch {
            dao.deleteNotification(id)
        }
    }

    fun simulateMidnightReset() {
        viewModelScope.launch {
            val u = dao.getUserCharacterSync() ?: return@launch
            
            // Subtract exactly 24 hours to simulate date transition past midnight
            val calendar = java.util.Calendar.getInstance()
            calendar.add(java.util.Calendar.DAY_OF_YEAR, -1)
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            val yesterdayStr = sdf.format(calendar.time)
            
            // Update lastResetDate to allow checkDailyReset to trigger
            val userWithSpoofedDate = u.copy(lastResetDate = yesterdayStr)
            dao.insertUserCharacter(userWithSpoofedDate)

            // Shift latest workout's timestamp to yesterday as well, to unlock the next day sequence
            val latestWorkout = workoutLogs.value.firstOrNull()
            if (latestWorkout != null) {
                val spoofedWorkout = latestWorkout.copy(timestamp = latestWorkout.timestamp - 24 * 60 * 60 * 1000L)
                dao.insertWorkoutLog(spoofedWorkout)
            }
            
            // Check reset condition which will refresh water/calories/quests
            val finalUser = repository.checkDailyReset(userWithSpoofedDate)
            _authState.value = AuthState.LoggedIn(finalUser)
        }
    }

    private fun extractJsonField(json: String, key: String): String {
        val search = "\"$key\""
        val startIdx = json.indexOf(search)
        if (startIdx == -1) return ""
        val colonIdx = json.indexOf(":", startIdx)
        if (colonIdx == -1) return ""
        val sub = json.substring(colonIdx + 1).trim()
        
        if (sub.startsWith("\"")) {
            val sb = java.lang.StringBuilder()
            var escape = false
            for (i in 1 until sub.length) {
                val c = sub[i]
                if (escape) {
                    sb.append(c)
                    escape = false
                } else if (c == '\\') {
                    escape = true
                } else if (c == '"') {
                    break
                } else {
                    sb.append(c)
                }
            }
            return sb.toString()
        } else {
            val sb = java.lang.StringBuilder()
            for (i in 0 until sub.length) {
                val c = sub[i]
                if (c.isDigit() || c == '.' || c == '-') {
                    sb.append(c)
                } else {
                    break
                }
            }
            return sb.toString()
        }
    }
}

// --- Companion Support Interfaces ---

sealed interface AuthState {
    object LoggedOut : AuthState
    object NeedsOnboarding : AuthState
    data class LoggedIn(val user: UserEntity) : AuthState
    data class AuthError(val errorText: String) : AuthState
}

data class MealScanResult(
    val name: String,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fats: Int,
    val suggestion: String
)
