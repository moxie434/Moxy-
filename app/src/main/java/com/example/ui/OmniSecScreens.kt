package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.sin

// --- BOTTOM NAVIGATION NAVIGATION TAB MODEL ---
enum class OmniSecTab(val label: String, val iconSelected: ImageVector, val iconUnselected: ImageVector) {
    DASHBOARD("Dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    CHAT("Chat", Icons.Filled.Chat, Icons.Outlined.Chat),
    VIDEO("Video Call", Icons.Filled.Videocam, Icons.Outlined.Videocam),
    NETWORKS("Networks", Icons.Filled.PeopleAlt, Icons.Outlined.People),
    MARKETPLACE("Market", Icons.Filled.Storefront, Icons.Outlined.Storefront),
    SECURITY("Security", Icons.Filled.Shield, Icons.Outlined.Shield)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OmniSecMainContent(viewModel: OmniSecViewModel) {
    var activeTab by remember { mutableStateOf(OmniSecTab.DASHBOARD) }
    val scope = rememberCoroutineScope()

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = ObsidianSurface,
                tonalElevation = 6.dp,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                OmniSecTab.values().forEach { tab ->
                    NavigationBarItem(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        icon = {
                            Icon(
                                imageVector = if (activeTab == tab) tab.iconSelected else tab.iconUnselected,
                                contentDescription = tab.label,
                                tint = if (activeTab == tab) CyberMint else TechGray
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                color = if (activeTab == tab) Color.White else TechGray,
                                fontSize = 10.sp,
                                fontWeight = if (activeTab == tab) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = ObsidianCard
                        )
                    )
                }
            }
        },
        containerColor = ObsidianBack
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(targetState = activeTab, label = "TabTransition") { tab ->
                when (tab) {
                    OmniSecTab.DASHBOARD -> DashboardScreen(viewModel, onNavigateToChat = { activeTab = OmniSecTab.CHAT })
                    OmniSecTab.CHAT -> ChatHubScreen(viewModel)
                    OmniSecTab.VIDEO -> VideoCallHubScreen(viewModel)
                    OmniSecTab.NETWORKS -> SocialFeedHubScreen(viewModel)
                    OmniSecTab.MARKETPLACE -> CreatorMarketplaceHubScreen(viewModel)
                    OmniSecTab.SECURITY -> SecurityDashboardScreen(viewModel)
                }
            }
        }
    }
}

// ==========================================
// 1. DASHBOARD SCREEN
// ==========================================
@Composable
fun DashboardScreen(viewModel: OmniSecViewModel, onNavigateToChat: () -> Unit) {
    val posts by viewModel.posts.collectAsState()
    val logs by viewModel.securityLogs.collectAsState()
    val scope = rememberCoroutineScope()

    // Filter and calculate beautiful ad CTR statistics to show live campaign tracking
    val adPosts = remember(posts) { posts.filter { it.isSponsored } }
    val totalImpressions = adPosts.sumOf { it.adImpressions }
    val totalClicks = adPosts.sumOf { it.adClicks }
    val ctrPercent = if (totalImpressions > 0) (totalClicks.toDouble() / totalImpressions * 100) else 0.0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "OMNISEC.HUB",
                        color = CyberMint,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.testTag("app_brand_title")
                    )
                    Text(
                        text = "Quantum Encrypted Decentralized Network",
                        color = TechGray,
                        fontSize = 11.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(CyberMint, shape = CircleShape)
                        .drawBehind {
                            drawCircle(
                                color = CyberMint.copy(alpha = 0.4f),
                                radius = size.minDimension * 1.5f,
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                )
            }
        }

        // --- HERO BANNER ---
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clickable {
                        scope.launch {
                            viewModel.logSecurityEvent("Hero Banner authenticated", "INFO")
                        }
                    },
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.dp, BorderGray)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_security_hero_1782117044875),
                        contentDescription = "Security Hero Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    // Gradient Scrim
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, ObsidianBack.copy(alpha = 0.95f)),
                                    startY = 50f
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(CyberCyan.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                .border(1.dp, CyberCyan, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "CORE SHIELD: ENCRYPTED",
                                color = CyberCyan,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Next-Generation Digital Hub",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Absolute sovereignty for conversations, creators & commerce",
                            color = TechGray,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // --- SECTIONS LAYOUT (STATS & CONTROLS) ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Cryptographic Health Widget
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(1.dp, BorderGray)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.SafetyCheck, contentDescription = "Security", tint = CyberMint, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("System Integrity", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("100% SECURED", color = CyberMint, fontSize = 16.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                        Text("Zero packets leaked", color = TechGray, fontSize = 10.sp)
                    }
                }

                // Ad Campaign Campaign CTR Metrics
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(1.dp, BorderGray)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Campaign, contentDescription = "Campaigns", tint = CyberCyan, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ads CTR Tracker", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("${"%.2f".format(ctrPercent)}% Ratio", color = CyberCyan, fontSize = 16.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                        Text("$totalClicks Clicks / $totalImpressions View", color = TechGray, fontSize = 10.sp)
                    }
                }
            }
        }

        // --- AD HUB HIGHLIGHT ---
        if (adPosts.isNotEmpty()) {
            item {
                Text("LIVE ADVERTISING CHANNELS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.height(4.dp))
                val topAd = adPosts.first()
                LaunchedEffect(topAd) {
                    viewModel.registerAdImpression(topAd)
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface.copy(alpha = 0.5f)),
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(ObsidianCard, shape = CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Campaign, contentDescription = "Sponsored", tint = CyberCyan, modifier = Modifier.size(14.dp))
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(topAd.author, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .background(CyberCyan.copy(alpha = 0.1f), RoundedCornerShape(2.dp))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text("SPONSORED", color = CyberCyan, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = topAd.text,
                            color = Color.White,
                            fontSize = 11.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "📈 Impressions: ${topAd.adImpressions}",
                                color = TechGray,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Button(
                                onClick = { viewModel.handleAdClick(topAd) },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text("Engage Promo", color = ObsidianBack, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // --- RECENT NETWORK LOGS BLOCK ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("ACTIVE FIREWALL AUDITSTREAM", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                IconButton(
                    onClick = { scope.launch { viewModel.clearSecurityLogs() } },
                    modifier = Modifier.size(20.dp)
                ) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear logs", tint = AlertRed, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.dp, BorderGray)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    if (logs.isEmpty()) {
                        Text("No firewall logs captured, system pristine.", color = TechGray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    } else {
                        logs.take(4).forEach { log ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(
                                            color = when (log.severity) {
                                                "SECURE" -> CyberMint
                                                "WARNING" -> AlertRed
                                                else -> CyberCyan
                                            },
                                            shape = CircleShape
                                        )
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = log.event,
                                    color = if (log.severity == "SECURE") CyberMint else Color.White,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(log.timestamp)),
                                    color = TechGray,
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ==========================================
// 2. SECURE CHAT HUB SCREEN
// ==========================================
@Composable
fun ChatHubScreen(viewModel: OmniSecViewModel) {
    val activeChatId by viewModel.activeChatId.collectAsState()
    val allMessages by viewModel.messages.collectAsState()
    var messageText by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    val chatChannels = listOf(
        Pair("Group_Tech", "💻 Tech & Dev Channel"),
        Pair("Group_Crypto", "🪙 Crypto & Tokenomics"),
        Pair("Group_Art", "🎨 Creator Digital Art"),
        Pair("Sarah Connor", "👤 Sarah Connor"),
        Pair("Tony Stark", "👤 Tony Stark")
    )

    // Scroll chat list automatically
    val stateList = rememberScrollState()

    val currentRoomMessages = remember(allMessages, activeChatId) {
        allMessages.filter { it.recipient == activeChatId }
    }

    LaunchedEffect(currentRoomMessages.size) {
        stateList.animateScrollTo(stateList.maxValue)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Horizontal channels selector
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(ObsidianSurface)
                .padding(vertical = 12.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(chatChannels) { (id, label) ->
                val isSelected = activeChatId == id
                Box(
                    modifier = Modifier
                        .background(
                            color = if (isSelected) CyberMint.copy(alpha = 0.15f) else ObsidianCard,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) CyberMint else BorderGray,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .clickable { viewModel.selectActiveChat(id) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) CyberMint else Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // Active header details
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ObsidianCard)
                .border(width = 0.5.dp, color = BorderGray, shape = RoundedCornerShape(0.dp))
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "SECURE LINK ID: $activeChatId",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "Perfect Forward Secrecy: ACTIVE",
                    color = CyberMint,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            Icon(Icons.Filled.Lock, contentDescription = "Safe", tint = CyberMint, modifier = Modifier.size(16.dp))
        }

        // Messages list
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            if (currentRoomMessages.isEmpty()) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Filled.LockPerson, contentDescription = "E2EE", tint = TechGray, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No messages in this safe channel yet.", color = TechGray, fontSize = 12.sp)
                    Text("Type a message below to start E2EE communications.", color = TechGray.copy(alpha = 0.7f), fontSize = 10.sp)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(stateList)
                ) {
                    Spacer(modifier = Modifier.height(12.dp))
                    currentRoomMessages.forEach { msg ->
                        val isSelf = msg.sender == "You"
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalAlignment = if (isSelf) Alignment.End else Alignment.Start
                        ) {
                            Text(
                                text = "${msg.sender} • E2EE Verified",
                                color = if (isSelf) CyberMint else CyberCyan,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                            Card(
                                shape = RoundedCornerShape(
                                    topStart = 12.dp,
                                    topEnd = 12.dp,
                                    bottomStart = if (isSelf) 12.dp else 0.dp,
                                    bottomEnd = if (isSelf) 0.dp else 12.dp
                                ),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelf) ObsidianCard else ObsidianSurface
                                ),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isSelf) CyberMint.copy(alpha = 0.5f) else BorderGray
                                ),
                                modifier = Modifier.widthIn(max = 280.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = msg.text,
                                        color = Color.White,
                                        fontSize = 11.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = msg.keyFingerprint,
                                            color = TechGray.copy(alpha = 0.6f),
                                            fontSize = 7.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Text(
                                            text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(msg.timestamp)),
                                            color = TechGray,
                                            fontSize = 8.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }

        // Message input row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ObsidianSurface)
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextField(
                value = messageText,
                onValueChange = { messageText = it },
                placeholder = { Text("Encrypted transmission...", color = TechGray, fontSize = 11.sp) },
                colors = TextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = ObsidianCard,
                    unfocusedContainerColor = ObsidianCard,
                    focusedIndicatorColor = CyberMint,
                    unfocusedIndicatorColor = BorderGray,
                ),
                shape = RoundedCornerShape(24.dp),
                textStyle = TextStyle(fontSize = 12.sp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_field"),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                maxLines = 3
            )

            FloatingActionButton(
                onClick = {
                    if (messageText.isNotBlank()) {
                        viewModel.postSecureMessage(activeChatId, messageText)
                        messageText = ""
                    }
                },
                containerColor = CyberMint,
                shape = CircleShape,
                modifier = Modifier
                    .size(42.dp)
                    .testTag("chat_send_button")
            ) {
                Icon(Icons.Filled.Send, contentDescription = "Send encrypted", tint = ObsidianBack, modifier = Modifier.size(18.dp))
            }
        }
    }
}

// ==========================================
// 3. SECURE VIDEO CALL HUB SCREEN
// ==========================================
@Composable
fun VideoCallHubScreen(viewModel: OmniSecViewModel) {
    val callState by viewModel.callState.collectAsState()
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        if (!callState.isCallActive) {
            // Out of Call Dashboard: Select someone to dial securely
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Filled.AddModerator,
                    contentDescription = "Security Call",
                    tint = CyberMint,
                    modifier = Modifier.size(72.dp)
                )
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "OmniSec Encrypted Voice/Video",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Routes via peer-to-peer WebRTC packets wrapped in a rolling AES-GCM 256bit encryption key directly outside server visibility.",
                    color = TechGray,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = "SELECT NODE TO DIAL",
                    color = CyberMint,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(12.dp))

                val targets = listOf("Sarah Connor", "Tony Stark", "Alice_Crypto", "Bob_Dev")
                targets.forEach { target ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { viewModel.startCall(target) },
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                        border = BorderStroke(1.dp, BorderGray)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(ObsidianCard, shape = CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Person, contentDescription = "Contact", tint = CyberCyan, modifier = Modifier.size(20.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(target, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Icon(Icons.Filled.ChevronRight, contentDescription = "Dial", tint = CyberMint, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        } else {
            // Active Call Screen Overlay
            VideoCallingActiveScreen(callState, onEndCall = { viewModel.endCall() }, onToggleMute = { viewModel.toggleMuteCall() }, onToggleCam = { viewModel.toggleCameraCall() })
        }
    }
}

@Composable
fun VideoCallingActiveScreen(
    callState: OmniSecViewModel.VideoCallState,
    onEndCall: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleCam: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "Radar")
    val alphaAnim by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "alpha"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBack)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Upper Title / Security State
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface.copy(alpha = 0.8f)),
            border = BorderStroke(1.dp, CyberMint)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(CyberMint, shape = CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "CALL STATUS: ${callState.callStatus}",
                        color = CyberMint,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Text(
                    text = "${callState.cryptoLevel}",
                    color = CyberCyan,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        // Visualizer Canvas representing Encrypted stream packets / simulated WebRTC nodes!
        Box(
            modifier = Modifier
                .size(250.dp)
                .clip(CircleShape)
                .background(ObsidianSurface)
                .border(2.dp, CyberMint.copy(alpha = alphaAnim), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (callState.isCameraOn) {
                // Draw incredible security sound/cryptographic wave particle systems!
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2, size.height / 2)
                    drawCircle(
                        color = CyberMint.copy(alpha = 0.05f),
                        radius = size.minDimension / 2,
                    )
                    
                    // Rotating cyber circles
                    val radius = size.minDimension / 3
                    drawCircle(
                        color = CyberCyan.copy(alpha = 0.15f),
                        radius = radius,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Connecting particle systems simulating cipher nodes
                    val angles = listOf(45f, 120f, 210f, 315f)
                    angles.forEachIndexed { i, angle ->
                        val rad = Math.toRadians((angle + (callState.callDurationSeconds * 12)).toDouble())
                        val x = center.x + radius * Math.cos(rad).toFloat()
                        val y = center.y + radius * Math.sin(rad).toFloat()
                        
                        drawCircle(
                            color = CyberMint,
                            radius = 6.dp.toPx(),
                            center = Offset(x, y)
                        )
                        drawLine(
                            color = CyberMint.copy(alpha = 0.4f),
                            start = center,
                            end = Offset(x, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Centred padlock pulsing
                    drawCircle(
                        color = CyberMint.copy(alpha = 0.1f),
                        radius = 18.dp.toPx(),
                        center = center
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Filled.Lock,
                        contentDescription = "Secure lock",
                        tint = CyberMint,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = callState.callerName,
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "SECURE STREAM",
                        color = TechGray,
                        fontSize = 8.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Filled.VideocamOff,
                        contentDescription = "Camera off",
                        tint = AlertRed,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Camera Feed Hushed", color = TechGray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }

        // Footer detail dashboard
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "SESSION TERM KEY",
                color = TechGray,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .background(ObsidianSurface, RoundedCornerShape(6.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = callState.sessionKey,
                    color = CyberMint,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    fontWeight = FontWeight.Bold,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            val mins = callState.callDurationSeconds / 60
            val secs = callState.callDurationSeconds % 60
            Text(
                text = "${"%.2d".format(mins)}:${"%.2d".format(secs)} (SECURE SESSION)",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }

        // Mute, Camera, Call Terminate Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Mute Control
            FilledTonalIconButton(
                onClick = onToggleMute,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = if (callState.isMuted) AlertRed.copy(alpha = 0.15f) else ObsidianSurface
                ),
                shape = CircleShape,
                modifier = Modifier.size(52.dp)
            ) {
                Icon(
                    imageVector = if (callState.isMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                    contentDescription = "Mute Toggle",
                    tint = if (callState.isMuted) AlertRed else CyberCyan,
                    modifier = Modifier.size(22.dp)
                )
            }

            // End Call Control
            LargeFloatingActionButton(
                onClick = onEndCall,
                containerColor = AlertRed,
                shape = CircleShape,
                modifier = Modifier.size(64.dp)
            ) {
                Icon(
                    Icons.Filled.CallEnd,
                    contentDescription = "Terminate Encryption",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            // Video Toggle
            FilledTonalIconButton(
                onClick = onToggleCam,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = if (!callState.isCameraOn) AlertRed.copy(alpha = 0.15f) else ObsidianSurface
                ),
                shape = CircleShape,
                modifier = Modifier.size(52.dp)
            ) {
                Icon(
                    imageVector = if (callState.isCameraOn) Icons.Filled.Videocam else Icons.Filled.VideocamOff,
                    contentDescription = "Camera Toggle",
                    tint = if (callState.isCameraOn) CyberCyan else AlertRed,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

// ==========================================
// 4. NETWORKS & ADVERTISING SCREENS
// ==========================================
@Composable
fun SocialFeedHubScreen(viewModel: OmniSecViewModel) {
    val posts by viewModel.posts.collectAsState()
    var postText by remember { mutableStateOf("") }
    var classTag by remember { mutableStateOf("Public") } // Public, Encrypted, Restrict
    var showClassMenu by remember { mutableStateOf(false) }

    // Ad Space Campaign Creators
    var showAdCreator by remember { mutableStateOf(false) }
    val adName by viewModel.adCampName.collectAsState()
    val adText by viewModel.adCampText.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SOCIAL FEED NETWORK",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text("Secured Content Sharing & Hub Group Feeds", color = TechGray, fontSize = 11.sp)
                }
                OutlinedButton(
                    onClick = { showAdCreator = !showAdCreator },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberCyan),
                    border = BorderStroke(1.dp, CyberCyan),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.Filled.Analytics, contentDescription = "Ads", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (showAdCreator) "Show Feed" else "Ad Portal", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (showAdCreator) {
            // Creators & Sponsors Ad Deployment UI
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(1.dp, CyberCyan)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "ADVERTISING & SPONSOR CAMPAIGNS",
                            color = CyberCyan,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Deploy advertisements natively into social group networks. Real impressions, clicks, and CTR (Click-Through Rate) computations log direct to the local dashboard. Perfect transparency for partners.",
                            color = TechGray,
                            fontSize = 10.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = adName,
                            onValueChange = { viewModel.setAdCampName(it) },
                            label = { Text("Partner/Sponsor Brand Name", color = TechGray, fontSize = 10.sp) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = CyberCyan,
                                unfocusedBorderColor = BorderGray,
                            ),
                            textStyle = TextStyle(fontSize = 12.sp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = adText,
                            onValueChange = { viewModel.setAdCampText(it) },
                            label = { Text("Ad Campaign Copy & Promo Pitch", color = TechGray, fontSize = 10.sp) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = CyberCyan,
                                unfocusedBorderColor = BorderGray,
                            ),
                            textStyle = TextStyle(fontSize = 12.sp),
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                viewModel.launchAdCampaign()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Deploy Camp Cryptosignature Banner", color = ObsidianBack, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        } else {
            // Normal Feed and Posting Content Area
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(1.dp, BorderGray)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("SHARE EXCLUSIVE NEW CONTENT", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        
                        TextField(
                            value = postText,
                            onValueChange = { postText = it },
                            placeholder = { Text("What digital breakthrough happened today?", color = TechGray, fontSize = 11.sp) },
                            colors = TextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedContainerColor = ObsidianCard,
                                unfocusedContainerColor = ObsidianCard,
                                focusedIndicatorColor = CyberMint,
                                unfocusedIndicatorColor = BorderGray
                            ),
                            textStyle = TextStyle(fontSize = 12.sp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(72.dp),
                            maxLines = 4
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Security Classification selector dropdown
                            Box {
                                OutlinedButton(
                                    onClick = { showClassMenu = true },
                                    border = BorderStroke(1.dp, if (classTag == "Public") TechGray else CyberMint),
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (classTag == "Public") Icons.Filled.Public else Icons.Filled.Security,
                                        contentDescription = "Lock",
                                        tint = if (classTag == "Public") TechGray else CyberMint,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Class: $classTag", color = if (classTag == "Public") Color.White else CyberMint, fontSize = 10.sp)
                                }
                                DropdownMenu(
                                    expanded = showClassMenu,
                                    onDismissRequest = { showClassMenu = false },
                                    modifier = Modifier.background(ObsidianCard)
                                ) {
                                    listOf("Public", "E2EE Encrypted", "Creators Exclusive").forEach { label ->
                                        DropdownMenuItem(
                                            text = { Text(label, color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace) },
                                            onClick = {
                                                classTag = label
                                                showClassMenu = false
                                            }
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    if (postText.isNotBlank()) {
                                        viewModel.submitPost(postText, isSponsored = false, classification = classTag)
                                        postText = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberMint),
                                shape = RoundedCornerShape(20.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("Post Cipher", color = ObsidianBack, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // POSTS STREAM
        items(posts) { post ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(
                    1.dp,
                    if (post.isSponsored) CyberCyan.copy(alpha = 0.5f) else if (post.isE2EEShared) CyberMint.copy(alpha = 0.3f) else BorderGray
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(ObsidianCard, shape = CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (post.isSponsored) Icons.Filled.Campaign else Icons.Filled.Fingerprint,
                                    contentDescription = "Avatar",
                                    tint = if (post.isSponsored) CyberCyan else CyberMint,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = post.author,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = post.authorBadge,
                                    color = if (post.isSponsored) CyberCyan else CyberMint,
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                        
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (post.isE2EEShared) {
                                Icon(
                                    Icons.Filled.Lock,
                                    contentDescription = "E2E Post",
                                    tint = CyberMint,
                                    modifier = Modifier
                                        .size(14.dp)
                                        .padding(end = 4.dp)
                                )
                            }
                            IconButton(onClick = { viewModel.deletePostById(post.id) }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Filled.Close, contentDescription = "Delete", tint = AlertRed.copy(alpha = 0.6f), modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = post.text,
                        color = Color.White,
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = BorderGray, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(post.timestamp)),
                            color = TechGray,
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace
                        )

                        if (post.isSponsored) {
                            // CTR metrics analyzer
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(text = "Views: ${post.adImpressions}", color = TechGray, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                Text(text = "Clicks: ${post.adClicks}", color = CyberCyan, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                Button(
                                    onClick = { viewModel.handleAdClick(post) },
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan.copy(alpha = 0.2f)),
                                    border = BorderStroke(1.dp, CyberCyan),
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Text("Campaign Link", color = CyberCyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Favorite, contentDescription = "Like", tint = AlertRed, modifier = Modifier.size(14.dp))
                                Text(text = "${post.likes}", color = Color.White, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comment", tint = TechGray, modifier = Modifier.size(14.dp))
                                Text(text = "${post.comments}", color = TechGray, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. CREATOR MARKETPLACE & DIGITAL COMMERCE
// ==========================================
@Composable
fun CreatorMarketplaceHubScreen(viewModel: OmniSecViewModel) {
    val products by viewModel.products.collectAsState()
    var purchaseTarget by remember { mutableStateOf<DigitalProduct?>(null) } // Target asset for Fingerprint Checkout
    var isCheckingOut by remember { mutableStateOf(false) }

    // Upload asset state
    var showUpPanel by remember { mutableStateOf(false) }
    var itemTitle by remember { mutableStateOf("") }
    var itemDesc by remember { mutableStateOf("") }
    var itemPrice by remember { mutableStateOf("") }
    var itemCategory by remember { mutableStateOf("Templates") }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "CREATORS MARKETPLACE",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text("Exchange digital source ciphers & media", color = TechGray, fontSize = 11.sp)
                    }
                    Button(
                        onClick = { showUpPanel = !showUpPanel },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberMint),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        Text(if (showUpPanel) "Check Space" else "List Code", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ObsidianBack)
                    }
                }
            }

            if (showUpPanel) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                        border = BorderStroke(1.dp, CyberMint)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("LIST CRYPTO SECURITY SHIELD TEMPLATE OR E-BOOK", color = CyberMint, fontWeight = FontWeight.Bold, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            
                            OutlinedTextField(
                                value = itemTitle,
                                onValueChange = { itemTitle = it },
                                label = { Text("Product Asset Title", color = TechGray, fontSize = 10.sp) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = CyberMint,
                                    unfocusedBorderColor = BorderGray,
                                ),
                                textStyle = TextStyle(fontSize = 12.sp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = itemDesc,
                                onValueChange = { itemDesc = it },
                                label = { Text("Detailed Specifications Description", color = TechGray, fontSize = 10.sp) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = CyberMint,
                                    unfocusedBorderColor = BorderGray,
                                ),
                                textStyle = TextStyle(fontSize = 12.sp),
                                modifier = Modifier.fillMaxWidth(),
                                maxLines = 3
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = itemPrice,
                                    onValueChange = { itemPrice = it },
                                    label = { Text("Price (USD)", color = TechGray, fontSize = 10.sp) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = CyberMint,
                                        unfocusedBorderColor = BorderGray,
                                    ),
                                    textStyle = TextStyle(fontSize = 12.sp),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f)
                                )

                                Box(modifier = Modifier.weight(1f)) {
                                    var catExpanded by remember { mutableStateOf(false) }
                                    OutlinedButton(
                                        onClick = { catExpanded = true },
                                        border = BorderStroke(1.dp, BorderGray),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp)
                                    ) {
                                        Text(itemCategory, fontSize = 11.sp, maxLines = 1)
                                    }
                                    DropdownMenu(
                                        expanded = catExpanded,
                                        onDismissRequest = { catExpanded = false },
                                        modifier = Modifier.background(ObsidianCard)
                                    ) {
                                        listOf("Templates", "Artwork", "Decrypter Keys", "E-Books").forEach { c ->
                                            DropdownMenuItem(
                                                text = { Text(c, color = Color.White, fontSize = 11.sp) },
                                                onClick = {
                                                    itemCategory = c
                                                    catExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    val priceVal = itemPrice.toDoubleOrNull() ?: 1.99
                                    viewModel.uploadMarketplaceItem(itemTitle, itemDesc, priceVal, itemCategory, "UserNode_37")
                                    itemTitle = ""
                                    itemDesc = ""
                                    itemPrice = ""
                                    showUpPanel = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberMint),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Publish ECDSA Token Cryptographic Signature", color = ObsidianBack, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            // Subscriptions Hub Block for Online Creators
            item {
                Text("INTEGRATED CREATORS PORTALS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val creators = listOf(
                        Triple("Artemis_Prime", "64 Locked Modules", "Support Decentralized Web"),
                        Triple("Neo_Art", "12 Active Designs", "Encrypted UI elements"),
                        Triple("QuantumScribe", "8 Cryptography Ebooks", "Interactive Proof libraries")
                    )
                    items(creators) { (name, assets, motive) ->
                        Card(
                            modifier = Modifier
                                .width(220.dp),
                            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                            border = BorderStroke(1.dp, BorderGray)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .background(CyberCyan.copy(alpha = 0.1f), shape = CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.WorkspacePremium, contentDescription = "Premium", tint = CyberCyan, modifier = Modifier.size(14.dp))
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(name, color = Color.White, fontWeight = FontWeight.Black, fontSize = 11.sp)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(assets, color = CyberMint, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                Text(motive, color = TechGray, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = {
                                        viewModel.postSecureMessage("Group_Tech", "🔔 Direct Member VIP Subscription initialized for $name securely!", "System")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(28.dp)
                                ) {
                                    Text("Tip Secure Cryptokey ($4.99/mo)", color = ObsidianBack, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text("DIGITAL GOODS & KEY ASSETS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
            }

            items(products) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(1.dp, if (item.isPurchased) CyberMint.copy(alpha = 0.5f) else BorderGray)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(CyberCyan.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(item.category.uppercase(), color = CyberCyan, fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            }
                            Text(
                                text = "$${item.price}",
                                color = CyberMint,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(item.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Author node: ${item.creator}", color = TechGray, fontSize = 10.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(item.description, color = TechGray, fontSize = 11.sp)

                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = BorderGray, thickness = 0.5.dp)
                        Spacer(modifier = Modifier.height(10.dp))

                        if (item.isPurchased) {
                            // Revealed secure item
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(CyberMint.copy(alpha = 0.05f), RoundedCornerShape(6.dp))
                                    .border(1.dp, CyberMint.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                    .padding(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Download, contentDescription = "Ready", tint = CyberMint, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("AUTHENTIC ASSET SIGNATURE RELEASED", color = CyberMint, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                }
                                Text(
                                    text = item.cryptographicSignature,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        } else {
                            Button(
                                onClick = {
                                    purchaseTarget = item
                                    isCheckingOut = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberMint),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.Fingerprint, contentDescription = "Buy", tint = ObsidianBack, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Secured Instant Checkout", color = ObsidianBack, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        // --- CUSTOM GLOWING THUMBPRINT SCANNER BOTTOM SHEET OVERLAY ---
        if (isCheckingOut && purchaseTarget != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.85f))
                    .clickable { /* Block underlying clicks */ }
            ) {
                Card(
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(1.dp, CyberMint)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .navigationBarsPadding(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("SECURITY BIOMETRICS CHALLENGE", color = CyberMint, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            IconButton(onClick = { isCheckingOut = false }) {
                                Icon(Icons.Filled.Close, contentDescription = "Cancel", tint = AlertRed)
                            }
                        }

                        Text(
                            text = "Authorize cryptographic signature for digital asset: ${purchaseTarget?.title}",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "PRICE DUELY DIRECTED: $${purchaseTarget?.price} USD",
                            color = CyberCyan,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black
                        )

                        Divider(color = BorderGray)

                        // Glowing Biometric scanner custom Canvas element with tap detection!
                        var isPressingScanner by remember { mutableStateOf(false) }
                        val scannerPulseScale = rememberInfiniteTransition(label = "BioPulse")
                        val pulseWidth by scannerPulseScale.animateFloat(
                            initialValue = 2.dp.value,
                            targetValue = 6.dp.value,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1000, easing = LinearEasing),
                                repeatMode = RepeatMode.Reverse
                            ), label = "pulse"
                        )

                        Text(
                            text = if (isPressingScanner) "VERIFYING SIGNATURE DECRPYTING..." else "PRESS & HOLD SCANNER TO SIGN ECDSA",
                            color = if (isPressingScanner) CyberMint else TechGray,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )

                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .background(if (isPressingScanner) CyberMint.copy(alpha = 0.2f) else ObsidianCard)
                                .border(
                                    width = pulseWidth.dp,
                                    color = if (isPressingScanner) CyberMint else BorderGray,
                                    shape = CircleShape
                                )
                                .pointerInput(Unit) {
                                    detectTapGestures(
                                        onPress = {
                                            isPressingScanner = true
                                            tryAwaitRelease()
                                            isPressingScanner = false
                                            
                                            // Process complete
                                            viewModel.buyMarketplaceItem(purchaseTarget!!)
                                            isCheckingOut = false
                                        }
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Fingerprint,
                                contentDescription = "Sensor",
                                tint = if (isPressingScanner) CyberMint else TechGray,
                                modifier = Modifier.size(56.dp)
                            )
                        }

                        Text(
                            text = "This checkout guarantees direct sovereign ledger verification.",
                            color = TechGray,
                            fontSize = 9.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 6. SECURITY CONTROL & AUDIT LOGS SCREEN
// ==========================================
@Composable
fun SecurityDashboardScreen(viewModel: OmniSecViewModel) {
    val logs by viewModel.securityLogs.collectAsState()
    val bioEnabled by viewModel.biometricsEnabled.collectAsState()
    val quantumDefense by viewModel.quantumDefenseEnabled.collectAsState()
    val currentMasterPin by viewModel.masterPin.collectAsState()
    val scope = rememberCoroutineScope()

    var pinText by remember { mutableStateOf("") }
    var showPinModify by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "HARDWARE SHIELD CONTROL",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text("Lock device layers & decrypt master logs", color = TechGray, fontSize = 11.sp)
            }
        }

        // SWITTCHES BLOCK
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.dp, BorderGray)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("SECURED GATEWAYS STATUS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Bio-Metric Touch ID Sensor", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Enforces fingerprint validation dialogs on checkouts.", color = TechGray, fontSize = 9.sp)
                        }
                        Switch(
                            checked = bioEnabled,
                            onCheckedChange = { viewModel.toggleBiometrics() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianBack,
                                checkedTrackColor = CyberMint,
                                uncheckedThumbColor = TechGray,
                                uncheckedTrackColor = ObsidianCard
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = BorderGray, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Post-Quantum Cryptography", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Applies Kyber/Dilithium visual keys simulation on direct files.", color = TechGray, fontSize = 9.sp)
                        }
                        Switch(
                            checked = quantumDefense,
                            onCheckedChange = { viewModel.toggleQuantumDefense() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianBack,
                                checkedTrackColor = CyberCyan,
                                uncheckedThumbColor = TechGray,
                                uncheckedTrackColor = ObsidianCard
                            )
                        )
                    }
                }
            }
        }

        // MASTER CONTROL PIN VIEW
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.dp, BorderGray)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("MASTER SIGNATURE PIN CODE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            Text("Current secure passcode: [ $currentMasterPin ]", color = CyberMint, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        }
                        Button(
                            onClick = { showPinModify = !showPinModify },
                            colors = ButtonDefaults.buttonColors(containerColor = ObsidianCard),
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) {
                            Text(if (showPinModify) "Collapse" else "Modify PIN", fontSize = 10.sp, color = Color.White)
                        }
                    }

                    if (showPinModify) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = pinText,
                                onValueChange = { if (it.length <= 4 && it.all { char -> char.isDigit() }) pinText = it },
                                label = { Text("Enter 4-Digit Passcode", color = TechGray, fontSize = 9.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = CyberMint,
                                    unfocusedBorderColor = BorderGray,
                                ),
                                textStyle = TextStyle(fontSize = 12.sp, fontFamily = FontFamily.Monospace),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    if (pinText.length == 4) {
                                        viewModel.setMasterPin(pinText)
                                        pinText = ""
                                        showPinModify = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberMint),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Update ID", color = ObsidianBack, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // FULL FIREWALL AUDITSTREAM LOG INDEX
        item {
            Text("SECURE DEVICE LOGS INTEGRITY STREAM", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
            Spacer(modifier = Modifier.height(4.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.dp, BorderGray)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (logs.isEmpty()) {
                        Text("Encryption logs cleared.", color = TechGray, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    } else {
                        logs.forEach { log ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 4.dp)
                                        .size(6.dp)
                                        .background(
                                            color = when (log.severity) {
                                                "SECURE" -> CyberMint
                                                "WARNING" -> AlertRed
                                                else -> CyberCyan
                                            },
                                            shape = CircleShape
                                        )
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = log.event,
                                        color = if (log.severity == "SECURE") CyberMint else if (log.severity == "WARNING") AlertRed else Color.White,
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        text = "Severity: ${log.severity} • CipherNode: sandbox_local_host",
                                        color = TechGray,
                                        fontSize = 8.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                                Text(
                                    text = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(log.timestamp)),
                                    color = TechGray,
                                    fontSize = 8.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
