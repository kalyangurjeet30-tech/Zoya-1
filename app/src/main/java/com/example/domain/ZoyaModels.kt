package com.example.domain

import androidx.compose.ui.graphics.vector.ImageVector

enum class AssistantState {
    IDLE,
    LISTENING,
    THINKING,
    SPEAKING
}

enum class ZoyaPersonaStyle(val displayName: String, val tagline: String) {
    EXTRA_SASSY("Extra Sassy", "Maximum spice, quick wit, and unapologetic charm"),
    PLAYFUL_FLIRTY("Playful & Flirty", "Charming teasing with warm energetic vibes"),
    SHARP_WITTY("Sharp & Witty", "Clever one-liners and lightning-fast intellect"),
    BOSS_MODE("Boss Mode", "High-efficiency, direct commanding presence")
}

data class PermissionItem(
    val id: String,
    val permissionKey: String,
    val title: String,
    val description: String,
    val sassyDeniedQuote: String,
    val isGranted: Boolean
)

data class AppIntegrationInfo(
    val packageName: String,
    val appName: String,
    val category: String,
    val description: String,
    val capabilities: List<String>,
    val isInstalled: Boolean,
    val deepLinkAction: String
)

data class AssistantMessage(
    val id: String = System.currentTimeMillis().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val actionFeedback: String? = null
)
