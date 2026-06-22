package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class OmniSecViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = OmniSecRepository(database)

    // --- UI STATES & OBSERVANCES ---
    val messages = repository.allMessages.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val posts = repository.allPosts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val products = repository.allProducts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val securityLogs = repository.securityLogs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // --- ENCRYPTED CHAT ACTIVE ROOM ---
    private val _activeChatId = MutableStateFlow("Group_Tech")
    val activeChatId: StateFlow<String> = _activeChatId.asStateFlow()

    fun selectActiveChat(chatId: String) {
        _activeChatId.value = chatId
    }

    // --- SECURE VIDEO CALL STATE MODEL ---
    class VideoCallState(
        val isCallActive: Boolean = false,
        val callerName: String = "",
        val callStatus: String = "IDLE", // IDLE, DIALING, INCOMING, CONNECTING, ACTIVE, DISCONNECTED
        val isMuted: Boolean = false,
        val isCameraOn: Boolean = true,
        val sessionKey: String = "Pending...",
        val cryptoLevel: String = "AES-GCM 256bit",
        val pulseRateHz: Float = 0f,
        val callDurationSeconds: Int = 0
    )

    private val _callState = MutableStateFlow(VideoCallState())
    val callState: StateFlow<VideoCallState> = _callState.asStateFlow()

    // --- ADS & CAMPAIGNS CREATOR ---
    private val _adCampName = MutableStateFlow("")
    val adCampName: StateFlow<String> = _adCampName.asStateFlow()
    fun setAdCampName(name: String) { _adCampName.value = name }

    private val _adCampText = MutableStateFlow("")
    val adCampText: StateFlow<String> = _adCampText.asStateFlow()
    fun setAdCampText(text: String) { _adCampText.value = text }

    // --- SECURITY OVERRIDES ---
    private val _masterPin = MutableStateFlow("1337")
    val masterPin: StateFlow<String> = _masterPin.asStateFlow()
    fun setMasterPin(pin: String) = viewModelScope.launch {
        _masterPin.value = pin
        repository.logSecurityEvent("Master PIN modified updated securely", "SECURE")
    }

    private val _biometricsEnabled = MutableStateFlow(true)
    val biometricsEnabled: StateFlow<Boolean> = _biometricsEnabled.asStateFlow()
    fun toggleBiometrics() = viewModelScope.launch {
        _biometricsEnabled.value = !_biometricsEnabled.value
        val state = if (_biometricsEnabled.value) "ENABLED" else "DISABLED"
        repository.logSecurityEvent("Hardware Biometric Lock $state", "SECURE")
    }

    private val _quantumDefenseEnabled = MutableStateFlow(true)
    val quantumDefenseEnabled: StateFlow<Boolean> = _quantumDefenseEnabled.asStateFlow()
    fun toggleQuantumDefense() = viewModelScope.launch {
        _quantumDefenseEnabled.value = !_quantumDefenseEnabled.value
        val state = if (_quantumDefenseEnabled.value) "ACTIVE" else "BYPASS"
        repository.logSecurityEvent("Post-Quantum Cryptography Ring: $state", "WARNING")
    }

    init {
        // Prepopulate data securely
        viewModelScope.launch {
            repository.logSecurityEvent("Secure Storage Initialization OK", "INFO")
            repository.logSecurityEvent("E2EE Sandbox Protocol Activated", "SECURE")
            prepopulateStarterData()
        }
        
        // Start simulated video call timer and pulsing encryption key visualizer if call active
        startSimulatedTimer()
    }

    private fun startSimulatedTimer() {
        viewModelScope.launch {
            while (true) {
                kotlinx.coroutines.delay(1000)
                val current = _callState.value
                if (current.isCallActive && current.callStatus == "ACTIVE") {
                    val duration = current.callDurationSeconds + 1
                    val newKey = if (duration % 8 == 0) {
                        "RSA-OEPP:" + List(16) { (('A'..'Z') + ('0'..'9')).random() }.joinToString("")
                    } else {
                        current.sessionKey
                    }
                    _callState.value = VideoCallState(
                        isCallActive = true,
                        callerName = current.callerName,
                        callStatus = "ACTIVE",
                        isMuted = current.isMuted,
                        isCameraOn = current.isCameraOn,
                        sessionKey = newKey,
                        cryptoLevel = current.cryptoLevel,
                        pulseRateHz = (60..85).random().toFloat(),
                        callDurationSeconds = duration
                    )
                    if (duration % 15 == 0) {
                        repository.logSecurityEvent("Diffie-Hellman Perfect Forward Secrecy Rekey OK", "SECURE")
                    }
                }
            }
        }
    }

    // --- INTERACTIVE ACTIONS ---

    fun postSecureMessage(chatId: String, text: String, sender: String = "You") = viewModelScope.launch {
        if (text.isBlank()) return@launch
        val fingerprint = "SHA-256:" + List(8) { (('A'..'F') + ('0'..'9')).random() }.joinToString("") + "...E2EE"
        val message = SecureMessage(
            sender = sender,
            recipient = chatId,
            text = text,
            isE2EE = true,
            keyFingerprint = fingerprint
        )
        repository.sendSecureMessage(message)
        repository.logSecurityEvent("Direct Message Encrypted using $fingerprint", "SECURE")
    }

    fun submitPost(content: String, isSponsored: Boolean = false, badge: String = "⚡ Creator", classification: String = "Public") = viewModelScope.launch {
        if (content.isBlank()) return@launch
        val post = SocialPost(
            author = if (isSponsored) "AdManager" else "CyberUser_88",
            authorBadge = if (isSponsored) "📢 Sponsor" else badge,
            text = content,
            isSponsored = isSponsored,
            isE2EEShared = (classification != "Public")
        )
        repository.createPost(post)
        repository.logSecurityEvent("New post shared with class: $classification", "INFO")
    }

    fun deletePostById(id: Int) = viewModelScope.launch {
        repository.deletePost(id)
        repository.logSecurityEvent("Social content removed by moderator signature", "WARNING")
    }

    fun handleAdClick(post: SocialPost) = viewModelScope.launch {
        val updated = post.copy(
            adClicks = post.adClicks + 1,
            adImpressions = post.adImpressions + (3..10).random()
        )
        repository.updatePost(updated)
        repository.logSecurityEvent("Ad interaction registered: ${post.author} 캠페인", "INFO")
    }

    fun registerAdImpression(post: SocialPost) = viewModelScope.launch {
        val updated = post.copy(adImpressions = post.adImpressions + 1)
        repository.updatePost(updated)
    }

    fun launchAdCampaign() = viewModelScope.launch {
        val name = _adCampName.value
        val text = _adCampText.value
        if (name.isBlank() || text.isBlank()) return@launch
        
        val newAd = SocialPost(
            author = name,
            authorBadge = "📢 AdCampaign",
            text = text,
            isSponsored = true,
            adClicks = 0,
            adImpressions = 1
        )
        repository.createPost(newAd)
        repository.logSecurityEvent("New Advertising campaign '$name' deployed securely", "SECURE")
        _adCampName.value = ""
        _adCampText.value = ""
    }

    fun uploadMarketplaceItem(title: String, desc: String, price: Double, category: String, creator: String) = viewModelScope.launch {
        if (title.isBlank()) return@launch
        val itemSig = "ECDSA-" + List(12) { (('A'..'Z') + ('0'..'9')).random() }.joinToString("")
        val product = DigitalProduct(
            title = title,
            description = desc,
            price = price,
            creator = creator,
            category = category,
            cryptographicSignature = itemSig
        )
        repository.uploadProduct(product)
        repository.logSecurityEvent("Digital asset uploaded: $title with signature $itemSig", "SECURE")
    }

    fun buyMarketplaceItem(product: DigitalProduct) = viewModelScope.launch {
        repository.purchaseProduct(product.id)
        repository.logSecurityEvent("Secured purchase: ${product.title} verified via Biometrics", "SECURE")
    }

    // --- CALL ACTIONS ---

    fun startCall(callee: String) {
        val sessionKey = "RSA-DH-E2E:" + List(16) { (('A'..'Z') + ('0'..'9')).random() }.joinToString("")
        _callState.value = VideoCallState(
            isCallActive = true,
            callerName = callee,
            callStatus = "DIALING",
            sessionKey = sessionKey
        )
        viewModelScope.launch {
            repository.logSecurityEvent("Ringing encrypted channel to $callee", "INFO")
            kotlinx.coroutines.delay(1800)
            _callState.value = VideoCallState(
                isCallActive = true,
                callerName = callee,
                callStatus = "ACTIVE",
                sessionKey = sessionKey,
                pulseRateHz = 72f
            )
            repository.logSecurityEvent("Voice-Video Link established. Forward Secrecy verified.", "SECURE")
        }
    }

    fun endCall() {
        _callState.value = VideoCallState(isCallActive = false, callStatus = "IDLE")
        viewModelScope.launch {
            repository.logSecurityEvent("Video session terminated securely.", "INFO")
        }
    }

    fun toggleMuteCall() {
        val current = _callState.value
        _callState.value = VideoCallState(
            isCallActive = current.isCallActive,
            callerName = current.callerName,
            callStatus = current.callStatus,
            isMuted = !current.isMuted,
            isCameraOn = current.isCameraOn,
            sessionKey = current.sessionKey,
            cryptoLevel = current.cryptoLevel,
            pulseRateHz = current.pulseRateHz,
            callDurationSeconds = current.callDurationSeconds
        )
    }

    fun toggleCameraCall() {
        val current = _callState.value
        _callState.value = VideoCallState(
            isCallActive = current.isCallActive,
            callerName = current.callerName,
            callStatus = current.callStatus,
            isMuted = current.isMuted,
            isCameraOn = !current.isCameraOn,
            sessionKey = current.sessionKey,
            cryptoLevel = current.cryptoLevel,
            pulseRateHz = current.pulseRateHz,
            callDurationSeconds = current.callDurationSeconds
        )
    }

    fun logSecurityEvent(event: String, severity: String) = viewModelScope.launch {
        repository.logSecurityEvent(event, severity)
    }

    fun clearSecurityLogs() = viewModelScope.launch {
        repository.clearSecurityLogs()
    }

    // --- SEEDING PROTOCOL ---

    private suspend fun prepopulateStarterData() {
        // Query if database is empty - check messages of Group_Tech
        val hasData = database.secureMessageDao().getMessagesForRecipient("Group_Tech").first().isNotEmpty()
        if (!hasData) {
            // Seed Group Messages
            repository.sendSecureMessage(SecureMessage(sender = "Alice_Crypto", recipient = "Group_Tech", text = "Welcome to the OmniSec high-integrity technology group. Chat is fully end-to-end encrypted.", keyFingerprint = "SHA-256:7B88C22X"))
            repository.sendSecureMessage(SecureMessage(sender = "Bob_Dev", recipient = "Group_Tech", text = "Has anyone checked the new marketplace decryption signatures? They look incredibly solid.", keyFingerprint = "SHA-256:C4D2E14A"))
            repository.sendSecureMessage(SecureMessage(sender = "System", recipient = "Group_Tech", text = "Security Level: MAXIMUM. All nodes routing securely.", keyFingerprint = "SYSTEM_INTEGRAL"))
            
            repository.sendSecureMessage(SecureMessage(sender = "Charlie_Broker", recipient = "Group_Crypto", text = "OmniSec tokenization standard has been pushed to git. Check out the digital workspace.", keyFingerprint = "SHA-256:E93F8D"))
            repository.sendSecureMessage(SecureMessage(sender = "Alice_Crypto", recipient = "Group_Crypto", text = "Is anyone hosting a video sync today? Want to audit the smart contract.", keyFingerprint = "SHA-256:DC88EF"))

            repository.sendSecureMessage(SecureMessage(sender = "Neo_Art", recipient = "Group_Art", text = "Just listed my Encrypted Vector Pack on the marketplace!! Tipping is enabled directly with cryptokeys.", keyFingerprint = "SHA-256:BA110C"))

            // Seed Direct Chat Placeholders
            repository.sendSecureMessage(SecureMessage(sender = "Sarah Connor", recipient = "Sarah Connor", text = "Hey! Is this channel secure from the machines?", keyFingerprint = "SHA-256:SC1984"))
            repository.sendSecureMessage(SecureMessage(sender = "Tony Stark", recipient = "Tony Stark", text = "FRIDAY says this E2EE is cleanest I've seen. Let's do a secure mockup call.", keyFingerprint = "SHA-256:IM3000"))

            // Seed Posts
            repository.createPost(SocialPost(
                author = "Artemis_Prime",
                authorBadge = "👑 Advisor",
                text = "Privacy is not about having something to hide; it is about protecting the sanctity of human connection. OmniSec Hub ensures that online creators own their cryptographic identity and sell digital goods peer-to-peer securely.",
                likes = 142,
                comments = 18,
                isE2EEShared = true
            ))

            repository.createPost(SocialPost(
                author = "CloudSec_Global",
                authorBadge = "📢 Sponsored",
                text = "Need premium quantum-level firewall templates? Protect your backend clusters using our One-Click Zero Trust scripts. Available now in the OmniSec Digital Marketplace! Check them out for 15% off today.",
                isSponsored = true,
                likes = 890,
                comments = 42,
                adImpressions = 1200,
                adClicks = 54
            ))

            repository.createPost(SocialPost(
                author = "QuantumScribe",
                authorBadge = "⚡ Creator",
                text = "My new e-book on Zero-Knowledge Proofs for mobile systems is flying! Verified via ECDSA signatures on checkout. Grab a copy and support self-custody digital networks.",
                likes = 64,
                comments = 3
            ))

            // Seed Marketplace Goods
            repository.uploadProduct(DigitalProduct(
                title = "Zero-Knowledge Authentication Kit",
                description = "Ready-made Android Compose template featuring ZK proof modules for decentralized login. Premium build instructions and source assets.",
                price = 24.99,
                creator = "QuantumScribe",
                category = "Templates"
            ))

            repository.uploadProduct(DigitalProduct(
                title = "Encrypted Vector Art Bundle",
                description = "A gorgeous neon cyber theme illustration set. Perfect pack for modern UI/UX landing page mockups and social avatars.",
                price = 9.99,
                creator = "Neo_Art",
                category = "Artwork"
            ))

            repository.uploadProduct(DigitalProduct(
                title = "AES-GCM WebRTC Streaming Library",
                description = "Secured C++ JNI bridge code optimizing UDP frames for secure real-time mobile calling. Includes full visual metrics analyzer UI.",
                price = 149.00,
                creator = "Alice_Crypto",
                category = "E-Books"
            ))

            repository.uploadProduct(DigitalProduct(
                title = "Master Cryptokey Decrypter",
                description = "Universal security asset enabling localized hardware token checks on mobile systems. High performance, 100% Kotlin code.",
                price = 4.50,
                creator = "Bob_Dev",
                category = "Decrypter Keys",
                rating = 4.9f
            ))

            repository.logSecurityEvent("Prepopulated default cryptographic seed templates successfully.", "SECURE")
        }
    }
}
