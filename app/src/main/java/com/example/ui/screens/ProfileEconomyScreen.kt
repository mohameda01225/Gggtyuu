package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.SecondaryScreen
import com.example.ui.components.GlassCard
import com.example.ui.components.MagicalVioletBackground
import com.example.ui.components.SonaAvatar
import com.example.ui.components.VipOrFounderBadge
import com.example.ui.components.formatNumberCompact
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.LocalSonaColors
import com.example.ui.theme.PkRed
import com.example.ui.theme.RoyalGold
import kotlin.math.roundToLong

@Composable
fun MeHubScreen(
    user: UserProfile,
    onNavigate: (SecondaryScreen) -> Unit,
    onOpenDailyRewards: () -> Unit,
) {
    val sona = LocalSonaColors.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Profile Header Card
        item {
            GlassCard(
                borderColor = if (user.isFounder) RoyalGold else null,
                onClick = { onNavigate(SecondaryScreen.Profile) },
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SonaAvatar(
                        avatarRes = user.avatarRes,
                        avatarUri = user.avatarUri,
                        contentDescription = user.displayName,
                        size = 68.dp,
                        ringColors = if (user.isFounder) listOf(RoyalGold, Color(0xFFFF406E)) else listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary),
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(user.displayName, style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.width(6.dp))
                            if (user.isFounder) {
                                VipOrFounderBadge("مؤسس التطبيق 👑", isFounder = true)
                            } else {
                                VipOrFounderBadge(user.vipTier)
                            }
                        }
                        Text("ID: ${user.userId} • ${user.gender.labelAr}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(user.bio, style = MaterialTheme.typography.bodySmall, maxLines = 1, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = null)
                }
            }
        }

        // Economy Cards Row (Coins & Diamonds)
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassCard(
                    modifier = Modifier.weight(1f).testTag("me_coins_card"),
                    borderColor = RoyalGold.copy(alpha = 0.6f),
                    onClick = { onNavigate(SecondaryScreen.CoinsStore) },
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("🪙 الكوينزات", style = MaterialTheme.typography.labelMedium, color = RoyalGold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            com.example.ui.components.formatCoinsBalance(user.coins, user.isFounder),
                            style = MaterialTheme.typography.headlineSmall,
                            color = RoyalGold,
                        )
                        Text(if (user.isFounder) "رصيد لا نهائي بلا حدود" else "اضغط للشحن", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                GlassCard(
                    modifier = Modifier.weight(1f).testTag("me_diamonds_card"),
                    borderColor = DiamondCyan.copy(alpha = 0.6f),
                    onClick = { onNavigate(SecondaryScreen.DiamondsWallet) },
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("💎 الماسات", style = MaterialTheme.typography.labelMedium, color = DiamondCyan)
                        Spacer(Modifier.height(4.dp))
                        Text(formatNumberCompact(user.diamonds), style = MaterialTheme.typography.headlineSmall, color = DiamondCyan)
                        Text("تحويل أو سحب", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Rich Club Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(sona.goldGradient)
                    .clickable { onNavigate(SecondaryScreen.RichClub) }
                    .padding(16.dp)
                    .testTag("me_rich_club_banner"),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = Color(0xFF2B1700), modifier = Modifier.size(34.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("نادي الأغنياء (R1–R8 / SR1–SR5)", style = MaterialTheme.typography.titleMedium, color = Color(0xFF2B1700), fontWeight = FontWeight.Bold)
                        Text("مستواك الحالي: ${user.vipTier} • استمتع بالمزايا الحصرية", style = MaterialTheme.typography.bodySmall, color = Color(0xFF4A2B00))
                    }
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = null, tint = Color(0xFF2B1700))
                }
            }
        }

        // Menu Items
        item {
            MenuRowItem(Icons.Rounded.CardGiftcard, "مكافأة الدخول اليومي (7 أيام)", "احصل على كوينزات يومياً", onOpenDailyRewards)
        }
        item {
            MenuRowItem(Icons.Rounded.Person, "الملف الشخصي والمنشورات", "المساهمات: ${user.contributionsCount}", { onNavigate(SecondaryScreen.Profile) })
        }
        item {
            MenuRowItem(
                Icons.Rounded.BusinessCenter,
                "الوكالات المعتمدة",
                if (user.isFounder) "لوحة اعتماد الإدارة متاحة" else "الحالة: ${user.agencyStatus.labelAr}",
                { onNavigate(SecondaryScreen.Agencies) },
            )
        }
        item {
            MenuRowItem(Icons.Rounded.Settings, "الإعدادات والمظهر", "الوضع الداكن / الفاتح، الأمان وتسجيل الخروج", { onNavigate(SecondaryScreen.Settings) })
        }
    }
}

@Composable
private fun MenuRowItem(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    GlassCard(onClick = onClick) {
        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Rounded.ChevronLeft, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun ProfileDetailScreen(
    user: UserProfile,
    myPosts: List<FeedPostEntity>,
    onBack: () -> Unit,
    onUpdateQuick: (String, Gender) -> Unit,
) {
    var editing by remember { mutableStateOf(false) }
    var bio by remember { mutableStateOf(user.bio) }
    var gender by remember { mutableStateOf(user.gender) }

    MagicalVioletBackground {
        Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            TopSubBar("الملف الشخصي", onBack)
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    GlassCard(borderColor = if (user.isFounder) RoyalGold else null) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            SonaAvatar(user.avatarRes, user.displayName, size = 88.dp, avatarUri = user.avatarUri, ringColors = listOf(RoyalGold, MaterialTheme.colorScheme.primary))
                            Spacer(Modifier.height(10.dp))
                            Text(user.displayName, style = MaterialTheme.typography.headlineSmall)
                            Text("ID: ${user.userId} • ${user.birthDate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(6.dp))
                            VipOrFounderBadge(if (user.isFounder) "مؤسس التطبيق 👑" else user.vipTier, isFounder = user.isFounder)
                            Spacer(Modifier.height(10.dp))
                            Text(user.bio, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                Text("المساهمات: ${user.contributionsCount}", style = MaterialTheme.typography.labelLarge, color = RoyalGold)
                                Text("المنشورات: ${myPosts.size}", style = MaterialTheme.typography.labelLarge)
                            }
                            Spacer(Modifier.height(8.dp))
                            TextButton(onClick = { editing = true }) { Text("تعديل التوقيع أو النوع") }
                        }
                    }
                }
                item {
                    Text("منشوراتي", style = MaterialTheme.typography.titleMedium)
                }
                if (myPosts.isEmpty()) {
                    item {
                        GlassCard {
                            Text("لم تقم بنشر أي بوست بعد من تبويب الحائط.", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                } else {
                    items(myPosts, key = { it.id }) { post ->
                        GlassCard {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(post.content, style = MaterialTheme.typography.bodyMedium)
                                Spacer(Modifier.height(6.dp))
                                Text("❤️ ${post.likesCount} • 💬 ${post.commentsCount}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }

    if (editing) {
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text("تحديث الملف الشخصي") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("التوقيع") }, maxLines = 3)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Gender.entries.forEach { g ->
                            FilterChip(selected = gender == g, onClick = { gender = g }, label = { Text(g.labelAr) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { onUpdateQuick(bio, gender); editing = false }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { editing = false }) { Text("إلغاء") } },
        )
    }
}

@Composable
fun CoinsStoreScreen(
    coins: Long,
    isFounder: Boolean,
    transactions: List<WalletTxEntity>,
    onBack: () -> Unit,
    onBuyPackage: (CoinPackage) -> Unit,
) {
    MagicalVioletBackground {
        Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            TopSubBar("متجر الكوينزات 🪙", onBack)
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                GlassCard(borderColor = RoyalGold) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("رصيدك الحالي", style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (isFounder) "🪙 ∞ (لا نهائي)" else "🪙 ${formatNumberCompact(coins)}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = RoyalGold,
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.height(310.dp),
                ) {
                    items(SeedData.coinPackages, key = { it.id }) { pkg ->
                        GlassCard(
                            borderColor = if (pkg.isPopular) RoyalGold else null,
                            onClick = { onBuyPackage(pkg) },
                        ) {
                            Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                if (pkg.isPopular) {
                                    VipOrFounderBadge("الأكثر طلباً 🔥", isFounder = true)
                                    Spacer(Modifier.height(4.dp))
                                }
                                Text("🪙 ${formatNumberCompact(pkg.coins)}", style = MaterialTheme.typography.titleMedium, color = RoyalGold)
                                Text("+${pkg.bonusCoins} بونص", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                Spacer(Modifier.height(6.dp))
                                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primary) {
                                    Text(pkg.priceUsd, modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp), color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("سجل العمليات", style = MaterialTheme.typography.titleSmall)
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
                    items(transactions, key = { it.id }) { tx ->
                        GlassCard {
                            Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text(tx.title, style = MaterialTheme.typography.labelLarge)
                                    Text(tx.details, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(tx.amountLabel, style = MaterialTheme.typography.labelMedium, color = if (tx.isCredit) Color(0xFF2CE59B) else PkRed, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DiamondsWalletScreen(
    diamonds: Long,
    onBack: () -> Unit,
    onConvertToCoins: (Long) -> Unit,
    onRequestWithdrawal: (Long, String, String) -> Unit,
) {
    var tab by remember { mutableIntStateOf(0) }
    var convertAmountStr by remember { mutableStateOf("1000") }
    var withdrawAmountStr by remember { mutableStateOf("500") }
    var channel by remember { mutableStateOf("إدارة التطبيق") }
    var accountInfo by remember { mutableStateOf("") }

    MagicalVioletBackground {
        Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            TopSubBar("محفظة الماسات 💎", onBack)
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassCard(borderColor = DiamondCyan) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("الماسات المتاحة", style = MaterialTheme.typography.titleMedium)
                        Text("💎 ${formatNumberCompact(diamonds)}", style = MaterialTheme.typography.headlineSmall, color = DiamondCyan)
                    }
                }
                TabRow(selectedTabIndex = tab, containerColor = Color.Transparent) {
                    Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("تحويل لكوينزات") })
                    Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("السحب النقدي") })
                }

                if (tab == 0) {
                    val amount = convertAmountStr.toLongOrNull() ?: 0L
                    val fee = (amount * 0.30).roundToLong()
                    val netCoins = (amount - fee).coerceAtLeast(0L)
                    GlassCard {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("استبدال الماسات بكوينزات (يُخصم 30% من القيمة بعد الفك)", style = MaterialTheme.typography.bodySmall, color = PkRed, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = convertAmountStr,
                                onValueChange = { convertAmountStr = it.filter { ch -> ch.isDigit() } },
                                label = { Text("كمية الماسات") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            HorizontalDivider()
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("قيمة الخصم (30%):")
                                Text("-$fee", color = PkRed, fontWeight = FontWeight.Bold)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("الكوينزات المستلمة:")
                                Text("🪙 $netCoins", color = RoyalGold, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { onConvertToCoins(amount) },
                                modifier = Modifier.fillMaxWidth().testTag("convert_diamonds_button"),
                            ) { Text("تأكيد التحويل الآن") }
                        }
                    }
                } else {
                    GlassCard {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("اختر جهة السحب النقدي:", style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("إدارة التطبيق", "الوكالة المعتمدة").forEach { option ->
                                    FilterChip(selected = channel == option, onClick = { channel = option }, label = { Text(option) })
                                }
                            }
                            OutlinedTextField(
                                value = withdrawAmountStr,
                                onValueChange = { withdrawAmountStr = it.filter { ch -> ch.isDigit() } },
                                label = { Text("كمية الماسات للسحب") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = accountInfo,
                                onValueChange = { accountInfo = it },
                                label = { Text("بيانات الاستلام (محفظة / حساب بنكي)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Button(
                                onClick = { onRequestWithdrawal(withdrawAmountStr.toLongOrNull() ?: 0L, channel, accountInfo) },
                                modifier = Modifier.fillMaxWidth(),
                            ) { Text("إرسال طلب السحب") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RichClubScreen(currentTier: String, onBack: () -> Unit) {
    var showSuper by remember { mutableStateOf(false) }
    val tiers = SeedData.richLevels.filter { it.isSuper == showSuper }

    MagicalVioletBackground {
        Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            TopSubBar("نادي الأغنياء 👑", onBack)
            TabRow(selectedTabIndex = if (showSuper) 1 else 0, containerColor = Color.Transparent) {
                Tab(selected = !showSuper, onClick = { showSuper = false }, text = { Text("الأغنياء (R1–R8)") })
                Tab(selected = showSuper, onClick = { showSuper = true }, text = { Text("الأغنياء الكبار (SR1–SR5)") })
            }
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(tiers, key = { it.code }) { info ->
                    val isCurrent = currentTier == info.code
                    GlassCard(borderColor = if (isCurrent || info.isSuper) RoyalGold else null) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            VipOrFounderBadge(info.code, isFounder = info.isSuper)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("${info.title} ${if (isCurrent) "(مستواك)" else ""}", style = MaterialTheme.typography.titleSmall)
                                Text(info.perk, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("🪙 ${formatNumberCompact(info.thresholdCoins)}", style = MaterialTheme.typography.labelMedium, color = RoyalGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AgenciesScreen(
    user: UserProfile,
    requests: List<AgencyRequestEntity>,
    onBack: () -> Unit,
    onSubmitRequest: (String, Int, String) -> Unit,
    onReviewRequest: (AgencyRequestEntity, Boolean) -> Unit,
    onInspectApplicant: (AgencyRequestEntity) -> Unit,
) {
    var agencyName by remember { mutableStateOf("") }
    var hostsCount by remember { mutableStateOf("10") }
    var note by remember { mutableStateOf("") }

    MagicalVioletBackground {
        Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            TopSubBar("بوابة الوكالات", onBack)
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Approved Agency Dashboard (exclusive for approved accounts or Founder)
                if (user.agencyStatus == AgencyStatus.APPROVED || user.isFounder) {
                    item {
                        GlassCard(borderColor = RoyalGold) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                VipOrFounderBadge("وكالة معتمدة ✓", isFounder = true)
                                Spacer(Modifier.height(6.dp))
                                Text(user.agencyName.ifBlank { "وكالة سوناماتش الملكية" }, style = MaterialTheme.typography.titleLarge)
                                Text("يمكنك إدارة المضيفين واعتماد سحب الماسات ومتابعة ترتيب الوكالة.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                } else {
                    item {
                        GlassCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("الوكالات تفتح حصرياً للحسابات المعتمدة من الإدارة", style = MaterialTheme.typography.titleSmall, color = RoyalGold)
                                Text("حالة طلبك الحالي: ${user.agencyStatus.labelAr}", style = MaterialTheme.typography.bodySmall)
                                OutlinedTextField(value = agencyName, onValueChange = { agencyName = it }, label = { Text("اسم الوكالة المقترح") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = hostsCount, onValueChange = { hostsCount = it.filter { c -> c.isDigit() } }, label = { Text("عدد المضيفين المتوقع") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("ملاحظات للإدارة") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = { onSubmitRequest(agencyName, hostsCount.toIntOrNull() ?: 10, note) },
                                    modifier = Modifier.fillMaxWidth(),
                                ) { Text("تقديم طلب اعتماد وكالة") }
                            }
                        }
                    }
                }

                // Founder Admin Approval Panel
                if (user.isFounder) {
                    item {
                        Text("لوحة اعتماد الإدارة (خاصة بالمؤسس 00000)", style = MaterialTheme.typography.titleMedium, color = RoyalGold)
                    }
                    items(requests, key = { it.id }) { req ->
                        GlassCard(onClick = { onInspectApplicant(req) }) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(req.agencyName, style = MaterialTheme.typography.titleSmall)
                                    Text(req.status, style = MaterialTheme.typography.labelSmall, color = RoyalGold)
                                }
                                Text("مقدم الطلب: ${req.applicantName} (ID: ${req.applicantId}) • ${req.expectedHosts} مضيف", style = MaterialTheme.typography.bodySmall)
                                if (req.status == AgencyStatus.PENDING.name) {
                                    Spacer(Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(onClick = { onReviewRequest(req, true) }, modifier = Modifier.weight(1f)) { Text("اعتماد") }
                                        OutlinedButton(onClick = { onReviewRequest(req, false) }, modifier = Modifier.weight(1f)) { Text("رفض") }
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
fun SettingsScreen(
    themeMode: ThemeMode,
    onSetThemeMode: (ThemeMode) -> Unit,
    onBack: () -> Unit,
    onLogout: () -> Unit,
) {
    var privacyLocked by remember { mutableStateOf(true) }
    var onlineVisible by remember { mutableStateOf(true) }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    MagicalVioletBackground {
        Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            TopSubBar("الإعدادات", onBack)
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    GlassCard {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("إعدادات التطبيق — المظهر", style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ThemeMode.entries.forEach { mode ->
                                    FilterChip(
                                        selected = themeMode == mode,
                                        onClick = { onSetThemeMode(mode) },
                                        label = { Text(mode.labelAr) },
                                        modifier = Modifier.testTag("theme_${mode.name.lowercase()}"),
                                    )
                                }
                            }
                        }
                    }
                }
                item {
                    GlassCard {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("الأمان والخصوصية", style = MaterialTheme.typography.titleMedium)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("إظهار حالة الاتصال للآخرين")
                                Switch(checked = onlineVisible, onCheckedChange = { onlineVisible = it })
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("حماية الحساب والرسائل الخاصة")
                                Switch(checked = privacyLocked, onCheckedChange = { privacyLocked = it })
                            }
                        }
                    }
                }
                item {
                    Button(
                        onClick = { showLogoutConfirm = true },
                        colors = ButtonDefaults.buttonColors(containerColor = PkRed),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("logout_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("تسجيل الخروج", color = Color.White)
                    }
                }
            }
        }
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = { Text("تسجيل الخروج") },
            text = { Text("هل أنت متأكد من رغبتك في تسجيل الخروج من حسابك؟") },
            confirmButton = {
                Button(onClick = { showLogoutConfirm = false; onLogout() }) { Text("خروج") }
            },
            dismissButton = { TextButton(onClick = { showLogoutConfirm = false }) { Text("إلغاء") } },
        )
    }
}

@Composable
private fun TopSubBar(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
        }
        Text(title, style = MaterialTheme.typography.headlineSmall)
    }
}
