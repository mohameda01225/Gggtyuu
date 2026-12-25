package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.FounderCrimson
import com.example.ui.theme.LocalSonaColors
import com.example.ui.theme.RoyalGold

@Composable
fun MagicalVioletBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val sona = LocalSonaColors.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(sona.backgroundBrush)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(sona.accentGlow, Color.Transparent),
                        center = Offset(size.width * 0.2f, size.height * 0.12f),
                        radius = size.width * 0.85f,
                    ),
                    radius = size.width * 0.85f,
                    center = Offset(size.width * 0.2f, size.height * 0.12f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFE04892).copy(alpha = if (sona.isDark) 0.18f else 0.08f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.82f),
                        radius = size.width * 0.7f,
                    ),
                    radius = size.width * 0.7f,
                    center = Offset(size.width * 0.85f, size.height * 0.82f),
                )
            },
        content = content,
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    borderColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val sona = LocalSonaColors.current
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = sona.glassCard,
        border = BorderStroke(1.dp, borderColor ?: sona.glassBorder),
        tonalElevation = 2.dp,
    ) {
        content()
    }
}

@Composable
fun SonaAvatar(
    avatarRes: Int,
    contentDescription: String,
    size: Dp,
    avatarUri: String? = null,
    ringColors: List<Color>? = null,
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(avatarRes) else null
    val model: Any = avatarUri?.takeIf { it.isNotBlank() } ?: avatarRes

    Box(
        modifier = modifier
            .size(size)
            .then(
                if (ringColors != null) {
                    Modifier
                        .border(2.5.dp, Brush.linearGradient(ringColors), CircleShape)
                        .padding(3.dp)
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = model,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape),
        )
    }
}

@Composable
fun CurrencyPill(
    emoji: String,
    amount: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val sona = LocalSonaColors.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(50),
        color = sona.glassCard,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = emoji, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.width(4.dp))
            Text(
                text = amount,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = accentColor,
            )
        }
    }
}

@Composable
fun VipOrFounderBadge(
    label: String,
    isFounder: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val bgBrush = when {
        isFounder -> Brush.horizontalGradient(listOf(FounderCrimson, RoyalGold))
        label.startsWith("SR") -> Brush.horizontalGradient(listOf(Color(0xFFFF8C24), RoyalGold))
        else -> Brush.horizontalGradient(listOf(Color(0xFF7B2FF7), Color(0xFFB57CFF)))
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bgBrush)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
    }
}

@Composable
fun SoundWaveBars(
    color: Color = MaterialTheme.colorScheme.primary,
    barCount: Int = 3,
    maxHeight: Dp = 14.dp,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "wave")
    Row(
        modifier = modifier.height(maxHeight),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        repeat(barCount) { idx ->
            val ratio by transition.animateFloat(
                initialValue = 0.3f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 360 + idx * 140, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "bar_$idx",
            )
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(maxHeight * ratio)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color),
            )
        }
    }
}

fun formatNumberCompact(value: Long): String {
    return when {
        value >= 1_000_000 -> String.format("%.1fM", value / 1_000_000.0)
        value >= 10_000 -> String.format("%.1fK", value / 1_000.0)
        else -> "%,d".format(value)
    }
}

fun formatCoinsBalance(coins: Long, isFounder: Boolean): String {
    return if (isFounder) "∞" else formatNumberCompact(coins)
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun PublicUserProfileSheet(
    profile: com.example.data.PublicUserProfile,
    isFollowed: Boolean,
    isSelf: Boolean,
    onDismiss: () -> Unit,
    onToggleFollow: () -> Unit,
    onSendMessage: () -> Unit,
    onSendGift: (() -> Unit)? = null,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val sona = LocalSonaColors.current
    val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager

    androidx.compose.material3.ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = sona.bgMiddle,
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SonaAvatar(
                avatarRes = profile.avatarRes,
                avatarUri = profile.avatarUri,
                contentDescription = profile.displayName,
                size = 86.dp,
                ringColors = if (profile.isFounder) {
                    listOf(RoyalGold, FlameColor)
                } else {
                    listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                },
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    profile.displayName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                VipOrFounderBadge(
                    label = if (profile.isFounder) "مؤسس التطبيق 👑" else profile.vipBadge,
                    isFounder = profile.isFounder,
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable {
                        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("userId", profile.userId))
                        android.widget.Toast.makeText(context, "تم نسخ ID: ${profile.userId}", android.widget.Toast.LENGTH_SHORT).show()
                    }
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    "ID: ${profile.userId}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                androidx.compose.material3.Text("📋", style = MaterialTheme.typography.labelSmall)
                if (profile.isOnline) {
                    Spacer(Modifier.width(4.dp))
                    Box(Modifier.size(8.dp).clip(CircleShape).background(sona.online))
                    Text("متصل", style = MaterialTheme.typography.labelSmall, color = sona.online)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                buildString {
                    append(profile.genderLabel)
                    if (profile.age != null) append(" • ${profile.age} سنة")
                    if (profile.city.isNotBlank()) append(" • ${profile.city}")
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                profile.bio,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            if (profile.hobbies.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    profile.hobbies.take(4).forEach { hobby ->
                        Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
                            Text(
                                hobby,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    ProfileStatItem("المتابِعون", formatNumberCompact((profile.followersCount + if (isFollowed) 1 else 0).toLong()))
                    ProfileStatItem("يتابع", formatNumberCompact(profile.followingCount.toLong()))
                    ProfileStatItem("نقاط الدعم", formatNumberCompact(profile.giftsScore))
                }
            }

            if (!isSelf) {
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    androidx.compose.material3.Button(
                        onClick = onToggleFollow,
                        modifier = Modifier.weight(1f),
                        colors = if (isFollowed) {
                            androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            )
                        } else {
                            androidx.compose.material3.ButtonDefaults.buttonColors()
                        },
                    ) {
                        Text(if (isFollowed) "متابَع ✓" else "+ متابعة")
                    }
                    androidx.compose.material3.OutlinedButton(
                        onClick = onSendMessage,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("رسالة خاصة")
                    }
                    if (onSendGift != null) {
                        androidx.compose.material3.Button(
                            onClick = onSendGift,
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = RoyalGold,
                                contentColor = Color(0xFF2B1600),
                            ),
                        ) {
                            Text("🎁")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatItem(label: String, value: String) {
    androidx.compose.foundation.layout.Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = RoyalGold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

val CoinGoldColor = RoyalGold
val DiamondAccentColor = DiamondCyan
private val FlameColor = com.example.ui.theme.FlameOrange

