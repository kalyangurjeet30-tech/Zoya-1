package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ActionType(val title: String, val description: String) {
    OPEN_APP("Open App", "Launch an installed application"),
    CALL_CONTACT("Call Contact", "Direct call or open dialer for a contact"),
    WHATSAPP_MSG("WhatsApp Message", "Send a pre-filled WhatsApp message"),
    SEND_EMAIL("Send Email", "Compose an email with pre-filled details"),
    CUSTOM_PROMPT("Voice Prompt", "Custom AI voice command prompt")
}

@Entity(tableName = "shortcuts")
data class ShortcutEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val aliasPhrase: String,
    val actionType: ActionType,
    val targetValue: String, // package name, contact name/phone, email, etc.
    val payloadExtra: String = "", // message text, email subject/body
    val category: String = "General", // Communication, Media, Productivity, System
    val iconName: String = "zap", // mic, phone, chat, email, app, music, star, zap
    val colorHex: Long = 0xFF00F5D4,
    val isEnabled: Boolean = true,
    val usageCount: Int = 0,
    val lastUsedTimestamp: Long = System.currentTimeMillis()
)
