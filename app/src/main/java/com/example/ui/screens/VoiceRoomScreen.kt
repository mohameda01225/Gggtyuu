package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.*
import com.example.ui.GiftBannerEvent
import com.example.ui.components.GlassCard
import com.example.ui.components.SonaAvatar
import com.example.ui.components.SoundWaveBars
import com.example.ui.components.formatNumberCompact
import com.example.ui.theme.PkBlue
import com.example.ui.theme.PkRed
import com.example.ui.theme.RoyalGold
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceRoomScreen(
    room: VoiceRoom,
    userCoins: Long,
    isFounder: Boolean,
    pendingGiftSeat: Int?,
    tickerMessage: String,
    chatLines: List<RoomChatLine>,
    giftBanner: GiftBannerEvent?,
    isRoomMuted: Boolean,
    isMicMuted: Boolean,
    onMinimize: () -> Unit,
    onLeave: () -> Unit,
    onToggleMuteRoom: () -> Unit,
    onToggleMuteMic: () -> Unit,
    onTogglePk: () -> Unit,
    onUpdateSettings: (String, String, Int) -> Unit,
    onToggleMicSeat: (Int) -> Unit,
    onSendChat: (String) -> Unit,
    onSendGift: (GiftItem, Int, Int) -> Unit,
    onClaimBox: (RewardBoxLevel) -> Unit,
    onOpenPrivateThread: (String) -> Unit,
    onInspectSeat: (RoomMicSeat) -> Unit,
    onInspectSupporter: (name: String, avatarRes: Int) -> Unit,
    onConsumePendingGiftSeat: () -> Unit,
) {
    val context = LocalContext.current
    var draft by remember { mutableStateOf("") }
    var showMenu by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showRewardBoxDialog by remember { mutableStateOf(false) }
    var showGiftSheet by remember { mutableStateOf(false) }
    var showMessengerSheet by remember { mutableStateOf(false) }
    var selectedGiftTargetSeat by remember { mutableIntStateOf(0) }
    val chatState = rememberLazyListState()

    BackHandler { onMinimize() }

    LaunchedEffect(pendingGiftSeat) {
        if (pendingGiftSeat != null) {
            selectedGiftTargetSeat = pendingGiftSeat
            showGiftSheet = true
            onConsumePendingGiftSeat()
        }
    }

    LaunchedEffect(chatLines.size) {
        if (chatLines.isNotEmpty()) chatState.animateScrollToItem(chatLines.size - 1)
    }

    val previewBg = if (LocalInspectionMode.current) painterResource(R.drawable.img_voice_room_bg) else null

    Box(modifier = Modifier.fillMaxSize()) {
        // Atmospheric Voice Stage Background
        AsyncImage(
            model = R.drawable.img_voice_room_bg,
            contentDescription = null,
            placeholder = previewBg,
            error = previewBg,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xB8110624), Color(0xCC160A2D), Color(0xF20B0518)),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            // --- Top Bar: Room Info + 1-Second Global Ticker + Controls (Minimize / Shutdown / 3-dots) ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0x661C0E38),
                    border = BorderStroke(1.dp, Color(0x55B57CFF)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SonaAvatar(room.hostAvatarRes, room.hostName, size = 30.dp)
                        Spacer(Modifier.width(6.dp))
                        Column {
                            Text(
                                room.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 110.dp),
                            )
                            Text(
                                "${room.listenerCount} مستمع • ${room.maxMics} مايك",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD4C4FF),
                            )
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                // 3-dots Menu, Minimize, Shutdown
                Box {
                    IconButton(
                        onClick = { showMenu = true },
                        modifier = Modifier.testTag("room_menu_button"),
                    ) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "خيارات الغرفة", tint = Color.White)
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("إعدادات الروم والمايكات") },
                            leadingIcon = { Icon(Icons.Rounded.Tune, contentDescription = null) },
                            onClick = { showMenu = false; showSettingsDialog = true },
                        )
                        DropdownMenuItem(
                            text = { Text(if (room.isPkActive) "إيقاف تحدي PK" else "تفعيل تحدي PK") },
                            leadingIcon = { Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = PkRed) },
                            onClick = { showMenu = false; onTogglePk() },
                        )
                        DropdownMenuItem(
                            text = { Text("مشاركة الروم") },
                            leadingIcon = { Icon(Icons.Rounded.Share, contentDescription = null) },
                            onClick = {
                                showMenu = false
                                val share = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "انضم إليّ في غرفة ${room.title} على تطبيق سوناماتش! 🎤✨")
                                }
                                context.startActivity(Intent.createChooser(share, "مشاركة الغرفة"))
                            },
                        )
                    }
                }
                IconButton(
                    onClick = onMinimize,
                    modifier = Modifier.testTag("room_minimize_button"),
                ) {
                    Icon(Icons.Rounded.Minimize, contentDescription = "تصغير الغرفة", tint = Color.White)
                }
                IconButton(
                    onClick = onLeave,
                    modifier = Modifier.testTag("room_shutdown_button"),
                ) {
                    Icon(Icons.Rounded.PowerSettingsNew, contentDescription = "خروج من الروم", tint = PkRed)
                }
            }

            // Center Global Announcement Ticker (rotates every 1 second)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                shape = RoundedCornerShape(50),
                color = Color(0x99351863),
                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.55f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Campaign, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    AnimatedContent(
                        targetState = tickerMessage,
                        transitionSpec = { (slideInVertically { it } + fadeIn()) togetherWith (slideOutVertically { -it } + fadeOut()) },
                        label = "ticker",
                        modifier = Modifier.weight(1f),
                    ) { msg ->
                        Text(
                            msg,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // --- Royal Throne + Reward Box Icon Row ---
            val hostSeat = room.seats.firstOrNull { it.seatIndex == 0 }
            Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
                // Reward Box Icon (4 Levels)
                Surface(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { showRewardBoxDialog = true }
                        .testTag("room_reward_box_button"),
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xCC4B1E8C),
                    border = BorderStroke(1.5.dp, RoyalGold),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("🎁", style = MaterialTheme.typography.titleLarge)
                        Text("المكافآت", style = MaterialTheme.typography.labelSmall, color = RoyalGold, fontWeight = FontWeight.Bold)
                    }
                }

                // Royal Throne (Host Seat) — tap to inspect host profile
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clickable {
                            if (hostSeat != null) {
                                onInspectSeat(hostSeat)
                            } else {
                                onInspectSupporter(room.hostName, room.hostAvatarRes)
                            }
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(contentAlignment = Alignment.TopCenter) {
                        SonaAvatar(
                            avatarRes = hostSeat?.avatarRes ?: room.hostAvatarRes,
                            contentDescription = "الكرسي الملكي",
                            size = 66.dp,
                            ringColors = listOf(RoyalGold, Color(0xFFFF8C24), RoyalGold),
                            modifier = Modifier.padding(top = 8.dp),
                        )
                        Text("👑", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        "الكرسي الملكي • ${hostSeat?.userName ?: room.hostName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = RoyalGold,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "🪙 ${formatNumberCompact(hostSeat?.coinsReceived ?: 0)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                    )
                }

                // Quick PK Indicator Toggle
                Surface(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onTogglePk)
                        .testTag("room_pk_toggle_button"),
                    shape = RoundedCornerShape(16.dp),
                    color = if (room.isPkActive) PkRed.copy(alpha = 0.85f) else Color(0x99251345),
                    border = BorderStroke(1.dp, if (room.isPkActive) Color.White else PkRed),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = "PK", tint = Color.White, modifier = Modifier.size(20.dp))
                        Text("PK", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // --- PK Bar (Red vs Blue + Top Supporters under each team) ---
            AnimatedVisibility(visible = room.isPkActive) {
                PkScoreboard(room = room, onInspectSupporter = onInspectSupporter)
            }

            // --- Dynamic Mic Seats Grid (Up to 48 Mics) ---
            val otherSeats = room.seats.drop(1)
            val cols = if (room.maxMics > 20) 5 else 4
            LazyVerticalGrid(
                columns = GridCells.Fixed(cols),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = if (room.isPkActive) 185.dp else 235.dp)
                    .padding(horizontal = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(vertical = 6.dp),
            ) {
                items(otherSeats, key = { it.seatIndex }) { seat ->
                    val seatBorder = when {
                        room.isPkActive && seat.team == PkTeam.RED -> PkRed
                        room.isPkActive && seat.team == PkTeam.BLUE -> PkBlue
                        seat.userId != null -> Color(0xFFB57CFF)
                        else -> Color(0x44FFFFFF)
                    }
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                if (seat.userId != null) {
                                    onInspectSeat(seat)
                                } else {
                                    onToggleMicSeat(seat.seatIndex)
                                }
                            }
                            .padding(vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (cols == 5) 42.dp else 48.dp)
                                .clip(CircleShape)
                                .background(if (seat.userId != null) Color(0x663B1D70) else Color(0x441B0F33))
                                .border(1.5.dp, seatBorder, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (seat.avatarRes != null && seat.userId != null) {
                                SonaAvatar(seat.avatarRes, seat.userName ?: "", size = if (cols == 5) 38.dp else 44.dp)
                            } else {
                                Icon(Icons.Rounded.MicNone, contentDescription = "مايك ${seat.seatIndex}", tint = Color(0xAABBB2D6), modifier = Modifier.size(18.dp))
                            }
                        }
                        Text(
                            seat.userName ?: "${seat.seatIndex}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            maxLines = 1,
                        )
                        // Normal mode displays coins counter under each account on mic
                        if (seat.userId != null && !room.isPkActive) {
                            Text(
                                "🪙${formatNumberCompact(seat.coinsReceived)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalGold,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // --- Room Live Chat Stream ---
            LazyColumn(
                state = chatState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(vertical = 6.dp),
            ) {
                items(chatLines, key = { it.id }) { line ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            line.isGift -> Color(0xBB6B1EA8)
                            line.isSystem -> Color(0x88241345)
                            else -> Color(0x880E081B)
                        },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (line.senderBadge != null) {
                                Text("[${line.senderBadge}] ", style = MaterialTheme.typography.labelSmall, color = RoyalGold, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                "${line.senderName}: ",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (line.isSystem) RoyalGold else Color(0xFFE0B8FF),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable(enabled = !line.isSystem) {
                                    onInspectSupporter(line.senderName, room.hostAvatarRes)
                                },
                            )
                            Text(
                                line.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White,
                            )
                        }
                    }
                }
            }

            // --- Bottom Room Bar: Text Input, Mute Room, Mute Mic, المرسال (DM Envelope), Gift Box ---
            Surface(color = Color(0xE0130926)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text("قل شيئاً...", color = Color(0xFFB5A7D6)) },
                        singleLine = true,
                        shape = RoundedCornerShape(50),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFFB57CFF),
                            unfocusedBorderColor = Color(0x55B57CFF),
                        ),
                        trailingIcon = {
                            IconButton(onClick = {
                                if (draft.isNotBlank()) {
                                    onSendChat(draft)
                                    draft = ""
                                }
                            }) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "إرسال", tint = Color(0xFFB57CFF))
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onToggleMuteRoom) {
                        Icon(
                            if (isRoomMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                            contentDescription = "كتم الروم",
                            tint = if (isRoomMuted) PkRed else Color.White,
                        )
                    }
                    IconButton(onClick = onToggleMuteMic) {
                        Icon(
                            if (isMicMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                            contentDescription = "كتم المايك",
                            tint = if (isMicMuted) PkRed else Color.White,
                        )
                    }
                    // المرسال (Private Room Messenger Envelope)
                    IconButton(
                        onClick = { showMessengerSheet = true },
                        modifier = Modifier.testTag("room_messenger_button"),
                    ) {
                        Icon(Icons.Rounded.Mail, contentDescription = "المرسال", tint = Color(0xFF7BE8FF))
                    }
                    // Gift Box Button
                    FilledIconButton(
                        onClick = { showGiftSheet = true },
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = RoyalGold),
                        modifier = Modifier.testTag("room_gift_button"),
                    ) {
                        Icon(Icons.Rounded.CardGiftcard, contentDescription = "صندوق الهدايا", tint = Color(0xFF2B1600))
                    }
                }
            }
        }

        // Animated Gift Banner Overlay
        AnimatedVisibility(
            visible = giftBanner != null,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 110.dp),
        ) {
            giftBanner?.let { banner ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xEE5B1799),
                    border = BorderStroke(1.5.dp, RoyalGold),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(banner.giftEmoji, style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "${banner.senderName} أرسل ${banner.giftName} ×${banner.quantity} إلى ${banner.recipientName}!",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }

    // Room Settings Dialog (Title, Announcement, Dynamic Mic Count up to 48)
    if (showSettingsDialog) {
        var newTitle by remember { mutableStateOf(room.title) }
        var newAnnouncement by remember { mutableStateOf(room.announcement) }
        var newMicCount by remember { mutableFloatStateOf(room.maxMics.toFloat()) }
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = { Text("إعدادات الغرفة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = newTitle, onValueChange = { newTitle = it }, label = { Text("اسم الروم") }, singleLine = true)
                    OutlinedTextField(value = newAnnouncement, onValueChange = { newAnnouncement = it }, label = { Text("رسالة الترحيب") }, maxLines = 2)
                    Text("عدد المايكات: ${newMicCount.roundToInt()} (الحد الأقصى 48)", fontWeight = FontWeight.Bold)
                    Slider(value = newMicCount, onValueChange = { newMicCount = it }, valueRange = 8f..48f, steps = 7)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateSettings(newTitle, newAnnouncement, newMicCount.roundToInt())
                    showSettingsDialog = false
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showSettingsDialog = false }) { Text("إلغاء") } },
        )
    }

    // 4-Level Reward Box Modal
    if (showRewardBoxDialog) {
        AlertDialog(
            onDismissRequest = { showRewardBoxDialog = false },
            title = { Text("🎁 صندوق المكافآت (4 ليفيلات)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "دعم الغرفة الحالي: 🪙 ${formatNumberCompact(room.boxSupportProgress)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = RoyalGold,
                    )
                    SeedData.rewardBoxLevels.forEach { lvl ->
                        val unlocked = room.boxSupportProgress >= lvl.requiredSupport
                        GlassCard(
                            borderColor = if (unlocked) RoyalGold else null,
                            onClick = { onClaimBox(lvl) },
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(lvl.title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    Text(if (unlocked) "جاهز ✓" else formatNumberCompact(lvl.requiredSupport), style = MaterialTheme.typography.labelSmall, color = RoyalGold)
                                }
                                Spacer(Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { (room.boxSupportProgress.toFloat() / lvl.requiredSupport.toFloat()).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    lvl.gifts.forEach { g ->
                                        Text(g, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showRewardBoxDialog = false }) { Text("إغلاق") } },
        )
    }

    // المرسال (Private Room Messenger Sheet)
    if (showMessengerSheet) {
        ModalBottomSheet(onDismissRequest = { showMessengerSheet = false }) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text("المرسال — الرسائل الخاصة داخل الروم", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(10.dp))
                SeedData.chatThreads.forEach { thread ->
                    GlassCard(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        onClick = {
                            showMessengerSheet = false
                            onMinimize()
                            onOpenPrivateThread(thread.threadId)
                        },
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            SonaAvatar(thread.peerAvatarRes, thread.peerName, size = 44.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(thread.peerName, style = MaterialTheme.typography.titleSmall)
                                Text(thread.lastMessage, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                            }
                            Text(thread.timeLabel, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }

    // 5-Tab Gift Box Modal (عادي، حظ، فعاليات، CP، حصري الروم)
    if (showGiftSheet) {
        var selectedCat by remember { mutableStateOf(GiftCategory.NORMAL) }
        var qty by remember { mutableIntStateOf(1) }
        val filtered = SeedData.giftCatalog.filter { it.category == selectedCat }
        ModalBottomSheet(onDismissRequest = { showGiftSheet = false }) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("صندوق الهدايا 🎁", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "رصيدك: 🪙 ${com.example.ui.components.formatCoinsBalance(userCoins, isFounder)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = RoyalGold,
                    )
                }
                Spacer(Modifier.height(6.dp))
                ScrollableTabRow(selectedTabIndex = selectedCat.ordinal, edgePadding = 4.dp) {
                    GiftCategory.entries.forEach { cat ->
                        Tab(
                            selected = selectedCat == cat,
                            onClick = { selectedCat = cat },
                            text = { Text(cat.labelAr, fontWeight = FontWeight.Bold) },
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.height(165.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(filtered, key = { it.id }) { gift ->
                        GlassCard(
                            onClick = {
                                onSendGift(gift, selectedGiftTargetSeat, qty)
                                showGiftSheet = false
                            },
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(gift.emoji, style = MaterialTheme.typography.headlineSmall)
                                Text(gift.name, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                Text("${gift.price}", style = MaterialTheme.typography.labelSmall, color = RoyalGold, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("الكمية:", style = MaterialTheme.typography.labelMedium)
                    listOf(1, 10, 99).forEach { count ->
                        FilterChip(selected = qty == count, onClick = { qty = count }, label = { Text("x$count") })
                    }
                }
            }
        }
    }
}

@Composable
private fun PkScoreboard(
    room: VoiceRoom,
    onInspectSupporter: (name: String, avatarRes: Int) -> Unit,
) {
    val total = (room.redScore + room.blueScore).coerceAtLeast(1L)
    val redFraction = (room.redScore.toFloat() / total.toFloat()).coerceIn(0.15f, 0.85f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        // Red vs Blue Score Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .clip(RoundedCornerShape(50))
                .background(PkBlue),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(redFraction)
                    .background(PkRed),
            )
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("🔴 ${formatNumberCompact(room.redScore)}", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                Text("PK", style = MaterialTheme.typography.labelSmall, color = RoyalGold, fontWeight = FontWeight.Bold)
                Text("${formatNumberCompact(room.blueScore)} 🔵", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(4.dp))
        // Top Supporter Avatar under each team (tap to inspect supporter profile)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onInspectSupporter(room.redTopSupporter, room.redTopAvatar) },
            ) {
                SonaAvatar(room.redTopAvatar, room.redTopSupporter, size = 22.dp, ringColors = listOf(PkRed, RoyalGold))
                Spacer(Modifier.width(4.dp))
                Text("أفضل داعم: ${room.redTopSupporter}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFB3C6))
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onInspectSupporter(room.blueTopSupporter, room.blueTopAvatar) },
            ) {
                Text("أفضل داعم: ${room.blueTopSupporter}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFB3D4FF))
                Spacer(Modifier.width(4.dp))
                SonaAvatar(room.blueTopAvatar, room.blueTopSupporter, size = 22.dp, ringColors = listOf(PkBlue, RoyalGold))
            }
        }
    }
}

@Composable
fun FloatingMiniRoomBubble(
    room: VoiceRoom,
    onRestore: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    Surface(
        modifier = modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    offsetX += dragAmount.x
                    offsetY += dragAmount.y
                }
            }
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onRestore)
            .testTag("floating_mini_room"),
        shape = RoundedCornerShape(50),
        color = Color(0xEE2B1259),
        border = BorderStroke(1.5.dp, RoyalGold),
        shadowElevation = 8.dp,
    ) {
        Row(
            modifier = Modifier.padding(start = 6.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SonaAvatar(room.hostAvatarRes, room.title, size = 36.dp)
            Spacer(Modifier.width(6.dp))
            SoundWaveBars(color = RoyalGold, maxHeight = 14.dp)
            Spacer(Modifier.width(4.dp))
            IconButton(onClick = onClose, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Rounded.Close, contentDescription = "إغلاق الغرفة", tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
    }
}
