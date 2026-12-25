package com.example.ui

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.*
import com.example.ui.components.formatNumberCompact
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.roundToLong

private val Context.sonaPrefs by preferencesDataStore(name = "sonamatch_prefs")

enum class AuthStage { LOGIN, PROFILE_SETUP, MAIN }

sealed class SecondaryScreen {
    data object None : SecondaryScreen()
    data object Rankings : SecondaryScreen()
    data class ChatDetail(val threadId: String) : SecondaryScreen()
    data object Notifications : SecondaryScreen()
    data object Profile : SecondaryScreen()
    data object CoinsStore : SecondaryScreen()
    data object DiamondsWallet : SecondaryScreen()
    data object RichClub : SecondaryScreen()
    data object Agencies : SecondaryScreen()
    data object Settings : SecondaryScreen()
}

data class GiftBannerEvent(
    val id: String = UUID.randomUUID().toString(),
    val senderName: String,
    val giftName: String,
    val giftEmoji: String,
    val recipientName: String,
    val quantity: Int,
)

class SonaViewModel(application: Application) : AndroidViewModel(application) {
    private val context = application.applicationContext
    private val dao = SonaDatabase.getInstance(context).sonaDao()

    private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
    private val KEY_ACTIVE_USER_ID = stringPreferencesKey("active_user_id")

    private val _themeMode = MutableStateFlow(ThemeMode.DARK)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _authStage = MutableStateFlow(AuthStage.LOGIN)
    val authStage: StateFlow<AuthStage> = _authStage.asStateFlow()

    private val _currentTab = MutableStateFlow(MainTab.HOME)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    private val _secondaryScreen = MutableStateFlow<SecondaryScreen>(SecondaryScreen.None)
    val secondaryScreen: StateFlow<SecondaryScreen> = _secondaryScreen.asStateFlow()

    private val _currentUser = MutableStateFlow<UserProfile?>(null)
    val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _showDailyRewardDialog = MutableStateFlow(false)
    val showDailyRewardDialog: StateFlow<Boolean> = _showDailyRewardDialog.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    // Matching
    private val _matchMode = MutableStateFlow(MatchMode.TEXT_CHAT)
    val matchMode: StateFlow<MatchMode> = _matchMode.asStateFlow()

    private val _swipedIds = MutableStateFlow<Set<String>>(emptySet())
    val matchedCandidate = MutableStateFlow<MatchCandidate?>(null)

    val matchDeck: StateFlow<List<MatchCandidate>> = combine(_currentUser, _swipedIds) { user, swiped ->
        val targetGender = if (user?.gender == Gender.FEMALE) Gender.MALE else Gender.FEMALE
        SeedData.matchCandidates.filter { it.gender == targetGender && it.id !in swiped }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Voice Rooms & Active Room State
    private val _rooms = MutableStateFlow(SeedData.initialRooms)
    val rooms: StateFlow<List<VoiceRoom>> = _rooms.asStateFlow()

    private val _activeRoomId = MutableStateFlow<String?>(null)
    val activeRoom: StateFlow<VoiceRoom?> = combine(_rooms, _activeRoomId) { list, id ->
        list.firstOrNull { it.id == id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _isRoomMinimized = MutableStateFlow(false)
    val isRoomMinimized: StateFlow<Boolean> = _isRoomMinimized.asStateFlow()

    private val _isRoomMuted = MutableStateFlow(false)
    val isRoomMuted: StateFlow<Boolean> = _isRoomMuted.asStateFlow()

    private val _isMicMuted = MutableStateFlow(false)
    val isMicMuted: StateFlow<Boolean> = _isMicMuted.asStateFlow()

    private val _roomChatLines = MutableStateFlow<List<RoomChatLine>>(emptyList())
    val roomChatLines: StateFlow<List<RoomChatLine>> = _roomChatLines.asStateFlow()

    private val _tickerIndex = MutableStateFlow(0)
    val tickerMessage: StateFlow<String> = _tickerIndex.map { idx ->
        SeedData.globalTickerMessages[idx % SeedData.globalTickerMessages.size]
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SeedData.globalTickerMessages.first())

    private val _giftBanner = MutableStateFlow<GiftBannerEvent?>(null)
    val giftBanner: StateFlow<GiftBannerEvent?> = _giftBanner.asStateFlow()

    // Inspect any user profile anywhere in the app
    private val _inspectedProfile = MutableStateFlow<PublicUserProfile?>(null)
    val inspectedProfile: StateFlow<PublicUserProfile?> = _inspectedProfile.asStateFlow()

    private val _followedUserIds = MutableStateFlow<Set<String>>(emptySet())
    val followedUserIds: StateFlow<Set<String>> = _followedUserIds.asStateFlow()

    // Optional callback trigger when tapping "Gift" inside a room member's profile sheet
    private val _pendingRoomGiftSeat = MutableStateFlow<Int?>(null)
    val pendingRoomGiftSeat: StateFlow<Int?> = _pendingRoomGiftSeat.asStateFlow()

    // Feed
    private val _feedFilter = MutableStateFlow(FeedFilter.TOP)
    val feedFilter: StateFlow<FeedFilter> = _feedFilter.asStateFlow()

    val feedPosts: StateFlow<List<FeedPostEntity>> = _feedFilter.flatMapLatest { filter ->
        if (filter == FeedFilter.TOP) dao.observeFeedTop() else dao.observeFeedLatest()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Messages & Notifications
    private val _activeChatThreadId = MutableStateFlow("support_team")
    val chatMessages: StateFlow<List<ChatMessageEntity>> = _activeChatThreadId.flatMapLatest { id ->
        dao.observeMessages(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = dao.observeNotifications()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadNotificationCount: StateFlow<Int> = notifications.map { list ->
        list.count { it.isUnread }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Wallet & Agencies
    val transactions: StateFlow<List<WalletTxEntity>> = dao.observeTransactions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val agencyRequests: StateFlow<List<AgencyRequestEntity>> = dao.observeAgencyRequests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            seedDatabaseIfEmpty()
            // Restore theme & founder account persistence
            val prefs = context.sonaPrefs.data.first()
            prefs[KEY_THEME_MODE]?.let { name ->
                runCatching { ThemeMode.valueOf(name) }.getOrNull()?.let { _themeMode.value = it }
            }
            val savedId = prefs[KEY_ACTIVE_USER_ID]
            if (savedId != null) {
                dao.getAccount(savedId)?.toDomain()?.let { profile ->
                    _currentUser.value = profile
                    _authStage.value = AuthStage.MAIN
                    maybeShowDailyReward(profile)
                }
            }
        }
        // Global room announcement ticker rotates every 1 second as specified in PRD
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _tickerIndex.update { (it + 1) % SeedData.globalTickerMessages.size }
            }
        }
    }

    private suspend fun seedDatabaseIfEmpty() {
        // Ensure Founder account ID 00000 ("الادي") exists permanently in Room
        if (dao.getAccount(PasswordHasher.FOUNDER_ID) == null) {
            val founder = UserProfile(
                userId = PasswordHasher.FOUNDER_ID,
                username = PasswordHasher.FOUNDER_USERNAME,
                displayName = "الادي",
                gender = Gender.MALE,
                birthDate = "2000-11-20",
                bio = "مؤسس تطبيق سوناماتش 👑 أهلاً بكم في عالم الصوت والمطابقة الساحر",
                hobbies = listOf("الدردشة الصوتية", "الموسيقى", "التصميم"),
                avatarRes = R.drawable.img_avatar_royal_host,
                coins = Long.MAX_VALUE / 2,
                diamonds = 80_000L,
                vipTier = "SR5",
                isFounder = true,
                authProvider = AuthProvider.FOUNDER,
                dailyStreakDay = 0,
                lastClaimEpochDay = -1L,
                agencyStatus = AgencyStatus.APPROVED,
                agencyName = "وكالة سوناماتش الملكية",
                contributionsCount = 148,
            )
            dao.upsertAccount(founder.toEntity())
        }
        if (dao.feedCount() == 0) dao.insertPosts(SeedData.seedPosts())
        if (dao.messageCount() == 0) dao.insertMessages(SeedData.seedMessages())
        if (dao.notificationCount() == 0) dao.insertNotifications(SeedData.seedNotifications())
        if (dao.agencyCount() == 0) SeedData.seedAgencyRequests().forEach { dao.insertAgencyRequest(it) }
    }

    // --- AUTH & ONBOARDING ---
    fun clearAuthError() { _authError.value = null }
    fun clearSnackbar() { _snackbarMessage.value = null }
    private fun showSnack(msg: String) { _snackbarMessage.value = msg }

    fun loginWithProvider(provider: AuthProvider, phoneNumber: String? = null) {
        viewModelScope.launch {
            val id = when (provider) {
                AuthProvider.GOOGLE -> "G_${(10000..99999).random()}"
                AuthProvider.FACEBOOK -> "F_${(10000..99999).random()}"
                AuthProvider.PHONE -> phoneNumber?.filter { it.isDigit() }?.takeLast(8)?.ifBlank { "55102938" } ?: "55102938"
                AuthProvider.FOUNDER -> PasswordHasher.FOUNDER_ID
            }
            val starter = UserProfile(
                userId = id,
                username = if (provider == AuthProvider.PHONE) "مستخدم_${id.takeLast(4)}" else "ضيف سوناماتش",
                displayName = "",
                gender = Gender.MALE,
                birthDate = "2000-05-15",
                bio = "",
                hobbies = listOf("الدردشة الصوتية", "الموسيقى"),
                avatarRes = R.drawable.img_avatar_male_1,
                coins = 5000,
                diamonds = 1500,
                vipTier = "R1",
                isFounder = false,
                authProvider = provider,
            )
            _currentUser.value = starter
            _authError.value = null
            _authStage.value = AuthStage.PROFILE_SETUP
        }
    }

    fun loginAsFounder(identifier: String, password: String) {
        viewModelScope.launch {
            if (!PasswordHasher.verifyFounder(identifier, password)) {
                _authError.value = "بيانات الدخول غير صحيحة. تأكد من الـ ID/اسم المستخدم وكلمة المرور."
                return@launch
            }
            seedDatabaseIfEmpty()
            val founder = dao.getAccount(PasswordHasher.FOUNDER_ID)?.toDomain()
            if (founder != null) {
                _currentUser.value = founder
                _authError.value = null
                persistActiveUserId(founder.userId)
                _authStage.value = AuthStage.MAIN
                maybeShowDailyReward(founder)
                showSnack("مرحباً بمؤسس التطبيق ${founder.displayName} [ID: 00000] 👑")
            }
        }
    }

    fun completeProfileSetup(
        displayName: String,
        birthDate: String,
        gender: Gender,
        hobbies: List<String>,
        bio: String,
        avatarUri: String?,
    ) {
        val current = _currentUser.value ?: return
        val updated = current.copy(
            displayName = displayName.trim().ifBlank { current.username },
            username = displayName.trim().ifBlank { current.username },
            birthDate = birthDate,
            gender = gender,
            hobbies = hobbies.ifEmpty { listOf("الدردشة الصوتية") },
            bio = bio.trim().ifBlank { "عضو جديد في سوناماتش ✨" },
            avatarRes = if (gender == Gender.FEMALE) R.drawable.img_avatar_female_1 else R.drawable.img_avatar_male_1,
            avatarUri = avatarUri,
        )
        viewModelScope.launch {
            dao.upsertAccount(updated.toEntity())
            _currentUser.value = updated
            persistActiveUserId(updated.userId)
            _authStage.value = AuthStage.MAIN
            _showDailyRewardDialog.value = true
        }
    }

    private fun maybeShowDailyReward(profile: UserProfile) {
        val today = System.currentTimeMillis() / 86_400_000L
        if (profile.lastClaimEpochDay < today) {
            _showDailyRewardDialog.value = true
        }
    }

    fun dismissDailyReward() { _showDailyRewardDialog.value = false }

    fun claimDailyReward() {
        val user = _currentUser.value ?: return
        val today = System.currentTimeMillis() / 86_400_000L
        if (user.lastClaimEpochDay == today) {
            _showDailyRewardDialog.value = false
            return
        }
        val nextDay = (user.dailyStreakDay % 7) + 1
        val reward = SeedData.dailyRewards.first { it.day == nextDay }
        val updated = user.copy(
            coins = user.coins + reward.coins,
            dailyStreakDay = nextDay,
            lastClaimEpochDay = today,
        )
        viewModelScope.launch {
            dao.upsertAccount(updated.toEntity())
            dao.insertTx(
                WalletTxEntity(
                    title = "مكافأة الدخول اليومي — اليوم $nextDay",
                    details = reward.badge,
                    amountLabel = "+${reward.coins} كوينز",
                    isCredit = true,
                    createdAt = System.currentTimeMillis(),
                ),
            )
            _currentUser.value = updated
            _showDailyRewardDialog.value = false
            showSnack("تم استلام ${reward.coins} كوينز من مكافأة اليوم $nextDay 🎉")
        }
    }

    fun logout() {
        viewModelScope.launch {
            context.sonaPrefs.edit { prefs -> prefs.remove(KEY_ACTIVE_USER_ID) }
            _activeRoomId.value = null
            _isRoomMinimized.value = false
            _secondaryScreen.value = SecondaryScreen.None
            _currentTab.value = MainTab.HOME
            _currentUser.value = null
            _authStage.value = AuthStage.LOGIN
        }
    }

    private suspend fun persistActiveUserId(id: String) {
        context.sonaPrefs.edit { prefs -> prefs[KEY_ACTIVE_USER_ID] = id }
    }

    // --- NAVIGATION & THEME ---
    fun selectTab(tab: MainTab) {
        _secondaryScreen.value = SecondaryScreen.None
        _currentTab.value = tab
    }

    fun openSecondary(screen: SecondaryScreen) {
        if (screen is SecondaryScreen.ChatDetail) {
            _activeChatThreadId.value = screen.threadId
        }
        if (screen is SecondaryScreen.Notifications) {
            viewModelScope.launch { dao.markAllNotificationsRead() }
        }
        _secondaryScreen.value = screen
    }

    fun closeSecondary() {
        _secondaryScreen.value = SecondaryScreen.None
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        viewModelScope.launch {
            context.sonaPrefs.edit { prefs -> prefs[KEY_THEME_MODE] = mode.name }
        }
    }

    // --- MATCHING ---
    fun setMatchMode(mode: MatchMode) { _matchMode.value = mode }

    fun swipeCard(candidate: MatchCandidate, isLike: Boolean) {
        _swipedIds.update { it + candidate.id }
        if (isLike) {
            matchedCandidate.value = candidate
        }
    }

    fun resetSwipeDeck() { _swipedIds.value = emptySet() }
    fun dismissMatchDialog() { matchedCandidate.value = null }

    // --- VOICE ROOMS ---
    fun createRoom(title: String, category: String, maxMics: Int) {
        val user = _currentUser.value ?: return
        val newRoom = VoiceRoom(
            id = "room_${System.currentTimeMillis()}",
            title = title.trim().ifBlank { "غرفة ${user.displayName} الصوتية" },
            hostName = user.displayName,
            hostId = user.userId,
            hostAvatarRes = user.avatarRes,
            announcement = "مرحباً بالجميع! احترموا القوانين واستمتعوا بالوقت 💜",
            category = category,
            listenerCount = 1,
            maxMics = maxMics.coerceIn(8, 48),
            isPkActive = false,
            seats = SeedData.createSeats(maxMics.coerceIn(8, 48), user.displayName, user.userId, user.avatarRes),
        )
        _rooms.update { listOf(newRoom) + it }
        enterRoom(newRoom.id)
    }

    fun enterRoom(roomId: String) {
        _activeRoomId.value = roomId
        _isRoomMinimized.value = false
        val room = _rooms.value.firstOrNull { it.id == roomId }
        _roomChatLines.value = listOf(
            RoomChatLine("sys_1", "النظام", text = "أهلاً بك في ${room?.title ?: "الغرفة"}! يرجى الالتزام بقواعد الاحترام.", isSystem = true),
            RoomChatLine("sys_2", room?.hostName ?: "المضيف", "مضيف", "نورتوا جميعاً الروم، من يريد الصعود للمايك؟ ✨"),
        )
    }

    fun minimizeRoom() { _isRoomMinimized.value = true }
    fun restoreRoom() { _isRoomMinimized.value = false }
    fun leaveRoom() {
        _activeRoomId.value = null
        _isRoomMinimized.value = false
    }

    fun toggleMuteRoom() { _isRoomMuted.update { !it } }
    fun toggleMuteMic() { _isMicMuted.update { !it } }

    fun togglePkMode() {
        val roomId = _activeRoomId.value ?: return
        _rooms.update { list ->
            list.map { r ->
                if (r.id == roomId) {
                    val active = !r.isPkActive
                    appendRoomLine("النظام", null, if (active) "🔥 تم تفعيل وضع التحدي PK! الأحمر ضد الأزرق" else "تم إنهاء وضع التحدي PK", isSystem = true)
                    r.copy(isPkActive = active)
                } else r
            }
        }
    }

    fun updateRoomSettings(title: String, announcement: String, maxMics: Int) {
        val roomId = _activeRoomId.value ?: return
        val clamped = maxMics.coerceIn(8, 48)
        _rooms.update { list ->
            list.map { r ->
                if (r.id == roomId) {
                    val updatedSeats = if (clamped > r.seats.size) {
                        r.seats + (r.seats.size until clamped).map { idx ->
                            RoomMicSeat(seatIndex = idx, team = if (idx % 2 == 1) PkTeam.RED else PkTeam.BLUE)
                        }
                    } else {
                        r.seats.take(clamped)
                    }
                    r.copy(
                        title = title.trim().ifBlank { r.title },
                        announcement = announcement.trim().ifBlank { r.announcement },
                        maxMics = clamped,
                        seats = updatedSeats,
                    )
                } else r
            }
        }
        showSnack("تم تحديث إعدادات الغرفة ($clamped مايك)")
    }

    fun sendRoomMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val user = _currentUser.value
        appendRoomLine(
            sender = user?.displayName ?: "ضيف",
            badge = if (user?.isFounder == true) "مؤسس 👑" else user?.vipTier,
            text = trimmed,
        )
    }

    private fun appendRoomLine(sender: String, badge: String?, text: String, isGift: Boolean = false, isSystem: Boolean = false) {
        _roomChatLines.update {
            (it + RoomChatLine(UUID.randomUUID().toString(), sender, badge, text, isGift, isSystem)).takeLast(60)
        }
    }

    fun toggleMicSeat(seatIndex: Int) {
        val roomId = _activeRoomId.value ?: return
        val user = _currentUser.value ?: return
        _rooms.update { list ->
            list.map { room ->
                if (room.id != roomId) room
                else {
                    val seats = room.seats.map { s ->
                        when {
                            s.seatIndex == seatIndex && s.userId == null && !s.isLocked -> {
                                s.copy(userId = user.userId, userName = user.displayName, avatarRes = user.avatarRes, isSpeaking = true)
                            }
                            s.seatIndex == seatIndex && s.userId == user.userId -> {
                                s.copy(userId = null, userName = null, avatarRes = null, isSpeaking = false)
                            }
                            else -> s
                        }
                    }
                    room.copy(seats = seats)
                }
            }
        }
    }

    fun sendRoomGift(gift: GiftItem, targetSeatIndex: Int, quantity: Int) {
        val user = _currentUser.value ?: return
        val roomId = _activeRoomId.value ?: return
        val cost = gift.price * quantity
        if (!user.isFounder && user.coins < cost) {
            showSnack("رصيد الكوينزات غير كافٍ. يمكنك الشحن من المحفظة!")
            return
        }
        val room = _rooms.value.firstOrNull { it.id == roomId } ?: return
        val targetSeat = room.seats.firstOrNull { it.seatIndex == targetSeatIndex } ?: room.seats.first()
        val recipientName = targetSeat.userName ?: room.hostName
        val updatedUser = user.copy(
            coins = if (user.isFounder) user.coins else (user.coins - cost).coerceAtLeast(0L),
            contributionsCount = user.contributionsCount + 1,
        )
        viewModelScope.launch {
            dao.upsertAccount(updatedUser.toEntity())
            dao.insertTx(
                WalletTxEntity(
                    title = "هدية ${gift.name} ×$quantity",
                    details = "إلى $recipientName في ${room.title}",
                    amountLabel = if (user.isFounder) "∞ (مؤسس)" else "-$cost كوينز",
                    isCredit = false,
                    createdAt = System.currentTimeMillis(),
                ),
            )
            _currentUser.value = updatedUser
        }
        _rooms.update { list ->
            list.map { r ->
                if (r.id != roomId) r
                else {
                    val newSeats = r.seats.map { s ->
                        if (s.seatIndex == targetSeat.seatIndex) s.copy(coinsReceived = s.coinsReceived + cost) else s
                    }
                    val addRed = r.isPkActive && targetSeat.team == PkTeam.RED
                    val addBlue = r.isPkActive && targetSeat.team == PkTeam.BLUE
                    r.copy(
                        seats = newSeats,
                        boxSupportProgress = r.boxSupportProgress + cost,
                        redScore = if (addRed) r.redScore + cost else r.redScore,
                        blueScore = if (addBlue) r.blueScore + cost else r.blueScore,
                        redTopSupporter = if (addRed) user.displayName else r.redTopSupporter,
                        blueTopSupporter = if (addBlue) user.displayName else r.blueTopSupporter,
                    )
                }
            }
        }
        appendRoomLine(user.displayName, if (user.isFounder) "مؤسس 👑" else user.vipTier, "أرسل ${gift.emoji} ${gift.name} ×$quantity إلى $recipientName!", isGift = true)
        val banner = GiftBannerEvent(
            senderName = user.displayName,
            giftName = gift.name,
            giftEmoji = gift.emoji,
            recipientName = recipientName,
            quantity = quantity,
        )
        _giftBanner.value = banner
        viewModelScope.launch {
            delay(2800L)
            if (_giftBanner.value?.id == banner.id) _giftBanner.value = null
        }
    }

    fun claimRewardBox(level: RewardBoxLevel) {
        val user = _currentUser.value ?: return
        val room = activeRoom.value ?: return
        if (room.boxSupportProgress < level.requiredSupport) {
            showSnack("لم يكتمل الدعم المطلوب لفتح المستوى ${level.level} بعد")
            return
        }
        val bonus = level.level * 250L
        val updated = user.copy(coins = user.coins + bonus)
        viewModelScope.launch {
            dao.upsertAccount(updated.toEntity())
            _currentUser.value = updated
            showSnack("🎁 تم فتح صندوق المكافآت المستوى ${level.level} وحصلت على +$bonus كوينز!")
        }
    }

    // --- FEED ---
    fun setFeedFilter(filter: FeedFilter) { _feedFilter.value = filter }

    fun publishPost(content: String, imageUri: String?) {
        val user = _currentUser.value ?: return
        val text = content.trim()
        if (text.isEmpty() && imageUri == null) return
        viewModelScope.launch {
            dao.insertPost(
                FeedPostEntity(
                    authorId = user.userId,
                    authorName = user.displayName,
                    authorBadge = if (user.isFounder) "مؤسس التطبيق 👑" else user.vipTier,
                    authorAvatarRes = user.avatarRes,
                    content = text,
                    imageUri = imageUri,
                    likesCount = 1,
                    isLiked = true,
                    commentsCount = 0,
                    createdAt = System.currentTimeMillis(),
                ),
            )
            showSnack("تم نشر المنشور على الحائط ✨")
        }
    }

    fun toggleLikePost(post: FeedPostEntity) {
        viewModelScope.launch {
            val nextLiked = !post.isLiked
            val nextCount = (post.likesCount + if (nextLiked) 1 else -1).coerceAtLeast(0)
            dao.updatePostLike(post.id, nextCount, nextLiked)
        }
    }

    fun addCommentToPost(post: FeedPostEntity) {
        viewModelScope.launch {
            dao.incrementPostComment(post.id)
            showSnack("تمت إضافة تعليقك")
        }
    }

    // --- DIRECT MESSAGES ---
    fun sendDirectText(threadId: String, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            dao.insertMessage(
                ChatMessageEntity(
                    threadId = threadId,
                    senderName = user.displayName,
                    isMine = true,
                    text = trimmed,
                    messageType = "TEXT",
                    createdAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    fun sendDirectVoice(threadId: String, durationSec: Int) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            dao.insertMessage(
                ChatMessageEntity(
                    threadId = threadId,
                    senderName = user.displayName,
                    isMine = true,
                    text = "تسجيل صوتي",
                    messageType = "VOICE",
                    voiceDurationSec = durationSec.coerceAtLeast(1),
                    createdAt = System.currentTimeMillis(),
                ),
            )
            showSnack("تم إرسال التسجيل الصوتي 🎤")
        }
    }

    fun sendDirectGift(threadId: String, gift: GiftItem) {
        val user = _currentUser.value ?: return
        if (!user.isFounder && user.coins < gift.price) {
            showSnack("رصيد الكوينزات غير كافٍ لإرسال هذه الهدية")
            return
        }
        val updated = user.copy(
            coins = if (user.isFounder) user.coins else (user.coins - gift.price).coerceAtLeast(0L),
        )
        viewModelScope.launch {
            dao.upsertAccount(updated.toEntity())
            dao.insertMessage(
                ChatMessageEntity(
                    threadId = threadId,
                    senderName = user.displayName,
                    isMine = true,
                    text = "أرسلت لك ${gift.name} (${gift.price} كوينز)",
                    messageType = "GIFT",
                    giftEmoji = gift.emoji,
                    createdAt = System.currentTimeMillis(),
                ),
            )
            _currentUser.value = updated
            showSnack("تم إرسال ${gift.emoji} ${gift.name}!")
        }
    }

    // --- PROFILE INSPECTION ---
    fun inspectProfile(profile: PublicUserProfile) {
        _inspectedProfile.value = profile
    }

    fun inspectProfileFromCandidate(c: MatchCandidate) {
        _inspectedProfile.value = PublicUserProfile(
            userId = c.id.removePrefix("m_").uppercase(),
            displayName = c.name,
            avatarRes = c.avatarRes,
            genderLabel = c.gender.labelAr,
            age = c.age,
            city = c.city,
            bio = c.bio,
            hobbies = c.hobbies,
            vipBadge = c.vipBadge,
            isOnline = c.isOnline,
            followersCount = 2400 + (c.name.hashCode().and(0xFF) * 7),
            followingCount = 120 + (c.age * 3),
            giftsScore = 45_000L + (c.name.length * 6_500L),
        )
    }

    fun inspectProfileByName(
        userId: String?,
        name: String,
        fallbackAvatar: Int,
        fallbackBadge: String = "R2",
        roomSeatIndex: Int? = null,
        coinsScore: Long? = null,
    ) {
        val current = _currentUser.value
        if (current != null && (userId == current.userId || name == current.displayName)) {
            _inspectedProfile.value = PublicUserProfile(
                userId = current.userId,
                displayName = current.displayName,
                avatarRes = current.avatarRes,
                avatarUri = current.avatarUri,
                genderLabel = current.gender.labelAr,
                city = "سوناماتش",
                bio = current.bio.ifBlank { "عضو في سوناماتش ✨" },
                hobbies = current.hobbies,
                vipBadge = if (current.isFounder) "SR5" else current.vipTier,
                isFounder = current.isFounder,
                isOnline = true,
                followersCount = if (current.isFounder) 98_500 else 1_250,
                followingCount = 142,
                giftsScore = if (current.isFounder) 5_420_000L else (coinsScore ?: 12_000L),
                roomSeatIndex = roomSeatIndex,
            )
            return
        }
        val match = SeedData.matchCandidates.firstOrNull {
            it.name.contains(name.substringBefore(" ")) || name.contains(it.name.substringBefore(" "))
        }
        val isFounderPeer = userId == PasswordHasher.FOUNDER_ID || name == PasswordHasher.FOUNDER_USERNAME
        _inspectedProfile.value = PublicUserProfile(
            userId = userId?.takeIf { it.isNotBlank() } ?: match?.id?.uppercase() ?: "10${kotlin.math.abs(name.hashCode() % 899 + 100)}",
            displayName = match?.name ?: name,
            avatarRes = match?.avatarRes ?: fallbackAvatar,
            genderLabel = if (isFounderPeer) "ذكر" else (match?.gender?.labelAr ?: "عضو"),
            age = match?.age,
            city = match?.city ?: "سوناماتش",
            bio = if (isFounderPeer) "مؤسس تطبيق سوناماتش 👑 أهلاً بكم في عالم الصوت والمطابقة الساحر" else (match?.bio ?: "أهلاً بكم في حسابي على سوناماتش ✨"),
            hobbies = match?.hobbies ?: listOf("الدردشة الصوتية", "الموسيقى"),
            vipBadge = if (isFounderPeer) "SR5" else (match?.vipBadge ?: fallbackBadge),
            isFounder = isFounderPeer,
            isOnline = true,
            followersCount = if (isFounderPeer) 98_500 else (1_100 + kotlin.math.abs(name.hashCode() % 4_500)),
            followingCount = 85 + kotlin.math.abs(name.hashCode() % 180),
            giftsScore = coinsScore ?: (if (isFounderPeer) 5_420_000L else 18_500L + kotlin.math.abs(name.hashCode() % 90_000)),
            roomSeatIndex = roomSeatIndex,
        )
    }

    fun dismissInspectedProfile() { _inspectedProfile.value = null }

    fun toggleFollow(userId: String) {
        _followedUserIds.update { set ->
            if (userId in set) {
                showSnack("تم إلغاء المتابعة")
                set - userId
            } else {
                showSnack("تمت المتابعة بنجاح ✨")
                set + userId
            }
        }
    }

    fun requestRoomGiftForSeat(seatIndex: Int) {
        _pendingRoomGiftSeat.value = seatIndex
    }

    fun clearPendingRoomGiftSeat() {
        _pendingRoomGiftSeat.value = null
    }

    // --- ECONOMY ---
    fun purchaseCoinPackage(pkg: CoinPackage) {
        val user = _currentUser.value ?: return
        val total = pkg.coins + pkg.bonusCoins
        val updated = user.copy(coins = user.coins + total)
        viewModelScope.launch {
            dao.upsertAccount(updated.toEntity())
            dao.insertTx(
                WalletTxEntity(
                    title = "شحن باقة ${formatNumberCompact(pkg.coins)} كوينز",
                    details = "مكافأة +${pkg.bonusCoins} (${pkg.priceUsd})",
                    amountLabel = "+${formatNumberCompact(total)} كوينز",
                    isCredit = true,
                    createdAt = System.currentTimeMillis(),
                ),
            )
            _currentUser.value = updated
            showSnack("تمت إضافة ${formatNumberCompact(total)} كوينز إلى رصيدك! (وضع تجريبي)")
        }
    }

    fun convertDiamondsToCoins(amount: Long) {
        val user = _currentUser.value ?: return
        if (amount <= 0L || amount > user.diamonds) {
            showSnack("أدخل كمية ماسات صالحة ضمن رصيدك")
            return
        }
        // PRD Rule: 30% deduction upon conversion
        val fee = (amount * 0.30).roundToLong()
        val coinsReceived = (amount - fee).coerceAtLeast(0L)
        val updated = user.copy(
            diamonds = user.diamonds - amount,
            coins = user.coins + coinsReceived,
        )
        viewModelScope.launch {
            dao.upsertAccount(updated.toEntity())
            dao.insertTx(
                WalletTxEntity(
                    title = "تحويل ماسات لكوينزات (خصم 30%)",
                    details = "تم فك $amount ماسة • خصم $fee",
                    amountLabel = "+$coinsReceived كوينز",
                    isCredit = true,
                    createdAt = System.currentTimeMillis(),
                ),
            )
            _currentUser.value = updated
            showSnack("تم تحويل $amount ماسة إلى $coinsReceived كوينز (بعد خصم 30%)")
        }
    }

    fun requestDiamondWithdrawal(amount: Long, channel: String, accountInfo: String) {
        val user = _currentUser.value ?: return
        if (amount < 100L || amount > user.diamonds) {
            showSnack("الحد الأدنى للسحب 100 ماسة وضمن رصيدك المتاح")
            return
        }
        val updated = user.copy(diamonds = user.diamonds - amount)
        viewModelScope.launch {
            dao.upsertAccount(updated.toEntity())
            dao.insertTx(
                WalletTxEntity(
                    title = "طلب سحب نقدي عبر $channel",
                    details = accountInfo.ifBlank { "قيد مراجعة الإدارة" },
                    amountLabel = "-$amount ماسة",
                    isCredit = false,
                    createdAt = System.currentTimeMillis(),
                ),
            )
            _currentUser.value = updated
            showSnack("تم رفع طلب السحب ($amount ماسة) عبر $channel بنجاح")
        }
    }

    // --- AGENCIES ---
    fun submitAgencyRequest(agencyName: String, expectedHosts: Int, note: String) {
        val user = _currentUser.value ?: return
        if (agencyName.isBlank()) {
            showSnack("يرجى كتابة اسم الوكالة المقترح")
            return
        }
        val updatedUser = user.copy(agencyStatus = AgencyStatus.PENDING, agencyName = agencyName.trim())
        viewModelScope.launch {
            dao.upsertAccount(updatedUser.toEntity())
            dao.insertAgencyRequest(
                AgencyRequestEntity(
                    applicantId = user.userId,
                    applicantName = user.displayName,
                    agencyName = agencyName.trim(),
                    expectedHosts = expectedHosts.coerceAtLeast(1),
                    note = note.trim(),
                    status = AgencyStatus.PENDING.name,
                    createdAt = System.currentTimeMillis(),
                ),
            )
            _currentUser.value = updatedUser
            showSnack("تم إرسال طلب الوكالة للإدارة بنجاح — قيد المراجعة")
        }
    }

    fun reviewAgencyRequest(req: AgencyRequestEntity, approve: Boolean) {
        val newStatus = if (approve) AgencyStatus.APPROVED else AgencyStatus.REJECTED
        viewModelScope.launch {
            dao.updateAgencyStatus(req.id, newStatus.name)
            dao.getAccount(req.applicantId)?.let { acc ->
                dao.upsertAccount(acc.copy(agencyStatus = newStatus.name, agencyName = req.agencyName))
                if (_currentUser.value?.userId == req.applicantId) {
                    _currentUser.value = _currentUser.value?.copy(agencyStatus = newStatus, agencyName = req.agencyName)
                }
            }
            showSnack(if (approve) "تم اعتماد وكالة ${req.agencyName}" else "تم رفض طلب ${req.agencyName}")
        }
    }

    fun updateProfileQuick(bio: String, gender: Gender) {
        val user = _currentUser.value ?: return
        val updated = user.copy(bio = bio.trim(), gender = gender)
        viewModelScope.launch {
            dao.upsertAccount(updated.toEntity())
            _currentUser.value = updated
            showSnack("تم تحديث بيانات الحساب")
        }
    }

    private fun UserProfile.toEntity() = UserAccountEntity(
        userId = userId,
        username = username,
        displayName = displayName,
        gender = gender.name,
        birthDate = birthDate,
        bio = bio,
        hobbiesCsv = hobbies.joinToString(","),
        avatarRes = avatarRes,
        avatarUri = avatarUri,
        coins = coins,
        diamonds = diamonds,
        vipTier = vipTier,
        isFounder = isFounder,
        authProvider = authProvider.name,
        dailyStreakDay = dailyStreakDay,
        lastClaimEpochDay = lastClaimEpochDay,
        agencyStatus = agencyStatus.name,
        agencyName = agencyName,
        contributionsCount = contributionsCount,
    )

    private fun UserAccountEntity.toDomain() = UserProfile(
        userId = userId,
        username = username,
        displayName = displayName,
        gender = runCatching { Gender.valueOf(gender) }.getOrDefault(Gender.MALE),
        birthDate = birthDate,
        bio = bio,
        hobbies = hobbiesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() },
        avatarRes = avatarRes,
        avatarUri = avatarUri,
        coins = coins,
        diamonds = diamonds,
        vipTier = vipTier,
        isFounder = isFounder,
        authProvider = runCatching { AuthProvider.valueOf(authProvider) }.getOrDefault(AuthProvider.PHONE),
        dailyStreakDay = dailyStreakDay,
        lastClaimEpochDay = lastClaimEpochDay,
        agencyStatus = runCatching { AgencyStatus.valueOf(agencyStatus) }.getOrDefault(AgencyStatus.NONE),
        agencyName = agencyName,
        contributionsCount = contributionsCount,
    )
}
