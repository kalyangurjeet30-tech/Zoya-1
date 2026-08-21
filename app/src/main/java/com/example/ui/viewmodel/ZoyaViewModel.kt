package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ActionType
import com.example.data.local.ShortcutEntity
import com.example.data.local.ZoyaDatabase
import com.example.data.repository.ShortcutRepository
import com.example.domain.AppIntegrationInfo
import com.example.domain.AssistantMessage
import com.example.domain.AssistantState
import com.example.domain.DeviceActionManager
import com.example.domain.PermissionItem
import com.example.domain.ZoyaPersonaStyle
import com.example.domain.ZoyaPersonality
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainNavigationTab {
    ASSISTANT_LIVE,
    ZOYAS_DEN
}

enum class DenSubTab(val title: String) {
    PERMISSIONS("Permissions"),
    APPS("App Directory"),
    SHORTCUTS("Voice Shortcuts"),
    PERSONA("Zoya Persona")
}

data class ZoyaUiState(
    val currentTab: MainNavigationTab = MainNavigationTab.ASSISTANT_LIVE,
    val currentDenSubTab: DenSubTab = DenSubTab.PERMISSIONS,
    val assistantState: AssistantState = AssistantState.IDLE,
    val messages: List<AssistantMessage> = emptyList(),
    val permissions: List<PermissionItem> = emptyList(),
    val apps: List<AppIntegrationInfo> = emptyList(),
    val personaStyle: ZoyaPersonaStyle = ZoyaPersonaStyle.EXTRA_SASSY,
    val isWakeWordEnabled: Boolean = true,
    val wakeWordSensitivity: Float = 0.8f,
    val shortcutSearchQuery: String = "",
    val appFilterCategory: String = "All",
    val lastExecutedActionFeedback: String? = null
)

class ZoyaViewModel(application: Application) : AndroidViewModel(application) {

    val deviceManager = DeviceActionManager(application)
    private val database = ZoyaDatabase.getDatabase(application)
    private val shortcutRepo = ShortcutRepository(database.shortcutDao())

    val shortcuts: StateFlow<List<ShortcutEntity>> = shortcutRepo.allShortcuts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _uiState = MutableStateFlow(ZoyaUiState())
    val uiState: StateFlow<ZoyaUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            shortcutRepo.seedDefaultsIfEmpty()
            refreshPermissions()
            refreshApps()
            // Initial welcoming message from Zoya
            val welcome = ZoyaPersonality.greetings.random()
            _uiState.update {
                it.copy(
                    messages = listOf(
                        AssistantMessage(
                            text = welcome,
                            isUser = false
                        )
                    )
                )
            }
        }
    }

    fun selectMainTab(tab: MainNavigationTab) {
        _uiState.update { it.copy(currentTab = tab) }
        if (tab == MainNavigationTab.ZOYAS_DEN) {
            refreshPermissions()
            refreshApps()
        }
    }

    fun selectDenSubTab(subTab: DenSubTab) {
        _uiState.update { it.copy(currentDenSubTab = subTab) }
        if (subTab == DenSubTab.PERMISSIONS) {
            refreshPermissions()
        } else if (subTab == DenSubTab.APPS) {
            refreshApps()
        }
    }

    fun refreshPermissions() {
        val perms = deviceManager.getAllPermissionStates()
        _uiState.update { it.copy(permissions = perms) }
    }

    fun refreshApps() {
        val apps = deviceManager.getKnownAppIntegrations()
        _uiState.update { it.copy(apps = apps) }
    }

    fun setPersonaStyle(style: ZoyaPersonaStyle) {
        _uiState.update { it.copy(personaStyle = style) }
        addZoyaMessage("Switched to ${style.displayName} mode! ${style.tagline} 😎")
    }

    fun toggleWakeWord(enabled: Boolean) {
        _uiState.update { it.copy(isWakeWordEnabled = enabled) }
        val msg = if (enabled) {
            "Wake word 'Zoya' is actively listening in the background! Just call my name."
        } else {
            "Background wake-word paused. Tap my orb whenever you need me."
        }
        addZoyaMessage(msg)
    }

    fun setWakeWordSensitivity(sensitivity: Float) {
        _uiState.update { it.copy(wakeWordSensitivity = sensitivity) }
    }

    fun setShortcutSearchQuery(query: String) {
        _uiState.update { it.copy(shortcutSearchQuery = query) }
    }

    fun setAppFilterCategory(category: String) {
        _uiState.update { it.copy(appFilterCategory = category) }
    }

    fun onOrbClick() {
        when (_uiState.value.assistantState) {
            AssistantState.IDLE -> {
                startListening()
            }
            AssistantState.LISTENING -> {
                // Simulate spoken command completion
                processVoiceCommand("Tell me what you can do")
            }
            AssistantState.THINKING -> {
                // Already thinking
            }
            AssistantState.SPEAKING -> {
                // Interrupt speech gracefully
                _uiState.update { it.copy(assistantState = AssistantState.IDLE) }
            }
        }
    }

    fun startListening() {
        val hasMic = deviceManager.checkPermission(android.Manifest.permission.RECORD_AUDIO)
        if (!hasMic) {
            val sass = ZoyaPersonality.getMissingPermissionSass("Microphone")
            addZoyaMessage(sass)
            _uiState.update { it.copy(assistantState = AssistantState.SPEAKING) }
            viewModelScope.launch {
                delay(3000)
                _uiState.update { it.copy(assistantState = AssistantState.IDLE) }
            }
            return
        }

        _uiState.update { it.copy(assistantState = AssistantState.LISTENING) }
    }

    fun processVoiceCommand(commandText: String) {
        viewModelScope.launch {
            // Add user message
            val userMsg = AssistantMessage(text = commandText, isUser = true)
            _uiState.update {
                it.copy(
                    assistantState = AssistantState.THINKING,
                    messages = it.messages + userMsg
                )
            }

            delay(900) // Thinking animation delay

            // Check if matches a custom shortcut alias
            val matchedShortcut = shortcutRepo.findMatchingShortcut(commandText)
            if (matchedShortcut != null && matchedShortcut.isEnabled) {
                executeShortcut(matchedShortcut)
                return@launch
            }

            // Standard intent evaluation
            val lower = commandText.lowercase()
            when {
                lower.contains("permission") || lower.contains("den") -> {
                    selectMainTab(MainNavigationTab.ZOYAS_DEN)
                    val response = "Opening Zoya's Den! Here you can check my permissions, view integrated apps, and configure your custom shortcuts."
                    addZoyaMessage(response)
                }
                lower.contains("youtube") || lower.contains("video") -> {
                    deviceManager.openApp("com.google.android.youtube")
                    addZoyaMessage("Launching YouTube! Get ready for awesome videos.")
                }
                lower.contains("spotify") || lower.contains("music") -> {
                    deviceManager.openApp("com.spotify.music")
                    addZoyaMessage("Putting on your jams on Spotify! 🎵")
                }
                lower.contains("whatsapp") -> {
                    deviceManager.sendWhatsAppMessage("Friend", "Hey! Sent via Zoya.")
                    addZoyaMessage("Opening WhatsApp to send your message.")
                }
                lower.contains("email") || lower.contains("gmail") -> {
                    deviceManager.sendEmail("hello@example.com", "Hello from Zoya", "Sent with Zoya AI Assistant")
                    addZoyaMessage("Opening your email client.")
                }
                lower.contains("call") -> {
                    val target = commandText.substringAfter("call", "Mom").trim()
                    deviceManager.searchAndCallContact(target)
                    addZoyaMessage("Placing call to $target right now!")
                }
                lower.contains("what can you do") || lower.contains("help") -> {
                    val sass = "I can launch your favorite apps, make voice calls, send WhatsApp pings, compose emails, and run custom shortcut aliases in Zoya's Den!"
                    addZoyaMessage(sass)
                }
                else -> {
                    val sass = "${ZoyaPersonality.randomOneLiners.random()} You said '$commandText'. Want me to create a shortcut for that in Zoya's Den?"
                    addZoyaMessage(sass)
                }
            }

            _uiState.update { it.copy(assistantState = AssistantState.SPEAKING) }
            delay(3500)
            _uiState.update { it.copy(assistantState = AssistantState.IDLE) }
        }
    }

    fun executeShortcut(shortcut: ShortcutEntity) {
        viewModelScope.launch {
            _uiState.update { it.copy(assistantState = AssistantState.THINKING) }
            delay(600)

            val sassyResponse = deviceManager.executeShortcut(shortcut)
            shortcutRepo.recordUsage(shortcut.id)

            val msg = AssistantMessage(
                text = sassyResponse,
                isUser = false,
                actionFeedback = "Executed: ${shortcut.actionType.title} -> ${shortcut.targetValue}"
            )

            _uiState.update {
                it.copy(
                    assistantState = AssistantState.SPEAKING,
                    messages = it.messages + msg,
                    lastExecutedActionFeedback = "Fired ${shortcut.aliasPhrase}"
                )
            }

            delay(3000)
            _uiState.update { it.copy(assistantState = AssistantState.IDLE) }
        }
    }

    fun launchAppTest(appInfo: AppIntegrationInfo) {
        val result = deviceManager.openApp(appInfo.packageName)
        val feedback = result.getOrDefault("Launched ${appInfo.appName}")
        addZoyaMessage("Launching ${appInfo.appName} for you! Enjoy the ride 🚀", feedback)
    }

    fun addOrUpdateShortcut(shortcut: ShortcutEntity) {
        viewModelScope.launch {
            if (shortcut.id == 0L) {
                shortcutRepo.insertShortcut(shortcut)
                addZoyaMessage(ZoyaPersonality.getShortcutCreatedSass(shortcut.aliasPhrase))
            } else {
                shortcutRepo.updateShortcut(shortcut)
                addZoyaMessage("Updated shortcut '${shortcut.aliasPhrase}' with the new settings! ✨")
            }
        }
    }

    fun toggleShortcut(shortcut: ShortcutEntity, isEnabled: Boolean) {
        viewModelScope.launch {
            shortcutRepo.toggleEnabled(shortcut.id, isEnabled)
        }
    }

    fun deleteShortcut(shortcut: ShortcutEntity) {
        viewModelScope.launch {
            shortcutRepo.deleteShortcut(shortcut.id)
            addZoyaMessage("Shortcut '${shortcut.aliasPhrase}' has been deleted. Out with the old!")
        }
    }

    private fun addZoyaMessage(text: String, feedback: String? = null) {
        val msg = AssistantMessage(text = text, isUser = false, actionFeedback = feedback)
        _uiState.update { it.copy(messages = it.messages + msg) }
    }
}
