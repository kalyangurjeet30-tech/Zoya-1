package com.example.data.repository

import com.example.data.local.ActionType
import com.example.data.local.ShortcutDao
import com.example.data.local.ShortcutEntity
import kotlinx.coroutines.flow.Flow

class ShortcutRepository(private val dao: ShortcutDao) {

    val allShortcuts: Flow<List<ShortcutEntity>> = dao.getAllShortcuts()
    val enabledShortcuts: Flow<List<ShortcutEntity>> = dao.getEnabledShortcuts()

    suspend fun findMatchingShortcut(query: String): ShortcutEntity? {
        val trimmed = query.trim()
        return dao.findMatchingShortcut(trimmed)
    }

    suspend fun insertShortcut(shortcut: ShortcutEntity): Long {
        return dao.insertShortcut(shortcut)
    }

    suspend fun updateShortcut(shortcut: ShortcutEntity) {
        dao.updateShortcut(shortcut)
    }

    suspend fun deleteShortcut(id: Long) {
        dao.deleteShortcutById(id)
    }

    suspend fun toggleEnabled(id: Long, isEnabled: Boolean) {
        dao.setShortcutEnabled(id, isEnabled)
    }

    suspend fun recordUsage(id: Long) {
        dao.recordShortcutUsage(id)
    }

    suspend fun seedDefaultsIfEmpty() {
        if (dao.getCount() == 0) {
            val defaults = listOf(
                ShortcutEntity(
                    aliasPhrase = "Chill Mode",
                    actionType = ActionType.OPEN_APP,
                    targetValue = "com.spotify.music",
                    category = "Media",
                    iconName = "music",
                    colorHex = 0xFF00F5D4,
                    isEnabled = true,
                    usageCount = 4
                ),
                ShortcutEntity(
                    aliasPhrase = "Ping Bestie",
                    actionType = ActionType.WHATSAPP_MSG,
                    targetValue = "Bestie",
                    payloadExtra = "Hey gorgeous! What's the tea today? ✨",
                    category = "Communication",
                    iconName = "chat",
                    colorHex = 0xFFF72585,
                    isEnabled = true,
                    usageCount = 7
                ),
                ShortcutEntity(
                    aliasPhrase = "Call Mom",
                    actionType = ActionType.CALL_CONTACT,
                    targetValue = "Mom",
                    category = "Communication",
                    iconName = "phone",
                    colorHex = 0xFFFFBE0B,
                    isEnabled = true,
                    usageCount = 12
                ),
                ShortcutEntity(
                    aliasPhrase = "Work Pulse",
                    actionType = ActionType.OPEN_APP,
                    targetValue = "com.google.android.gm",
                    category = "Productivity",
                    iconName = "email",
                    colorHex = 0xFF4361EE,
                    isEnabled = true,
                    usageCount = 2
                ),
                ShortcutEntity(
                    aliasPhrase = "Quick Video Fix",
                    actionType = ActionType.OPEN_APP,
                    targetValue = "com.google.android.youtube",
                    category = "Media",
                    iconName = "zap",
                    colorHex = 0xFFEF4444,
                    isEnabled = true,
                    usageCount = 9
                ),
                ShortcutEntity(
                    aliasPhrase = "Emergency SOS Email",
                    actionType = ActionType.SEND_EMAIL,
                    targetValue = "support@example.com",
                    payloadExtra = "Subject: Urgent Check-in\nBody: Hey, need a quick hand!",
                    category = "Productivity",
                    iconName = "star",
                    colorHex = 0xFF7209B7,
                    isEnabled = true,
                    usageCount = 1
                )
            )
            dao.insertAll(defaults)
        }
    }
}
