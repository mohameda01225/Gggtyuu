package com.example.data

import com.example.R

object SeedData {
    val allHobbies = listOf(
        "الموسيقى", "الدردشة الصوتية", "الألعاب", "السفر", "الشعر",
        "التصوير", "الأفلام", "الغناء", "التصميم", "الرياضة",
    )

    val dailyRewards = listOf(
        DailyReward(1, "اليوم 1", 200, "كوينز", "🪙"),
        DailyReward(2, "اليوم 2", 350, "كوينز", "✨"),
        DailyReward(3, "اليوم 3", 500, "إطار بنفسجي", "💜"),
        DailyReward(4, "اليوم 4", 750, "هدية حظ", "🍀"),
        DailyReward(5, "اليوم 5", 1000, "كوينز", "🎁"),
        DailyReward(6, "اليوم 6", 1500, "تذكرة روم", "👑"),
        DailyReward(7, "اليوم 7", 3000, "الصندوق الملكي", "💎"),
    )

    val globalTickerMessages = listOf(
        "👑 أرسل الادي [00000] تاج الأسطورة في غرفة ليالي البنفسج!",
        "💎 حققت سارة مستوى الأغنياء R6 — ألف مبروك!",
        "💞 ارتبط كريم وليلى بخاتم CP الماسي في روم النجوم!",
        "🔥 فوز الفريق الأحمر في تحدي PK الكبير بـ 124,500 نقطة!",
        "🚀 وكالة سوناماتش الملكية تتصدر ترتيب الأسبوع!",
        "🎁 فتح صندوق المكافآت المستوى 4 في غرفة صوت القمر!",
    )

    val giftCatalog = listOf(
        // عادي
        GiftItem("g_rose", "وردة بنفسجية", 50, GiftCategory.NORMAL, "🌹"),
        GiftItem("g_heart", "قلب متوهج", 100, GiftCategory.NORMAL, "💜"),
        GiftItem("g_coffee", "فنجان مزاج", 150, GiftCategory.NORMAL, "☕"),
        GiftItem("g_mic", "مايك ذهبي", 300, GiftCategory.NORMAL, "🎤"),
        // حظ
        GiftItem("g_clover", "ورقة حظ", 200, GiftCategory.LUCKY, "🍀", "x500"),
        GiftItem("g_dice", "نرد الماس", 500, GiftCategory.LUCKY, "🎲", "x100"),
        GiftItem("g_star", "شهاب سحري", 1000, GiftCategory.LUCKY, "🌠", "مضاعف"),
        GiftItem("g_chest", "صندوق الحظ", 2000, GiftCategory.LUCKY, "🎁", "نادر"),
        // فعاليات
        GiftItem("g_crown", "تاج الفعالية", 1500, GiftCategory.EVENTS, "👑", "موسمي"),
        GiftItem("g_fire", "قلب النار", 2500, GiftCategory.EVENTS, "🔥", "جديد"),
        GiftItem("g_lantern", "فانوس القمر", 800, GiftCategory.EVENTS, "🏮", "خاص"),
        GiftItem("g_rocket", "صاروخ الحفل", 5000, GiftCategory.EVENTS, "🚀", "مميز"),
        // CP
        GiftItem("g_ring", "خاتم CP", 1200, GiftCategory.CP, "💍", "ارتباط"),
        GiftItem("g_wings", "أجنحة العشق", 3000, GiftCategory.CP, "🪽", "ثنائي"),
        GiftItem("g_castle", "قصر الأحلام", 9999, GiftCategory.CP, "🏰", "ملكي"),
        GiftItem("g_lock", "قفل القلوب", 600, GiftCategory.CP, "🔐", "رومانسي"),
        // حصري الروم
        GiftItem("g_throne", "العرش البنفسجي", 7500, GiftCategory.ROOM_EXCLUSIVE, "🪑", "حصري"),
        GiftItem("g_harp", "قيثارة السحر", 4000, GiftCategory.ROOM_EXCLUSIVE, "🎵", "حصري"),
        GiftItem("g_car", "مركبة الدخول", 12000, GiftCategory.ROOM_EXCLUSIVE, "🏎️", "VIP"),
        GiftItem("g_lion", "أسد الفخامة", 15000, GiftCategory.ROOM_EXCLUSIVE, "🦁", "أسطوري"),
    )

    val rewardBoxLevels = listOf(
        RewardBoxLevel(1, "المستوى 1 — بداية الحماس", 2000, listOf("🌹 وردة", "🪙 200", "✨ إطار يوم", "🎤 ملصق")),
        RewardBoxLevel(2, "المستوى 2 — تألق الروم", 6000, listOf("🍀 حظ", "🪙 600", "💜 شارة", "🎵 مؤثر صوت")),
        RewardBoxLevel(3, "المستوى 3 — دعم الكبار", 15000, listOf("👑 تاج", "🪙 1,800", "🔥 دخولية", "💎 50 ماسة")),
        RewardBoxLevel(4, "المستوى 4 — الخزينة الملكية", 30000, listOf("🏰 قصر", "🪙 5,000", "🦁 أسطورة", "💎 250 ماسة")),
    )

    val coinPackages = listOf(
        CoinPackage("p1", 1000, 100, "$0.99"),
        CoinPackage("p2", 5000, 750, "$4.99", isPopular = true),
        CoinPackage("p3", 12000, 2000, "$9.99"),
        CoinPackage("p4", 30000, 6000, "$24.99"),
        CoinPackage("p5", 70000, 15000, "$49.99"),
        CoinPackage("p6", 150000, 40000, "$99.99"),
    )

    val richLevels: List<RichLevelInfo> = listOf(
        RichLevelInfo("R1", "عضو واعد", false, 1_000, "شارة R1 بنفسجية"),
        RichLevelInfo("R2", "داعم نشط", false, 5_000, "إطار دردشة مميز"),
        RichLevelInfo("R3", "نجم الحفل", false, 15_000, "أولوية طلب المايك"),
        RichLevelInfo("R4", "فارس الليل", false, 35_000, "مؤثر دخول صوتي"),
        RichLevelInfo("R5", "سيد القاعة", false, 70_000, "لون اسم ذهبي"),
        RichLevelInfo("R6", "أرستقراطي", false, 120_000, "مركبة فضية للغرف"),
        RichLevelInfo("R7", "أمير الدعم", false, 200_000, "رسالة شريط عالمية"),
        RichLevelInfo("R8", "قمة الأغنياء", false, 350_000, "شارة متحركة + هدايا حصرية"),
        RichLevelInfo("SR1", "النخبة الكبرى I", true, 600_000, "دخولية القصر البنفسجي"),
        RichLevelInfo("SR2", "النخبة الكبرى II", true, 1_000_000, "تاج ناري متحرك"),
        RichLevelInfo("SR3", "أسطورة القاعة III", true, 1_800_000, "حماية الغرفة + ID مميز"),
        RichLevelInfo("SR4", "سلطان الصوت IV", true, 3_000_000, "مدير حساب خاص + مكافأة أسبوعية"),
        RichLevelInfo("SR5", "مقام المؤسسين V", true, 5_000_000, "أعلى مرتبة ملكية وإعلانات دائمة"),
    )

    val matchCandidates = listOf(
        MatchCandidate("m_f1", "سارة المنصور", 23, "الرياض", Gender.FEMALE, "أحب الغناء والسهرات الصوتية الهادئة", listOf("الغناء", "الموسيقى", "السفر"), R.drawable.img_avatar_female_1, "R4"),
        MatchCandidate("m_f2", "ريم العلي", 25, "دبي", Gender.FEMALE, "مهتمة بالشعر والمحادثات العميقة", listOf("الشعر", "التصوير", "الأفلام"), R.drawable.img_avatar_female_1, "R6"),
        MatchCandidate("m_f3", "ليلى حسن", 22, "القاهرة", Gender.FEMALE, "نلعب معاً في رومات سوناماتش كل مساء", listOf("الألعاب", "الدردشة الصوتية"), R.drawable.img_avatar_female_1, "R3"),
        MatchCandidate("m_f4", "نور الهدى", 24, "عمّان", Gender.FEMALE, "أبحث عن شريك صوتي رائع للدردشة والمزاح", listOf("الموسيقى", "التصميم"), R.drawable.img_avatar_female_1, "R5"),
        MatchCandidate("m_m1", "يوسف الخالدي", 26, "جدة", Gender.MALE, "مضيف غرف طربية وعاشق للموسيقى الكلاسيكية", listOf("الموسيقى", "السفر", "الشعر"), R.drawable.img_avatar_male_1, "R5"),
        MatchCandidate("m_m2", "عمر الشريف", 28, "الإسكندرية", Gender.MALE, "أهلاً بكم في عالم التحديات الصوتية والـ PK", listOf("الألعاب", "الرياضة", "الأفلام"), R.drawable.img_avatar_male_1, "R7"),
        MatchCandidate("m_m3", "كريم ناصر", 24, "الكويت", Gender.MALE, "مصمم وأحب التعرف على أصدقاء جدد بالصوت", listOf("التصميم", "التصوير"), R.drawable.img_avatar_male_1, "R4"),
        MatchCandidate("m_m4", "طارق زياد", 27, "الدوحة", Gender.MALE, "جلسات سمر ومسابقات ليلية ممتعة", listOf("الدردشة الصوتية", "الغناء"), R.drawable.img_avatar_male_1, "SR1"),
    )

    fun createSeats(maxMics: Int, hostName: String, hostId: String, hostAvatar: Int): List<RoomMicSeat> {
        val sampleGuests = listOf(
            Triple("g1", "سارة", R.drawable.img_avatar_female_1),
            Triple("g2", "يوسف", R.drawable.img_avatar_male_1),
            Triple("g3", "ريم", R.drawable.img_avatar_female_1),
            Triple("g4", "كريم", R.drawable.img_avatar_male_1),
            Triple("g5", "ليلى", R.drawable.img_avatar_female_1),
            Triple("g6", "طارق", R.drawable.img_avatar_male_1),
        )
        return (0 until maxMics).map { index ->
            when {
                index == 0 -> RoomMicSeat(
                    seatIndex = 0,
                    userId = hostId,
                    userName = hostName,
                    avatarRes = hostAvatar,
                    coinsReceived = 18_500,
                    isSpeaking = true,
                    team = PkTeam.RED,
                )
                index in 1..6 && index < maxMics -> {
                    val g = sampleGuests[index - 1]
                    RoomMicSeat(
                        seatIndex = index,
                        userId = g.first,
                        userName = g.second,
                        avatarRes = g.third,
                        coinsReceived = (1200L * (7 - index)),
                        isSpeaking = index == 1 || index == 2,
                        team = if (index % 2 == 1) PkTeam.RED else PkTeam.BLUE,
                    )
                }
                else -> RoomMicSeat(
                    seatIndex = index,
                    team = if (index % 2 == 1) PkTeam.RED else PkTeam.BLUE,
                )
            }
        }
    }

    val initialRooms = listOf(
        VoiceRoom(
            id = "room_1",
            title = "ليالي البنفسج الملكية 👑",
            hostName = "الادي",
            hostId = PasswordHasher.FOUNDER_ID,
            hostAvatarRes = R.drawable.img_avatar_royal_host,
            announcement = "أهلاً بكم في الغرفة الرسمية لمؤسس سوناماتش — تحدي PK الليلة مفتوح!",
            category = "ملكي",
            listenerCount = 342,
            maxMics = 12,
            isPkActive = true,
            redScore = 28_400,
            blueScore = 21_900,
            redTopSupporter = "سارة",
            blueTopSupporter = "يوسف",
            boxSupportProgress = 8_500,
            seats = createSeats(12, "الادي", PasswordHasher.FOUNDER_ID, R.drawable.img_avatar_royal_host),
        ),
        VoiceRoom(
            id = "room_2",
            title = "سهرة طرب وموسيقى حية 🎵",
            hostName = "يوسف الخالدي",
            hostId = "10204",
            hostAvatarRes = R.drawable.img_avatar_male_1,
            announcement = "اطلب أغنيتك المفضلة واصعد المايك الآن",
            category = "طرب",
            listenerCount = 186,
            maxMics = 16,
            isPkActive = false,
            boxSupportProgress = 3_200,
            seats = createSeats(16, "يوسف", "10204", R.drawable.img_avatar_male_1),
        ),
        VoiceRoom(
            id = "room_3",
            title = "ملتقى الأصدقاء الكبير (48 مايك)",
            hostName = "سارة المنصور",
            hostId = "10588",
            hostAvatarRes = R.drawable.img_avatar_female_1,
            announcement = "أكبر تجمع مفتوح حتى 48 مايك للتعارف والفعاليات!",
            category = "فعاليات",
            listenerCount = 524,
            maxMics = 48,
            isPkActive = true,
            redScore = 41_200,
            blueScore = 44_600,
            redTopSupporter = "ليلى",
            blueTopSupporter = "عمر",
            boxSupportProgress = 18_400,
            seats = createSeats(48, "سارة", "10588", R.drawable.img_avatar_female_1),
        ),
        VoiceRoom(
            id = "room_4",
            title = "دردشة هادئة وشعر 💜",
            hostName = "ريم العلي",
            hostId = "10891",
            hostAvatarRes = R.drawable.img_avatar_female_1,
            announcement = "أمسية هادئة لمحبي القصائد والخواطر",
            category = "دردشة",
            listenerCount = 98,
            maxMics = 8,
            isPkActive = false,
            boxSupportProgress = 1_450,
            seats = createSeats(8, "ريم", "10891", R.drawable.img_avatar_female_1),
        ),
    )

    val rankingData: Map<RankingTab, List<RankingEntry>> = mapOf(
        RankingTab.ACCOUNTS to listOf(
            RankingEntry(1, "الادي", "ID: 00000 • مؤسس التطبيق", "5,420,000", R.drawable.img_avatar_royal_host, "SR5"),
            RankingEntry(2, "عمر الشريف", "داعم ذهبي", "2,180,500", R.drawable.img_avatar_male_1, "SR2"),
            RankingEntry(3, "ريم العلي", "ملكة الجاذبية", "1,640,200", R.drawable.img_avatar_female_1, "R8"),
            RankingEntry(4, "سارة المنصور", "نجمة الرومات", "980,000", R.drawable.img_avatar_female_1, "R6"),
            RankingEntry(5, "يوسف الخالدي", "فارس الطرب", "720,400", R.drawable.img_avatar_male_1, "R5"),
        ),
        RankingTab.ROOMS to listOf(
            RankingEntry(1, "ليالي البنفسج الملكية", "بقيادة الادي", "1,290,000", R.drawable.img_avatar_royal_host, "TOP 1"),
            RankingEntry(2, "ملتقى الأصدقاء الكبير", "48 مايك نشط", "845,000", R.drawable.img_avatar_female_1, "TOP 2"),
            RankingEntry(3, "سهرة طرب وموسيقى", "يوسف الخالدي", "612,000", R.drawable.img_avatar_male_1, "TOP 3"),
            RankingEntry(4, "دردشة هادئة وشعر", "ريم العلي", "320,500", R.drawable.img_avatar_female_1, "HOT"),
        ),
        RankingTab.AGENCIES to listOf(
            RankingEntry(1, "وكالة سوناماتش الملكية", "142 مضيف نشط", "3,850,000", R.drawable.img_avatar_royal_host, "معتمدة"),
            RankingEntry(2, "وكالة النجوم الذهبية", "88 مضيف نشط", "2,410,000", R.drawable.img_avatar_male_1, "معتمدة"),
            RankingEntry(3, "وكالة صوت القمر", "64 مضيف نشط", "1,790,000", R.drawable.img_avatar_female_1, "معتمدة"),
        ),
        RankingTab.CP to listOf(
            RankingEntry(1, "كريم ❤️ ليلى", "خاتم القصر الماسي", "680,000", R.drawable.img_avatar_female_1, "CP LV.9"),
            RankingEntry(2, "يوسف ❤️ سارة", "أجنحة العشق", "495,000", R.drawable.img_avatar_male_1, "CP LV.7"),
            RankingEntry(3, "طارق ❤️ ريم", "خاتم البنفسج", "310,000", R.drawable.img_avatar_female_1, "CP LV.5"),
        ),
    )

    val chatThreads = listOf(
        ChatThreadSummary("support_team", "خدمة عملاء سوناماتش", R.drawable.img_avatar_royal_host, isSupport = true, "أهلاً بك! كيف يمكننا مساعدتك اليوم؟", "الآن", 1),
        ChatThreadSummary("dm_sara", "سارة المنصور", R.drawable.img_avatar_female_1, false, "متى تفتحون روم الليلة؟", "منذ 5 د", 2),
        ChatThreadSummary("dm_youssef", "يوسف الخالدي", R.drawable.img_avatar_male_1, false, "تحدي PK القادم سيكون نار 🔥", "منذ 18 د", 0),
        ChatThreadSummary("dm_reem", "ريم العلي", R.drawable.img_avatar_female_1, false, "شكراً على الهدية البنفسجية 💜", "أمس", 0),
    )

    fun seedPosts(): List<FeedPostEntity> = listOf(
        FeedPostEntity(
            authorId = PasswordHasher.FOUNDER_ID,
            authorName = "الادي",
            authorBadge = "مؤسس التطبيق 👑",
            authorAvatarRes = R.drawable.img_avatar_royal_host,
            content = "مرحباً بالجميع في سوناماتش ✨ أطلقنا اليوم تحديث الغرف الصوتية حتى 48 مايك ونظام تحديات PK الجديد! شاركونا آراءكم.",
            imageUri = null,
            likesCount = 1284,
            isLiked = true,
            commentsCount = 96,
            createdAt = System.currentTimeMillis() - 1000L * 60 * 30,
        ),
        FeedPostEntity(
            authorId = "10588",
            authorName = "سارة المنصور",
            authorBadge = "R4",
            authorAvatarRes = R.drawable.img_avatar_female_1,
            content = "أجمل سهرة طرب الليلة في غرفة ليالي البنفسج! شكراً لكل الداعمين والأصدقاء الرائعين 💜🎤",
            imageUri = null,
            likesCount = 642,
            isLiked = false,
            commentsCount = 41,
            createdAt = System.currentTimeMillis() - 1000L * 60 * 120,
        ),
        FeedPostEntity(
            authorId = "10204",
            authorName = "يوسف الخالدي",
            authorBadge = "R5",
            authorAvatarRes = R.drawable.img_avatar_male_1,
            content = "من مستعد لتحدي الفريق الأزرق الليلة؟ الفائز يفتح صندوق المكافآت المستوى الرابع 🎁🔥",
            imageUri = null,
            likesCount = 418,
            isLiked = false,
            commentsCount = 27,
            createdAt = System.currentTimeMillis() - 1000L * 60 * 240,
        ),
    )

    fun seedMessages(): List<ChatMessageEntity> = listOf(
        ChatMessageEntity(
            threadId = "support_team",
            senderName = "خدمة العملاء",
            isMine = false,
            text = "مرحباً بك في الدعم الرسمي لتطبيق سوناماتش! فريقنا متاح على مدار الساعة لطلبات الشحن، السحب، والوكالات.",
            messageType = "TEXT",
            createdAt = System.currentTimeMillis() - 600_000L,
        ),
        ChatMessageEntity(
            threadId = "dm_sara",
            senderName = "سارة المنصور",
            isMine = false,
            text = "أهلاً! غرفة الليلة كانت رائعة جداً، متى التحدي القادم؟",
            messageType = "TEXT",
            createdAt = System.currentTimeMillis() - 300_000L,
        ),
        ChatMessageEntity(
            threadId = "dm_youssef",
            senderName = "يوسف الخالدي",
            isMine = false,
            text = "رسالة صوتية",
            messageType = "VOICE",
            voiceDurationSec = 7,
            createdAt = System.currentTimeMillis() - 1_200_000L,
        ),
        ChatMessageEntity(
            threadId = "dm_reem",
            senderName = "ريم العلي",
            isMine = false,
            text = "شكراً لك على الهدية اللطيفة 💜",
            messageType = "GIFT",
            giftEmoji = "🌹",
            createdAt = System.currentTimeMillis() - 86_400_000L,
        ),
    )

    fun seedNotifications(): List<NotificationEntity> = listOf(
        NotificationEntity(
            title = "مرحباً بك في سوناماتش 🎉",
            body = "لا تنس استلام مكافأة الدخول اليومي لمدة 7 أيام من الشاشة الرئيسية.",
            timeLabel = "الآن",
            isUnread = true,
            createdAt = System.currentTimeMillis(),
        ),
        NotificationEntity(
            title = "تحديث نظام الـ PK",
            body = "أصبح بإمكانك رؤية أفضل داعم تحت كل فريق ومضاعفة نقاط التحدي!",
            timeLabel = "منذ ساعة",
            isUnread = true,
            createdAt = System.currentTimeMillis() - 3_600_000L,
        ),
        NotificationEntity(
            title = "ميزة الماسات",
            body = "تحويل الماسات إلى كوينزات متاح فوراً مع خصم 30% رسوم تحويل.",
            timeLabel = "أمس",
            isUnread = false,
            createdAt = System.currentTimeMillis() - 86_400_000L,
        ),
    )

    fun seedAgencyRequests(): List<AgencyRequestEntity> = listOf(
        AgencyRequestEntity(
            applicantId = "10588",
            applicantName = "سارة المنصور",
            agencyName = "وكالة ليالي الماس",
            expectedHosts = 25,
            note = "لدينا فريق من المضيفات النشطات في الغرف الصوتية.",
            status = AgencyStatus.PENDING.name,
            createdAt = System.currentTimeMillis() - 7_200_000L,
        ),
        AgencyRequestEntity(
            applicantId = "10204",
            applicantName = "يوسف الخالدي",
            agencyName = "وكالة طرب بلس",
            expectedHosts = 18,
            note = "متخصصون في سهرات الغناء والمسابقات الصوتية.",
            status = AgencyStatus.APPROVED.name,
            createdAt = System.currentTimeMillis() - 172_800_000L,
        ),
    )
}
