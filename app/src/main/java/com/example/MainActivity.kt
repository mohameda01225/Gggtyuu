package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.AuthStage
import com.example.ui.SecondaryScreen
import com.example.ui.SonaViewModel
import com.example.ui.components.MagicalVioletBackground
import com.example.ui.components.PublicUserProfileSheet
import com.example.ui.screens.*
import com.example.ui.theme.LocalSonaColors
import com.example.ui.theme.SonaMatchTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: SonaViewModel = viewModel()
            val themeMode by vm.themeMode.collectAsStateWithLifecycle()
            val darkTheme = when (themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            // Force native Arabic RTL layout direction across the entire app
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                SonaMatchTheme(darkTheme = darkTheme) {
                    SonaMatchRoot(vm = vm)
                }
            }
        }
    }
}

@Composable
private fun SonaMatchRoot(vm: SonaViewModel) {
    val authStage by vm.authStage.collectAsStateWithLifecycle()
    val currentUser by vm.currentUser.collectAsStateWithLifecycle()
    val authError by vm.authError.collectAsStateWithLifecycle()
    val showDailyDialog by vm.showDailyRewardDialog.collectAsStateWithLifecycle()
    val currentTab by vm.currentTab.collectAsStateWithLifecycle()
    val secondary by vm.secondaryScreen.collectAsStateWithLifecycle()
    val snackbarMsg by vm.snackbarMessage.collectAsStateWithLifecycle()

    val matchMode by vm.matchMode.collectAsStateWithLifecycle()
    val matchDeck by vm.matchDeck.collectAsStateWithLifecycle()
    val matchedCandidate by vm.matchedCandidate.collectAsStateWithLifecycle()

    val rooms by vm.rooms.collectAsStateWithLifecycle()
    val activeRoom by vm.activeRoom.collectAsStateWithLifecycle()
    val isRoomMinimized by vm.isRoomMinimized.collectAsStateWithLifecycle()
    val isRoomMuted by vm.isRoomMuted.collectAsStateWithLifecycle()
    val isMicMuted by vm.isMicMuted.collectAsStateWithLifecycle()
    val roomChatLines by vm.roomChatLines.collectAsStateWithLifecycle()
    val tickerMessage by vm.tickerMessage.collectAsStateWithLifecycle()
    val giftBanner by vm.giftBanner.collectAsStateWithLifecycle()

    val feedFilter by vm.feedFilter.collectAsStateWithLifecycle()
    val feedPosts by vm.feedPosts.collectAsStateWithLifecycle()
    val chatMessages by vm.chatMessages.collectAsStateWithLifecycle()
    val notifications by vm.notifications.collectAsStateWithLifecycle()
    val unreadNotifications by vm.unreadNotificationCount.collectAsStateWithLifecycle()
    val transactions by vm.transactions.collectAsStateWithLifecycle()
    val agencyRequests by vm.agencyRequests.collectAsStateWithLifecycle()
    val themeMode by vm.themeMode.collectAsStateWithLifecycle()
    val inspectedProfile by vm.inspectedProfile.collectAsStateWithLifecycle()
    val followedUserIds by vm.followedUserIds.collectAsStateWithLifecycle()
    val pendingRoomGiftSeat by vm.pendingRoomGiftSeat.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMsg) {
        snackbarMsg?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearSnackbar()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (authStage) {
            AuthStage.LOGIN -> LoginScreen(
                errorText = authError,
                onClearError = vm::clearAuthError,
                onGoogleLogin = { vm.loginWithProvider(AuthProvider.GOOGLE) },
                onFacebookLogin = { vm.loginWithProvider(AuthProvider.FACEBOOK) },
                onPhoneLogin = { phone -> vm.loginWithProvider(AuthProvider.PHONE, phone) },
                onFounderLogin = vm::loginAsFounder,
            )

            AuthStage.PROFILE_SETUP -> ProfileSetupScreen(
                provider = currentUser?.authProvider ?: AuthProvider.PHONE,
                onSave = vm::completeProfileSetup,
            )

            AuthStage.MAIN -> {
                val user = currentUser
                if (activeRoom != null && !isRoomMinimized) {
                    VoiceRoomScreen(
                        room = activeRoom!!,
                        userCoins = user?.coins ?: 0,
                        isFounder = user?.isFounder == true,
                        pendingGiftSeat = pendingRoomGiftSeat,
                        tickerMessage = tickerMessage,
                        chatLines = roomChatLines,
                        giftBanner = giftBanner,
                        isRoomMuted = isRoomMuted,
                        isMicMuted = isMicMuted,
                        onMinimize = vm::minimizeRoom,
                        onLeave = vm::leaveRoom,
                        onToggleMuteRoom = vm::toggleMuteRoom,
                        onToggleMuteMic = vm::toggleMuteMic,
                        onTogglePk = vm::togglePkMode,
                        onUpdateSettings = vm::updateRoomSettings,
                        onToggleMicSeat = vm::toggleMicSeat,
                        onSendChat = vm::sendRoomMessage,
                        onSendGift = vm::sendRoomGift,
                        onClaimBox = vm::claimRewardBox,
                        onOpenPrivateThread = { tid -> vm.openSecondary(SecondaryScreen.ChatDetail(tid)) },
                        onInspectSeat = { seat ->
                            vm.inspectProfileByName(
                                userId = seat.userId,
                                name = seat.userName ?: activeRoom!!.hostName,
                                fallbackAvatar = seat.avatarRes ?: activeRoom!!.hostAvatarRes,
                                fallbackBadge = if (seat.seatIndex == 0) "مضيف 👑" else "R3",
                                roomSeatIndex = seat.seatIndex,
                                coinsScore = seat.coinsReceived,
                            )
                        },
                        onInspectSupporter = { name, avatar ->
                            vm.inspectProfileByName(
                                userId = null,
                                name = name,
                                fallbackAvatar = avatar,
                                fallbackBadge = "R5",
                            )
                        },
                        onConsumePendingGiftSeat = vm::clearPendingRoomGiftSeat,
                    )
                } else if (secondary != SecondaryScreen.None && user != null) {
                    BackHandler { vm.closeSecondary() }
                    when (val screen = secondary) {
                        SecondaryScreen.Rankings -> RankingsScreen(
                            onBack = vm::closeSecondary,
                            onInspectEntry = { entry ->
                                vm.inspectProfileByName(
                                    userId = null,
                                    name = entry.title.substringBefore(" ❤️"),
                                    fallbackAvatar = entry.avatarRes,
                                    fallbackBadge = entry.badge,
                                )
                            },
                        )
                        is SecondaryScreen.ChatDetail -> ChatDetailScreen(
                            threadId = screen.threadId,
                            messages = chatMessages,
                            userCoins = user.coins,
                            isFounder = user.isFounder,
                            onBack = vm::closeSecondary,
                            onSendText = { vm.sendDirectText(screen.threadId, it) },
                            onSendVoice = { vm.sendDirectVoice(screen.threadId, it) },
                            onSendGift = { vm.sendDirectGift(screen.threadId, it) },
                            onInspectPeer = { peer ->
                                vm.inspectProfileByName(
                                    userId = if (peer.isSupport) "SUPPORT" else null,
                                    name = peer.peerName,
                                    fallbackAvatar = peer.peerAvatarRes,
                                    fallbackBadge = if (peer.isSupport) "رسمي ✓" else "R4",
                                )
                            },
                        )
                        SecondaryScreen.Notifications -> NotificationsScreen(
                            notifications = notifications,
                            onBack = vm::closeSecondary,
                        )
                        SecondaryScreen.Profile -> ProfileDetailScreen(
                            user = user,
                            myPosts = feedPosts.filter { it.authorId == user.userId },
                            onBack = vm::closeSecondary,
                            onUpdateQuick = vm::updateProfileQuick,
                        )
                        SecondaryScreen.CoinsStore -> CoinsStoreScreen(
                            coins = user.coins,
                            isFounder = user.isFounder,
                            transactions = transactions,
                            onBack = vm::closeSecondary,
                            onBuyPackage = vm::purchaseCoinPackage,
                        )
                        SecondaryScreen.DiamondsWallet -> DiamondsWalletScreen(
                            diamonds = user.diamonds,
                            onBack = vm::closeSecondary,
                            onConvertToCoins = vm::convertDiamondsToCoins,
                            onRequestWithdrawal = vm::requestDiamondWithdrawal,
                        )
                        SecondaryScreen.RichClub -> RichClubScreen(
                            currentTier = user.vipTier,
                            onBack = vm::closeSecondary,
                        )
                        SecondaryScreen.Agencies -> AgenciesScreen(
                            user = user,
                            requests = agencyRequests,
                            onBack = vm::closeSecondary,
                            onSubmitRequest = vm::submitAgencyRequest,
                            onReviewRequest = vm::reviewAgencyRequest,
                            onInspectApplicant = { req ->
                                vm.inspectProfileByName(
                                    userId = req.applicantId,
                                    name = req.applicantName,
                                    fallbackAvatar = R.drawable.img_avatar_female_1,
                                    fallbackBadge = "مقدم وكالة",
                                )
                            },
                        )
                        SecondaryScreen.Settings -> SettingsScreen(
                            themeMode = themeMode,
                            onSetThemeMode = vm::setThemeMode,
                            onBack = vm::closeSecondary,
                            onLogout = vm::logout,
                        )
                        SecondaryScreen.None -> Unit
                    }
                } else {
                    val sona = LocalSonaColors.current
                    Scaffold(
                        containerColor = androidx.compose.ui.graphics.Color.Transparent,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        contentWindowInsets = WindowInsets.safeDrawing,
                        bottomBar = {
                            NavigationBar(
                                containerColor = sona.navBarBg,
                                windowInsets = WindowInsets.navigationBars,
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    val icon = when (tab) {
                                        MainTab.HOME -> if (selected) Icons.Rounded.Style else Icons.Outlined.Style
                                        MainTab.ROOMS -> if (selected) Icons.Rounded.GraphicEq else Icons.Outlined.GraphicEq
                                        MainTab.MESSAGES -> if (selected) Icons.Rounded.ChatBubble else Icons.Outlined.ChatBubbleOutline
                                        MainTab.FEED -> if (selected) Icons.Rounded.DynamicFeed else Icons.Outlined.DynamicFeed
                                        MainTab.ME -> if (selected) Icons.Rounded.Person else Icons.Outlined.PersonOutline
                                    }
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { vm.selectTab(tab) },
                                        icon = { Icon(icon, contentDescription = tab.labelAr) },
                                        label = { Text(tab.labelAr) },
                                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                                    )
                                }
                            }
                        },
                    ) { innerPadding ->
                        MagicalVioletBackground {
                            Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                                when (currentTab) {
                                    MainTab.HOME -> MatchingScreen(
                                        user = user,
                                        matchMode = matchMode,
                                        deck = matchDeck,
                                        matchedCandidate = matchedCandidate,
                                        onSelectMode = vm::setMatchMode,
                                        onSwipe = vm::swipeCard,
                                        onResetDeck = vm::resetSwipeDeck,
                                        onDismissMatch = vm::dismissMatchDialog,
                                        onOpenRooms = { vm.selectTab(MainTab.ROOMS) },
                                        onOpenCoins = { vm.openSecondary(SecondaryScreen.CoinsStore) },
                                        onOpenChatWithMatch = { vm.openSecondary(SecondaryScreen.ChatDetail("dm_sara")) },
                                        onInspectCandidate = vm::inspectProfileFromCandidate,
                                    )
                                    MainTab.ROOMS -> RoomsLobbyScreen(
                                        rooms = rooms,
                                        onEnterRoom = vm::enterRoom,
                                        onOpenRankings = { vm.openSecondary(SecondaryScreen.Rankings) },
                                        onCreateRoom = vm::createRoom,
                                        onInspectHost = { room ->
                                            vm.inspectProfileByName(
                                                userId = room.hostId,
                                                name = room.hostName,
                                                fallbackAvatar = room.hostAvatarRes,
                                                fallbackBadge = "مضيف 👑",
                                            )
                                        },
                                    )
                                    MainTab.MESSAGES -> MessagesInboxScreen(
                                        unreadNotifications = unreadNotifications,
                                        onOpenNotifications = { vm.openSecondary(SecondaryScreen.Notifications) },
                                        onOpenThread = { tid -> vm.openSecondary(SecondaryScreen.ChatDetail(tid)) },
                                        onInspectPeer = { peer ->
                                            vm.inspectProfileByName(
                                                userId = if (peer.isSupport) "SUPPORT" else null,
                                                name = peer.peerName,
                                                fallbackAvatar = peer.peerAvatarRes,
                                                fallbackBadge = if (peer.isSupport) "رسمي ✓" else "R4",
                                            )
                                        },
                                    )
                                    MainTab.FEED -> FeedScreen(
                                        filter = feedFilter,
                                        posts = feedPosts,
                                        onFilterChange = vm::setFeedFilter,
                                        onPublish = vm::publishPost,
                                        onLike = vm::toggleLikePost,
                                        onComment = vm::addCommentToPost,
                                        onInspectAuthor = { post ->
                                            vm.inspectProfileByName(
                                                userId = post.authorId,
                                                name = post.authorName,
                                                fallbackAvatar = post.authorAvatarRes,
                                                fallbackBadge = post.authorBadge,
                                            )
                                        },
                                    )
                                    MainTab.ME -> if (user != null) {
                                        MeHubScreen(
                                            user = user,
                                            onNavigate = vm::openSecondary,
                                            onOpenDailyRewards = { vm.claimDailyReward() },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Floating Minimized Voice Room Bubble (persists across tabs!)
                if (activeRoom != null && isRoomMinimized) {
                    FloatingMiniRoomBubble(
                        room = activeRoom!!,
                        onRestore = vm::restoreRoom,
                        onClose = vm::leaveRoom,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 16.dp, bottom = 96.dp),
                    )
                }

                // 7-Day Daily Login Reward Popup
                if (showDailyDialog && user != null) {
                    DailyLoginRewardDialog(
                        currentStreakDay = user.dailyStreakDay,
                        onClaim = vm::claimDailyReward,
                        onDismiss = vm::dismissDailyReward,
                    )
                }

                // Global "Inspect Any User Profile" Bottom Sheet (works over ANY screen including Voice Rooms)
                inspectedProfile?.let { profile ->
                    PublicUserProfileSheet(
                        profile = profile,
                        isFollowed = profile.userId in followedUserIds,
                        isSelf = currentUser?.userId == profile.userId,
                        onDismiss = vm::dismissInspectedProfile,
                        onToggleFollow = { vm.toggleFollow(profile.userId) },
                        onSendMessage = {
                            vm.dismissInspectedProfile()
                            if (activeRoom != null && !isRoomMinimized) {
                                vm.minimizeRoom()
                            }
                            val targetThread = when {
                                profile.displayName.contains("سارة") -> "dm_sara"
                                profile.displayName.contains("يوسف") -> "dm_youssef"
                                profile.displayName.contains("ريم") -> "dm_reem"
                                else -> "support_team"
                            }
                            vm.openSecondary(SecondaryScreen.ChatDetail(targetThread))
                        },
                        onSendGift = if (profile.roomSeatIndex != null && activeRoom != null) {
                            {
                                val seatIdx = profile.roomSeatIndex
                                vm.dismissInspectedProfile()
                                vm.requestRoomGiftForSeat(seatIdx)
                            }
                        } else null,
                    )
                }
            }
        }

        // Top-level snackbar for Voice Room & Secondary Screens
        if (activeRoom != null || secondary != SecondaryScreen.None || authStage != AuthStage.MAIN) {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = 72.dp),
            )
        }
    }
}
