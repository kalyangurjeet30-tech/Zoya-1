package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.local.ActionType
import com.example.data.local.ShortcutEntity
import com.example.domain.PermissionItem
import com.example.ui.screens.ZoyasDenScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.DenSubTab
import com.example.ui.viewmodel.ZoyaUiState
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun greeting_screenshot() {
    val sampleShortcuts = listOf(
      ShortcutEntity(
        id = 1,
        aliasPhrase = "Chill Mode",
        actionType = ActionType.OPEN_APP,
        targetValue = "com.spotify.music",
        payloadExtra = "",
        category = "Media",
        colorHex = 0xFF00F5D4,
        isEnabled = true,
        usageCount = 5
      )
    )

    val samplePermissions = listOf(
      PermissionItem(
        id = "microphone",
        title = "Microphone Access",
        permissionKey = android.Manifest.permission.RECORD_AUDIO,
        description = "Allows Zoya to hear and process your voice commands in real-time.",
        isGranted = true,
        sassyDeniedQuote = "If I can't hear you, darling, how am I supposed to run your life?"
      )
    )

    composeTestRule.setContent {
      MyApplicationTheme {
        ZoyasDenScreen(
          uiState = ZoyaUiState(
            currentDenSubTab = DenSubTab.PERMISSIONS,
            permissions = samplePermissions
          ),
          shortcuts = sampleShortcuts,
          onBackToAssistant = {},
          onSelectSubTab = {},
          onRefreshPermissions = {},
          onLaunchAppTest = {},
          onExecuteShortcut = {},
          onSaveShortcut = {},
          onToggleShortcut = { _, _ -> },
          onDeleteShortcut = {},
          onSetPersonaStyle = {},
          onToggleWakeWord = {},
          onSetWakeWordSensitivity = {}
        )
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}

