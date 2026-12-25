package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.*
import com.example.ui.components.GlassCard
import com.example.ui.components.MagicalVioletBackground
import com.example.ui.components.SonaAvatar
import com.example.ui.components.SoundWaveBars
import com.example.ui.theme.LocalSonaColors
import com.example.ui.theme.RoyalGold
import kotlinx.coroutines.delay

@Composable
fun MessagesInboxScreen(
    unreadNotifications: Int,
    onOpenNotifications: () -> Unit,
    onOpenThread: (String) -> Unit,
    onInspectPeer: (ChatThreadSummary) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        // Header with Bell icon at end-left in RTL (visually top-left!)
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("الرسائل", style = MaterialTheme.typography.headlineSmall)
            IconButton(
                onClick = onOpenNotifications,
                modifier = Modifier.testTag("notifications_bell_button"),
            ) {
                BadgedBox(
                    badge = {
                        if (unreadNotifications > 0) {
                            Badge { Text("$unreadNotifications") }
                        }
                    },
                ) {
                    Icon(Icons.Rounded.Notifications, contentDescription = "الإشعارات", tint = RoyalGold)
                }
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            items(SeedData.chatThreads, key = { it.threadId }) { thread ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth().testTag("thread_${thread.threadId}"),
                    borderColor = if (thread.isSupport) RoyalGold.copy(alpha = 0.7f) else null,
                    onClick = { onOpenThread(thread.threadId) },
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SonaAvatar(
                            avatarRes = thread.peerAvatarRes,
                            contentDescription = thread.peerName,
                            size = 52.dp,
                            ringColors = if (thread.isSupport) listOf(RoyalGold, Color(0xFFFF8C24)) else null,
                            modifier = Modifier.clickable { onInspectPeer(thread) },
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(thread.peerName, style = MaterialTheme.typography.titleSmall)
                                if (thread.isSupport) {
                                    Spacer(Modifier.width(6.dp))
                                    Icon(Icons.Rounded.SupportAgent, contentDescription = "دعم", tint = RoyalGold, modifier = Modifier.size(16.dp))
                                }
                            }
                            Text(
                                thread.lastMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(thread.timeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (thread.unreadCount > 0) {
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier.size(20.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("${thread.unreadCount}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary)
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
fun NotificationsScreen(
    notifications: List<NotificationEntity>,
    onBack: () -> Unit,
) {
    MagicalVioletBackground {
        Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                }
                Text("الإشعارات والتنبيهات", style = MaterialTheme.typography.headlineSmall)
            }
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(notifications, key = { it.id }) { item ->
                    GlassCard {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(item.title, style = MaterialTheme.typography.titleSmall)
                                    Text(item.timeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(item.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatDetailScreen(
    threadId: String,
    messages: List<ChatMessageEntity>,
    userCoins: Long,
    isFounder: Boolean,
    onBack: () -> Unit,
    onSendText: (String) -> Unit,
    onSendVoice: (Int) -> Unit,
    onSendGift: (GiftItem) -> Unit,
    onInspectPeer: (ChatThreadSummary) -> Unit,
) {
    val context = LocalContext.current
    val sona = LocalSonaColors.current
    val peer = SeedData.chatThreads.firstOrNull { it.threadId == threadId }
    var draft by remember { mutableStateOf("") }
    var isRecording by remember { mutableStateOf(false) }
    var recordSeconds by remember { mutableIntStateOf(0) }
    var showGiftSheet by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val micPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            isRecording = true
            recordSeconds = 0
        }
    }

    LaunchedEffect(isRecording) {
        while (isRecording) {
            delay(1000L)
            recordSeconds += 1
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    MagicalVioletBackground {
        Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            // Top Bar
            Surface(color = sona.navBarBg) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { if (peer != null) onInspectPeer(peer) }
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SonaAvatar(
                            avatarRes = peer?.peerAvatarRes ?: SeedData.chatThreads.first().peerAvatarRes,
                            contentDescription = peer?.peerName ?: "عضو",
                            size = 40.dp,
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(peer?.peerName ?: "محادثة", style = MaterialTheme.typography.titleMedium)
                            Text(if (peer?.isSupport == true) "متاح الآن" else "متصل • اضغط لعرض الحساب", style = MaterialTheme.typography.labelSmall, color = sona.online)
                        }
                    }
                }
            }

            // Messages Stream
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(messages, key = { it.id }) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isMine) Arrangement.End else Arrangement.Start,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = when {
                                msg.messageType == "GIFT" -> Color(0xFF4F1D7A)
                                msg.isMine -> MaterialTheme.colorScheme.primary
                                else -> sona.glassCard
                            },
                            modifier = Modifier.widthIn(max = 270.dp),
                        ) {
                            when (msg.messageType) {
                                "VOICE" -> Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "تشغيل", tint = if (msg.isMine) Color.White else MaterialTheme.colorScheme.primary)
                                    SoundWaveBars(color = if (msg.isMine) Color.White else MaterialTheme.colorScheme.primary, barCount = 5, maxHeight = 14.dp)
                                    Spacer(Modifier.width(8.dp))
                                    Text("${msg.voiceDurationSec} ث", color = if (msg.isMine) Color.White else MaterialTheme.colorScheme.onSurface)
                                }
                                "GIFT" -> Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(msg.giftEmoji ?: "🎁", style = MaterialTheme.typography.headlineSmall)
                                    Spacer(Modifier.width(8.dp))
                                    Text(msg.text, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                                }
                                else -> Text(
                                    msg.text,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    color = if (msg.isMine) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Composer: Voice Recorder + Gift Box + Text Input
            Surface(color = sona.navBarBg) {
                if (isRecording) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SoundWaveBars(color = sona.pkRed, barCount = 4)
                        Spacer(Modifier.width(10.dp))
                        Text("جاري التسجيل... $recordSeconds ث", modifier = Modifier.weight(1f), color = sona.pkRed, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { isRecording = false }) { Text("إلغاء") }
                        Button(onClick = {
                            val dur = recordSeconds.coerceAtLeast(1)
                            isRecording = false
                            onSendVoice(dur)
                        }) { Text("إرسال") }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = { showGiftSheet = true }) {
                            Icon(Icons.Rounded.CardGiftcard, contentDescription = "إرسال هدية", tint = RoyalGold)
                        }
                        IconButton(onClick = {
                            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                isRecording = true
                                recordSeconds = 0
                            } else {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }) {
                            Icon(Icons.Rounded.Mic, contentDescription = "تسجيل صوتي", tint = MaterialTheme.colorScheme.secondary)
                        }
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            placeholder = { Text("اكتب رسالة...") },
                            singleLine = true,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = {
                                if (draft.isNotBlank()) {
                                    onSendText(draft)
                                    draft = ""
                                }
                            },
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "إرسال", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }

    if (showGiftSheet) {
        AlertDialog(
            onDismissRequest = { showGiftSheet = false },
            title = { Text("إرسال هدية • رصيدك: ${com.example.ui.components.formatCoinsBalance(userCoins, isFounder)} 🪙") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SeedData.giftCatalog.take(5).forEach { gift ->
                        GlassCard(
                            onClick = {
                                onSendGift(gift)
                                showGiftSheet = false
                            },
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(gift.emoji, style = MaterialTheme.typography.titleLarge)
                                Spacer(Modifier.width(10.dp))
                                Text(gift.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                                Text("${gift.price} 🪙", color = RoyalGold, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showGiftSheet = false }) { Text("إغلاق") } },
        )
    }
}
