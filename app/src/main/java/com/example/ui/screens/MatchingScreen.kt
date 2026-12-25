package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.Gender
import com.example.data.MatchCandidate
import com.example.data.MatchMode
import com.example.data.UserProfile
import com.example.ui.components.CoinGoldColor
import com.example.ui.components.CurrencyPill
import com.example.ui.components.DiamondAccentColor
import com.example.ui.components.GlassCard
import com.example.ui.components.VipOrFounderBadge
import com.example.ui.components.formatCoinsBalance
import com.example.ui.components.formatNumberCompact
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.LocalSonaColors
import com.example.ui.theme.PkRed
import com.example.ui.theme.RoyalGold

@Composable
fun MatchingScreen(
    user: UserProfile?,
    matchMode: MatchMode,
    deck: List<MatchCandidate>,
    matchedCandidate: MatchCandidate?,
    onSelectMode: (MatchMode) -> Unit,
    onSwipe: (MatchCandidate, Boolean) -> Unit,
    onResetDeck: () -> Unit,
    onDismissMatch: () -> Unit,
    onOpenRooms: () -> Unit,
    onOpenCoins: () -> Unit,
    onOpenChatWithMatch: () -> Unit,
    onInspectCandidate: (MatchCandidate) -> Unit,
) {
    val sona = LocalSonaColors.current
    val showingLabel = if (user?.gender == Gender.FEMALE) "حسابات شباب فقط" else "حسابات بنات فقط"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "سوناماتش • المطابقة",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    showingLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            CurrencyPill(
                emoji = "🪙",
                amount = formatCoinsBalance(user?.coins ?: 0, user?.isFounder == true),
                accentColor = CoinGoldColor,
                onClick = onOpenCoins,
            )
            Spacer(Modifier.width(6.dp))
            CurrencyPill(
                emoji = "💎",
                amount = formatNumberCompact(user?.diamonds ?: 0),
                accentColor = DiamondAccentColor,
            )
        }

        // Top Matching Modes (Text Chat / Voice Call / Voice Rooms)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MatchMode.entries.forEach { mode ->
                val selected = matchMode == mode
                val icon = when (mode) {
                    MatchMode.TEXT_CHAT -> Icons.Rounded.ChatBubble
                    MatchMode.VOICE_CALL -> Icons.Rounded.Call
                    MatchMode.VOICE_ROOMS -> Icons.Rounded.GraphicEq
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 58.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            onSelectMode(mode)
                            if (mode == MatchMode.VOICE_ROOMS) onOpenRooms()
                        }
                        .testTag("match_mode_${mode.name.lowercase()}"),
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary else sona.glassCard,
                    border = BorderStroke(1.dp, if (selected) RoyalGold.copy(alpha = 0.7f) else sona.glassBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            icon,
                            contentDescription = mode.labelAr,
                            tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            mode.labelAr,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Swipe Cards Deck
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            if (deck.isEmpty()) {
                GlassCard(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("انتهت بطاقات المطابقة حالياً", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "أعد التصفح لاكتشاف أعضاء جدد الآن",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = onResetDeck) { Text("تحديث الكروت") }
                    }
                }
            } else {
                // Back card preview for depth
                if (deck.size > 1) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(0.92f)
                            .graphicsLayer {
                                scaleX = 0.94f
                                scaleY = 0.94f
                                translationY = 18f
                                alpha = 0.55f
                            }
                            .clip(RoundedCornerShape(28.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    )
                }

                val topCard = deck.first()
                key(topCard.id) {
                    SwipeableMatchCard(
                        candidate = topCard,
                        mode = matchMode,
                        onSwipeLeft = { onSwipe(topCard, false) },
                        onSwipeRight = { onSwipe(topCard, true) },
                        onInspect = { onInspectCandidate(topCard) },
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Action Controls (Pass / Super / Like)
        if (deck.isNotEmpty()) {
            val current = deck.first()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilledTonalIconButton(
                    onClick = { onSwipe(current, false) },
                    modifier = Modifier.size(58.dp).testTag("swipe_pass_button"),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "تخطي", tint = PkRed, modifier = Modifier.size(28.dp))
                }
                FilledIconButton(
                    onClick = { onSwipe(current, true) },
                    modifier = Modifier.size(52.dp).testTag("swipe_super_button"),
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = RoyalGold),
                ) {
                    Icon(Icons.Rounded.Star, contentDescription = "إعجاب فائق", tint = Color(0xFF2E1A00), modifier = Modifier.size(26.dp))
                }
                FilledIconButton(
                    onClick = { onSwipe(current, true) },
                    modifier = Modifier.size(64.dp).testTag("swipe_like_button"),
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.primary),
                ) {
                    Icon(Icons.Rounded.Favorite, contentDescription = "إعجاب ومطابقة", tint = Color.White, modifier = Modifier.size(32.dp))
                }
            }
        }
    }

    if (matchedCandidate != null) {
        AlertDialog(
            onDismissRequest = onDismissMatch,
            title = {
                Text("✨ تطابق جديد!", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.primary)
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = matchedCandidate.avatarRes,
                        contentDescription = matchedCandidate.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(92.dp).clip(CircleShape),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("تمت المطابقة مع ${matchedCandidate.name}", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "الوضع الحالي: ${matchMode.labelAr} (${matchMode.subtitleAr})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onDismissMatch()
                    onOpenChatWithMatch()
                }) { Text("ابدأ المحادثة الآن") }
            },
            dismissButton = {
                TextButton(onClick = onDismissMatch) { Text("متابعة التصفح") }
            },
        )
    }
}

@Composable
private fun SwipeableMatchCard(
    candidate: MatchCandidate,
    mode: MatchMode,
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
    onInspect: () -> Unit,
) {
    var dragX by remember { mutableFloatStateOf(0f) }
    val animatedX by animateFloatAsState(targetValue = dragX, animationSpec = spring(), label = "swipeX")
    val previewPainter = if (LocalInspectionMode.current) painterResource(candidate.avatarRes) else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                translationX = animatedX
                rotationZ = (animatedX / 28f).coerceIn(-16f, 16f)
            }
            .clip(RoundedCornerShape(28.dp))
            .pointerInput(candidate.id) {
                detectDragGestures(
                    onDragEnd = {
                        when {
                            dragX > 220f -> onSwipeRight()
                            dragX < -220f -> onSwipeLeft()
                            else -> dragX = 0f
                        }
                    },
                    onDragCancel = { dragX = 0f },
                    onDrag = { change, amount ->
                        change.consume()
                        dragX += amount.x
                    },
                )
            },
    ) {
        AsyncImage(
            model = candidate.avatarRes,
            contentDescription = candidate.name,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        // Bottom gradient scrim for crisp text legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.45f to Color.Transparent,
                        0.78f to Color(0xAA130A26),
                        1f to Color(0xF20D061B),
                    ),
                ),
        )

        // Top mode + online badge
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(shape = RoundedCornerShape(50), color = Color(0xAA130A26)) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(EmeraldOnline))
                    Spacer(Modifier.width(6.dp))
                    Text("متصل الآن", style = MaterialTheme.typography.labelSmall, color = Color.White)
                }
            }
            VipOrFounderBadge(label = candidate.vipBadge)
        }

        // Swipe direction visual badge
        if (animatedX > 70f) {
            Surface(
                modifier = Modifier.align(Alignment.TopStart).padding(20.dp),
                color = EmeraldOnline,
                shape = RoundedCornerShape(10.dp),
            ) {
                Text("إعجاب 💜", modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), color = Color(0xFF062115), fontWeight = FontWeight.Bold)
            }
        } else if (animatedX < -70f) {
            Surface(
                modifier = Modifier.align(Alignment.TopEnd).padding(20.dp),
                color = PkRed,
                shape = RoundedCornerShape(10.dp),
            ) {
                Text("تخطي", modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        // Candidate Info (tap to view full account profile)
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .clickable(onClick = onInspect)
                .padding(18.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    "${candidate.name}، ${candidate.age}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                )
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Rounded.Verified, contentDescription = "موثق", tint = RoyalGold, modifier = Modifier.size(20.dp))
                Spacer(Modifier.weight(1f))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0x99351863),
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.7f)),
                    modifier = Modifier.testTag("inspect_match_profile"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.PersonSearch, contentDescription = "عرض الحساب", tint = RoyalGold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("عرض الحساب", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Text(
                "${candidate.city} • ${mode.subtitleAr}",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFE0D4FF),
            )
            Spacer(Modifier.height(6.dp))
            Text(
                candidate.bio,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.92f),
                maxLines = 2,
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                candidate.hobbies.take(3).forEach { hobby ->
                    Surface(shape = RoundedCornerShape(50), color = Color(0x55B57CFF)) {
                        Text(
                            hobby,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }
}
