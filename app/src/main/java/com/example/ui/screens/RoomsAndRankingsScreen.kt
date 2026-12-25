package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.RankingTab
import com.example.data.SeedData
import com.example.data.VoiceRoom
import com.example.ui.components.GlassCard
import com.example.ui.components.MagicalVioletBackground
import com.example.ui.components.SonaAvatar
import com.example.ui.components.SoundWaveBars
import com.example.ui.components.VipOrFounderBadge
import com.example.ui.theme.LocalSonaColors
import com.example.ui.theme.PkBlue
import com.example.ui.theme.PkRed
import com.example.ui.theme.RoyalGold

@Composable
fun RoomsLobbyScreen(
    rooms: List<VoiceRoom>,
    onEnterRoom: (String) -> Unit,
    onOpenRankings: () -> Unit,
    onCreateRoom: (title: String, category: String, maxMics: Int) -> Unit,
    onInspectHost: (VoiceRoom) -> Unit,
) {
    val sona = LocalSonaColors.current
    var showCreateDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top Header with Rankings Trophy Button
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("الغرف الصوتية", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "${rooms.sumOf { it.listenerCount }} متصل الآن في ${rooms.size} غرفة نشطة",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenRankings)
                            .testTag("open_rankings_button"),
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF3E2270),
                        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.8f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = "لوحة المتصدرين", tint = RoyalGold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("المتصدرون", style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Events Announcement Banner
            item {
                val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_event_banner) else null
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(128.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(onClick = onOpenRankings),
                ) {
                    AsyncImage(
                        model = R.drawable.img_event_banner,
                        contentDescription = "إعلان فعاليات سوناماتش",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.horizontalGradient(listOf(Color(0xCC120726), Color(0x44120726)))),
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(16.dp),
                    ) {
                        VipOrFounderBadge("فعالية الأسبوع ✨", isFounder = true)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "بطولة الـ PK الكبرى",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                        )
                        Text(
                            "ادعم غرفتك وافتح صندوق المكافآت المستوى 4!",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE7DAFF),
                        )
                    }
                }
            }

            // Active Voice Rooms
            items(rooms, key = { it.id }) { room ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth().testTag("room_card_${room.id}"),
                    onClick = { onEnterRoom(room.id) },
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            contentAlignment = Alignment.BottomCenter,
                            modifier = Modifier.clickable { onInspectHost(room) },
                        ) {
                            SonaAvatar(
                                avatarRes = room.hostAvatarRes,
                                contentDescription = room.hostName,
                                size = 62.dp,
                                ringColors = if (room.isPkActive) listOf(PkRed, PkBlue) else listOf(MaterialTheme.colorScheme.primary, RoyalGold),
                            )
                            Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primary) {
                                Text(
                                    room.category,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(room.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                            Text(
                                "المضيف: ${room.hostName} • حتى ${room.maxMics} مايك",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    SoundWaveBars(color = MaterialTheme.colorScheme.secondary, maxHeight = 12.dp)
                                    Spacer(Modifier.width(4.dp))
                                    Text("${room.listenerCount}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                                if (room.isPkActive) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = PkRed.copy(alpha = 0.2f),
                                        border = BorderStroke(1.dp, PkRed),
                                    ) {
                                        Text(
                                            "PK نشط 🔥",
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PkRed,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }
                        }
                        Icon(
                            Icons.Rounded.GraphicEq,
                            contentDescription = "دخول الغرفة",
                            tint = sona.gold,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }
        }

        // Create Room FAB
        ExtendedFloatingActionButton(
            onClick = { showCreateDialog = true },
            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
            text = { Text("إنشاء غرفة") },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("create_room_fab"),
        )
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("دردشة") }
        var micCount by remember { mutableIntStateOf(12) }
        val presets = listOf(8, 12, 16, 24, 32, 48)
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("إنشاء غرفة صوتية جديدة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("اسم الغرفة") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text("عدد المايكات (حتى 48):", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        presets.take(4).forEach { count ->
                            FilterChip(selected = micCount == count, onClick = { micCount = count }, label = { Text("$count") })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        presets.drop(4).forEach { count ->
                            FilterChip(selected = micCount == count, onClick = { micCount = count }, label = { Text("$count") })
                        }
                    }
                    Text("التصنيف:", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("دردشة", "طرب", "فعاليات").forEach { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    showCreateDialog = false
                    onCreateRoom(title, category, micCount)
                }) { Text("فتح الغرفة") }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("إلغاء") } },
        )
    }
}

@Composable
fun RankingsScreen(
    onBack: () -> Unit,
    onInspectEntry: (com.example.data.RankingEntry) -> Unit,
) {
    var selectedTab by remember { mutableStateOf(RankingTab.ACCOUNTS) }
    val entries = SeedData.rankingData[selectedTab].orEmpty()

    MagicalVioletBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                }
                Text("لوحة المتصدرين 🏆", style = MaterialTheme.typography.headlineSmall)
            }

            ScrollableTabRow(
                selectedTabIndex = selectedTab.ordinal,
                containerColor = Color.Transparent,
                edgePadding = 12.dp,
            ) {
                RankingTab.entries.forEach { tab ->
                    Tab(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        text = { Text(tab.labelAr, fontWeight = FontWeight.Bold) },
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(entries, key = { "${selectedTab.name}_${it.rank}" }) { entry ->
                    val rankColor = when (entry.rank) {
                        1 -> RoyalGold
                        2 -> Color(0xFFD6DCE8)
                        3 -> Color(0xFFE09A6A)
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    GlassCard(
                        borderColor = if (entry.rank == 1) RoyalGold.copy(alpha = 0.8f) else null,
                        onClick = { onInspectEntry(entry) },
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "#${entry.rank}",
                                style = MaterialTheme.typography.titleLarge,
                                color = rankColor,
                                modifier = Modifier.width(36.dp),
                            )
                            SonaAvatar(
                                avatarRes = entry.avatarRes,
                                contentDescription = entry.title,
                                size = 50.dp,
                                ringColors = if (entry.rank == 1) listOf(RoyalGold, Color(0xFFFF8C24)) else null,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.title, style = MaterialTheme.typography.titleSmall)
                                Text(entry.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                VipOrFounderBadge(entry.badge, isFounder = entry.rank == 1 && selectedTab == RankingTab.ACCOUNTS)
                                Spacer(Modifier.height(4.dp))
                                Text(entry.score, style = MaterialTheme.typography.labelMedium, color = RoyalGold, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
