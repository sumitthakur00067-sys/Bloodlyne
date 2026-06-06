package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardAndNav(
    viewModel: BloodlyneViewModel,
    user: UserEntity,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) } // 0=Home, 1=Quests, 2=Progress, 3=Guild, 4=Profile
    var activeSubScreen by remember { mutableStateOf<String?>(null) } // "Workout", "Nutrition", "AI Coach"

    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            if (activeSubScreen == null) {
                NavigationBar(
                    containerColor = Color(0xFF0F0F0F),
                    modifier = Modifier
                        .border(BorderStroke(1.dp, Color(0xFF1E1E1E)))
                        .windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    val tabs = listOf(
                        Triple("Home", Icons.Default.Home, 0),
                        Triple("Quests", Icons.Default.List, 1),
                        Triple("Progress", Icons.Default.DirectionsRun, 2),
                        Triple("Guild", Icons.Default.Group, 3),
                        Triple("Profile", Icons.Default.Person, 4)
                    )

                    tabs.forEach { (title, icon, idx) ->
                        val isSelected = selectedTab == idx
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { selectedTab = idx },
                            icon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = title,
                                    tint = if (isSelected) NeonRedGlow else TextGray
                                )
                            },
                            label = {
                                Text(
                                    text = title,
                                    color = if (isSelected) Color.White else TextGray,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    style = Typography.labelSmall
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = Color(0xFF2A0000)
                            )
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            // Hot trigger for workout completion
            if (activeSubScreen == null && selectedTab == 0) {
                FloatingActionButton(
                    onClick = { activeSubScreen = "Workout" },
                    containerColor = BloodRedPrimary,
                    contentColor = Color.White,
                    modifier = Modifier.padding(bottom = 12.dp).testTag("quick_workout_fab")
                ) {
                    Icon(
                        imageVector = Icons.Default.FitnessCenter,
                        contentDescription = "Begin Workout"
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BlackBackground)
                .padding(if (activeSubScreen != null) PaddingValues(0.dp) else innerPadding)
        ) {
            AnimatedContent(
                targetState = activeSubScreen,
                label = "SubScreenNavigation"
            ) { sub ->
                if (sub != null) {
                    when (sub) {
                        "Workout" -> WorkoutMainScreen(
                            viewModel = viewModel,
                            user = user,
                            onBack = { activeSubScreen = null }
                        )
                        "Nutrition" -> NutritionManagerScreen(
                            viewModel = viewModel,
                            user = user,
                            onBack = { activeSubScreen = null }
                        )
                        "AI Coach" -> AICoachChatScreen(
                            viewModel = viewModel,
                            user = user,
                            onBack = { activeSubScreen = null }
                        )
                        "Social Hub" -> SocialHubScreen(
                            viewModel = viewModel,
                            user = user,
                            onBack = { activeSubScreen = null }
                        )
                    }
                } else {
                    // Standard navigation tabs
                    when (selectedTab) {
                        0 -> MainHomeTab(
                            viewModel = viewModel,
                            user = user,
                            navigateToWorkout = { activeSubScreen = "Workout" },
                            navigateToNutrition = { activeSubScreen = "Nutrition" },
                            navigateToCoach = { activeSubScreen = "AI Coach" },
                            navigateToSocial = { activeSubScreen = "Social Hub" }
                        )
                        1 -> QuestsTab(viewModel = viewModel)
                        2 -> ProgressStatsTab(viewModel = viewModel, user = user)
                        3 -> GuildRaidTab(viewModel = viewModel, user = user)
                        4 -> ProfileAestheticsTab(viewModel = viewModel, user = user)
                        else -> MainHomeTab(
                            viewModel = viewModel,
                            user = user,
                            navigateToWorkout = { activeSubScreen = "Workout" },
                            navigateToNutrition = { activeSubScreen = "Nutrition" },
                            navigateToCoach = { activeSubScreen = "AI Coach" },
                            navigateToSocial = { activeSubScreen = "Social Hub" }
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// TABS 1: MAIN HOME DASHBOARD
// ==========================================
@Composable
fun MainHomeTab(
    viewModel: BloodlyneViewModel,
    user: UserEntity,
    navigateToWorkout: () -> Unit,
    navigateToNutrition: () -> Unit,
    navigateToCoach: () -> Unit,
    navigateToSocial: () -> Unit,
    modifier: Modifier = Modifier
) {
    val quests by viewModel.quests.collectAsState()
    val activeQuest = quests.firstOrNull { !it.isCompleted }
    var showWaterDialog by remember { mutableStateOf(false) }

    // --- Friends & Social States ---
    val friendsList by viewModel.friendsFlow.collectAsState()
    val activeFriendsList = friendsList.filter { it.status == "FRIEND" }
    val pendingFriendsList = friendsList.filter { it.status == "PENDING" }

    var showAllianceDialog by remember { mutableStateOf(false) }
    var searchInput by remember { mutableStateOf("") }
    var searchResult by remember { mutableStateOf<FriendEntity?>(null) }
    var searchAttempted by remember { mutableStateOf(false) }
    var searchFeedbackMessage by remember { mutableStateOf("") }
    var inviteStatusMessage by remember { mutableStateOf<String?>(null) }

    var chattingFriend by remember { mutableStateOf<FriendEntity?>(null) }
    var chatTextInput by remember { mutableStateOf("") }
    val chatMessages by viewModel.chatMessagesFlow.collectAsState()

    if (showWaterDialog) {
        Dialog(
            onDismissRequest = { showWaterDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F0F0F)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
                    .border(1.dp, BloodRedPrimary, shape = RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "WATER SENSOR REGULATOR",
                            style = Typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        IconButton(onClick = { showWaterDialog = false }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }

                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(100.dp)) {
                        CircleGoalDial(
                            progress = user.dailyWaterMl / 3000f,
                            color = Color(0xFF00AAFF),
                            secondaryColor = Color(0xFF003050),
                            size = 100.dp
                        ) {
                            Text(
                                text = "${((user.dailyWaterMl / 3000f) * 100).toInt().coerceIn(0, 100)}%",
                                style = Typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = "Vessel hydration task: drink 3 Liters of water daily. Current dose: ${user.dailyWaterMl} ml / 3000 ml.",
                        style = Typography.bodyMedium,
                        color = TextGray,
                        textAlign = TextAlign.Center
                    )

                    // Selection buttons
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf(
                            Triple(250, "SHOT INJECTOR", "+250 ml"),
                            Triple(500, "PLASMA FLASK", "+500 ml"),
                            Triple(1000, "HYDRO-CORE CELL", "+1000 ml (1.0 L)")
                        ).forEach { (amt, label, display) ->
                            Button(
                                onClick = {
                                    viewModel.addDailyWater(amt)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF141414)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .border(1.dp, Color(0xFF00AAFF), shape = RoundedCornerShape(12.dp)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Default.LocalDrink, contentDescription = null, tint = Color(0xFF00AAFF))
                                        Text(text = label, style = Typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                    Text(text = display, style = Typography.labelLarge, color = Color(0xFF00AAFF), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // A big finish target
                    val remaining = (3000 - user.dailyWaterMl).coerceAtLeast(0)
                    if (remaining > 0) {
                        Button(
                            onClick = {
                                viewModel.addDailyWater(remaining)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .background(Brush.horizontalGradient(listOf(Color(0xFF005588), Color(0xFF0088CC))), shape = RoundedCornerShape(12.dp)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("COMPLETE 3L TARGET (+${remaining} ml)", style = Typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0x3B00BA00), shape = RoundedCornerShape(12.dp))
                                .border(1.dp, Color.Green, shape = RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("✓ 3L WATER MATRIX DEPLOYED", color = Color.Green, style = Typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // --- Social Alliance Hub Dialog ---
    if (showAllianceDialog) {
        Dialog(
            onDismissRequest = { 
                showAllianceDialog = false 
                searchAttempted = false
                inviteStatusMessage = null
            },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0C0C0C)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
                    .fillMaxHeight(0.85f)
                    .border(1.dp, BloodRedPrimary, shape = RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxSize()
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(imageVector = Icons.Default.Group, contentDescription = null, tint = NeonRedGlow)
                            Text(
                                "ALLIANCE GATEWAY",
                                style = Typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(onClick = { 
                            showAllianceDialog = false 
                            searchAttempted = false
                            inviteStatusMessage = null
                        }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }

                    Divider(color = Color(0xFF1F1F1F), thickness = 1.dp, modifier = Modifier.padding(vertical = 12.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Section 1: Search Friend ID
                        item {
                            Text(
                                "LINK-SEARCH VESSEL BY USER ID",
                                style = Typography.labelSmall,
                                color = BloodRedPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            OutlinedTextField(
                                value = searchInput,
                                onValueChange = { searchInput = it },
                                placeholder = { Text("Enter vessel id... (e.g., cyber_titan)", color = TextGray, style = Typography.bodyMedium) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BloodRedPrimary,
                                    unfocusedBorderColor = DarkGrayBorder,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                )
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            // Chip Recommendations to let users test instantly
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("cyber_titan", "blood_phoenix", "shadow_stalker", "valkyrie_7", "iron_fist").forEach { id ->
                                    Box(
                                        modifier = Modifier
                                            .background(if (searchInput == id) Color(0xFF3A0000) else Color(0xFF161616), shape = RoundedCornerShape(8.dp))
                                            .border(1.dp, if (searchInput == id) BloodRedPrimary else Color.Transparent, shape = RoundedCornerShape(8.dp))
                                            .clickable {
                                                searchInput = id
                                                viewModel.searchFriend(id) { res ->
                                                    searchResult = res
                                                    searchAttempted = true
                                                    searchFeedbackMessage = if (res == null) "Terminal Error: ID '$id' is invalid." else ""
                                                }
                                            }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(text = "@$id", color = if (searchInput == id) Color.White else NeonRedGlow, style = Typography.labelSmall, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Button(
                                onClick = {
                                    if (searchInput.isNotBlank()) {
                                        viewModel.searchFriend(searchInput.trim()) { res ->
                                            searchResult = res
                                            searchAttempted = true
                                            searchFeedbackMessage = if (res == null) "Terminal Error: ID '${searchInput}' not found." else ""
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Text("INITIATE SENSOR SEARCH", color = Color.White, style = Typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Search results block
                        if (searchAttempted) {
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF131313)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, Color(0xFF2A2A2A), shape = RoundedCornerShape(12.dp))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        val res = searchResult
                                        if (res != null) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(text = res.displayName, style = Typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                                    Text(text = "@${res.friendId} (Class: ${res.fitnessGoal})", style = Typography.bodySmall, color = TextGray)
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .background(Color(0xFF2E0000), shape = RoundedCornerShape(4.dp))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text("LVL ${res.level}", color = NeonRedGlow, style = Typography.labelSmall)
                                                }
                                            }

                                            Text(
                                                text = "Stats: STR ${res.statStrength} | SPD ${res.statSpeed} | END ${res.statEndurance} | VIT ${res.statVitality}",
                                                style = Typography.bodySmall,
                                                color = Color.LightGray
                                            )

                                            val isPending = friendsList.any { it.friendId == res.friendId && it.status == "PENDING" }
                                            val isFriend = friendsList.any { it.friendId == res.friendId && it.status == "FRIEND" }

                                            if (isFriend) {
                                                Button(
                                                    onClick = {},
                                                    enabled = false,
                                                    colors = ButtonDefaults.buttonColors(disabledContainerColor = Color(0xFF1E2F1E)),
                                                    modifier = Modifier.fillMaxWidth().height(36.dp)
                                                ) {
                                                    Text("✓ DIRECT LINK ESTABLISHED", color = Color.Green, style = Typography.labelSmall)
                                                }
                                            } else if (isPending) {
                                                Button(
                                                    onClick = {},
                                                    enabled = false,
                                                    colors = ButtonDefaults.buttonColors(disabledContainerColor = Color(0xFF251A1A)),
                                                    modifier = Modifier.fillMaxWidth().height(36.dp)
                                                ) {
                                                    Text("LINK TRANS-LOG PENDING", color = Color.Yellow, style = Typography.labelSmall)
                                                }
                                            } else {
                                                Button(
                                                    onClick = {
                                                        viewModel.sendFriendRequest(res)
                                                        searchResult = res.copy(status = "PENDING")
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                                                    modifier = Modifier.fillMaxWidth().height(36.dp)
                                                ) {
                                                    Text("SEND LINK REQUEST", color = Color.White, style = Typography.labelSmall, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        } else {
                                            Text(searchFeedbackMessage, color = NeonRedGlow, style = Typography.bodySmall, modifier = Modifier.padding(vertical = 4.dp))
                                        }
                                    }
                                }
                            }
                        }

                        // Section 2: Outgoing Requests (Simulate acceptance)
                        if (pendingFriendsList.isNotEmpty()) {
                            item {
                                Text(
                                    "PENDING SOVEREIGN LINKS",
                                    style = Typography.labelSmall,
                                    color = Color.Yellow,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }

                            items(pendingFriendsList) { req ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFF14120C), shape = RoundedCornerShape(12.dp))
                                        .border(1.dp, Color(0xFF33290E), shape = RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(req.displayName, style = Typography.bodyMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                        Text("@${req.friendId}", style = Typography.bodySmall, color = TextGray)
                                    }

                                    Button(
                                        onClick = {
                                            viewModel.acceptFriendRequest(req.friendId)
                                            searchAttempted = false
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8C640C)),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.height(30.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp)
                                    ) {
                                        Text("ACCEPT TRANSMISSION", style = Typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // Section 3: Competitive Leaderboard (Player + Friends)
                        item {
                            Text(
                                "ALLIANCE COMPETITIVE LADDER",
                                style = Typography.labelSmall,
                                color = BloodRedPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }

                        val ladderList = (friendsList.filter { it.status == "FRIEND" } + FriendEntity(
                            friendId = "player_node",
                            displayName = "${user.username} (You)",
                            level = user.level,
                            rankIndex = user.rankIndex,
                            xp = user.xp,
                            fitnessGoal = user.fitnessGoal,
                            status = "FRIEND"
                        )).sortedWith(
                            compareByDescending<FriendEntity> { it.level }
                                .thenByDescending { it.xp }
                        )

                        itemsIndexed(ladderList) { idx, entry ->
                            val isPlayer = entry.friendId == "player_node"
                            val borderThickness = if (isPlayer) 1.5.dp else 1.dp
                            val borderColor = if (isPlayer) BloodRedPrimary else Color(0xFF222222)
                            val containerColor = if (isPlayer) Color(0xFF1A0A0A) else Color(0xFF101010)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(containerColor, shape = RoundedCornerShape(12.dp))
                                    .border(borderThickness, borderColor, shape = RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Ladder Index
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(if (idx == 0) RankGold else Color.Black, shape = CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        style = Typography.labelSmall,
                                        color = if (idx == 0) Color.Black else Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                // User Details
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(text = entry.displayName, style = Typography.bodyMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                        if (isPlayer) {
                                            Box(
                                                modifier = Modifier
                                                    .background(BloodRedPrimary, shape = RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                            ) {
                                                Text("YOU", color = Color.White, style = Typography.labelSmall, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    val rankLabel = ExerciseDatabase.Ranks.getOrNull(entry.rankIndex) ?: "Rookie"
                                    Text(
                                        text = "$rankLabel | Lvl ${entry.level} | ${entry.xp} XP",
                                        style = Typography.bodySmall,
                                        color = TextGray
                                    )
                                }

                                // Interactive Friend Actions (Chat, Guild Add)
                                if (!isPlayer) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        // Chat Button
                                        IconButton(
                                            onClick = {
                                                viewModel.selectFriendForChat(entry.friendId)
                                                chattingFriend = entry
                                            },
                                            modifier = Modifier
                                                .size(34.dp)
                                                .background(Color(0xFF222222), shape = RoundedCornerShape(6.dp))
                                        ) {
                                            Icon(imageVector = Icons.Default.Send, contentDescription = "Chat", tint = NeonRedGlow, modifier = Modifier.size(16.dp))
                                        }

                                        // Guild Add Button
                                        val guildState = viewModel.guildFlow.collectAsState().value
                                        val isAdded = entry.isInGuild
                                        IconButton(
                                            onClick = {
                                                viewModel.addFriendToGuild(entry.friendId) { success ->
                                                    if (success) {
                                                        inviteStatusMessage = "Linked! ${entry.displayName} remains added to Crimson Syndicate."
                                                    } else {
                                                        val details = if ((guildState?.activeMembersCount ?: 0) >= 15) {
                                                            "Lobby full! Syndicate roster holds peak capacity (15/15)."
                                                        } else {
                                                            "Error establishing link. Friend status active?"
                                                        }
                                                        inviteStatusMessage = "Alert: $details"
                                                    }
                                                }
                                            },
                                            modifier = Modifier
                                                .size(34.dp)
                                                .background(if (isAdded) Color(0x3B00BA00) else Color(0x2E0909), shape = RoundedCornerShape(6.dp))
                                        ) {
                                            Icon(
                                                imageVector = if (isAdded) Icons.Default.CheckCircle else Icons.Default.Add,
                                                contentDescription = "Add Guild",
                                                tint = if (isAdded) Color.Green else NeonRedGlow,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (inviteStatusMessage != null) {
                        Text(
                            text = inviteStatusMessage ?: "",
                            color = if (inviteStatusMessage?.startsWith("Alert") == true) NeonRedGlow else Color.Green,
                            style = Typography.bodySmall,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                        )
                    }
                }
            }
        }
    }

    // Direct Comms (Chat Dialog)
    chattingFriend?.let { friend ->
        Dialog(
            onDismissRequest = { 
                chattingFriend = null 
                viewModel.selectFriendForChat(null)
            },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F0F0F)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
                    .fillMaxHeight(0.8f)
                    .border(1.dp, BloodRedPrimary, shape = RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp).fillMaxSize()) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(modifier = Modifier.size(8.dp).background(Color.Green, shape = CircleShape))
                            Column {
                                Text(friend.displayName, style = Typography.bodyMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                Text("@${friend.friendId} (Comms Node Active)", style = Typography.bodySmall, color = TextGray)
                            }
                        }
                        IconButton(onClick = { 
                            chattingFriend = null 
                            viewModel.selectFriendForChat(null)
                        }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = null, tint = Color.White)
                        }
                    }

                    Divider(color = Color(0xFF1E1E1E), modifier = Modifier.padding(vertical = 10.dp))

                    // Message list
                    val lazyListState = rememberLazyListState()
                    LaunchedEffect(chatMessages.size) {
                        if (chatMessages.isNotEmpty()) {
                            lazyListState.animateScrollToItem(chatMessages.size - 1)
                        }
                    }

                    LazyColumn(
                        state = lazyListState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (chatMessages.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "No historic transmissions decrypted. Type below to begin security link.",
                                        color = TextGray,
                                        style = Typography.bodySmall,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            items(chatMessages) { msg ->
                                val isMe = msg.isFromPlayer
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                                ) {
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isMe) BloodRedPrimary else Color(0xFF1C1C1C)
                                        ),
                                        shape = RoundedCornerShape(
                                            topStart = 12.dp,
                                            topEnd = 12.dp,
                                            bottomStart = if (isMe) 12.dp else 0.dp,
                                            bottomEnd = if (isMe) 0.dp else 12.dp
                                        ),
                                        modifier = Modifier.widthIn(max = 260.dp)
                                    ) {
                                        Text(
                                            text = msg.content,
                                            color = Color.White,
                                            style = Typography.bodyMedium,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Typing area
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = chatTextInput,
                            onValueChange = { chatTextInput = it },
                            placeholder = { Text("Enter payload signal...", color = TextGray, style = Typography.bodyMedium) },
                            modifier = Modifier.weight(1f),
                            maxLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BloodRedPrimary,
                                unfocusedBorderColor = DarkGrayBorder,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )

                        IconButton(
                            onClick = {
                                if (chatTextInput.isNotBlank()) {
                                    viewModel.sendChatMessage(friend.friendId, chatTextInput.trim())
                                    chatTextInput = ""
                                }
                            },
                            modifier = Modifier
                                .background(BloodRedPrimary, shape = CircleShape)
                                .size(48.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Send, contentDescription = "Send Message", tint = Color.White)
                        }
                    }
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(id = com.example.R.drawable.ic_bloodlyne_logo),
                    contentDescription = "Bloodlyne Logo",
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.5.dp, BloodRedPrimary, shape = RoundedCornerShape(8.dp))
                )
                Column {
                    Text(
                        text = "BLOODLYNE SYSTEM",
                        style = Typography.labelSmall,
                        color = BloodRedPrimary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "Vessel: ${user.username.uppercase()}",
                        style = Typography.titleLarge,
                        color = Color.White
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = navigateToSocial,
                    modifier = Modifier
                        .background(Color(0xFF161616), shape = RoundedCornerShape(8.dp))
                        .border(1.5.dp, BloodRedPrimary, shape = RoundedCornerShape(8.dp))
                        .testTag("launch_social_hub_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Group,
                        contentDescription = "Allies & Friends Hub",
                        tint = NeonRedGlow
                    )
                }

                IconButton(
                    onClick = navigateToCoach,
                    modifier = Modifier
                        .background(Color(0xFF161616), shape = RoundedCornerShape(8.dp))
                        .border(1.1.dp, BloodRedPrimary, shape = RoundedCornerShape(8.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.SmartToy,
                        contentDescription = "AI Coach Link",
                        tint = NeonRedGlow
                    )
                }
            }
        }

        // Procedural Character Card
        RPGCharacterCard(user = user)

        // XP Progress Indicator Bar
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkCardBg, shape = RoundedCornerShape(24.dp))
                .border(1.dp, DarkGrayBorder, shape = RoundedCornerShape(24.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "EXPERIENCE NODE",
                    style = Typography.labelSmall,
                    color = TextGray
                )
                Text(
                    text = "${user.xp} / ${user.xpNeeded} XP",
                    style = Typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            val progressRatio = (user.xp.toFloat() / user.xpNeeded.toFloat()).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .background(Color.Black, shape = RoundedCornerShape(5.dp))
                    .clip(RoundedCornerShape(5.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressRatio)
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(
                                colors = XpBarGradient
                            )
                        )
                )
            }
        }

        // Nutrition & Goals Summary
        Text(
            text = "BIOLOGICAL WELLNESS INTEL",
            style = Typography.labelSmall,
            color = BloodRedPrimary,
            letterSpacing = 1.5.sp,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Water Dial (Target 3000ml)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(DarkCardBg, shape = RoundedCornerShape(24.dp))
                    .border(1.dp, DarkGrayBorder, shape = RoundedCornerShape(24.dp))
                    .clickable { showWaterDialog = true }
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircleGoalDial(
                        progress = user.dailyWaterMl / 3000f,
                        color = Color(0xFF00AAFF),
                        secondaryColor = Color(0xFF003050),
                        size = 70.dp
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalDrink,
                            contentDescription = "Water",
                            tint = Color(0xFF00AAFF),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("WATER INTAKE", style = Typography.labelSmall, color = TextGray)
                    Text("${user.dailyWaterMl} / 3000 ml", style = Typography.bodyMedium, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // Calorie Goals (Target 2500 kcal)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(DarkCardBg, shape = RoundedCornerShape(24.dp))
                    .border(1.dp, DarkGrayBorder, shape = RoundedCornerShape(24.dp))
                    .clickable { navigateToNutrition() }
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircleGoalDial(
                        progress = user.dailyCalories / 2500f,
                        color = Color(0xFFFF9F00),
                        secondaryColor = Color(0xFF503000),
                        size = 70.dp
                    ) {
                        Icon(
                            imageVector = Icons.Default.Restaurant,
                            contentDescription = "Calories",
                            tint = Color(0xFFFF9F00),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("DAILY FUEL", style = Typography.labelSmall, color = TextGray)
                    Text("${user.dailyCalories} / 2500 kcal", style = Typography.bodyMedium, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Card: Alliance and Friends competitive card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BloodRedPrimary, shape = RoundedCornerShape(24.dp))
                .clickable { showAllianceDialog = true },
            colors = CardDefaults.cardColors(containerColor = DarkCardBg),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(imageVector = Icons.Default.Group, contentDescription = "Alliance Node", tint = NeonRedGlow)
                        Text(
                            text = "ALLIANCE CENTRAL LINK",
                            style = Typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF2E0909), shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${activeFriendsList.size} PEERS LINKED",
                            color = NeonRedGlow,
                            style = Typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = "Sync with other vessels to compare rankings, XP, and coordinate guild roster limits. Link-search user IDs to expand the syndicate.",
                    style = Typography.bodyMedium,
                    color = TextGray
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Competitive Ladder: Rank / Level / XP Tracker",
                        style = Typography.bodySmall,
                        color = TextGray,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "MANAGE ALLIANCE →",
                        style = Typography.labelSmall,
                        color = NeonRedGlow,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // ==========================================
        // SYSTEM TARGETS AND REQUIREMENTS MODULES
        // ==========================================
        val workoutLogs by viewModel.workoutLogs.collectAsState()
        val completedToday = workoutLogs.any {
            val cal1 = java.util.Calendar.getInstance().apply { timeInMillis = it.timestamp }
            val cal2 = java.util.Calendar.getInstance().apply { timeInMillis = System.currentTimeMillis() }
            cal1.get(java.util.Calendar.YEAR) == cal2.get(java.util.Calendar.YEAR) &&
            cal1.get(java.util.Calendar.DAY_OF_YEAR) == cal2.get(java.util.Calendar.DAY_OF_YEAR)
        }

        val userWeight = if (user.weight > 0.0) user.weight else 70.0
        val targetMultiplier = when (user.fitnessGoal) {
            "Strength" -> 2.2
            "Hypertrophy" -> 2.0
            else -> 1.6
        }
        val proteinTarget = (userWeight * targetMultiplier).toInt()
        val proteinRatio = if (proteinTarget > 0) (user.dailyProtein.toFloat() / proteinTarget.toFloat()).coerceIn(0f, 1f) else 0f

        Text(
            text = "CRITICAL TARGET MODULES (CLICK CARD TO ACCESS)",
            style = Typography.labelSmall,
            color = BloodRedPrimary,
            letterSpacing = 1.5.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 4.dp)
        )

        // Card 1: Protein Plan tracking
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp, 
                    if (user.dailyProtein >= proteinTarget) Color.Green else DarkGrayBorder, 
                    shape = RoundedCornerShape(24.dp)
                )
                .clickable { navigateToNutrition() },
            colors = CardDefaults.cardColors(containerColor = DarkCardBg),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = Icons.Default.FlashOn,
                            contentDescription = "Protein Plan",
                            tint = if (user.dailyProtein >= proteinTarget) Color.Green else NeonRedGlow
                        )
                        Text(
                            text = "PROTEIN PLAN TRACKING",
                            style = Typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(
                                if (user.dailyProtein >= proteinTarget) Color(0x3B00BA00) else Color(0x3BBA0000), 
                                shape = RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (user.dailyProtein >= proteinTarget) "CHARGED" else "SYNTHESIZING",
                            color = if (user.dailyProtein >= proteinTarget) Color.Green else NeonRedGlow,
                            style = Typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = "${user.fitnessGoal} Target: ${targetMultiplier}g protein per kg of bodyweight (${userWeight.toInt()}kg) = ${proteinTarget}g daily payload.",
                    style = Typography.bodyMedium,
                    color = TextGray
                )

                // Protein Progress Bar
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "METABOLIC ABSORPTION",
                            style = Typography.labelSmall,
                            color = TextGray
                        )
                        Text(
                            text = "${user.dailyProtein} / ${proteinTarget} g",
                            style = Typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .background(Color.Black, shape = RoundedCornerShape(4.dp))
                            .clip(RoundedCornerShape(4.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(proteinRatio)
                                .fillMaxHeight()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = if (user.dailyProtein >= proteinTarget) listOf(Color.Green, Color(0xFF00AA55)) else XpBarGradient
                                    )
                                )
                        )
                    }
                }

                Text(
                    text = if (user.dailyProtein >= proteinTarget) 
                        "✓ Daily protein target satisfied. Muscle rebuild matrix fully active!" 
                        else 
                        "⚠ Pending intake: ${proteinTarget - user.dailyProtein}g of protein remaining. Tap quick log injectors below:",
                    style = Typography.bodySmall,
                    color = if (user.dailyProtein >= proteinTarget) Color.Green else Color.LightGray,
                    fontWeight = FontWeight.Medium
                )

                if (user.dailyProtein < proteinTarget) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(20, 50).forEach { amt ->
                            Button(
                                onClick = {
                                    viewModel.addCustomFood(
                                        "Bloodlyne Amino Feed", 
                                        calories = amt * 4, 
                                        protein = amt, 
                                        carbs = 0, 
                                        fats = 0, 
                                        amount = 1.0, 
                                        unit = "serving"
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF161616)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .border(1.dp, BloodRedPrimary, shape = RoundedCornerShape(12.dp)),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("+$amt G", style = Typography.labelSmall, color = NeonRedGlow, fontWeight = FontWeight.Bold)
                            }
                        }
                        
                        val neededP = (proteinTarget - user.dailyProtein).coerceAtLeast(0)
                        if (neededP > 0) {
                            Button(
                                onClick = {
                                    viewModel.addCustomFood(
                                        "Biomass Protein Max-Payload", 
                                        calories = neededP * 4, 
                                        protein = neededP, 
                                        carbs = 0, 
                                        fats = 0, 
                                        amount = 1.0, 
                                        unit = "injection"
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(38.dp),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("COMPLETE", style = Typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Card 1.5: Water Hydration tracking (3L target)
        val waterRatio = (user.dailyWaterMl.toFloat() / 3000f).coerceIn(0f, 1f)
        val isWaterSatisfied = user.dailyWaterMl >= 3000
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp, 
                    if (isWaterSatisfied) Color.Green else Color(0xFF00AAFF), 
                    shape = RoundedCornerShape(24.dp)
                )
                .clickable { showWaterDialog = true },
            colors = CardDefaults.cardColors(containerColor = DarkCardBg),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = Icons.Default.LocalDrink,
                            contentDescription = "Hydration Goal",
                            tint = if (isWaterSatisfied) Color.Green else Color(0xFF00AAFF)
                        )
                        Text(
                            text = "WATER HYDRATION TRACKING",
                            style = Typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(
                                if (isWaterSatisfied) Color(0x3B00BA00) else Color(0x3B005588), 
                                shape = RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isWaterSatisfied) "SATURATED" else "HYDRATING",
                            color = if (isWaterSatisfied) Color.Green else Color(0xFF00AAFF),
                            style = Typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = "Vessel daily fluid requirements calibrated to 3000 ml (3.0L). Keeps cellular energy processing dynamic.",
                    style = Typography.bodyMedium,
                    color = TextGray
                )

                // Water Progress Bar
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "CELLULAR HYDRATION",
                            style = Typography.labelSmall,
                            color = TextGray
                        )
                        Text(
                            text = "${user.dailyWaterMl} / 3000 ml",
                            style = Typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .background(Color.Black, shape = RoundedCornerShape(4.dp))
                            .clip(RoundedCornerShape(4.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(waterRatio)
                                .fillMaxHeight()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = if (isWaterSatisfied) listOf(Color.Green, Color(0xFF00AA55)) else listOf(Color(0xFF005588), Color(0xFF00AAFF))
                                    )
                                )
                        )
                    }
                }

                Text(
                    text = if (isWaterSatisfied) 
                        "✓ Fluid compliance criteria met! Level-up stats fully lubricated." 
                        else 
                        "⚠ Pending Hydration: ${3000 - user.dailyWaterMl} ml remaining. Tap to log water or choose quick doses:",
                    style = Typography.bodySmall,
                    color = if (isWaterSatisfied) Color.Green else Color.LightGray,
                    fontWeight = FontWeight.Medium
                )

                if (!isWaterSatisfied) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(250, 500).forEach { amt ->
                            Button(
                                onClick = {
                                    viewModel.addDailyWater(amt)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF161616)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .border(1.dp, Color(0xFF00AAFF), shape = RoundedCornerShape(12.dp)),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("+$amt ml", style = Typography.labelSmall, color = Color(0xFF00AAFF), fontWeight = FontWeight.Bold)
                            }
                        }
                        
                        val neededW = (3000 - user.dailyWaterMl).coerceAtLeast(0)
                        if (neededW > 0) {
                            Button(
                                onClick = {
                                    viewModel.addDailyWater(neededW)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0066AA)),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(38.dp),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("DRINK ALL", style = Typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Card 2: Workout Battle Plan tracking
        val currentDayNum = workoutLogs.size + 1
        val cycleLength = 7
        val dayIndexForHome = ((workoutLogs.size) % cycleLength) + 1
        val dailyRoutineNameForHome = if (user.fitnessGoal == "Endurance") {
            when (dayIndexForHome) {
                1 -> "CHEST & TRICEPS CIRCUIT"
                2 -> "BACK & BICEPS GAUNTLET"
                3 -> "LEGACY LEGS & CORE"
                4 -> "SHOULDER SHATTER & ABS"
                5 -> "CARDIO ENDURANCE (RUNNING 5KM / HIIT)"
                6 -> "AGILITY & STAMINA DRILLS"
                else -> "ACTIVE REST & CELLULAR REGENERATION"
            }
        } else {
            when (dayIndexForHome) {
                1 -> "CHEST, TRICEPS & UPPER ABS BURNDOWN"
                2 -> "BACK, BICEPS & FOREARMS GAUNTLET"
                3 -> "LEGS, SHOULDERS & LOWER ABS COMBAT"
                4 -> "CHEST, TRICEPS & FULL ABS BURNDOWN"
                5 -> "BACK, BICEPS & FOREARMS OVERLOAD"
                6 -> "LEGS, SHOULDERS & OVERLOAD CARDIO (RUNNING 2KM)"
                else -> "ACTIVE REST & CELLULAR REGENERATION"
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp, 
                    if (completedToday) Color.Green else BloodRedPrimary, 
                    shape = RoundedCornerShape(24.dp)
                )
                .clickable { navigateToWorkout() },
            colors = CardDefaults.cardColors(containerColor = DarkCardBg),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = Icons.Default.FitnessCenter,
                            contentDescription = "Workout Plan",
                            tint = if (completedToday) Color.Green else BloodRedPrimary
                        )
                        Text(
                            text = "WORKOUT DAY TRACKING",
                            style = Typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(
                                if (completedToday) Color(0x3B00BA00) else Color(0x3BBA0000), 
                                shape = RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (completedToday) "COMPLETED" else if (dayIndexForHome == 7) "REST DAY AVAILABLE" else "DAY $currentDayNum PLAN READY",
                            color = if (completedToday) Color.Green else NeonRedGlow,
                            style = Typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = "Active Target: Day $currentDayNum - $dailyRoutineNameForHome",
                    style = Typography.bodyMedium,
                    color = TextGray
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PLAN COMPLIANCE:",
                        style = Typography.labelSmall,
                        color = TextGray
                    )
                    Text(
                        text = if (dayIndexForHome == 7) "REST & CELLULAR RECOVERY (+50 XP)" else "RECORD 1 DAILY CYCLE (+150 XP)",
                        style = Typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = if (completedToday) 
                        "✓ Routine recorded today! Boss HP reduced and stats accumulated." 
                        else if (dayIndexForHome == 7)
                        "⚡ Active Rest: Give your tissues a tactical window to repair. Tap BATTLE-SYSTEM to claim recovery rewards!"
                        else 
                        "☣ Workout pending. Complete Day $currentDayNum workout cycle below or go to fight nodes:",
                    style = Typography.bodySmall,
                    color = if (completedToday) Color.Green else if (dayIndexForHome == 7) Color.Yellow else NeonRedGlow,
                    fontWeight = FontWeight.Medium
                )

                if (!completedToday) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = navigateToWorkout,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF161616)),
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .border(1.dp, Color.Gray, shape = RoundedCornerShape(12.dp)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(if (dayIndexForHome == 7) "RECOVER MODULE" else "BATTLE-SYSTEM", style = Typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                viewModel.submitCompletedWorkout(
                                    workoutSummary = if (dayIndexForHome == 7) {
                                        "Completed Day $currentDayNum: Active Rest & Cellular Regeneration"
                                    } else {
                                        "Instant Battle Log: Day $currentDayNum ($dailyRoutineNameForHome)"
                                    },
                                    exercisesList = when (dayIndexForHome) {
                                        1 -> listOf("Overload Press-Ups", "Heavy Bench Press", "Diamond Push-Ups")
                                        2 -> listOf("Deadweight Pull-Ups", "Barbell Row", "Heavy Hammer Curls")
                                        3 -> listOf("Sovereign Bodyweight Squats", "Hypertrophy Lunges", "Abdominal Leg Raises")
                                        4 -> listOf("Pike Shoulder Press-Ups", "Wall Handstand Practice", "Maximum Plank Hold")
                                        5 -> listOf("Heavy Barbell Row", "Seated Incline Curls", "Deadweight Pull-Ups")
                                        6 -> listOf("Combat Jump Rope", "Vaporizer Burn-out Burpees", "High Knee Sprints")
                                        else -> emptyList()
                                    },
                                    focusStat = if (dayIndexForHome == 7) "Vitality" else when (user.fitnessGoal) {
                                        "Strength" -> "Strength"
                                        "Hypertrophy" -> "Strength"
                                        else -> "Endurance"
                                    }
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = if (dayIndexForHome == 7) Color(0xFF00AA55) else BloodRedPrimary),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(38.dp),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(if (dayIndexForHome == 7) "CLAIM REST" else "FAST BATTLE LOG", style = Typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Active Quest Board Panel
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, Color(0x3BBA0000), shape = RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = DarkCardBg),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(imageVector = Icons.Default.TrackChanges, contentDescription = "Quest", tint = BloodRedPrimary)
                        Text("ACTIVE VESSEL TARGET", style = Typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF2A0000), shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "ACTIVE",
                            color = NeonRedGlow,
                            style = Typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (activeQuest != null) {
                    Text(
                        text = activeQuest.name.uppercase(),
                        style = Typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = activeQuest.description,
                        style = Typography.bodyMedium,
                        color = TextGray,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PROGRESS: ${activeQuest.currentValue} / ${activeQuest.targetValue}",
                            style = Typography.labelSmall,
                            color = BloodRedPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "+${activeQuest.xpReward} XP / +${activeQuest.statRewardValue} ${activeQuest.statRewardName}",
                            style = Typography.labelSmall,
                            color = RankGold
                        )
                    }

                    // Simple Progress percentage line
                    val qPct = (activeQuest.currentValue.toFloat() / activeQuest.targetValue.toFloat()).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .height(4.dp)
                            .background(Color.Black, shape = RoundedCornerShape(2.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(qPct)
                                .fillMaxHeight()
                                .background(Brush.horizontalGradient(XpBarGradient))
                        )
                    }
                } else {
                    Text(
                        text = "ALL SYSTEM QUESTS CLAIMED",
                        style = Typography.titleMedium,
                        color = TextGray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                    )
                    Text(
                        text = "Daily targets will reset at 12:00 AM local time. Challenge raid bosses in the Guild screen to continue progression!",
                        style = Typography.bodySmall,
                        color = TextGray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Simulated Midnight Rollover Matrix
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF423B2A), shape = RoundedCornerShape(24.dp))
                .clickable { viewModel.simulateMidnightReset() },
            colors = CardDefaults.cardColors(containerColor = Color(0xFF14120C)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(imageVector = Icons.Default.Warning, contentDescription = "Simulate Reset", tint = Color(0xFFFF9F00))
                        Text(
                            text = "SYSTEM REGULATOR: CHRONO SHIFT",
                            style = Typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF3E2D0E), shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "12:00 AM RESET",
                            color = Color(0xFFFF9F00),
                            style = Typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = "Instantly fast-forward time to midnight (12:00 AM) to clear the active quest manifest, reset daily workout day status, and regenerate the next day sequence.",
                    style = Typography.bodySmall,
                    color = TextGray
                )
                
                Button(
                    onClick = { viewModel.simulateMidnightReset() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF533F13)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("TRIGGER MIDNIGHT TRANSITION MATRIX", color = Color.White, style = Typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// Procedural visual canvas for avatars
@Composable
fun RPGCharacterCard(user: UserEntity, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(2.dp, BloodRedPrimary, shape = RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.Black),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Animated Aura Ring around Avatar
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .drawBehind {
                        // Drawing custom spinning aura neon glows depending on current set Aura
                        val colors = when (user.currentAura) {
                            "Ruby Spark" -> listOf(Color(0xFFD10000), Color.Transparent)
                            "Crimson Vortex" -> listOf(Color(0xFFFF1E1E), Color(0xFF5B0000))
                            "Glitch Plasma" -> listOf(Color(0xFFFF1E1E), Color(0xFF00AAFF))
                            "Divine Bloodline" -> listOf(Color(0xFFFFD700), Color(0xFFFF1E1E))
                            "Infinite Void" -> listOf(Color(0xFF8B00FF), Color(0xFFFF1E1E))
                            else -> listOf(Color.Transparent, Color.Transparent)
                        }
                        if (user.currentAura != "None") {
                            drawCircle(
                                brush = Brush.sweepGradient(colors = colors),
                                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                // Procedural avatar drawing with glowing lines reflecting combat frames
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(Color(0xFF141414), shape = CircleShape)
                        .border(
                            2.dp,
                            when (user.currentFrame) {
                                "Bronze Border" -> RankBronze
                                "Steel Grate" -> Color.LightGray
                                "Neon Blood Line" -> NeonRedGlow
                                "Golden Crown" -> RankGold
                                "Aether Aura" -> Color.Cyan
                                "Immortal Core" -> Color(0xFFD10000)
                                else -> Color.DarkGray
                            },
                            shape = CircleShape
                        )
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Procedural custom body avatar representation
                        drawCircle(
                            color = BloodRedPrimary.copy(alpha = 0.2f),
                            radius = size.width / 2f
                        )
                        // Body circle
                        drawCircle(
                            color = Color.White,
                            radius = size.width / 5f,
                            center = Offset(size.width / 2f, size.height / 2.5f)
                        )
                        // Torso arc
                        drawArc(
                            color = Color.White,
                            startAngle = 0f,
                            sweepAngle = 180f,
                            useCenter = true,
                            size = Size(size.width / 1.5f, size.height / 1.5f),
                            topLeft = Offset(size.width / 6f, size.height / 2f)
                        )
                    }
                }
            }

            // Character Details Metrics
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "LVL ${user.level}",
                        style = Typography.labelLarge,
                        color = NeonRedGlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    
                    Text(
                        text = user.currentTitle,
                        style = Typography.labelSmall,
                        color = RankGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                val userRank = ExerciseDatabase.Ranks.getOrElse(user.rankIndex) { "Rookie" }
                Text(
                    text = "RANK: $userRank",
                    style = Typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )

                // Power Level Calculation
                val powerLevel = (user.statStrength + user.statSpeed + user.statEndurance + user.statVitality).toInt()
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(imageVector = Icons.Default.Bolt, contentDescription = "Power Level", tint = RankGold, modifier = Modifier.size(18.dp))
                    Text(
                        text = "POWER LEVEL: $powerLevel",
                        style = Typography.labelSmall,
                        color = RankGold,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Evolution Stage text tag
                val evoStage = when {
                    user.level >= 100 -> "Immortal Form"
                    user.level >= 75 -> "Animated Aura Form"
                    user.level >= 50 -> "Aura Form"
                    user.level >= 25 -> "Enhanced Form"
                    else -> "Basic Form"
                }

                Box(
                    modifier = Modifier
                        .background(Color(0xFF262626), shape = RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = evoStage.uppercase(),
                        color = Color.White,
                        style = Typography.labelSmall,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun CircleGoalDial(
    progress: Float,
    color: Color,
    secondaryColor: Color,
    size: Dp,
    content: @Composable () -> Unit
) {
    val cleanProgress = progress.coerceIn(0f, 1f)
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Draw background track
            drawCircle(
                color = secondaryColor,
                style = Stroke(width = 6.dp.toPx())
            )
            // Draw progress arc
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 360f * cleanProgress,
                useCenter = false,
                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        content()
    }
}


// ==========================================
// TABS 2: QUESTS DASHBOARD
// ==========================================
@Composable
fun QuestsTab(
    viewModel: BloodlyneViewModel,
    modifier: Modifier = Modifier
) {
    val quests by viewModel.quests.collectAsState()
    var selectedCategory by remember { mutableStateOf("Daily") } // Daily, Weekly, Seasonal, Ascension

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "SYNDICATE TASK HUB",
            style = Typography.displayLarge,
            fontSize = 22.sp,
            color = BloodRedPrimary,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.5.sp
        )

        // Category Choice Tabs
        ScrollableTabRow(
            selectedTabIndex = when (selectedCategory) {
                "Daily" -> 0
                "Weekly" -> 1
                "Seasonal" -> 2
                else -> 3
            },
            containerColor = Color.Transparent,
            contentColor = BloodRedPrimary,
            edgePadding = 0.dp
        ) {
            val categories = listOf("Daily", "Weekly", "Seasonal", "Ascension")
            categories.forEachIndexed { index, cat ->
                Tab(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    text = {
                        Text(
                            text = cat.uppercase(),
                            fontWeight = FontWeight.Bold,
                            style = Typography.labelSmall
                        )
                    }
                )
            }
        }

        // Active Quests Feed List
        val filteredQuests = quests.filter { 
            if (selectedCategory == "Ascension") {
                it.category == "Ascension"
            } else {
                it.category == selectedCategory
            }
        }

        if (filteredQuests.isEmpty() && selectedCategory == "Ascension") {
            // Simulated Ascension Quest depending on levels
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkCardBg, shape = RoundedCornerShape(24.dp))
                    .border(1.dp, DarkGrayBorder, shape = RoundedCornerShape(24.dp))
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Default.Lock, contentDescription = "Locked", tint = TextGray, modifier = Modifier.size(48.dp))
                    Text("NO ACTIVE ASCENSION TRIAL", style = Typography.titleMedium, color = Color.White)
                    Text(
                        text = "Ascension Trials trigger automatically at specialized level plateaus (Level 10, 20, 30, 40 etc.). Advance your standard workouts to unlock the Rank Trials!",
                        color = TextGray,
                        style = Typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else if (filteredQuests.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No quests cataloged in this matrix yet.",
                    color = TextGray,
                    style = Typography.bodyLarge
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(15.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(filteredQuests) { quest ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (quest.isCompleted && !quest.isClaimed) NeonRedGlow else DarkGrayBorder,
                                shape = RoundedCornerShape(24.dp)
                            ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (quest.isCompleted && !quest.isClaimed) Color(0x3BBA0000) else DarkCardBg
                        ),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = quest.name.uppercase(),
                                    style = Typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )

                                if (quest.isClaimed) {
                                    Box(
                                        modifier = Modifier
                                            .background(Color.DarkGray, shape = RoundedCornerShape(4.dp))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text("REWARDED", style = Typography.labelSmall, color = Color.LightGray)
                                    }
                                } else if (quest.isCompleted) {
                                    Button(
                                        onClick = { viewModel.claimCompletedQuest(quest) },
                                        colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                                        modifier = Modifier.height(30.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                                    ) {
                                        Text("CLAIM", style = Typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Text(
                                        text = "${quest.currentValue} / ${quest.targetValue}",
                                        style = Typography.labelSmall,
                                        color = TextGray,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Text(
                                text = quest.description,
                                style = Typography.bodyMedium,
                                color = TextGray,
                                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                            )

                            // Rewards line
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text(
                                    text = "+${quest.xpReward} XP",
                                    style = Typography.labelSmall,
                                    color = RankGold
                                )
                                Text(
                                    text = "+${quest.statRewardValue} ${quest.statRewardName}",
                                    style = Typography.labelSmall,
                                    color = NeonRedGlow
                                )
                            }

                            if (!quest.isCompleted && !quest.isClaimed) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "FAST INJECT LOG CONTROL:",
                                    style = Typography.labelSmall,
                                    color = TextGray,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (quest.targetType == "Water" || quest.name.contains("Hydration", ignoreCase = true)) {
                                        listOf(250, 500, 1000).forEach { amt ->
                                            Button(
                                                onClick = { viewModel.addDailyWater(amt) },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF002244)),
                                                modifier = Modifier.weight(1f).height(36.dp),
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(0.dp)
                                            ) {
                                                Text("+$amt ml", style = Typography.labelSmall, color = Color.Cyan, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        val left = (quest.targetValue - quest.currentValue).coerceAtLeast(0)
                                        if (left > 0) {
                                            Button(
                                                onClick = { viewModel.addDailyWater(left) },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF005588)),
                                                modifier = Modifier.weight(1.2f).height(36.dp),
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(0.dp)
                                            ) {
                                                Text("DRINK ALL", style = Typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    } else if (quest.targetType == "Protein" || quest.name.contains("Protein", ignoreCase = true)) {
                                        listOf(25, 50).forEach { amt ->
                                            Button(
                                                onClick = {
                                                    viewModel.addCustomFood(
                                                        "Bloodlyne Amino Feed", 
                                                        calories = amt * 4, 
                                                        protein = amt, 
                                                        carbs = 0, 
                                                        fats = 0, 
                                                        amount = 1.0, 
                                                        unit = "serving"
                                                    )
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF220000)),
                                                modifier = Modifier.weight(1f).height(36.dp),
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(0.dp)
                                            ) {
                                                Text("+$amt g", style = Typography.labelSmall, color = NeonRedGlow, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        val left = (quest.targetValue - quest.currentValue).coerceAtLeast(0)
                                        if (left > 0) {
                                            Button(
                                                onClick = {
                                                    viewModel.addCustomFood(
                                                        "Biomass Protein Max-Payload", 
                                                        calories = left * 4, 
                                                        protein = left, 
                                                        carbs = 0, 
                                                        fats = 0, 
                                                        amount = 1.0, 
                                                        unit = "injection"
                                                    )
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                                                modifier = Modifier.weight(1.2f).height(36.dp),
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(0.dp)
                                            ) {
                                                Text("COMPLETE", style = Typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    } else if (quest.targetType == "Workout" || quest.name.contains("Reps", ignoreCase = true) || quest.name.contains("Gladiator", ignoreCase = true)) {
                                        Button(
                                            onClick = {
                                                viewModel.submitCompletedWorkout(
                                                    workoutSummary = "Instant Quest Solder Session",
                                                    exercisesList = listOf("Gladiator Press", "Vascular Hyper-Drive"),
                                                    focusStat = "Strength"
                                                )
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                                            modifier = Modifier.fillMaxWidth().height(36.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Text("EXECUTE WORKOUT NODE (+1 UNIT)", style = Typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        Button(
                                            onClick = {
                                                viewModel.claimCompletedQuest(quest)
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                                            modifier = Modifier.fillMaxWidth().height(36.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Text("SIMULATE COMPLETED TRIGGER", style = Typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// TABS 3: PROGRESS, STATS & SKILL TREE
// ==========================================
@Composable
fun ProgressStatsTab(
    viewModel: BloodlyneViewModel,
    user: UserEntity,
    modifier: Modifier = Modifier
) {
    var subTabState by remember { mutableStateOf(0) } // 0=Stats, 1=Skill Tree, 2=Evolution

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Toggle tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF141414), shape = RoundedCornerShape(8.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val tabsLabel = listOf("STATS", "SKILL TREE", "EVOLUTION")
            tabsLabel.forEachIndexed { index, label ->
                val active = subTabState == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (active) BloodRedPrimary else Color.Transparent,
                            shape = RoundedCornerShape(6.dp)
                        )
                        .clickable { subTabState = index }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontWeight = FontWeight.Bold,
                        color = if (active) Color.White else TextGray,
                        style = Typography.labelSmall
                    )
                }
            }
        }

        when (subTabState) {
            0 -> {
                // Sliders of Stats
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "BIOLOGICAL SHELL CAPACITIES",
                        style = Typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )

                    val statsMap = listOf(
                        Triple("Strength", user.statStrength, "Power up via chest & back lifts"),
                        Triple("Speed", user.statSpeed, "Power up via running & cardio intervals"),
                        Triple("Endurance", user.statEndurance, "Power up via stamina circuit drills"),
                        Triple("Vitality", user.statVitality, "Power up via consistent nutrition and hydration")
                    )

                    statsMap.forEach { (name, value, source) ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, DarkGrayBorder, shape = RoundedCornerShape(24.dp))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                 ) {
                                    Text(text = name.uppercase(), style = Typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text(text = String.format("%.1f PTS", value), style = Typography.labelLarge, color = NeonRedGlow, fontWeight = FontWeight.Bold)
                                }

                                Text(text = source, style = Typography.bodySmall, color = TextGray)

                                // Bar simulation in Sophisticated Dark gradient
                                val barRatio = (value.toFloat() / 100f).coerceIn(0.1f, 1.0f)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .background(Color.Black, shape = RoundedCornerShape(4.dp))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(barRatio)
                                            .fillMaxHeight()
                                            .background(Brush.horizontalGradient(XpBarGradient), shape = RoundedCornerShape(4.dp))
                                    )
                                }
                            }
                        }
                    }

                    // Complete Achievements Carousel
                    Text(
                        text = "VESSEL DEVIATION BADGES",
                        style = Typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 10.dp)
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(ExerciseDatabase.Badges) { badge ->
                            val userBadges = try {
                                user.badgesJson.removeSurrounding("[", "]").split(",").map { it.trim().removeSurrounding("\"") }
                            } catch (e: Exception) {
                                emptyList()
                            }
                            val isUnlocked = badge in userBadges

                            Box(
                                modifier = Modifier
                                    .width(130.dp)
                                    .background(
                                        if (isUnlocked) Color(0x3BBA0000) else DarkCardBg,
                                        shape = RoundedCornerShape(24.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (isUnlocked) BloodRedPrimary else DarkGrayBorder,
                                        shape = RoundedCornerShape(24.dp)
                                    )
                                    .padding(14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(
                                        imageVector = if (isUnlocked) Icons.Default.MilitaryTech else Icons.Default.Lock,
                                        contentDescription = badge,
                                        tint = if (isUnlocked) RankGold else TextGray,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Text(
                                        text = badge,
                                        style = Typography.bodySmall,
                                        color = if (isUnlocked) Color.White else TextGray,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isUnlocked) "UNLOCKED" else "LOCKED",
                                        style = Typography.labelSmall,
                                        fontSize = 8.sp,
                                        color = if (isUnlocked) NeonRedGlow else TextGray
                                    )
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                // Skill Tree System panel
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "AVAIL SKILL POINTS: ${user.skillPoints}", style = Typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(text = "Earn 1 SP point every 5 levels", style = Typography.bodySmall, color = TextGray)
                        }

                        Button(
                            onClick = { viewModel.resetSkillTreePoints() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                        ) {
                            Text("FREE RESET", style = Typography.labelSmall, color = Color.White)
                        }
                    }

                    // Skills mapped list
                    val skillsGrouped = ExerciseDatabase.skillTrees.groupBy { it.tree }
                    skillsGrouped.forEach { (tree, nodes) ->
                        Text(
                            text = "${tree.uppercase()} PATHWAY",
                            style = Typography.labelSmall,
                            color = BloodRedPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 10.dp)
                        )

                        nodes.forEach { node ->
                            val unlockedList = try {
                                user.unlockedSkillsJson.removeSurrounding("[", "]").split(",").map { it.trim().removeSurrounding("\"") }.filter { it.isNotBlank() }
                            } catch (e: Exception) {
                                emptyList()
                            }
                            val isUnlocked = node.id in unlockedList

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        1.dp,
                                        if (isUnlocked) BloodRedPrimary else DarkGrayBorder,
                                        shape = RoundedCornerShape(24.dp)
                                    ),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isUnlocked) Color(0x3BBA0000) else DarkCardBg
                                ),
                                shape = RoundedCornerShape(24.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    IconButton(
                                        onClick = { 
                                            if (!isUnlocked && user.skillPoints > 0 && user.level >= node.levelRequired) {
                                                viewModel.unlockNode(node.id)
                                            }
                                        },
                                        modifier = Modifier
                                            .background(
                                                if (isUnlocked) BloodRedPrimary else Color.Black,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .border(1.dp, BloodRedPrimary, shape = RoundedCornerShape(8.dp))
                                            .size(44.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isUnlocked) Icons.Default.CheckCircle else Icons.Default.Add,
                                            contentDescription = "Unlock",
                                            tint = Color.White
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = node.name, style = Typography.titleMedium, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                        Text(text = node.description, style = Typography.bodyMedium, color = TextGray)
                                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            Text(text = "Bonus: ${node.bonusText}", style = Typography.labelSmall, color = RankGold, fontSize = 10.sp)
                                            Text(text = "Req Lvl: ${node.levelRequired}", style = Typography.labelSmall, color = TextGray, fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                // Character Visual Evolution showcase
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "SYNDICATE EVOLUTION PATHS",
                        style = Typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    val evolutions = listOf(
                        Pair(1, "Basic Mortality: Foundation Level"),
                        Pair(25, "Enhanced Vessel: High density bio-carbon bones"),
                        Pair(50, "Aura Awakening: External Ruby energy sparks"),
                        Pair(75, "Nova Plasma: Full animated plasma halo"),
                        Pair(100, "Blood Monarch: Absolute physical supremacy")
                    )

                    evolutions.forEach { (lvlReq, desc) ->
                        val active = user.level >= lvlReq
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (active) Color(0x3BBA0000) else DarkCardBg,
                                    shape = RoundedCornerShape(24.dp)
                                )
                                .border(
                                    1.dp,
                                    if (active) BloodRedPrimary else DarkGrayBorder,
                                    shape = RoundedCornerShape(24.dp)
                                )
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(
                                        if (active) BloodRedPrimary else Color.DarkGray,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "L$lvlReq",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    style = Typography.labelLarge
                                )
                            }

                            Column {
                                Text(
                                    text = desc.substringBefore(":"),
                                    style = Typography.titleMedium,
                                    color = if (active) Color.White else TextGray,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = desc.substringAfter(":"),
                                    style = Typography.bodyMedium,
                                    color = TextGray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// TABS 4: GUILD RAID & BOSS WORLD
// ==========================================
@Composable
fun GuildRaidTab(
    viewModel: BloodlyneViewModel,
    user: UserEntity,
    modifier: Modifier = Modifier
) {
    val guildState by viewModel.guildFlow.collectAsState()
    val bossState by viewModel.bossFlow.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Guild Status Panel
        guildState?.let { guild ->
            Text(
                text = "SYNDICATE MATRIX",
                style = Typography.displayLarge,
                fontSize = 22.sp,
                color = BloodRedPrimary,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, DarkGrayBorder, shape = RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(imageVector = Icons.Default.GroupWork, contentDescription = "Guild Logo", tint = BloodRedPrimary, modifier = Modifier.size(36.dp))
                            Column {
                                Text(text = guild.guildName.uppercase(), style = Typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                Text(text = "${guild.activeMembersCount} Active Cyber Vassals", style = Typography.bodyMedium, color = TextGray)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .background(Color(0xFF2A0000), shape = RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("LEVEL ${guild.level}", color = NeonRedGlow, style = Typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Guild glory milestone progress
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("SYNDICATE GLORY (GP)", style = Typography.labelSmall, color = TextGray)
                            Text("${guild.gloryPoints} / 500 GP", style = Typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                        }

                        val gpRatio = (guild.gloryPoints.toFloat() / 500f).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .background(Color.Black, shape = RoundedCornerShape(3.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(gpRatio)
                                    .fillMaxHeight()
                                    .background(BloodRedPrimary, shape = RoundedCornerShape(3.dp))
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0x3BBA0000), shape = RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Warning, contentDescription = "Decay Warning", tint = NeonRedGlow, modifier = Modifier.size(18.dp))
                        Text(
                            text = "GUILD DECAY THREAT: Inactivity for more than 3 days results in 50 GP loss and possible level demotion. Keep active workouts flowing!",
                            color = Color.White,
                            style = Typography.bodySmall,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        val friendsList by viewModel.friendsFlow.collectAsState()
        val friendsInGuild = friendsList.filter { it.isInGuild && it.status == "FRIEND" }

        // Syndicate Roster Cadres (Max 15 members total!)
        Text(
            text = "SYNDICATE ROSTER CADRES (${14 + friendsInGuild.size} / 15 MAXIMUM)",
            style = Typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 8.dp)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = DarkCardBg),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DarkGrayBorder, shape = RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // First, display the player node
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(BloodRedPrimary, shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "👑", color = Color.White, style = Typography.labelSmall)
                        }
                        Column {
                            Text(text = "${user.username} (Guild Leader)", style = Typography.bodyMedium, color = Color.White, fontWeight = FontWeight.Bold)
                            val rLabel = ExerciseDatabase.Ranks.getOrNull(user.rankIndex) ?: "Rookie"
                            Text(text = "$rLabel | Lvl ${user.level}", style = Typography.bodySmall, color = TextGray)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF2E0909), shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("MASTER", color = NeonRedGlow, style = Typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }

                Divider(color = Color(0xFF1E1E1E))

                // Display friends added to guild
                friendsInGuild.forEach { fd ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(Color(0xFF262626), shape = CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = fd.displayName.firstOrNull()?.toString()?.uppercase() ?: "F",
                                    color = Color.LightGray,
                                    style = Typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column {
                                Text(text = fd.displayName, style = Typography.bodyMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                val fdRank = ExerciseDatabase.Ranks.getOrNull(fd.rankIndex) ?: "Rookie"
                                Text(text = "$fdRank | Lvl ${fd.level} | Class: ${fd.fitnessGoal}", style = Typography.bodySmall, color = TextGray)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF191919), shape = RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("ALLIANCE", color = Color.LightGray, style = Typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                    Divider(color = Color(0xFF1E1E1E))
                }

                // Standard mock vassal members to demonstrate full guild dynamics
                val mockMembers = listOf(
                    "Saber Overlord" to "Lvl 42",
                    "Ghost Champion" to "Lvl 38",
                    "Giga Vanguard" to "Lvl 35",
                    "Shadow Assassin" to "Lvl 31",
                    "Neon Crusader" to "Lvl 29",
                    "Titan Striker" to "Lvl 25",
                    "Hypertrophy Sage" to "Lvl 22",
                    "Pec Destroyer" to "Lvl 20",
                    "LegDay Rebel" to "Lvl 18",
                    "Hydration Priest" to "Lvl 15",
                    "Protein Alchemist" to "Lvl 12",
                    "Rookie Pugilist" to "Lvl 8",
                    "Blood Core Disciple" to "Lvl 5"
                )

                // Fill only up to (14 - 1 - friendsInGuild.size) -> total size of 1 + mockRoster + friendsInGuild == 15
                // Mock roster takes 14 members default, but we subtract friends added to cap it at 15
                val remainingFreeSlots = (13 - friendsInGuild.size).coerceAtLeast(0)
                mockMembers.take(remainingFreeSlots).forEachIndexed { index, pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(Color(0xFF161616), shape = CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "${index + 1}", color = TextGray, style = Typography.labelSmall)
                            }
                            Column {
                                Text(text = pair.first, style = Typography.bodyMedium, color = Color.White)
                                Text(text = "Ranks: Heavy Elite | ${pair.second}", style = Typography.bodySmall, color = TextGray)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF141414), shape = RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("VASSAL", color = TextGray, style = Typography.labelSmall)
                        }
                    }
                    if (index < remainingFreeSlots - 1) {
                        Divider(color = Color(0x13FFFFFF))
                    }
                }
            }
        }

        // World Boss Raid Panel
        bossState?.let { boss ->
            Text(
                text = "WEEKLY BOSS CONFLICTS",
                style = Typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0x1BBA0000)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, BloodRedPrimary, shape = RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "ACTIVE BOSS", style = Typography.labelSmall, color = BloodRedPrimary, fontWeight = FontWeight.Bold)
                            Text(text = boss.bossName.uppercase(), style = Typography.displayMedium, fontSize = 24.sp, color = Color.White, fontWeight = FontWeight.ExtraBold)
                        }

                        Box(
                            modifier = Modifier
                                .background(if (boss.status == "SLAIN") Color.Green else BloodRedPrimary, shape = RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(boss.status, color = Color.White, style = Typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Boss HP slider
                    val hpPct = (boss.currentHp.toFloat() / boss.maxHp.toFloat()).coerceIn(0f, 1f)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("HEALTH CORE MATRIX", style = Typography.labelSmall, color = TextGray)
                            Text("${boss.currentHp} / ${boss.maxHp} HP", style = Typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .background(Color.Black, shape = RoundedCornerShape(6.dp))
                                .clip(RoundedCornerShape(6.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(hpPct)
                                    .fillMaxHeight()
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = XpBarGradient
                                        )
                                    )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("PLAYER ASSASSIN SLASHES", style = Typography.labelSmall, color = TextGray)
                            Text("${boss.playerContributedDamage} DMG", style = Typography.bodyLarge, color = RankGold, fontWeight = FontWeight.Bold)
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("GROUP TEAM CONTRIBUTIONS", style = Typography.labelSmall, color = TextGray)
                            Text("${boss.totalTeamDamage} DMG", style = Typography.bodyLarge, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (boss.status == "ACTIVE") {
                        Button(
                            onClick = { viewModel.triggerActiveBossCombat() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .background(Brush.linearGradient(BloodGradient), shape = RoundedCornerShape(12.dp))
                                .testTag("boss_attack_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(imageVector = Icons.Default.FlashOn, contentDescription = "Strike")
                                Text("LAUNCH COLLABORATIVE STRIKE (-1200 HP)", style = Typography.labelLarge, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// TABS 5: PROFILE & CUSTOMIZATION
// ==========================================
@Composable
fun PortraitAvatar(
    user: UserEntity,
    aura: String,
    frame: String,
    modifier: Modifier = Modifier
) {
    // Determine gradient brush based on chosen aura
    val auraBrush = when (aura) {
        "Ruby Spark" -> Brush.sweepGradient(listOf(Color(0xFFFF3333), Color(0xFFFF9999), Color(0xFFFF3333)))
        "Crimson Vortex" -> Brush.sweepGradient(listOf(Color(0xFF8B0000), Color(0xFFFF0033), Color(0xFF8B0000)))
        "Glitch Plasma" -> Brush.sweepGradient(listOf(Color(0xFF9900FF), Color(0xFF00FFFF), Color(0xFF9900FF)))
        "Divine Bloodline" -> Brush.sweepGradient(listOf(Color(0xFFFFD700), Color(0xFFFF5500), Color(0xFFFFD700)))
        "Infinite Void" -> Brush.sweepGradient(listOf(Color(0xFF4B0082), Color(0xFF1A1A2E), Color(0xFF4B0082)))
        else -> Brush.sweepGradient(listOf(Color(0xFF222222), Color(0xFF333333), Color(0xFF222222)))
    }

    // Determine frame brush based on frame
    val frameBrush = when (frame) {
        "Bronze Border" -> Brush.linearGradient(listOf(Color(0xFF8B5A2B), Color(0xFFCD7F32), Color(0xFF8B5A2B)))
        "Steel Grate" -> Brush.linearGradient(listOf(Color(0xFF7F8C8D), Color(0xFFBDC3C7), Color(0xFF7F8C8D)))
        "Neon Blood Line" -> Brush.linearGradient(listOf(Color(0xFFFF007F), Color(0xFFFF0000), Color(0xFFFF007F)))
        "Golden Crown" -> Brush.linearGradient(listOf(Color(0xFFFFD700), Color(0xFFFFA500), Color(0xFFFFD700)))
        "Aether Aura" -> Brush.linearGradient(listOf(Color(0xFF00C6FF), Color(0xFF0072FF), Color(0xFF00C6FF)))
        "Immortal Core" -> Brush.linearGradient(listOf(Color(0xFF8A2387), Color(0xFFE94057), Color(0xFFF27121)))
        else -> Brush.linearGradient(listOf(Color(0xFF333333), Color(0xFF333333)))
    }

    // Breathe transition for cosmic aura
    val infiniteTransition = rememberInfiniteTransition(label = "aura")
    val auraScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auraScale"
    )

    Box(
        modifier = modifier.size(100.dp),
        contentAlignment = Alignment.Center
    ) {
        // Glowing Aura Effect
        if (aura != "None") {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = auraScale
                        scaleY = auraScale
                    }
                    .background(auraBrush, shape = CircleShape)
                    .alpha(0.45f)
            )
        }

        // Portrait frame border
        Box(
            modifier = Modifier
                .size(86.dp)
                .background(Color.Black, shape = CircleShape)
                .border(
                    width = if (frame != "None") 3.dp else 1.dp,
                    brush = frameBrush,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            // Character Avatar Box
            Box(
                modifier = Modifier
                    .size(74.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF1E1E1E), Color(0xFF0A0A0A))
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    modifier = Modifier.size(36.dp),
                    tint = BloodRedPrimary
                )
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp).offset(y = (-1).dp),
                    tint = Color.White
                )
            }
        }

        // Golden Crown badge overlay
        if (frame == "Golden Crown") {
            Box(
                modifier = Modifier
                    .offset(y = (-42).dp)
                    .background(Color(0xFFFFB300), shape = RoundedCornerShape(4.dp))
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "👑 CROWN",
                    style = TextStyle(
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                )
            }
        }
    }
}

@Composable
fun ProfileAestheticsTab(
    viewModel: BloodlyneViewModel,
    user: UserEntity,
    modifier: Modifier = Modifier
) {
    var titleSelection by remember { mutableStateOf(user.currentTitle) }
    var frameSelection by remember { mutableStateOf(user.currentFrame) }
    var auraSelection by remember { mutableStateOf(user.currentAura) }

    val workoutLogs by viewModel.workoutLogs.collectAsState()
    val completedWorkouts = workoutLogs.size
    
    // Parse badges
    val userBadges = remember(user.badgesJson) {
        try {
            user.badgesJson.removeSurrounding("[", "]")
                .split(",")
                .map { it.trim().removeSurrounding("\"") }
                .filter { it.isNotEmpty() }
        } catch (e: Exception) {
            listOf<String>()
        }
    }

    val rankName = ExerciseDatabase.Ranks.getOrNull(user.rankIndex) ?: "Rookie"

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "SOVEREIGN VESSEL DETAILS",
            style = Typography.displayLarge,
            fontSize = 22.sp,
            color = BloodRedPrimary,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.5.sp
        )

        // 1. MAIN CHARACTER PORTRAIT CARD WITH XP AND LEVEL INFO
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkCardBg),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BloodRedPrimary, shape = RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PortraitAvatar(user = user, aura = auraSelection, frame = frameSelection)

                    Column {
                        if (titleSelection.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF220000), shape = RoundedCornerShape(6.dp))
                                    .border(1.dp, BloodRedPrimary, shape = RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = titleSelection.uppercase(),
                                    style = Typography.labelSmall,
                                    color = NeonRedGlow,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                        }

                        Text(
                            text = user.username.ifEmpty { "Vessel Recruit" }.uppercase(),
                            style = Typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        )

                        Text(
                            text = "RANK: $rankName",
                            style = Typography.bodyMedium,
                            color = TextGray,
                            fontWeight = FontWeight.Bold
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Adjust,
                                contentDescription = null,
                                tint = BloodRedPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "GOAL: ${user.fitnessGoal}",
                                style = Typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(DarkGrayBorder))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "LEVEL ${user.level}",
                            style = Typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${user.xp} / ${user.xpNeeded} XP PARTICLES",
                            style = Typography.labelSmall,
                            color = NeonRedGlow,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    val xpRatio = (user.xp.toFloat() / user.xpNeeded.toFloat()).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .background(Color.Black, shape = RoundedCornerShape(5.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(xpRatio)
                                .fillMaxHeight()
                                .background(Brush.horizontalGradient(XpBarGradient), shape = RoundedCornerShape(5.dp))
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Current Training Path: Day ${completedWorkouts + 1}",
                            style = Typography.bodySmall,
                            color = TextGray
                        )
                        val pct = (xpRatio * 100).toInt()
                        Text(
                            text = "$pct% to Ascension",
                            style = Typography.bodySmall,
                            color = Color.Green,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 2. BIOMETRIC ATTRIBUTES VALUES
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkCardBg),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DarkGrayBorder, shape = RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "VESSEL BIOMETRIC STATS",
                    style = Typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                val attributes = listOf(
                    Triple("STRENGTH (STR)", user.statStrength, Icons.Default.FitnessCenter),
                    Triple("SPEED (SPD)", user.statSpeed, Icons.Default.Speed),
                    Triple("ENDURANCE (END)", user.statEndurance, Icons.Default.DirectionsRun),
                    Triple("VITALITY (VIT)", user.statVitality, Icons.Default.Favorite)
                )

                attributes.forEach { (name, value, icon) ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(imageVector = icon, contentDescription = null, tint = BloodRedPrimary, modifier = Modifier.size(16.dp))
                                Text(text = name, style = Typography.bodyMedium, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = String.format("%.1f", value),
                                style = Typography.bodyMedium,
                                color = NeonRedGlow,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        val statRatio = (value / 100.0).toFloat().coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .background(Color.Black, shape = RoundedCornerShape(3.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(statRatio)
                                    .fillMaxHeight()
                                    .background(Brush.horizontalGradient(BloodGradient), shape = RoundedCornerShape(3.dp))
                            )
                        }
                    }
                }
            }
        }

        // 3. UNLOCKED SOVEREIGN BADGES SECTION
        if (userBadges.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, DarkGrayBorder, shape = RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "SECURED SOVEREIGN BADGES (${userBadges.size})",
                        style = Typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(userBadges) { badge ->
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF220000), shape = RoundedCornerShape(12.dp))
                                    .border(1.dp, BloodRedPrimary, shape = RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WorkspacePremium,
                                        contentDescription = null,
                                        tint = Color(0xFFFFD700),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = badge,
                                        color = Color.White,
                                        style = Typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. COSMETIC RE-CONFIGURATIONS (VESSEL DECORATORS)
        Text(
            text = "COSMETIC SCHEMA INJECTORS",
            style = Typography.labelLarge,
            color = BloodRedPrimary,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = DarkCardBg),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DarkGrayBorder, shape = RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Titles List choice
                Text("SELECT COMMANDING TITLE", style = Typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ExerciseDatabase.Titles) { t ->
                        val selected = titleSelection == t
                        Box(
                            modifier = Modifier
                                .background(
                                    if (selected) Brush.linearGradient(BloodGradient) else Brush.linearGradient(listOf(Color.Black, Color.Black)),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .border(1.dp, if (selected) BloodRedPrimary else DarkGrayBorder, shape = RoundedCornerShape(12.dp))
                                .clickable { titleSelection = t }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = t, color = Color.White, style = Typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Profile frames selection
                Text("SELECT PORTRAIT CROWNS (FRAMES)", style = Typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ExerciseDatabase.Frames) { f ->
                        val selected = frameSelection == f
                        Box(
                            modifier = Modifier
                                .background(
                                    if (selected) Brush.linearGradient(BloodGradient) else Brush.linearGradient(listOf(Color.Black, Color.Black)),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .border(1.dp, if (selected) BloodRedPrimary else DarkGrayBorder, shape = RoundedCornerShape(12.dp))
                                .clickable { frameSelection = f }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = f, color = Color.White, style = Typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Aura Choice selecting
                Text("SELECT COSMIC FORCE AURAS", style = Typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ExerciseDatabase.Auras) { a ->
                        // Unlock criteria checks
                        val selected = auraSelection == a
                        Box(
                            modifier = Modifier
                                .background(
                                    if (selected) Brush.linearGradient(BloodGradient) else Brush.linearGradient(listOf(Color.Black, Color.Black)),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .border(1.dp, if (selected) BloodRedPrimary else DarkGrayBorder, shape = RoundedCornerShape(12.dp))
                                .clickable { auraSelection = a }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = a, color = Color.White, style = Typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Button(
                    onClick = { viewModel.customizeProfile(titleSelection, frameSelection, auraSelection) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(Brush.linearGradient(BloodGradient), shape = RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("FAST-WRITE COSMETIC SCHEMA", style = Typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        // Standard Sign out
        OutlinedButton(
            onClick = { viewModel.logout() },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color.Gray)
        ) {
            Text("DISCONNECT VESSEL SENSORS", style = Typography.labelLarge, color = Color.White)
        }
    }
}


// ==========================================
// SUB-SCREEN 1: WORKOUT SYSTEM
// ==========================================
@Composable
fun WorkoutMainScreen(
    viewModel: BloodlyneViewModel,
    user: UserEntity,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val workoutLogs by viewModel.workoutLogs.collectAsState()
    val currentDayNum = workoutLogs.size + 1
    val goal = user.fitnessGoal
    val isEndurance = goal == "Endurance"
    
    // Day-based custom 7-day cycle configurations
    val cycleLength = 7
    val dayIndex = ((workoutLogs.size) % cycleLength) + 1

    val dailyRoutineName = if (isEndurance) {
        when (dayIndex) {
            1 -> "CHEST & TRICEPS CIRCUIT"
            2 -> "BACK & BICEPS GAUNTLET"
            3 -> "LEGACY LEGS & CORE"
            4 -> "SHOULDER SHATTER & ABS"
            5 -> "CARDIO ENDURANCE (RUNNING 5KM / HIIT)"
            6 -> "AGILITY & STAMINA DRILLS"
            else -> "ACTIVE REST & CELLULAR REGENERATION"
        }
    } else {
        when (dayIndex) {
            1 -> "CHEST, TRICEPS & UPPER ABS BURNDOWN"
            2 -> "BACK, BICEPS & FOREARMS GAUNTLET"
            3 -> "LEGS, SHOULDERS & LOWER ABS COMBAT"
            4 -> "CHEST, TRICEPS & FULL ABS BURNDOWN"
            5 -> "BACK, BICEPS & FOREARMS OVERLOAD"
            6 -> "LEGS, SHOULDERS & OVERLOAD CARDIO (RUNNING 2KM)"
            else -> "ACTIVE REST & CELLULAR REGENERATION"
        }
    }
    
    val dailyCategories = if (isEndurance) {
        when (dayIndex) {
            1 -> listOf("Chest", "Triceps")
            2 -> listOf("Back", "Biceps", "Forearms")
            3 -> listOf("Legs", "Lower Abs")
            4 -> listOf("Shoulders", "Upper Abs")
            5 -> listOf("Cardio", "Full Abs")
            6 -> listOf("Speed", "Legs")
            else -> emptyList() // Rest Day
        }
    } else {
        when (dayIndex) {
            1 -> listOf("Chest", "Triceps", "Upper Abs")
            2 -> listOf("Back", "Biceps", "Forearms")
            3 -> listOf("Legs", "Shoulders", "Lower Abs")
            4 -> listOf("Chest", "Triceps", "Full Abs")
            5 -> listOf("Back", "Biceps", "Forearms")
            6 -> listOf("Legs", "Shoulders", "Cardio")
            else -> emptyList() // Rest Day
        }
    }

    // Check if user completed a workout on the SAME calendar day
    val completedToday = workoutLogs.any {
        val cal1 = java.util.Calendar.getInstance().apply { timeInMillis = it.timestamp }
        val cal2 = java.util.Calendar.getInstance().apply { timeInMillis = System.currentTimeMillis() }
        cal1.get(java.util.Calendar.YEAR) == cal2.get(java.util.Calendar.YEAR) &&
        cal1.get(java.util.Calendar.DAY_OF_YEAR) == cal2.get(java.util.Calendar.DAY_OF_YEAR)
    }

    // Filter exercises based on daily categories, grouping them and getting 6 for each category
    val exercisesGrouped = remember(dayIndex, goal) {
        dailyCategories.associateWith { category ->
            ExerciseDatabase.exercises.filter { it.category == category }.shuffled().take(6)
        }
    }

    val selectedExercises = remember { mutableStateListOf<Exercise>() }
    // Force reset selected exercises if the day changes
    LaunchedEffect(dayIndex) {
        selectedExercises.clear()
    }

    // Ticking countdown until local 12:00 AM midnight
    var timeRemainingStr by remember { mutableStateOf("00h 00m 00s") }
    LaunchedEffect(completedToday) {
        if (completedToday) {
            while (true) {
                val now = java.util.Calendar.getInstance()
                val midnight = java.util.Calendar.getInstance().apply {
                    add(java.util.Calendar.DAY_OF_YEAR, 1)
                    set(java.util.Calendar.HOUR_OF_DAY, 0)
                    set(java.util.Calendar.MINUTE, 0)
                    set(java.util.Calendar.SECOND, 0)
                    set(java.util.Calendar.MILLISECOND, 0)
                }
                val diff = midnight.timeInMillis - now.timeInMillis
                if (diff > 0) {
                    val hours = diff / (3600 * 1000)
                    val minutes = (diff % (3600 * 1000)) / (60 * 1000)
                    val seconds = (diff % (60 * 1000)) / 1000
                    timeRemainingStr = String.format("%02dh %02dm %02ds", hours, minutes, seconds)
                } else {
                    timeRemainingStr = "00h 00m 00s"
                }
                delay(1000)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BlackBackground)
            .padding(16.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header and Back actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Close", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "REPS CONFLICT ROOM",
                    style = Typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            // Lockout status check
            if (completedToday) {
                // LOCKOUT TERMINAL SCREEN
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF140D0D)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BloodRedPrimary, shape = RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(Color(0xFF2E0909), shape = CircleShape)
                                .border(2.dp, BloodRedPrimary, shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Temporal Lockout Activated",
                                tint = BloodRedPrimary,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Text(
                            text = "TEMPORAL LOCKOUT ONLINE",
                            style = Typography.titleMedium,
                            color = BloodRedPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )

                        Text(
                            text = "Biometric training criteria achieved for today. To protect skeletal tissue, neural receptors, and prevent over-exhaustion, the active training grid is temporarily shut down.",
                            style = Typography.bodyMedium,
                            color = TextGray,
                            textAlign = TextAlign.Center
                        )

                        // Countdown to Midnight
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.Black),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color.DarkGray, shape = RoundedCornerShape(12.dp)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "NEXT SEQUENCE UNLOCKS IN:",
                                    style = Typography.labelSmall,
                                    color = TextGray,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = timeRemainingStr,
                                    style = Typography.titleLarge,
                                    color = Color.Yellow,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "After 12:00 AM (Midnight) Local Time",
                                    style = Typography.labelSmall,
                                    color = Color.Gray
                                )
                            }
                        }

                        // Display latest workout details
                        val latestLog = workoutLogs.firstOrNull()
                        if (latestLog != null) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "LATEST COGNITIVE FEEDBACK:",
                                    style = Typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = latestLog.workoutType,
                                    style = Typography.bodySmall,
                                    color = Color.Green,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Rewarding stats: +${latestLog.xpGained} XP | +${latestLog.statGainedValue} ${latestLog.statStrengthened}",
                                    style = Typography.bodySmall,
                                    color = TextGray
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // AI OVERRIDE BYPASS BUTTON
                        Button(
                            onClick = { viewModel.simulateMidnightReset() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF261D15)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFFF9F00), shape = RoundedCornerShape(8.dp)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "TEMPORAL OVERRIDE (SIMULATE MIDNIGHT)",
                                color = Color(0xFFFF9F00),
                                style = Typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else if (dayIndex == 7) {
                // ACTIVE REST DAY SCREEN (DAY 7)
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0C1410)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFF00AA55), shape = RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(Color(0xFF062111), shape = CircleShape)
                                .border(2.dp, Color(0xFF00AA55), shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Spa,
                                contentDescription = "Active Rest Sequence",
                                tint = Color(0xFF00AA55),
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Text(
                            text = "NANO-CELLULAR RECOVERY ACTIVE",
                            style = Typography.titleMedium,
                            color = Color(0xFF00AA55),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )

                        Text(
                            text = "Day 7 represents your tactical rest protocols. Tissues are undergoing advanced hormonal balance, lactic clearance, and complete glycogen synthesis.",
                            style = Typography.bodyMedium,
                            color = TextGray,
                            textAlign = TextAlign.Center
                        )

                        // Rest Advice Information Cards
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf(
                                "Myofibrillar Synaptic Repair" to "Muscles undergo micro-cellular remodeling without active external resistance.",
                                "Hormonal Neutralization" to "Cortisol stress levels drop, giving way to growth hormone & hydration synthesis.",
                                "Stretch & Active Elasticity" to "Focus on foam rolling, light walks, mobility routines, or light yoga."
                            ).forEach { (title, desc) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color.Black, shape = RoundedCornerShape(12.dp))
                                        .border(1.dp, Color.DarkGray, shape = RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Advice Bullet",
                                        tint = Color(0xFF00AA55),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(text = title, style = Typography.labelMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                        Text(text = desc, style = Typography.bodySmall, color = TextGray)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Trigger Cellular Recovery logging
                        Button(
                            onClick = {
                                viewModel.submitCompletedWorkout(
                                    workoutSummary = "Completed Day $currentDayNum: Active Rest & Cellular Regeneration Day",
                                    exercisesList = emptyList(),
                                    focusStat = "Vitality"
                                )
                                onBack()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00AA55)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("log_workout_button"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "CLAIM RECOVERY REWARDS (+150 XP / +1.5 VITALITY / -1500 BOSS HP)",
                                color = Color.White,
                                style = Typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else {
                // STANDARD WORKOUT SELECTION SCREEN (DAY 1 TO 6)
                // Info Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BloodRedPrimary, shape = RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ACTIVE DAY: DAY $currentDayNum SEQUENCE", 
                                style = Typography.labelSmall, 
                                color = BloodRedPrimary, 
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF220000), shape = RoundedCornerShape(8.dp))
                                    .border(1.dp, BloodRedPrimary, shape = RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                TEXT_GOAL_TAG(goal)
                            }
                        }
                        
                        Text(
                            text = dailyRoutineName,
                            style = Typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        )
                        
                        Text(
                            text = "Your goal regime dictates the load balance: Strength requires 5x5 Reps at heavy resistance. Hypertrophy requires 4x10 Reps. Endurance focuses on cardio/volume sets (3x20). Lock exactly 3 target nodes below to upload your daily logs.",
                            style = Typography.bodyMedium,
                            color = TextGray
                        )
                    }
                }

                // Compliance Checklist Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp, 
                            if (selectedExercises.size == 3) Color.Green else BloodRedPrimary, 
                            shape = RoundedCornerShape(24.dp)
                        )
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "BATTLE-PLAN COMPLIANCE CHECKLIST",
                            style = Typography.labelSmall,
                            color = BloodRedPrimary,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )

                        val workoutGoalText = when (goal) {
                            "Strength" -> "⚙ STRENGTH RATIO: 5 Sets x 5 Reps per exercise at heavy load (90% capacity)."
                            "Hypertrophy" -> "⚙ HYPERTROPHY RATIO: 4 Sets x 10 Reps per exercise at moderate load (75% capacity)."
                            else -> "⚙ ENDURANCE RATIO: 3 Sets x 20 Reps per exercise focused on cardiac & muscle velocity."
                        }
                        Text(text = workoutGoalText, style = Typography.bodyMedium, color = Color.White)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "EXERCISE NODES CONFIGURED:", style = Typography.labelSmall, color = TextGray)
                            Text(
                                text = "${selectedExercises.size} / 3 SELECTED", 
                                style = Typography.labelSmall, 
                                color = if (selectedExercises.size == 3) Color.Green else NeonRedGlow,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Progress bar for selection
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .background(Color.Black, shape = RoundedCornerShape(3.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(selectedExercises.size / 3f)
                                    .fillMaxHeight()
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = if (selectedExercises.size == 3) listOf(Color.Green, Color(0xFF00AA55)) else XpBarGradient
                                        )
                                    )
                            )
                        }

                        Text(
                            text = if (selectedExercises.size == 3)
                                "✓ STATUS: Battle Plan locked! Ready to record training node + reward system."
                                else
                                "⚠ STATUS: Requires exactly 3 exercises selected below to submit. Select ${3 - selectedExercises.size} more to satisfy compliance.",
                            style = Typography.bodySmall,
                            color = if (selectedExercises.size == 3) Color.Green else Color.LightGray,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Text(
                    text = "DAY $currentDayNum - SELECT EXACTLY 3 TRAINING NODES",
                    style = Typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                // Render Exercises Grouped
                exercisesGrouped.forEach { (category, exercisesInCategory) ->
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "${category.uppercase()} TRAINING BLOCK (6 TARGET NODES AVAILABLE)",
                        style = Typography.labelMedium,
                        color = BloodRedPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
                    )
                    
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        exercisesInCategory.forEach { ex ->
                            val isChecked = ex in selectedExercises
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (isChecked) Color(0x3BBA0000) else DarkCardBg,
                                        shape = RoundedCornerShape(24.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (isChecked) BloodRedPrimary else DarkGrayBorder,
                                        shape = RoundedCornerShape(24.dp)
                                    )
                                    .clickable {
                                        if (isChecked) {
                                            selectedExercises.remove(ex)
                                        } else {
                                            if (selectedExercises.size < 3) {
                                                selectedExercises.add(ex)
                                            }
                                        }
                                    }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(text = ex.name, style = Typography.titleMedium, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    Text(text = "Focus: ${ex.category}", style = Typography.bodySmall, color = TextGray)
                                }

                                // Prescribed volume depends on focus
                                val repText = when (goal) {
                                    "Strength" -> "5 Sets x 5 Reps (90% Max)"
                                    "Hypertrophy" -> "4 Sets x 10 Reps (75% Max)"
                                    else -> "3 Sets x 20 Reps (Bodyweight)"
                                }

                                Text(
                                    text = repText,
                                    style = Typography.labelSmall,
                                    color = if (isChecked) NeonRedGlow else TextGray,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (selectedExercises.size == 3) {
                            viewModel.submitCompletedWorkout(
                                workoutSummary = "Completed Day $currentDayNum: $dailyRoutineName (${selectedExercises.joinToString { it.name }})",
                                exercisesList = selectedExercises.map { it.name },
                                focusStat = when (goal) {
                                    "Strength" -> "Strength"
                                    "Hypertrophy" -> "Strength"
                                    "Endurance" -> "Endurance"
                                    else -> "Speed"
                                }
                            )
                            onBack()
                        }
                    },
                    enabled = selectedExercises.size == 3,
                    colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("log_workout_button"),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "RECORD COMPLETED reps (+150 XP / +1.2 STR / -1500 BOSS HP)",
                        style = Typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun TEXT_GOAL_TAG(goal: String) {
    Text(
        text = "GOAL: ${goal.uppercase()}", 
        style = Typography.labelSmall, 
        color = NeonRedGlow, 
        fontWeight = FontWeight.SemiBold
    )
}


// ==========================================
// SUB-SCREEN 2: NUTRITION & WATER MANAGER
// ==========================================
@Composable
fun NutritionManagerScreen(
    viewModel: BloodlyneViewModel,
    user: UserEntity,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val foodsList by viewModel.foodLogs.collectAsState()
    val scannerRes by viewModel.scannerResult.collectAsState()
    val isScanning by viewModel.scannerLoading.collectAsState()

    var customFoodName by remember { mutableStateOf("") }
    var customCalories by remember { mutableStateOf("150") }
    var customProtein by remember { mutableStateOf("10") }
    var customCarbs by remember { mutableStateOf("20") }
    var customFats by remember { mutableStateOf("4") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BlackBackground)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Back
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Close", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "MACRO REBUILD LOGS",
                style = Typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        // ==========================================
        // DYNAMIC PROTEIN REBUILD PLAN CALIBRATOR
        // ==========================================
        val userWeight = if (user.weight > 0.0) user.weight else 70.0
        val targetMultiplier = when (user.fitnessGoal) {
            "Strength" -> 2.2
            "Hypertrophy" -> 2.0
            else -> 1.6
        }
        val proteinTarget = (userWeight * targetMultiplier).toInt()
        val proteinRatio = if (proteinTarget > 0) (user.dailyProtein.toFloat() / proteinTarget.toFloat()).coerceIn(0f, 1f) else 0f

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp, 
                    if (user.dailyProtein >= proteinTarget) Color.Green else BloodRedPrimary, 
                    shape = RoundedCornerShape(24.dp)
                ),
            colors = CardDefaults.cardColors(containerColor = DarkCardBg),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "CELL REBUILD PLAN REQUIREMENTS",
                    style = Typography.labelSmall,
                    color = BloodRedPrimary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                
                Text(
                    text = "Goal specified ratio: $targetMultiplier g per kg of bodyweight (${userWeight.toInt()}kg) is required daily of high-density amino biomass.",
                    style = Typography.bodyMedium,
                    color = Color.White
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ORGANIC METABOLIZED PROTEIN:",
                        style = Typography.labelSmall,
                        color = TextGray
                    )
                    Text(
                        text = "${user.dailyProtein} g / $proteinTarget g",
                        style = Typography.labelSmall,
                        color = if (user.dailyProtein >= proteinTarget) Color.Green else NeonRedGlow,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Interactive progress bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .background(Color.Black, shape = RoundedCornerShape(4.dp))
                        .clip(RoundedCornerShape(4.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(proteinRatio)
                            .fillMaxHeight()
                            .background(
                                Brush.horizontalGradient(
                                    colors = if (user.dailyProtein >= proteinTarget) listOf(Color.Green, Color(0xFF00AA55)) else XpBarGradient
                                )
                            )
                    )
                }

                Text(
                    text = if (user.dailyProtein >= proteinTarget) 
                        "✓ CELL PAYLOAD REACHED: Nitrogen balance is positive. Muscle synthesis is currently at maximum performance levels." 
                        else 
                        "▲ PAYLOAD INSUFFICIENT: Need ${proteinTarget - user.dailyProtein}g more protein. Log your custom food entries structure or scan bio-mass plates below using AI.",
                    style = Typography.bodySmall,
                    color = if (user.dailyProtein >= proteinTarget) Color.Green else Color.LightGray
                )
            }
        }

        // Quick add water log
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkCardBg),
            modifier = Modifier.fillMaxWidth().border(1.dp, DarkGrayBorder, shape = RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("QUICK INJECT WATER SENSORS", style = Typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val quickAmt = listOf(250, 500, 1000)
                    quickAmt.forEach { amt ->
                        Button(
                            onClick = { viewModel.addDailyWater(amt) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF003D66)),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("+$amt ml", color = Color.Cyan)
                        }
                    }
                }
            }
        }

        // AI Meal scanner card using real Gemini Prompt
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0x1BBA0000)),
            modifier = Modifier.fillMaxWidth().border(2.dp, BloodRedPrimary, shape = RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Default.SmartToy, contentDescription = "AI Scanner", tint = BloodRedPrimary)
                    Text("COGNITIVE AI MEAL SCANNER", style = Typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
                }

                Text(
                    text = "Describe food, and let Gemini estimate quantities, macros, and nutrition data automatically!",
                    style = Typography.bodyMedium,
                    color = TextGray
                )

                OutlinedTextField(
                    value = customFoodName,
                    onValueChange = { customFoodName = it },
                    label = { Text("What did you consume?", color = TextGray) },
                    placeholder = { Text("e.g. 200g Paneer with Roti", color = TextGray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BloodRedPrimary,
                        unfocusedBorderColor = DarkGrayBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("ai_meal_input")
                )

                Button(
                    onClick = { viewModel.scanMealWithAI(null, customFoodName) },
                    enabled = customFoodName.isNotBlank() && !isScanning,
                    colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                    modifier = Modifier.fillMaxWidth().height(44.dp).testTag("ai_meal_scan_button"),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    if (isScanning) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text("SCAN BIO-MASS MATRIX", style = Typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                scannerRes?.let { r ->
                    // Expose results
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Black, shape = RoundedCornerShape(8.dp))
                            .border(1.dp, BloodRedPrimary, shape = RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = "DETECTED FOOD: ${r.name.uppercase()}", style = Typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Calories: ${r.calories} kcal", color = RankGold, style = Typography.bodyMedium)
                            Text("Protein: ${r.protein} g", color = Color.Cyan, style = Typography.bodyMedium)
                            Text("Carbs: ${r.carbs} g", color = Color.Green, style = Typography.bodyMedium)
                            Text("Fats: ${r.fats} g", color = NeonRedGlow, style = Typography.bodyMedium)
                        }
                        Text(text = r.suggestion, color = TextGray, style = Typography.bodySmall)

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    viewModel.addCustomFood(r.name, r.calories, r.protein, r.carbs, r.fats, 100.0, "g")
                                    viewModel.clearScanner()
                                    customFoodName = ""
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary)
                            ) {
                                Text("LOG METRICS", color = Color.White)
                            }
                            OutlinedButton(
                                onClick = { viewModel.clearScanner() },
                                modifier = Modifier.weight(1f),
                                border = BorderStroke(1.dp, Color.DarkGray)
                            ) {
                                Text("REJECT", color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // Daily logs listings
        Text("TODAY'S FUEL DEPOT", style = Typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
        if (foodsList.isEmpty()) {
            Text("No nutrition values logged for this cycle yet.", style = Typography.bodyMedium, color = TextGray)
        } else {
            foodsList.forEach { f ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF101010))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = f.name.uppercase(), style = Typography.titleMedium, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Calories: ${f.calories} kcal | Protein: ${f.protein}g | Carbs: ${f.carbs}g | Fats: ${f.fats}g",
                                style = Typography.bodySmall, color = TextGray
                            )
                        }

                        IconButton(onClick = { viewModel.deleteLoggedFood(f) }) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = NeonRedGlow)
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// SUB-SCREEN 3: COACH SCREEN
// ==========================================
@Composable
fun AICoachChatScreen(
    viewModel: BloodlyneViewModel,
    user: UserEntity,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coachResp by viewModel.coachResponse.collectAsState()
    val isLoading by viewModel.coachLoading.collectAsState()
    var promptQuery by remember { mutableStateOf("") }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BlackBackground)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Close", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "BLOOD COACH INTELLIGENCE",
                    style = Typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            // Central Chat Area
            Card(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .border(2.dp, BloodRedPrimary, shape = RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0C0707)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Host coach initial greeting
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF141414), shape = RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFF262626), shape = RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text("SYSTEM INITIATOR [BLOOD COACH AI]", style = Typography.labelSmall, color = BloodRedPrimary, fontWeight = FontWeight.Bold)
                            Text(
                                "I have parsed your molecular status. You reside at Level ${user.level} in the ${user.fitnessGoal} target pathways. Command me: Ask for tailored nutrition recommendations, optimal recovery cycles, or workout overloading guidance.",
                                style = Typography.bodyMedium,
                                color = Color.White,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }

                    if (isLoading) {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = BloodRedPrimary)
                        }
                    } else if (coachResp.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF220A0A), shape = RoundedCornerShape(12.dp))
                                .border(1.dp, BloodRedPrimary, shape = RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Column {
                                Text("COGNITIVE COACH SAYS", style = Typography.labelSmall, color = RankGold, fontWeight = FontWeight.Bold)
                                Text(
                                    text = coachResp,
                                    style = Typography.bodyMedium,
                                    color = Color.White,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Input Row
            Row(
                modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.ime),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = promptQuery,
                    onValueChange = { promptQuery = it },
                    placeholder = { Text("Ask Coach...", color = TextGray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BloodRedPrimary,
                        unfocusedBorderColor = DarkGrayBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.weight(1f).testTag("coach_input"),
                    singleLine = true
                )

                IconButton(
                    onClick = {
                        viewModel.askBloodCoach(promptQuery)
                        promptQuery = ""
                    },
                    modifier = Modifier
                        .background(BloodRedPrimary, shape = RoundedCornerShape(10.dp))
                        .size(48.dp)
                        .testTag("send_coach_button")
                ) {
                    Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                }
            }
        }
    }
}
