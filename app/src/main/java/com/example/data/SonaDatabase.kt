package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "user_account")
data class UserAccountEntity(
    @PrimaryKey val userId: String,
    val username: String,
    val displayName: String,
    val gender: String,
    val birthDate: String,
    val bio: String,
    val hobbiesCsv: String,
    val avatarRes: Int,
    val avatarUri: String?,
    val coins: Long,
    val diamonds: Long,
    val vipTier: String,
    val isFounder: Boolean,
    val authProvider: String,
    val dailyStreakDay: Int,
    val lastClaimEpochDay: Long,
    val agencyStatus: String,
    val agencyName: String,
    val contributionsCount: Int,
)

@Entity(tableName = "feed_posts")
data class FeedPostEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val authorId: String,
    val authorName: String,
    val authorBadge: String,
    val authorAvatarRes: Int,
    val content: String,
    val imageUri: String?,
    val likesCount: Int,
    val isLiked: Boolean,
    val commentsCount: Int,
    val createdAt: Long,
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val threadId: String,
    val senderName: String,
    val isMine: Boolean,
    val text: String,
    val messageType: String, // TEXT, VOICE, GIFT
    val voiceDurationSec: Int = 0,
    val giftEmoji: String? = null,
    val createdAt: Long,
)

@Entity(tableName = "wallet_transactions")
data class WalletTxEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val details: String,
    val amountLabel: String,
    val isCredit: Boolean,
    val createdAt: Long,
)

@Entity(tableName = "agency_requests")
data class AgencyRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val applicantId: String,
    val applicantName: String,
    val agencyName: String,
    val expectedHosts: Int,
    val note: String,
    val status: String, // PENDING, APPROVED, REJECTED
    val createdAt: Long,
)

@Entity(tableName = "app_notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val body: String,
    val timeLabel: String,
    val isUnread: Boolean,
    val createdAt: Long,
)

@Dao
interface SonaDao {
    // Account
    @Query("SELECT * FROM user_account WHERE userId = :id LIMIT 1")
    fun observeAccount(id: String): Flow<UserAccountEntity?>

    @Query("SELECT * FROM user_account WHERE userId = :id LIMIT 1")
    suspend fun getAccount(id: String): UserAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAccount(account: UserAccountEntity)

    // Feed
    @Query("SELECT * FROM feed_posts ORDER BY createdAt DESC")
    fun observeFeedLatest(): Flow<List<FeedPostEntity>>

    @Query("SELECT * FROM feed_posts ORDER BY likesCount DESC, createdAt DESC")
    fun observeFeedTop(): Flow<List<FeedPostEntity>>

    @Query("SELECT COUNT(*) FROM feed_posts")
    suspend fun feedCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: FeedPostEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosts(posts: List<FeedPostEntity>)

    @Query("UPDATE feed_posts SET likesCount = :likes, isLiked = :liked WHERE id = :postId")
    suspend fun updatePostLike(postId: Int, likes: Int, liked: Boolean)

    @Query("UPDATE feed_posts SET commentsCount = commentsCount + 1 WHERE id = :postId")
    suspend fun incrementPostComment(postId: Int)

    // Chat
    @Query("SELECT * FROM chat_messages WHERE threadId = :threadId ORDER BY createdAt ASC")
    fun observeMessages(threadId: String): Flow<List<ChatMessageEntity>>

    @Query("SELECT COUNT(*) FROM chat_messages")
    suspend fun messageCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(msg: ChatMessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(msgs: List<ChatMessageEntity>)

    // Wallet
    @Query("SELECT * FROM wallet_transactions ORDER BY createdAt DESC")
    fun observeTransactions(): Flow<List<WalletTxEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTx(tx: WalletTxEntity)

    // Agencies
    @Query("SELECT * FROM agency_requests ORDER BY createdAt DESC")
    fun observeAgencyRequests(): Flow<List<AgencyRequestEntity>>

    @Query("SELECT COUNT(*) FROM agency_requests")
    suspend fun agencyCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAgencyRequest(req: AgencyRequestEntity)

    @Query("UPDATE agency_requests SET status = :status WHERE id = :reqId")
    suspend fun updateAgencyStatus(reqId: Int, status: String)

    // Notifications
    @Query("SELECT * FROM app_notifications ORDER BY createdAt DESC")
    fun observeNotifications(): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM app_notifications")
    suspend fun notificationCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(items: List<NotificationEntity>)

    @Query("UPDATE app_notifications SET isUnread = 0")
    suspend fun markAllNotificationsRead()
}

@Database(
    entities = [
        UserAccountEntity::class,
        FeedPostEntity::class,
        ChatMessageEntity::class,
        WalletTxEntity::class,
        AgencyRequestEntity::class,
        NotificationEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class SonaDatabase : RoomDatabase() {
    abstract fun sonaDao(): SonaDao

    companion object {
        @Volatile
        private var INSTANCE: SonaDatabase? = null

        fun getInstance(context: Context): SonaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SonaDatabase::class.java,
                    "sonamatch.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
