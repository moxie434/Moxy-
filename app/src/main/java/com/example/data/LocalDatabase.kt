package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// --- ENTITIES ---

@Entity(tableName = "secure_messages")
data class SecureMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sender: String,
    val recipient: String, // Can be user name or "Group_Tech", "Group_Art", "Group_Crypto"
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isE2EE: Boolean = true,
    val keyFingerprint: String = "SHA-256:F4:C6:EA..."
)

@Entity(tableName = "social_posts")
data class SocialPost(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val author: String,
    val authorBadge: String = "⚡ Creator", // "👑 Advisor", "📢 Sponsored"
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val likes: Int = 0,
    val comments: Int = 0,
    val isSponsored: Boolean = false,
    val adClicks: Int = 0,
    val adImpressions: Int = 0,
    val isE2EEShared: Boolean = false // Content encryption status
)

@Entity(tableName = "digital_products")
data class DigitalProduct(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val price: Double,
    val creator: String,
    val category: String, // "Templates", "Artwork", "Decrypter Keys", "E-Books"
    val rating: Float = 4.8f,
    val isPurchased: Boolean = false,
    val cryptographicSignature: String = "OMNI-SIG-ECDSA-XXXX"
)

@Entity(tableName = "security_logs")
data class SecurityLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val event: String,
    val severity: String = "INFO", // "INFO", "WARNING", "SECURE", "BLOCKED"
    val timestamp: Long = System.currentTimeMillis()
)

// --- DATA ACCESS OBJECTS (DAOs) ---

@Dao
interface SecureMessageDao {
    @Query("SELECT * FROM secure_messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<SecureMessage>>

    @Query("SELECT * FROM secure_messages WHERE recipient = :recipient ORDER BY timestamp ASC")
    fun getMessagesForRecipient(recipient: String): Flow<List<SecureMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: SecureMessage)

    @Query("DELETE FROM secure_messages")
    suspend fun deleteAllMessages()
}

@Dao
interface SocialPostDao {
    @Query("SELECT * FROM social_posts ORDER BY timestamp DESC")
    fun getAllPosts(): Flow<List<SocialPost>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: SocialPost)

    @Update
    suspend fun updatePost(post: SocialPost)

    @Query("DELETE FROM social_posts WHERE id = :postId")
    suspend fun deletePost(postId: Int)
}

@Dao
interface DigitalProductDao {
    @Query("SELECT * FROM digital_products ORDER BY id DESC")
    fun getAllProducts(): Flow<List<DigitalProduct>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: DigitalProduct)

    @Update
    suspend fun updateProduct(product: DigitalProduct)

    @Query("UPDATE digital_products SET isPurchased = 1 WHERE id = :productId")
    suspend fun purchaseProduct(productId: Int)
}

@Dao
interface SecurityLogDao {
    @Query("SELECT * FROM security_logs ORDER BY timestamp DESC LIMIT 50")
    fun getRecentLogs(): Flow<List<SecurityLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: SecurityLog)

    @Query("DELETE FROM security_logs")
    suspend fun clearLogs()
}

// --- ROOM DATABASE ---

@Database(
    entities = [SecureMessage::class, SocialPost::class, DigitalProduct::class, SecurityLog::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun secureMessageDao(): SecureMessageDao
    abstract fun socialPostDao(): SocialPostDao
    abstract fun digitalProductDao(): DigitalProductDao
    abstract fun securityLogDao(): SecurityLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "omnisec_hub_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// --- REPOSITORY LAYER ---

class OmniSecRepository(private val db: AppDatabase) {
    val allMessages: Flow<List<SecureMessage>> = db.secureMessageDao().getAllMessages()
    val allPosts: Flow<List<SocialPost>> = db.socialPostDao().getAllPosts()
    val allProducts: Flow<List<DigitalProduct>> = db.digitalProductDao().getAllProducts()
    val securityLogs: Flow<List<SecurityLog>> = db.securityLogDao().getRecentLogs()

    fun getMessagesForChat(chatId: String): Flow<List<SecureMessage>> {
        return db.secureMessageDao().getMessagesForRecipient(chatId)
    }

    suspend fun sendSecureMessage(message: SecureMessage) {
        db.secureMessageDao().insertMessage(message)
    }

    suspend fun clearAllMessages() {
        db.secureMessageDao().deleteAllMessages()
    }

    suspend fun createPost(post: SocialPost) {
        db.socialPostDao().insertPost(post)
    }

    suspend fun updatePost(post: SocialPost) {
        db.socialPostDao().updatePost(post)
    }

    suspend fun deletePost(postId: Int) {
        db.socialPostDao().deletePost(postId)
    }

    suspend fun uploadProduct(product: DigitalProduct) {
        db.digitalProductDao().insertProduct(product)
    }

    suspend fun purchaseProduct(productId: Int) {
        db.digitalProductDao().purchaseProduct(productId)
    }

    suspend fun logSecurityEvent(event: String, severity: String) {
        db.securityLogDao().insertLog(SecurityLog(event = event, severity = severity))
    }

    suspend fun clearSecurityLogs() {
        db.securityLogDao().clearLogs()
    }

    // Prepopulate some default content to prevent empty state feeling, while retaining full interactivity
    suspend fun prepopulateDefaultDataIfNeeded() {
        // We will execute a simple check later in ViewModel
    }
}
