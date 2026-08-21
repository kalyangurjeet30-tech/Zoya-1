package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.ZoyaAssistantScreen
import com.example.ui.screens.ZoyasDenScreen
import com.example.ui.theme.DarkBgMain
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MainNavigationTab
import com.example.ui.viewmodel.ZoyaViewModel

class MainActivity : ComponentActivity() {

  private val viewModel: ZoyaViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        ZoyaApp(viewModel = viewModel)
      }
    }
  }

  override fun onResume() {
    super.onResume()
    viewModel.refreshPermissions()
    viewModel.refreshApps()
  }
}

@Composable
fun ZoyaApp(viewModel: ZoyaViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val shortcuts by viewModel.shortcuts.collectAsStateWithLifecycle()

  Scaffold(
    containerColor = DarkBgMain,
    modifier = Modifier.fillMaxSize()
  ) { innerPadding ->
    AnimatedContent(
      targetState = uiState.currentTab,
      transitionSpec = { fadeIn() togetherWith fadeOut() },
      label = "screen_transition",
      modifier = Modifier.padding(innerPadding)
    ) { currentTab ->
      when (currentTab) {
        MainNavigationTab.ASSISTANT_LIVE -> {
          ZoyaAssistantScreen(
            uiState = uiState,
            shortcuts = shortcuts,
            onOrbClick = { viewModel.onOrbClick() },
            onOpenZoyasDen = { viewModel.selectMainTab(MainNavigationTab.ZOYAS_DEN) },
            onSendCommand = { command -> viewModel.processVoiceCommand(command) },
            onExecuteShortcut = { shortcut -> viewModel.executeShortcut(shortcut) }
          )
        }

        MainNavigationTab.ZOYAS_DEN -> {
          ZoyasDenScreen(
            uiState = uiState,
            shortcuts = shortcuts,
            onBackToAssistant = { viewModel.selectMainTab(MainNavigationTab.ASSISTANT_LIVE) },
            onSelectSubTab = { subTab -> viewModel.selectDenSubTab(subTab) },
            onRefreshPermissions = { viewModel.refreshPermissions() },
            onLaunchAppTest = { appInfo -> viewModel.launchAppTest(appInfo) },
            onExecuteShortcut = { shortcut -> viewModel.executeShortcut(shortcut) },
            onSaveShortcut = { shortcut -> viewModel.addOrUpdateShortcut(shortcut) },
            onToggleShortcut = { shortcut, isEnabled -> viewModel.toggleShortcut(shortcut, isEnabled) },
            onDeleteShortcut = { shortcut -> viewModel.deleteShortcut(shortcut) },
            onSetPersonaStyle = { style -> viewModel.setPersonaStyle(style) },
            onToggleWakeWord = { enabled -> viewModel.toggleWakeWord(enabled) },
            onSetWakeWordSensitivity = { sens -> viewModel.setWakeWordSensitivity(sens) }
          )
        }
      }
    }
  }
}

