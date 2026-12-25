package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AuthProvider
import com.example.data.Gender
import com.example.data.SeedData
import com.example.ui.components.GlassCard
import com.example.ui.components.MagicalVioletBackground
import com.example.ui.theme.LocalSonaColors
import com.example.ui.theme.RoyalGold

@Composable
fun LoginScreen(
    errorText: String?,
    onClearError: () -> Unit,
    onGoogleLogin: () -> Unit,
    onFacebookLogin: () -> Unit,
    onPhoneLogin: (String) -> Unit,
    onFounderLogin: (String, String) -> Unit,
) {
    val sona = LocalSonaColors.current
    var showPhoneDialog by remember { mutableStateOf(false) }
    var showFounderDialog by remember { mutableStateOf(false) }

    MagicalVioletBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(16.dp))
            // User-provided SonaMatch brand logo
            val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_sonamatch_logo) else null
            Box(
                modifier = Modifier
                    .size(124.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .border(2.dp, sona.heroGradient, RoundedCornerShape(30.dp)),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = R.drawable.img_sonamatch_logo,
                    contentDescription = "شعار تطبيق سوناماتش",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Spacer(Modifier.height(18.dp))
            Text(
                text = "SonaMatch",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "سوناماتش • عالم الصوت والمطابقة الساحر",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(28.dp))

            // Separated Login Methods per PRD
            LoginOptionButton(
                title = "المتابعة عبر Google",
                subtitle = "تسجيل سريع وآمن بحساب جوجل",
                icon = Icons.Rounded.Public,
                containerColor = Color.White,
                contentColor = Color(0xFF1F1233),
                testTag = "login_google_button",
                onClick = onGoogleLogin,
            )
            Spacer(Modifier.height(12.dp))

            LoginOptionButton(
                title = "المتابعة عبر Facebook",
                subtitle = "اربط حساب فيسبوك بسهولة",
                icon = Icons.Rounded.Groups,
                containerColor = Color(0xFF1877F2),
                contentColor = Color.White,
                testTag = "login_facebook_button",
                onClick = onFacebookLogin,
            )
            Spacer(Modifier.height(12.dp))

            LoginOptionButton(
                title = "تسجيل الدخول برقم الهاتف",
                subtitle = "استلم رمز تحقق سريع (OTP)",
                icon = Icons.Rounded.PhoneAndroid,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                testTag = "login_phone_button",
                onClick = { showPhoneDialog = true },
            )

            Spacer(Modifier.height(20.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    text = "  أو  ",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
            }
            Spacer(Modifier.height(16.dp))

            // Founder / ID Login Button
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("login_founder_button"),
                borderColor = RoyalGold.copy(alpha = 0.7f),
                onClick = {
                    onClearError()
                    showFounderDialog = true
                },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(sona.goldGradient),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = Color(0xFF2B1700))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "تسجيل الدخول عبر ID",
                            style = MaterialTheme.typography.titleSmall,
                            color = RoyalGold,
                        )
                        Text(
                            text = "تسجيل الدخول عبر الـ ID أو اسم المستخدم وكلمة المرور",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = null, tint = RoyalGold)
                }
            }

            Spacer(Modifier.height(24.dp))
            Text(
                text = "بتسجيل دخولك أنت توافق على شروط الاستخدام وسياسة الخصوصية في سوناماتش.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }

    if (showPhoneDialog) {
        var phone by remember { mutableStateOf("") }
        var stepOtp by remember { mutableStateOf(false) }
        var otp by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPhoneDialog = false },
            title = { Text(if (stepOtp) "أدخل رمز التحقق" else "تسجيل برقم الهاتف") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (!stepOtp) {
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("رقم الهاتف") },
                            placeholder = { Text("+966 5X XXX XXXX") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth().testTag("phone_input"),
                        )
                    } else {
                        Text("أرسلنا رمز تحقق للرقم $phone (تجريبي: أدخل أي 4 أرقام)", style = MaterialTheme.typography.bodySmall)
                        OutlinedTextField(
                            value = otp,
                            onValueChange = { otp = it.take(6) },
                            label = { Text("رمز OTP") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (!stepOtp) {
                            if (phone.filter { it.isDigit() }.length >= 6) stepOtp = true
                        } else {
                            showPhoneDialog = false
                            onPhoneLogin(phone)
                        }
                    },
                ) { Text(if (stepOtp) "تأكيد الدخول" else "إرسال الرمز") }
            },
            dismissButton = {
                TextButton(onClick = { showPhoneDialog = false }) { Text("إلغاء") }
            },
        )
    }

    if (showFounderDialog) {
        var identifier by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var showPass by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showFounderDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Badge, contentDescription = null, tint = RoyalGold)
                    Spacer(Modifier.width(8.dp))
                    Text("الدخول عبر ID")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "أدخل الـ ID أو اسم المستخدم وكلمة المرور الخاصة بالحساب:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = identifier,
                        onValueChange = { identifier = it; onClearError() },
                        label = { Text("ID أو اسم المستخدم") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("founder_id_input"),
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; onClearError() },
                        label = { Text("كلمة المرور") },
                        singleLine = true,
                        visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPass = !showPass }) {
                                Icon(
                                    if (showPass) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = "إظهار كلمة المرور",
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("founder_password_input"),
                    )
                    if (errorText != null) {
                        Text(errorText, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    modifier = Modifier.testTag("founder_submit_button"),
                    onClick = { onFounderLogin(identifier, password) },
                ) { Text("دخول") }
            },
            dismissButton = {
                TextButton(onClick = { showFounderDialog = false }) { Text("إلغاء") }
            },
        )
    }
}

@Composable
private fun LoginOptionButton(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    contentColor: Color,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        tonalElevation = 3.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(26.dp))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = contentColor, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = contentColor.copy(alpha = 0.78f))
            }
            Icon(Icons.Rounded.ArrowBack, contentDescription = null, tint = contentColor.copy(alpha = 0.8f))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileSetupScreen(
    provider: AuthProvider,
    onSave: (name: String, birthDate: String, gender: Gender, hobbies: List<String>, bio: String, avatarUri: String?) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("2001-06-15") }
    var gender by remember { mutableStateOf(Gender.MALE) }
    var bio by remember { mutableStateOf("") }
    val selectedHobbies = remember { mutableStateListOf("الدردشة الصوتية", "الموسيقى") }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) pickedUri = uri
    }

    MagicalVioletBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("إكمال البيانات الشخصية", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
            Text(
                "تم الدخول عبر ${provider.labelAr} • أضف لمستك الشخصية",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(18.dp))

            // Avatar picker
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .border(2.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                    .clickable {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                contentAlignment = Alignment.Center,
            ) {
                val fallbackRes = if (gender == Gender.FEMALE) R.drawable.img_avatar_female_1 else R.drawable.img_avatar_male_1
                AsyncImage(
                    model = pickedUri ?: fallbackRes,
                    contentDescription = "اختيار الصورة الشخصية",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = "تغيير الصورة", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                }
            }

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("الاسم المستعار") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("setup_name_input"),
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = birthDate,
                onValueChange = { birthDate = it },
                label = { Text("تاريخ الميلاد (YYYY-MM-DD)") },
                singleLine = true,
                leadingIcon = { Icon(Icons.Rounded.Cake, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(14.dp))

            // Account Gender Selector (drives opposite-gender swipe cards!)
            Text("نوع الحساب (يحدد كروت المطابقة)", style = MaterialTheme.typography.titleSmall, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Gender.entries.forEach { g ->
                    val selected = gender == g
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { gender = g },
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, if (selected) RoyalGold else Color.Transparent),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(12.dp),
                        ) {
                            Icon(
                                if (g == Gender.MALE) Icons.Rounded.Male else Icons.Rounded.Female,
                                contentDescription = null,
                                tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                g.labelAr,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text("الهوايات المفضلة", style = MaterialTheme.typography.titleSmall, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SeedData.allHobbies.forEach { hobby ->
                    val selected = hobby in selectedHobbies
                    FilterChip(
                        selected = selected,
                        onClick = {
                            if (selected) selectedHobbies.remove(hobby) else selectedHobbies.add(hobby)
                        },
                        label = { Text(hobby) },
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it.take(120) },
                label = { Text("توقيع (Bio)") },
                placeholder = { Text("اكتب نبذة جذابة عنك...") },
                minLines = 2,
                maxLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(22.dp))

            Button(
                onClick = { onSave(name, birthDate, gender, selectedHobbies.toList(), bio, pickedUri?.toString()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("setup_save_button"),
                shape = RoundedCornerShape(18.dp),
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("حفظ والدخول إلى سوناماتش", style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

@Composable
fun DailyLoginRewardDialog(
    currentStreakDay: Int,
    onClaim: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sona = LocalSonaColors.current
    Dialog(onDismissRequest = onDismiss) {
        GlassCard(cornerRadius = 26.dp, borderColor = RoyalGold.copy(alpha = 0.7f)) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("🎁 مكافأة الدخول اليومي", style = MaterialTheme.typography.headlineSmall, color = RoyalGold)
                Text(
                    "سجّل دخولك لمدة 7 أيام متتالية لتحصل على الصندوق الملكي!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(14.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(190.dp),
                ) {
                    items(SeedData.dailyRewards) { reward ->
                        val claimed = reward.day <= currentStreakDay
                        val isNext = reward.day == (currentStreakDay % 7) + 1
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                claimed -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                isNext -> Color(0xFF4A208C)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            border = if (isNext) BorderStroke(1.5.dp, RoyalGold) else null,
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(reward.title, style = MaterialTheme.typography.labelSmall, color = if (isNext) RoyalGold else MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(reward.emoji, style = MaterialTheme.typography.titleLarge)
                                Text(
                                    if (claimed) "✓ تم" else "${reward.coins}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isNext) Color.White else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(sona.heroGradient)
                        .clickable(onClick = onClaim)
                        .testTag("claim_daily_reward_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("استلام مكافأة اليوم", style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = onDismiss) { Text("لاحقاً") }
            }
        }
    }
}
