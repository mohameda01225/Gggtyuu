package com.example.data

import com.example.R

enum class ThemeMode(val labelAr: String) {
    DARK("الوضع الداكن"),
    LIGHT("الوضع الفاتح"),
    SYSTEM("تلقائي (النظام)"),
}

enum class Gender(val labelAr: String) {
    MALE("ذكر"),
    FEMALE("أنثى"),
}

enum class AuthProvider(val labelAr: String) {
    GOOGLE("Google"),
    FACEBOOK("Facebook"),
    PHONE("رقم الهاتف"),
    FOUNDER("تسجيل الدخول عبر ID"),
}

enum class MainTab(val labelAr: String) {
    HOME("المطابقة"),
    ROOMS("الغرف"),
    MESSAGES("الرسائل"),
    FEED("الحائط"),
    ME("حسابي"),
}

enum class MatchMode(val labelAr: String, val subtitleAr: String) {
    TEXT_CHAT("محادثة نصية", "شاب وبنت مباشرة"),
    VOICE_CALL("مكالمة صوتية", "تعارف بالصوت"),
    VOICE_ROOMS("رومات صوتية", "جلسات جماعية"),
}

enum class RankingTab(val labelAr: String) {
    ACCOUNTS("أعلى الحسابات"),
    ROOMS("أعلى الرومات"),
    AGENCIES("الوكالات"),
    CP("ثنائي CP"),
}

enum class FeedFilter(val labelAr: String) {
    TOP("أبرز البوستات"),
    LATEST("أحدث البوستات"),
}

enum class GiftCategory(val labelAr: String) {
    NORMAL("عادي"),
    LUCKY("حظ"),
    EVENTS("فعاليات"),
    CP("CP"),
    ROOM_EXCLUSIVE("حصري الروم"),
}

enum class AgencyStatus(val labelAr: String) {
    NONE("غير مسجل"),
    PENDING("قيد المراجعة"),
    APPROVED("معتمدة"),
    REJECTED("مرفوضة"),
}

enum class PkTeam(val labelAr: String) {
    RED("الفريق الأحمر"),
    BLUE("الفريق الأزرق"),
}

data class UserProfile(
    val userId: String,
    val username: String,
    val displayName: String,
    val gender: Gender,
    val birthDate: String,
    val bio: String,
    val hobbies: List<String>,
    val avatarRes: Int = R.drawable.img_avatar_royal_host,
    val avatarUri: String? = null,
    val coins: Long = 5000,
    val diamonds: Long = 1200,
    val vipTier: String = "R1",
    val isFounder: Boolean = false,
    val authProvider: AuthProvider = AuthProvider.PHONE,
    val dailyStreakDay: Int = 0,
    val lastClaimEpochDay: Long = -1L,
    val agencyStatus: AgencyStatus = AgencyStatus.NONE,
    val agencyName: String = "",
    val contributionsCount: Int = 0,
)

data class MatchCandidate(
    val id: String,
    val name: String,
    val age: Int,
    val city: String,
    val gender: Gender,
    val bio: String,
    val hobbies: List<String>,
    val avatarRes: Int,
    val vipBadge: String,
    val isOnline: Boolean = true,
)

data class RoomMicSeat(
    val seatIndex: Int, // 0 = Royal throne (host), 1..47 = seats
    val userId: String? = null,
    val userName: String? = null,
    val avatarRes: Int? = null,
    val coinsReceived: Long = 0,
    val isMuted: Boolean = false,
    val isLocked: Boolean = false,
    val isSpeaking: Boolean = false,
    val team: PkTeam = if (seatIndex % 2 == 1) PkTeam.RED else PkTeam.BLUE,
)

data class VoiceRoom(
    val id: String,
    val title: String,
    val hostName: String,
    val hostId: String,
    val hostAvatarRes: Int,
    val announcement: String,
    val category: String,
    val listenerCount: Int,
    val maxMics: Int = 12,
    val isPkActive: Boolean = false,
    val redScore: Long = 0,
    val blueScore: Long = 0,
    val redTopSupporter: String = "سارة",
    val redTopAvatar: Int = R.drawable.img_avatar_female_1,
    val blueTopSupporter: String = "يوسف",
    val blueTopAvatar: Int = R.drawable.img_avatar_male_1,
    val boxSupportProgress: Long = 2400,
    val seats: List<RoomMicSeat> = emptyList(),
)

data class RoomChatLine(
    val id: String,
    val senderName: String,
    val senderBadge: String? = null,
    val text: String,
    val isGift: Boolean = false,
    val isSystem: Boolean = false,
)

data class GiftItem(
    val id: String,
    val name: String,
    val price: Long,
    val category: GiftCategory,
    val emoji: String,
    val tag: String = "",
)

data class RewardBoxLevel(
    val level: Int,
    val title: String,
    val requiredSupport: Long,
    val gifts: List<String>,
)

data class DailyReward(
    val day: Int,
    val title: String,
    val coins: Long,
    val badge: String,
    val emoji: String,
)

data class CoinPackage(
    val id: String,
    val coins: Long,
    val bonusCoins: Long,
    val priceUsd: String,
    val isPopular: Boolean = false,
)

data class RichLevelInfo(
    val code: String,
    val title: String,
    val isSuper: Boolean,
    val thresholdCoins: Long,
    val perk: String,
)

data class RankingEntry(
    val rank: Int,
    val title: String,
    val subtitle: String,
    val score: String,
    val avatarRes: Int,
    val badge: String,
)

data class ChatThreadSummary(
    val threadId: String,
    val peerName: String,
    val peerAvatarRes: Int,
    val isSupport: Boolean = false,
    val lastMessage: String,
    val timeLabel: String,
    val unreadCount: Int = 0,
)

data class PublicUserProfile(
    val userId: String,
    val displayName: String,
    val avatarRes: Int,
    val avatarUri: String? = null,
    val genderLabel: String = "غير محدد",
    val age: Int? = null,
    val city: String = "سوناماتش",
    val bio: String = "عضو نشط في عالم الصوت والمطابقة الساحر ✨",
    val hobbies: List<String> = emptyList(),
    val vipBadge: String = "R1",
    val isFounder: Boolean = false,
    val isOnline: Boolean = true,
    val followersCount: Int = 1280,
    val followingCount: Int = 142,
    val giftsScore: Long = 18_500,
    val roomSeatIndex: Int? = null,
)

