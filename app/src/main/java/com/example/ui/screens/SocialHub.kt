package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.*
import com.example.ui.theme.*

// Styling Palette Constants
val DeepRedAccent = Color(0xFFC62828)
val DarkSteelCard = Color(0xFF121212)
val NeonOrangeGlow = Color(0xFFFF6F00)
val NeonGreenGlow = Color(0xFF00E676)
val GrayBorder = Color(0xFF262626)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SocialHubScreen(
    viewModel: BloodlyneViewModel,
    user: UserEntity,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) } // 0=Allies, 1=Requests/Portal, 2=Feed, 3=Leaderboard, 4=Challenges, 5=Settings

    // State flows collected safely from the viewmodel
    val friendsList by viewModel.friendsFlow.collectAsState()
    val activitiesList by viewModel.activitiesFlow.collectAsState()
    val challengesList by viewModel.challengesFlow.collectAsState()
    val notificationsList by viewModel.notificationsFlow.collectAsState()

    // Filtered lists
    val activeFriends = friendsList.filter { it.status == "FRIEND" }
    val pendingIncoming = friendsList.filter { it.status == "PENDING_RECEIVED" }
    val pendingOutgoing = friendsList.filter { it.status == "PENDING_SENT" }

    // Screen-level state variables
    var activeComparisonFriend by remember { mutableStateOf<FriendEntity?>(null) }
    var activeProfileFriend by remember { mutableStateOf<FriendEntity?>(null) }
    var activeShareCardFriend by remember { mutableStateOf<FriendEntity?>(null) }

    // Unread check
    val unreadNotifications = notificationsList.filter { !it.isRead }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "BLOOD LYNC SOCIAL MATRIX",
                            style = Typography.labelSmall,
                            color = BloodRedPrimary,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = "ALLIANCES & OBJECTIVES",
                            style = Typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("social_hub_back_btn")
                    ) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF070707)),
                actions = {
                    Box(modifier = Modifier.padding(end = 8.dp)) {
                        IconButton(onClick = { selectedTab = 5 }) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Privacy & Notifications",
                                tint = NeonRedGlow
                            )
                        }
                        if (unreadNotifications.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(BloodRedPrimary, RoundedCornerShape(5.dp))
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-4).dp, y = 4.dp)
                            )
                        }
                    }
                }
            )
        },
        containerColor = BlackBackground
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(BlackBackground)
        ) {
            // User Identification Card Banner at the top
            UserIdentityHeader(user = user)

            // Dynamic Sub-tab Selector Folder Layout
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color(0xFF0F0F0F),
                contentColor = BloodRedPrimary,
                edgePadding = 8.dp,
                divider = { Divider(color = Color(0xFF1E1E1E), thickness = 1.dp) },
                indicator = { tabPositions ->
                    TabRowDefaults.Indicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = BloodRedPrimary,
                        height = 3.dp
                    )
                }
            ) {
                val subTabs = listOf(
                    Triple("👤 Allies (${activeFriends.size})", 0, "social_tab_allies"),
                    Triple("📬 Peer Portal (${pendingIncoming.size + pendingOutgoing.size})", 1, "social_tab_portal"),
                    Triple("📰 Radar Feed", 2, "social_tab_feed"),
                    Triple("🏆 Leaderboard", 3, "social_tab_leaderboard"),
                    Triple("⚔️ Objectives", 4, "social_tab_challenges"),
                    Triple("⚙️ Privacy & Air", 5, "social_tab_privacy")
                )

                subTabs.forEach { (title, index, tag) ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                style = Typography.labelMedium,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedTab == index) Color.White else TextGray
                            )
                        },
                        modifier = Modifier.testTag(tag)
                    )
                }
            }

            // Centralized Content Section with Animated Transitions
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                AnimatedContent(
                    targetState = selectedTab,
                    label = "SocialHubTabTransition"
                ) { targetTab ->
                    when (targetTab) {
                        0 -> AlliesTabContent(
                            viewModel = viewModel,
                            activeFriends = activeFriends,
                            user = user,
                            onCompareClick = { activeComparisonFriend = it },
                            onProfileClick = { activeProfileFriend = it },
                            onShareClick = { activeShareCardFriend = it }
                        )
                        1 -> PeerPortalTabContent(
                            viewModel = viewModel,
                            pendingIncoming = pendingIncoming,
                            pendingOutgoing = pendingOutgoing
                        )
                        2 -> ActivityRadarTabContent(
                            viewModel = viewModel,
                            activitiesList = activitiesList
                        )
                        3 -> LeaderboardsTabContent(
                            activeFriends = activeFriends,
                            user = user
                        )
                        4 -> ObjectivesTabContent(
                            viewModel = viewModel,
                            challengesList = challengesList,
                            activeFriends = activeFriends
                        )
                        5 -> PrivacyAndAlertsTabContent(
                            viewModel = viewModel,
                            user = user,
                            notificationsList = notificationsList
                        )
                    }
                }
            }
        }
    }

    // Modal Sheet 1: Detailed Friend Character RPG Profile Card
    activeProfileFriend?.let { friend ->
        FriendProfileDialog(
            friend = friend,
            user = user,
            viewModel = viewModel,
            onDismiss = { activeProfileFriend = null }
        )
    }

    // Modal Sheet 2: Side-by-Side Comparative Diagnostics Node
    activeComparisonFriend?.let { friend ->
        FriendComparisonDialog(
            friend = friend,
            user = user,
            onDismiss = { activeComparisonFriend = null }
        )
    }

    // Modal Sheet 3: RPG Share Card generator
    activeShareCardFriend?.let { friend ->
        FriendShareCardDialog(
            friend = friend,
            user = user,
            onDismiss = { activeShareCardFriend = null }
        )
    }
}

// ==========================================
// COMPOSABLE 1: USER IDENTIFICATION HEADER
// ==========================================
@Composable
fun UserIdentityHeader(user: UserEntity) {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .border(1.dp, Color(0xFF1A1A1A), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = DarkSteelCard),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(Color(0xFF220303), shape = RoundedCornerShape(23.dp))
                        .border(1.5.dp, BloodRedPrimary, shape = RoundedCornerShape(23.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🩸", fontSize = 22.sp)
                }
                Column {
                    Text(
                        text = user.username.uppercase(),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = Typography.titleMedium
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "BLOOD ID: ${user.bloodId}",
                            color = NeonRedGlow,
                            style = Typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("BLOOD ID", user.bloodId)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Sovereign ID Logged to Clipboard!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .size(24.dp)
                                .testTag("copy_blood_id_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy BLOOD ID",
                                tint = TextGray,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFF290000), shape = RoundedCornerShape(8.dp))
                        .border(1.dp, BloodRedPrimary, shape = RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "RANK index: ${user.rankIndex}",
                        color = Color.White,
                        style = Typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "LEVEL: ${user.level}",
                    color = TextGray,
                    style = Typography.labelSmall
                )
            }
        }
    }
}

// ==========================================
// SUB-TAB 0: ALLIES (ACTIVE FRIENDS & PROFILES)
// ==========================================
@Composable
fun AlliesTabContent(
    viewModel: BloodlyneViewModel,
    activeFriends: List<FriendEntity>,
    user: UserEntity,
    onCompareClick: (FriendEntity) -> Unit,
    onProfileClick: (FriendEntity) -> Unit,
    onShareClick: (FriendEntity) -> Unit
) {
    if (activeFriends.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("🕷️", fontSize = 54.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                "ALLIANCE ARCHIVE EMPTY",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                style = Typography.titleMedium
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "You have no registered Allies under linkage. Proceed to Peer Portal or search to link up veterans!",
                color = TextGray,
                style = Typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            // Training Partner quick indicator card
            if (user.trainingPartnerId.isNotBlank()) {
                val partner = activeFriends.find { it.friendId == user.trainingPartnerId }
                partner?.let { p ->
                    TrainingPartnerActiveBanner(partner = p, user = user, viewModel = viewModel)
                }
            }

            Text(
                text = "ACTIVE LINKS IN CRYPTO-CHAMBER",
                style = Typography.labelSmall,
                color = TextGray,
                modifier = Modifier.padding(vertical = 6.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(activeFriends) { friend ->
                    FriendCardItem(
                        friend = friend,
                        user = user,
                        viewModel = viewModel,
                        onCompareClick = { onCompareClick(friend) },
                        onProfileClick = { onProfileClick(friend) },
                        onShareClick = { onShareClick(friend) }
                    )
                }
            }
        }
    }
}

@Composable
fun TrainingPartnerActiveBanner(
    partner: FriendEntity,
    user: UserEntity,
    viewModel: BloodlyneViewModel
) {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .border(1.dp, NeonGreenGlow, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF03160C)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("🤜🤛", fontSize = 18.sp)
                    Text(
                        text = "AGREEMENT LINK CONFIRMED",
                        color = NeonGreenGlow,
                        style = Typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .background(Color(0xFF00330C), shape = RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "STREAK x${user.trainingPartnerSharedStreak}",
                        color = NeonGreenGlow,
                        fontWeight = FontWeight.Bold,
                        style = Typography.labelSmall
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Lethal synchronization has aligned you with ${partner.displayName}. Complete joint workouts daily to claim bonus multipliers!",
                color = Color.LightGray,
                style = Typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    // Action: completes joint workout! Awards +50 XP and +10 glory
                    viewModel.submitChallengeProgress("joint_tp", 1) // triggers general challenge check
                    viewModel.logSocialActivity(
                        friendId = partner.friendId,
                        displayName = partner.displayName,
                        text = "completed a Unified Workout Matrix! Joint Streaks multiplied.",
                        emoji = "⚡"
                    )
                    Toast.makeText(context, "✓ Joint Activity Registered: +50 XP & +10 Glory Secured!", Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF005018)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .testTag("joint_workout_partner_btn")
            ) {
                Text(
                    text = "SIMULATE COOPERATIVE WORKOUT LOG (+50 XP)",
                    style = Typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun FriendCardItem(
    friend: FriendEntity,
    user: UserEntity,
    viewModel: BloodlyneViewModel,
    onCompareClick: () -> Unit,
    onProfileClick: () -> Unit,
    onShareClick: () -> Unit
) {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFF1B1B1B), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF090909)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header Info Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onProfileClick() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(Color(0xFF161616), shape = RoundedCornerShape(19.dp))
                            .border(1.dp, BloodRedPrimary, shape = RoundedCornerShape(19.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = friend.avatarEmoji, fontSize = 20.sp)
                    }
                    Column {
                        Text(
                            text = friend.displayName,
                            color = Color.White,
                            style = Typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Lvl ${friend.level} • ${friend.currentTitle}",
                                color = TextGray,
                                style = Typography.labelSmall
                            )
                            Text(
                                text = friend.onlineStatus,
                                style = Typography.labelSmall,
                                color = if (friend.onlineStatus.contains("Online")) NeonGreenGlow else TextGray
                            )
                        }
                    }
                }

                // Streak pill details
                Box(
                    modifier = Modifier
                        .background(Color(0xFF1C0505), shape = RoundedCornerShape(12.dp))
                        .border(1.dp, BloodRedPrimary, shape = RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("🔥", fontSize = 12.sp)
                        Text(
                            text = "${friend.currentStreak}D",
                            color = NeonRedGlow,
                            fontWeight = FontWeight.ExtraBold,
                            style = Typography.labelSmall
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Divider(color = Color(0xFF141414), thickness = 1.dp)
            Spacer(modifier = Modifier.height(8.dp))

            // Action buttons row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // View diagnostics profile button
                Button(
                    onClick = onProfileClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF121212)),
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .border(1.dp, Color(0xFF333333), RoundedCornerShape(6.dp)),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("DIAGNOSTICS", style = Typography.labelSmall, color = Color.White)
                }

                // Comparison button
                IconButton(
                    onClick = onCompareClick,
                    modifier = Modifier
                        .background(Color(0xFF121212), RoundedCornerShape(6.dp))
                        .size(34.dp)
                        .border(1.dp, Color(0xFF333333), RoundedCornerShape(6.dp))
                ) {
                    Icon(imageVector = Icons.Default.CompareArrows, contentDescription = "Compare stats", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                }

                // Share cards
                IconButton(
                    onClick = onShareClick,
                    modifier = Modifier
                        .background(Color(0xFF121212), RoundedCornerShape(6.dp))
                        .size(34.dp)
                        .border(1.dp, Color(0xFF333333), RoundedCornerShape(6.dp))
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = "Share card generator", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                }

                // Training Partner linker
                if (user.trainingPartnerId != friend.friendId) {
                    IconButton(
                        onClick = { viewModel.setTrainingPartner(friend.friendId) },
                        modifier = Modifier
                            .background(Color(0xFF140D02), RoundedCornerShape(6.dp))
                            .size(34.dp)
                            .border(1.dp, NeonOrangeGlow, RoundedCornerShape(6.dp))
                    ) {
                        Icon(imageVector = Icons.Default.FitnessCenter, contentDescription = "Establish agreement", tint = NeonOrangeGlow, modifier = Modifier.size(16.dp))
                    }
                }

                // Add to guild button if they aren't already
                if (!friend.isInGuild) {
                    IconButton(
                        onClick = {
                            viewModel.addFriendToGuild(friend.friendId) { success ->
                                val m = if (success) "✓ Node aligned to Coalition!" else "Roster limit reached (Max 15)!"
                                Toast.makeText(context, m, Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .background(Color(0xFF03160C), RoundedCornerShape(6.dp))
                            .size(34.dp)
                            .border(1.dp, NeonGreenGlow, RoundedCornerShape(6.dp))
                    ) {
                        Icon(imageVector = Icons.Default.Shield, contentDescription = "Recruit to Guild", tint = NeonGreenGlow, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

// ==========================================
// SUB-TAB 1: PEER PORTAL & ACTIONS SIMULATOR
// ==========================================
@Composable
fun PeerPortalTabContent(
    viewModel: BloodlyneViewModel,
    pendingIncoming: List<FriendEntity>,
    pendingOutgoing: List<FriendEntity>
) {
    val context = LocalContext.current
    var searchInput by remember { mutableStateOf("") }
    var searchResult by remember { mutableStateOf<FriendEntity?>(null) }
    var searchAttempted by remember { mutableStateOf(false) }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        // Search bar
        item {
            Text(
                "VERIFY COALITION USER (BY USER ID, DISPLAY NAME OR BLOOD ID)",
                style = Typography.labelSmall,
                color = BloodRedPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = searchInput,
                onValueChange = { searchInput = it },
                placeholder = { Text("E.g., cyber_titan, Sumit, BLD-12345", color = TextGray) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("peer_search_input"),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BloodRedPrimary,
                    unfocusedBorderColor = GrayBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Quick click helper tags
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    Pair("cyber_titan", "Saber Titan"),
                    Pair("sumit_thakur", "Sumit Aura"),
                    Pair("valkyrie_7", "Valkyrie"),
                    Pair("gladiator_x", "Gladiator X"),
                    Pair("BLD-12345", "Sumit ID")
                ).forEach { item ->
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF141414), RoundedCornerShape(8.dp))
                            .clickable {
                                searchInput = item.first
                                viewModel.searchFriend(item.first) { res ->
                                    searchResult = res
                                    searchAttempted = true
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(text = item.second, color = NeonRedGlow, style = Typography.labelSmall)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (searchInput.isNotBlank()) {
                        viewModel.searchFriend(searchInput.trim()) { res ->
                            searchResult = res
                            searchAttempted = true
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("search_peer_btn")
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Text("DEPLOY MULTI-DIAGNOSTICS RADAR", style = Typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        // Search Results Section
        if (searchAttempted) {
            item {
                Text(
                    text = "RADAR DIAGNOSTICS LOG",
                    style = Typography.labelSmall,
                    color = TextGray
                )
                Spacer(modifier = Modifier.height(4.dp))

                val result = searchResult
                if (result != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, NeonRedGlow, RoundedCornerShape(12.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F0707)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(text = result.avatarEmoji, fontSize = 24.sp)
                                Column {
                                    Text(text = result.displayName, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text(text = "@${result.friendId} • Lvl ${result.level}", color = TextGray, style = Typography.labelSmall)
                                }
                            }

                            Button(
                                onClick = {
                                    viewModel.sendFriendRequest(result)
                                    Toast.makeText(context, "Sovereign request dispatched!", Toast.LENGTH_SHORT).show()
                                    searchAttempted = false
                                    searchInput = ""
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .height(32.dp)
                                    .testTag("send_request_found_btn")
                            ) {
                                Text("LINK CONNECT", style = Typography.labelSmall, color = Color.White)
                            }
                        }
                    }
                } else {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFF2C0E0E), RoundedCornerShape(12.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF140B0B)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "ERROR: ID target parameters are unverified. Please check formatting.",
                            color = Color(0xFFFFAAAA),
                            style = Typography.bodyMedium,
                            modifier = Modifier.padding(14.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Action Simulator Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .border(1.dp, NeonOrangeGlow, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF140D02)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("🧪", fontSize = 18.sp)
                        Text(
                            text = "SOVEREIGN LINK SANDBOX CONTROL",
                            color = NeonOrangeGlow,
                            style = Typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Manually coordinate server link logs to complete pending tests or simulate incoming battle request links.",
                        color = Color.LightGray,
                        style = Typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                // Simulate Incoming request from Sumit Aura
                                val mockSumit = FriendEntity("sumit_thakur", "Sumit Aura", 35, 6, 2100, "Strength", 17.0, 15.0, 14.0, 16.0, "Crimson Knight", "Basic Glow", "Gold Border", false, 8, 480, 10000, 210, "👑", "🟢 Online", "Just Now", "[\"Chest Master\"]", "PENDING_RECEIVED")
                                viewModel.sendFriendRequest(mockSumit.copy(status = "PENDING_RECEIVED"))
                                viewModel.logSocialActivity("sumit_thakur", "Sumit Aura", "sent you a sovereign battle invite requests! Link pending.", "👑")
                                Toast.makeText(context, "Simulated Invite Incoming from Sumit Aura!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF261D0F)),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("SIMULATE SUMIT IN", style = Typography.labelSmall, color = NeonOrangeGlow)
                        }

                        Button(
                            onClick = {
                                // Simulate Gladiator X Accept request
                                val mockGladiator = FriendEntity("gladiator_x", "Gladiator X", 8, 1, 350, "Strength", 12.0, 11.0, 11.0, 11.5, "Rookie Gladiator", "None", "Bronze Border", false, 1, 50, 800, 30, "🦁", "🟢 Online", "Just Now", "[\"Squire Shield\"]", "PENDING_RECEIVED")
                                viewModel.sendFriendRequest(mockGladiator.copy(status = "PENDING_RECEIVED"))
                                Toast.makeText(context, "Simulated Gladiator X Invite added!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF261D0F)),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("SIMULATE GLADIATOR", style = Typography.labelSmall, color = NeonOrangeGlow)
                        }
                    }
                }
            }
        }

        // Subsection Inbound Pending links
        if (pendingIncoming.isNotEmpty()) {
            item {
                Text(
                    text = "DISPATCHED REQUESTS CARRIERS (INCOMING - APPROVE REQS)",
                    style = Typography.labelSmall,
                    color = NeonGreenGlow,
                    fontWeight = FontWeight.Bold
                )
            }

            items(pendingIncoming) { req ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFF142416), RoundedCornerShape(10.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF070F08)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(text = req.avatarEmoji, fontSize = 20.sp)
                            Column {
                                Text(text = req.displayName, color = Color.White, fontWeight = FontWeight.Bold)
                                Text(text = "Lvl ${req.level} • Rank index ${req.rankIndex}", color = TextGray, style = Typography.bodySmall)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconButton(
                                onClick = { viewModel.acceptFriendRequest(req.friendId) },
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(Color(0xFF005018), RoundedCornerShape(6.dp))
                                    .testTag("accept_link_btn_${req.friendId}")
                            ) {
                                Icon(imageVector = Icons.Default.Check, contentDescription = "Accept", tint = Color.White, modifier = Modifier.size(16.dp))
                            }

                            IconButton(
                                onClick = { viewModel.rejectFriendRequest(req.friendId) },
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(Color(0xFF400A0A), RoundedCornerShape(6.dp))
                                    .testTag("reject_link_btn_${req.friendId}")
                            ) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = "Reject", tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        // Subsection Outbound Pending links
        if (pendingOutgoing.isNotEmpty()) {
            item {
                Text(
                    text = "LINK SUBMISSIONS OUTBOUND (OUTGOING)",
                    style = Typography.labelSmall,
                    color = TextGray
                )
            }

            items(pendingOutgoing) { req ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, GrayBorder, RoundedCornerShape(10.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0C0C0C)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(text = req.avatarEmoji, fontSize = 18.sp)
                            Column {
                                Text(text = req.displayName, color = Color.White)
                                Text(text = "Status: TRANSPOSING...", color = NeonOrangeGlow, style = Typography.labelSmall)
                            }
                        }

                        Button(
                            onClick = { viewModel.cancelFriendRequest(req.friendId) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF261111)),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .height(28.dp)
                                .testTag("cancel_outbound_btn_${req.friendId}"),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Text("ABORT", style = Typography.labelSmall, color = Color.Red)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SUB-TAB 2: ACTIVITY RADAR FEED & REACTIONS
// ==========================================
@Composable
fun ActivityRadarTabContent(
    viewModel: BloodlyneViewModel,
    activitiesList: List<FriendActivityEntity>
) {
    if (activitiesList.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "No alliance activity log registered on safe drawings.",
                color = TextGray,
                style = Typography.bodyMedium
            )
        }
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            Text(
                text = "REAL-TIME DIAGNOSTIC COMMUNICATOR FEED",
                style = Typography.labelSmall,
                color = BloodRedPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(activitiesList) { act ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFF161616), RoundedCornerShape(12.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF070707)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .background(Color(0xFF141414), RoundedCornerShape(17.dp))
                                            .border(1.dp, BloodRedPrimary, RoundedCornerShape(17.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = act.avatarEmoji, fontSize = 16.sp)
                                    }
                                    Column {
                                        Text(
                                            text = act.displayName,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            style = Typography.labelMedium
                                        )
                                        Text(
                                            text = "Diagnostics active",
                                            style = Typography.bodySmall,
                                            color = TextGray
                                        )
                                    }
                                }

                                Text(
                                    text = "LOGGED",
                                    color = NeonRedGlow,
                                    fontWeight = FontWeight.Bold,
                                    style = Typography.labelSmall
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = act.actionText,
                                style = Typography.bodyMedium,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Divider(color = Color(0xFF151414), thickness = 1.dp)
                            Spacer(modifier = Modifier.height(8.dp))

                            // Custom RPG reactions row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val reactions = listOf(
                                    Triple("respect", "❤️ RESPECT", act.respectCount to act.userReactedRespect),
                                    Triple("beast", "🔥 BEAST", act.beastCount to act.userReactedBeast),
                                    Triple("insane", "⚡ INSANE", act.insaneCount to act.userReactedInsane),
                                    Triple("monarch", "👑 MONARCH", act.monarchCount to act.userReactedMonarch)
                                )

                                reactions.forEach { (type, label, stats) ->
                                    val (count, active) = stats
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                if (active) Color(0xFF2A0808) else Color(0xFF121212),
                                                RoundedCornerShape(8.dp)
                                            )
                                            .border(
                                                1.dp,
                                                if (active) BloodRedPrimary else Color.Transparent,
                                                RoundedCornerShape(8.dp)
                                            )
                                            .clickable { viewModel.reactToActivity(act.id, type) }
                                            .padding(horizontal = 8.dp, vertical = 6.dp)
                                            .testTag("reaction_${type}_${act.id}")
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = label,
                                                color = if (active) Color.White else TextGray,
                                                style = Typography.labelSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = count.toString(),
                                                color = if (active) NeonRedGlow else TextGray,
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
            }
        }
    }
}

// ==========================================
// SUB-TAB 3: COMPARATIVE RPG LEADERBOARDS
// ==========================================
@Composable
fun LeaderboardsTabContent(
    activeFriends: List<FriendEntity>,
    user: UserEntity
) {
    var leaderboardCategory by remember { mutableStateOf(0) } // 0=Level, 1=Weekly XP, 2=Boss Damage, 3=Streak

    Column(modifier = Modifier.fillMaxSize()) {
        // Dropdown tag options
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "XP & LEVELS" to 0,
                "WEEKLY ACTIVE XP" to 1,
                "BOSS RAID Dmg" to 2,
                "MUTUAL STREAKS" to 3
            ).forEach { (lbl, idx) ->
                Box(
                    modifier = Modifier
                        .background(
                            if (leaderboardCategory == idx) Color(0xFF250505) else Color(0xFF121212),
                            RoundedCornerShape(8.dp)
                        )
                        .border(
                            1.dp,
                            if (leaderboardCategory == idx) BloodRedPrimary else Color.Transparent,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { leaderboardCategory = idx }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = lbl,
                        color = if (leaderboardCategory == idx) Color.White else TextGray,
                        style = Typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Create virtual list pairing player (User) and activeFriends
        val list = remember(activeFriends, user, leaderboardCategory) {
            val userRow = FriendEntity(
                friendId = "player_user",
                displayName = "${user.username} (YOU)",
                level = user.level,
                rankIndex = user.rankIndex,
                xp = user.xp,
                fitnessGoal = user.fitnessGoal,
                currentTitle = user.currentTitle,
                onlineStatus = "🟢 Online",
                currentStreak = user.streakCount,
                weeklyXp = user.weeklyXp,
                bossDamage = 1350, // default from boss State
                avatarEmoji = "🦁",
                status = "FRIEND"
            )

            val full = listOf(userRow) + activeFriends
            when (leaderboardCategory) {
                0 -> full.sortedByDescending { it.level * 10000 + it.xp }
                1 -> full.sortedByDescending { it.weeklyXp }
                2 -> full.sortedByDescending { it.bossDamage }
                3 -> full.sortedByDescending { it.currentStreak }
                else -> full
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(list.size) { index ->
                val record = list[index]
                val isMe = record.friendId == "player_user"

                val placementMedal = when (index) {
                    0 -> "🥇"
                    1 -> "🥈"
                    2 -> "🥉"
                    else -> "#${index + 1}"
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (isMe) NeonRedGlow else Color(0xFF1C1C1C),
                            RoundedCornerShape(10.dp)
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isMe) Color(0xFF160606) else Color(0xFF0B0B0B)
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = placementMedal,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (index < 3) Color.White else TextGray,
                                modifier = Modifier.width(32.dp)
                            )

                            Text(text = record.avatarEmoji, fontSize = 18.sp)

                            Column {
                                Text(
                                    text = record.displayName,
                                    color = if (isMe) NeonRedGlow else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    style = Typography.labelMedium
                                )
                                Text(
                                    text = record.currentTitle,
                                    color = TextGray,
                                    style = Typography.bodySmall
                                )
                            }
                        }

                        // Display dynamic index comparison details
                        val displayValue = when (leaderboardCategory) {
                            0 -> "Level ${record.level}"
                            1 -> "${record.weeklyXp} XP"
                            2 -> "${record.bossDamage} DMG"
                            3 -> "🔥 ${record.currentStreak} Days"
                            else -> ""
                        }

                        Text(
                            text = displayValue,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            style = Typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// SUB-TAB 4: OBJECTIVES (COMPETITIVE CHALLENGES)
// ==========================================
@Composable
fun ObjectivesTabContent(
    viewModel: BloodlyneViewModel,
    challengesList: List<FriendChallengeEntity>,
    activeFriends: List<FriendEntity>
) {
    val context = LocalContext.current
    var isCreatingChallenge by remember { mutableStateOf(false) }

    if (isCreatingChallenge) {
        CreateChallengeForm(
            viewModel = viewModel,
            activeFriends = activeFriends,
            onClose = { isCreatingChallenge = false }
        )
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LIVELOCK MUTUAL RIVALRIES",
                    style = Typography.labelSmall,
                    color = BloodRedPrimary,
                    fontWeight = FontWeight.Bold
                )

                Button(
                    onClick = { isCreatingChallenge = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF140D02)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .height(30.dp)
                        .border(1.dp, NeonOrangeGlow, RoundedCornerShape(8.dp)),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Text("LAUNCH NEW RAID", style = Typography.labelSmall, color = NeonOrangeGlow)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (challengesList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No active objective challenges aligned.", color = TextGray)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(challengesList) { challenge ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    1.dp,
                                    if (challenge.status.contains("WON")) NeonGreenGlow else Color(0xFF262626),
                                    RoundedCornerShape(12.dp)
                                ),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0A0A0A)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = challenge.challengeName.uppercase(),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            style = Typography.labelMedium
                                        )
                                        Text(
                                            text = "Opposition: ${challenge.opponentName}",
                                            style = Typography.bodySmall,
                                            color = TextGray
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .background(
                                                if (challenge.status.contains("WON")) Color(0xFF03300C) else Color(0xFF330C0C),
                                                RoundedCornerShape(8.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = challenge.status,
                                            color = if (challenge.status.contains("WON")) NeonGreenGlow else NeonRedGlow,
                                            style = Typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Comparative progress bars
                                Text(text = "YOUR DIAGNOSTIC PROGRESS: ${challenge.playerProgress} / ${challenge.targetGoal}", style = Typography.bodySmall, color = Color.White)
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = (challenge.playerProgress.toFloat() / challenge.targetGoal.toFloat()).coerceIn(0f, 1f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = BloodRedPrimary,
                                    trackColor = Color(0xFF252525)
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(text = "RIVAL'S PROGRESS: ${challenge.opponentProgress} / ${challenge.targetGoal}", style = Typography.bodySmall, color = Color.White)
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = (challenge.opponentProgress.toFloat() / challenge.targetGoal.toFloat()).coerceIn(0f, 1f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = NeonOrangeGlow,
                                    trackColor = Color(0xFF252525)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                if (challenge.status == "ACTIVE") {
                                    Button(
                                        onClick = {
                                            viewModel.submitChallengeProgress(challenge.challengeId, 25)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF141414)),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(34.dp)
                                            .border(1.dp, BloodRedPrimary, RoundedCornerShape(8.dp))
                                            .testTag("log_challenge_${challenge.challengeId}")
                                    ) {
                                        Text("LOG BATTLE PROGRESS REPS (+25 REGISTRATIONS)", style = Typography.labelSmall, color = Color.White)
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

@Composable
fun CreateChallengeForm(
    viewModel: BloodlyneViewModel,
    activeFriends: List<FriendEntity>,
    onClose: () -> Unit
) {
    var chalName by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("Push-Up") } // Push-Up, Workout Set, Streak Speed
    var durationDays by remember { mutableStateOf(3) }
    var targetGoal by remember { mutableStateOf(100) }
    var selectedRival by remember { mutableStateOf<FriendEntity?>(null) }

    val context = LocalContext.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, NeonOrangeGlow, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0C0C0C)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DEPLOY BATTLE MATRIX",
                    color = NeonOrangeGlow,
                    fontWeight = FontWeight.Bold,
                    style = Typography.titleMedium
                )
                IconButton(onClick = onClose) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text("Challenge Label Name:", style = Typography.bodySmall, color = TextGray)
            OutlinedTextField(
                value = chalName,
                onValueChange = { chalName = it },
                placeholder = { Text("E.g., Morning Pushup War", color = TextGray) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("chal_name_input"),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = NeonOrangeGlow,
                    unfocusedBorderColor = GrayBorder
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text("Target Objective Type:", style = Typography.bodySmall, color = TextGray)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Push-Up", "Workout Set", "Streak Speed").forEach { type ->
                    val isS = selectedType == type
                    Box(
                        modifier = Modifier
                            .background(if (isS) Color(0xFFC62828) else Color(0xFF121212), RoundedCornerShape(8.dp))
                            .border(1.dp, if (isS) Color.White else Color.Transparent, RoundedCornerShape(8.dp))
                            .clickable {
                                selectedType = type
                                targetGoal = when (type) {
                                    "Push-Up" -> 150
                                    "Workout Set" -> 5
                                    "Streak Speed" -> 10
                                    else -> 100
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(text = type, color = Color.White, style = Typography.labelSmall)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text("Duration Parameters & Goal limit (target reps/days):", style = Typography.bodySmall, color = TextGray)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(1, 3, 7, 30).forEach { days ->
                    val isS = durationDays == days
                    Box(
                        modifier = Modifier
                            .background(if (isS) Color(0xFFFF6F00) else Color(0xFF121212), RoundedCornerShape(8.dp))
                            .clickable { durationDays = days }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(text = "$days Daily", color = Color.White, style = Typography.labelSmall)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text("Align Target Duel Rival Ally:", style = Typography.bodySmall, color = TextGray)
            if (activeFriends.isEmpty()) {
                Text("No allies registered on database.", color = Color.Red, style = Typography.bodySmall)
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    activeFriends.forEach { f ->
                        val isS = selectedRival?.friendId == f.friendId
                        Box(
                            modifier = Modifier
                                .background(if (isS) Color(0xFF220303) else Color(0xFF141414), RoundedCornerShape(8.dp))
                                .border(1.5.dp, if (isS) BloodRedPrimary else Color.Transparent, RoundedCornerShape(8.dp))
                                .clickable { selectedRival = f }
                                .padding(8.dp)
                        ) {
                            Text(text = f.displayName, color = Color.White, style = Typography.labelSmall)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = {
                    val rival = selectedRival
                    if (chalName.isNotBlank() && rival != null) {
                        viewModel.createFriendChallenge(
                            opponentId = rival.friendId,
                            name = chalName,
                            type = selectedType,
                            durationDays = durationDays,
                            goal = targetGoal,
                            rewardXp = 300,
                            rewardGp = 50
                        )
                        Toast.makeText(context, "Sovereign Challenge Lock Active!", Toast.LENGTH_SHORT).show()
                        onClose()
                    } else {
                        Toast.makeText(context, "Parameters or Rival unaligned!", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("confirm_spawn_battle")
            ) {
                Text("SPAWN COMPETITIVE MUTUAL CHALLENGE", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ==========================================
// SUB-TAB 5: PRIVACY MATRIX & ALERT HISTORIES
// ==========================================
@Composable
fun PrivacyAndAlertsTabContent(
    viewModel: BloodlyneViewModel,
    user: UserEntity,
    notificationsList: List<SocialNotificationEntity>
) {
    val context = LocalContext.current

    // Individual Privacy states
    var pStats by remember { mutableStateOf(user.privacyStats) }
    var pStreak by remember { mutableStateOf(user.privacyStreak) }
    var pOnline by remember { mutableStateOf(user.privacyOnlineStatus) }
    var pGuild by remember { mutableStateOf(user.privacyGuild) }
    var pFeed by remember { mutableStateOf(user.privacyActivityFeed) }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        // Privacy Toggles card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF1E1E1E), RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F0F0F)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = NeonRedGlow)
                        Text(
                            text = "DIAGNOSTIC PRIVACY MATRIX",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = Typography.titleMedium
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Encapsulize your parameters. Limit what allies or non-allies can track in real-time.",
                        color = TextGray,
                        style = Typography.bodySmall
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    val privacyLevels = listOf("Public", "Friends Only", "Private")

                    // Toggle 1: Stats
                    Text("Vessel Core Stats Privacy:", style = Typography.bodySmall, color = Color.LightGray)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        privacyLevels.forEach { lvl ->
                            val isS = pStats == lvl
                            Box(
                                modifier = Modifier
                                    .background(if (isS) Color(0xFF330C0C) else Color(0xFF1A1A1A), RoundedCornerShape(8.dp))
                                    .clickable { pStats = lvl }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(text = lvl, color = Color.White, style = Typography.labelSmall)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Toggle 2: Streaks
                    Text("Active Streak Tracker Privacy:", style = Typography.bodySmall, color = Color.LightGray)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        privacyLevels.forEach { lvl ->
                            val isS = pStreak == lvl
                            Box(
                                modifier = Modifier
                                    .background(if (isS) Color(0xFF330C0C) else Color(0xFF1A1A1A), RoundedCornerShape(8.dp))
                                    .clickable { pStreak = lvl }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(text = lvl, color = Color.White, style = Typography.labelSmall)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Toggle 3: Online status
                    Text("Online Link Availability Privacy:", style = Typography.bodySmall, color = Color.LightGray)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        privacyLevels.forEach { lvl ->
                            val isS = pOnline == lvl
                            Box(
                                modifier = Modifier
                                    .background(if (isS) Color(0xFF330C0C) else Color(0xFF1A1A1A), RoundedCornerShape(8.dp))
                                    .clickable { pOnline = lvl }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(text = lvl, color = Color.White, style = Typography.labelSmall)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            viewModel.updatePrivacySettings(pStats, pStreak, pOnline, pGuild, pFeed)
                            Toast.makeText(context, "✓ Privacy Settings Locked!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                            .testTag("apply_privacy_settings")
                    ) {
                        Text("APPLY DEPRECATIONS", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Notifications card
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "HISTORICAL ALIGNMENT SIGNALS",
                    style = Typography.labelSmall,
                    color = TextGray
                )

                if (notificationsList.isNotEmpty()) {
                    TextButton(
                        onClick = { viewModel.markNotificationsAsRead() }
                    ) {
                        Text("MARK ALL SIGNALS READ", color = NeonRedGlow, style = Typography.labelSmall)
                    }
                }
            }
        }

        if (notificationsList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("All communication signals are dead on safe drawings.", color = TextGray)
                }
            }
        } else {
            items(notificationsList) { note ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (note.isRead) Color(0xFF070707) else Color(0xFF120303)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = null,
                                tint = if (note.isRead) TextGray else NeonRedGlow,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = note.title.uppercase(),
                                    color = if (note.isRead) Color.White else NeonRedGlow,
                                    fontWeight = FontWeight.Bold,
                                    style = Typography.labelSmall
                                )
                                Text(
                                    text = note.message,
                                    color = Color.LightGray,
                                    style = Typography.bodyMedium
                                )
                            }
                        }

                        IconButton(
                            onClick = { viewModel.deleteNotification(note.id) },
                            modifier = Modifier.testTag("delete_note_${note.id}")
                        ) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Delete", tint = TextGray, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// MODAL DIALOG 1: DETAILED FRIEND PROFILE CARD (RPG)
// ==========================================
@Composable
fun FriendProfileDialog(
    friend: FriendEntity,
    user: UserEntity,
    viewModel: BloodlyneViewModel,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0A0A0A)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight()
                .border(2.dp, BloodRedPrimary, shape = RoundedCornerShape(16.dp))
                .padding(4.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                // Header Info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "SOVEREIGN AGENT PROFILE",
                            color = BloodRedPrimary,
                            style = Typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = friend.displayName.uppercase(),
                            color = Color.White,
                            style = Typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Divider(color = Color(0xFF222222), thickness = 1.dp, modifier = Modifier.padding(vertical = 12.dp))

                // Avatar Frame Section
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .border(1.5.dp, Color(0xFFCD9B26), RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF14120D)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(Color(0xFF2B220C), shape = RoundedCornerShape(32.dp))
                                .border(2.dp, Color(0xFFCD9B26), shape = RoundedCornerShape(32.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = friend.avatarEmoji, fontSize = 34.sp)
                        }

                        Column {
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF220303), shape = RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "FRAME: ${friend.currentFrame}",
                                    color = NeonRedGlow,
                                    style = Typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Aura effect: ${friend.currentAura}",
                                color = Color.White,
                                style = Typography.bodySmall
                            )
                            Text(
                                text = "Lvl ${friend.level} • Rank: Master Warrior",
                                color = TextGray,
                                style = Typography.bodySmall
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // RPG Stats Wheel Block representation
                Text(
                    text = "AURA COMBAT INDICES (STRENGTH VECTORS)",
                    style = Typography.labelSmall,
                    color = BloodRedPrimary,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                val maxStat = 25.0
                val stats = listOf(
                    Triple("Strength Vector:", friend.statStrength, Color(0xFFE50914)),
                    Triple("Speed Index:", friend.statSpeed, Color(0xFF00E676)),
                    Triple("Endurance Capacity:", friend.statEndurance, Color(0xFF00AAFF)),
                    Triple("Vitality Recovery:", friend.statVitality, Color(0xFFFF6F00))
                )

                stats.forEach { (label, value, color) ->
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = label, style = Typography.bodySmall, color = Color.White)
                            Text(text = "${value.toInt()} / ${maxStat.toInt()}", style = Typography.bodySmall, color = color, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        LinearProgressIndicator(
                            progress = (value / maxStat).toFloat().coerceIn(0f, 1f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = color,
                            trackColor = Color(0xFF222222)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color(0xFF141414), RoundedCornerShape(8.dp))
                            .padding(10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🔥 STREAK", color = TextGray, style = Typography.labelSmall)
                            Text("${friend.currentStreak} Days", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color(0xFF141414), RoundedCornerShape(8.dp))
                            .padding(10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("⚔️ RAID DAMAGE", color = TextGray, style = Typography.labelSmall)
                            Text("${friend.bossDamage} HP", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        viewModel.removeFriend(friend.friendId)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2B0B0B)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .testTag("sever_alliance_btn")
                ) {
                    Text("SEVER SOVEREIGN LINK CONNECTION", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ==========================================
// MODAL DIALOG 2: SIDE-BY-SIDE DIAGNOSTICS COMPARISON
// ==========================================
@Composable
fun FriendComparisonDialog(
    friend: FriendEntity,
    user: UserEntity,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0B0B0B)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .border(2.dp, NeonOrangeGlow, shape = RoundedCornerShape(16.dp))
                .padding(4.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DIAGNOSTICS COMPARISON NODE",
                        color = NeonOrangeGlow,
                        style = Typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Headers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "CRITERIA", color = TextGray, style = Typography.labelSmall, modifier = Modifier.weight(1.2f))
                    Text(text = "YOU", color = BloodRedPrimary, style = Typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    Text(text = friend.displayName.take(7).uppercase(), color = NeonOrangeGlow, style = Typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                }

                Divider(color = Color(0xFF1F1F1F), thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))

                // Comparative Row stats
                val comparisons = listOf(
                    Triple("Vessel Level index:", user.level.toDouble(), friend.level.toDouble()),
                    Triple("Rank parameters:", user.rankIndex.toDouble(), friend.rankIndex.toDouble()),
                    Triple("Tracking Streak (days):", user.streakCount.toDouble(), friend.currentStreak.toDouble()),
                    Triple("Weekly Accumulated XP:", user.weeklyXp.toDouble(), friend.weeklyXp.toDouble()),
                    Triple("Strength Index:", user.statStrength, friend.statStrength),
                    Triple("Speed metrics:", user.statSpeed, friend.statSpeed),
                    Triple("Endurance Capacity:", user.statEndurance, friend.statEndurance)
                )

                comparisons.forEach { (label, me, them) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = label, color = Color.White, style = Typography.bodySmall, modifier = Modifier.weight(1.2f))

                        val highlightMe = me > them
                        val highlightThem = them > me

                        Text(
                            text = me.toInt().toString(),
                            color = if (highlightMe) NeonGreenGlow else Color.White,
                            fontWeight = if (highlightMe) FontWeight.Bold else FontWeight.Normal,
                            style = Typography.bodySmall,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = them.toInt().toString(),
                            color = if (highlightThem) NeonGreenGlow else Color.White,
                            fontWeight = if (highlightThem) FontWeight.Bold else FontWeight.Normal,
                            style = Typography.bodySmall,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center
                        )
                    }
                    Divider(color = Color(0xFF141414), thickness = 1.dp)
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E1402), RoundedCornerShape(8.dp))
                        .border(1.dp, NeonOrangeGlow, RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Diagnostics conclude: Alignment results synchronized.",
                        color = Color.LightGray,
                        style = Typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

// ==========================================
// MODAL DIALOG 3: PREMIUM RPG CARD SHARE GENERATOR
// ==========================================
@Composable
fun FriendShareCardDialog(
    friend: FriendEntity,
    user: UserEntity,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF070707)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, NeonRedGlow, shape = RoundedCornerShape(16.dp))
                .padding(4.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("RPG RECRUITMENT COALITION SHARE", color = NeonRedGlow, style = Typography.labelSmall, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // The visual card itself
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.5f)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF2C0A0A), Color(0xFF0F0505), Color(0xFF000000))
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .border(1.5.dp, BloodRedPrimary, shape = RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    // Accent symbols
                    Text("🩸", fontSize = 64.sp, modifier = Modifier.align(Alignment.CenterEnd).offset(x = 10.dp).alpha(0.2f))

                    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("BLOODLYNE COALITION", style = Typography.labelSmall, color = BloodRedPrimary, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                Text("Sovereign Pact: Allies", style = Typography.bodySmall, color = Color.White)
                            }
                            Text("Lvl ${friend.level}", color = NeonRedGlow, fontWeight = FontWeight.ExtraBold, style = Typography.titleMedium)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(Color(0xFF1C1313), RoundedCornerShape(21.dp))
                                    .border(1.dp, NeonRedGlow, RoundedCornerShape(21.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(friend.avatarEmoji, fontSize = 20.sp)
                            }

                            Column {
                                Text(friend.displayName, color = Color.White, fontWeight = FontWeight.Bold, style = Typography.titleMedium)
                                Text("Alliance Established: SUCCESS", color = NeonGreenGlow, style = Typography.labelSmall)
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("STREAK: ${friend.currentStreak} Days", style = Typography.labelSmall, color = TextGray)
                            Text("COMBAT INDEX: 8.9k", style = Typography.labelSmall, color = TextGray)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Generate premium RPG visual layouts to assert dominance over web communication services.",
                    color = Color.LightGray,
                    style = Typography.bodySmall,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        Toast.makeText(context, "✓ Alignment Card Saved to system storage!", Toast.LENGTH_SHORT).show()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("GENERATE DIAGNOSTIC IMAGE & EXPORT", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
