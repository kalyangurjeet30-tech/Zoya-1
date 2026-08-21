package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ShortcutEntity
import com.example.domain.AppIntegrationInfo
import com.example.domain.PermissionItem
import com.example.domain.ZoyaPersonaStyle
import com.example.ui.components.AddEditShortcutDialog
import com.example.ui.components.AppIntegrationCard
import com.example.ui.components.PermissionCard
import com.example.ui.components.ShortcutCard
import com.example.ui.theme.DarkBgMain
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.DarkSurfaceGlass
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.StatusActive
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSubtle
import com.example.ui.theme.TextWhite
import com.example.ui.viewmodel.DenSubTab
import com.example.ui.viewmodel.ZoyaUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ZoyasDenScreen(
    uiState: ZoyaUiState,
    shortcuts: List<ShortcutEntity>,
    onBackToAssistant: () -> Unit,
    onSelectSubTab: (DenSubTab) -> Unit,
    onRefreshPermissions: () -> Unit,
    onLaunchAppTest: (AppIntegrationInfo) -> Unit,
    onExecuteShortcut: (ShortcutEntity) -> Unit,
    onSaveShortcut: (ShortcutEntity) -> Unit,
    onToggleShortcut: (ShortcutEntity, Boolean) -> Unit,
    onDeleteShortcut: (ShortcutEntity) -> Unit,
    onSetPersonaStyle: (ZoyaPersonaStyle) -> Unit,
    onToggleWakeWord: (Boolean) -> Unit,
    onSetWakeWordSensitivity: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var editingShortcut by remember { mutableStateOf<ShortcutEntity?>(null) }
    var isAddShortcutOpen by remember { mutableStateOf(false) }
    var shortcutSearchQuery by remember { mutableStateOf("") }
    var appSearchQuery by remember { mutableStateOf("") }
    var selectedAppCategory by remember { mutableStateOf("All") }

    // Permission Request Launchers
    var targetPermissionToRequest by remember { mutableStateOf<String?>(null) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        onRefreshPermissions()
    }

    val multiplePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        onRefreshPermissions()
    }

    val openSettings = {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    Surface(
        color = DarkBgMain,
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Top Header: Back button + Title
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBackToAssistant,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(DarkSurfaceElevated)
                            .testTag("den_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Assistant",
                            tint = NeonCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Zoya's Den",
                                color = TextWhite,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "👑", fontSize = 16.sp)
                        }
                        Text(
                            text = "Control Center, Permissions & Shortcuts",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                }

                // Quick Add Shortcut Button in Header
                if (uiState.currentDenSubTab == DenSubTab.SHORTCUTS) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(NeonCyan)
                            .clickable { isAddShortcutOpen = true }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("header_add_shortcut_btn")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add Shortcut",
                                tint = Color.Black,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "New Alias",
                                color = Color.Black,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Sub Navigation Tabs
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(DenSubTab.values()) { subTab ->
                    val isSelected = uiState.currentDenSubTab == subTab
                    val tabIcon = when (subTab) {
                        DenSubTab.PERMISSIONS -> Icons.Default.Security
                        DenSubTab.APPS -> Icons.Default.Apps
                        DenSubTab.SHORTCUTS -> Icons.Default.FlashOn
                        DenSubTab.PERSONA -> Icons.Default.AutoAwesome
                    }

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) NeonCyan.copy(alpha = 0.2f) else DarkSurfaceCard
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) NeonCyan else DarkBorder
                        ),
                        modifier = Modifier
                            .clickable { onSelectSubTab(subTab) }
                            .testTag("den_tab_${subTab.name.lowercase()}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                        ) {
                            Icon(
                                imageVector = tabIcon,
                                contentDescription = subTab.title,
                                tint = if (isSelected) NeonCyan else TextMuted,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = subTab.title,
                                color = if (isSelected) NeonCyan else TextWhite,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Tab Content
            when (uiState.currentDenSubTab) {
                // 1. PERMISSIONS TAB
                DenSubTab.PERMISSIONS -> {
                    val grantedCount = uiState.permissions.count { it.isGranted }
                    val totalCount = uiState.permissions.size
                    val allGranted = grantedCount == totalCount && totalCount > 0

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("permissions_list")
                    ) {
                        item {
                            // Status Summary Banner
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (allGranted) DarkSurfaceCard else DarkSurfaceElevated
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (allGranted) StatusActive.copy(alpha = 0.4f) else RadiantGold.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(CircleShape)
                                                .background(if (allGranted) StatusActive.copy(alpha = 0.2f) else StatusWarning.copy(alpha = 0.2f))
                                        ) {
                                            Icon(
                                                imageVector = if (allGranted) Icons.Default.CheckCircle else Icons.Default.Warning,
                                                contentDescription = null,
                                                tint = if (allGranted) StatusActive else StatusWarning,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column {
                                            Text(
                                                text = if (allGranted) "All Permissions Granted" else "$grantedCount of $totalCount Authorized",
                                                color = TextWhite,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = if (allGranted) "Zoya has complete device control access" else "Grant remaining permissions for full voice capabilities",
                                                color = TextMuted,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }

                                    if (!allGranted) {
                                        Button(
                                            onClick = {
                                                val ungranted = uiState.permissions.filter { !it.isGranted }.map { it.permissionKey }.toTypedArray()
                                                multiplePermissionLauncher.launch(ungranted)
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = NeonCyan,
                                                contentColor = Color.Black
                                            ),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.testTag("grant_all_permissions_btn")
                                        ) {
                                            Text(
                                                text = "Grant All",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        items(uiState.permissions) { item ->
                            PermissionCard(
                                item = item,
                                onRequestPermission = {
                                    targetPermissionToRequest = item.permissionKey
                                    permissionLauncher.launch(item.permissionKey)
                                },
                                onOpenSettings = openSettings
                            )
                        }

                        item {
                            Spacer(modifier = Modifier.height(20.dp))
                        }
                    }
                }

                // 2. APPS DIRECTORY TAB
                DenSubTab.APPS -> {
                    val categories = listOf("All", "Communication", "Media & Entertainment", "Productivity", "Navigation", "System Tools")

                    val filteredApps = uiState.apps.filter { app ->
                        val matchesCategory = selectedAppCategory == "All" || app.category.contains(selectedAppCategory, ignoreCase = true)
                        val matchesSearch = app.appName.contains(appSearchQuery, ignoreCase = true) ||
                                app.packageName.contains(appSearchQuery, ignoreCase = true) ||
                                app.description.contains(appSearchQuery, ignoreCase = true)
                        matchesCategory && matchesSearch
                    }

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("app_directory_list")
                    ) {
                        item {
                            // Search bar
                            OutlinedTextField(
                                value = appSearchQuery,
                                onValueChange = { appSearchQuery = it },
                                placeholder = { Text("Search integrated apps...", color = TextSubtle, fontSize = 13.sp) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Search",
                                        tint = TextMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NeonCyan,
                                    unfocusedBorderColor = DarkBorder,
                                    focusedTextColor = TextWhite,
                                    unfocusedTextColor = TextWhite,
                                    focusedContainerColor = DarkSurfaceCard,
                                    unfocusedContainerColor = DarkSurfaceCard
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("app_search_input")
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Category Filter Chips
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(categories) { cat ->
                                    val isSelected = selectedAppCategory == cat
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSelected) NeonMagenta.copy(alpha = 0.25f) else DarkSurfaceElevated)
                                            .clickable { selectedAppCategory = cat }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = cat,
                                            color = if (isSelected) NeonMagenta else TextMuted,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        items(filteredApps) { appInfo ->
                            AppIntegrationCard(
                                appInfo = appInfo,
                                onLaunchTest = { onLaunchAppTest(appInfo) }
                            )
                        }

                        item {
                            Spacer(modifier = Modifier.height(20.dp))
                        }
                    }
                }

                // 3. VOICE SHORTCUTS & ALIASES TAB
                DenSubTab.SHORTCUTS -> {
                    val filteredShortcuts = shortcuts.filter {
                        it.aliasPhrase.contains(shortcutSearchQuery, ignoreCase = true) ||
                                it.targetValue.contains(shortcutSearchQuery, ignoreCase = true) ||
                                it.category.contains(shortcutSearchQuery, ignoreCase = true)
                    }

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("shortcuts_list")
                    ) {
                        item {
                            // Header description banner & stats
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "Voice Command Aliases",
                                                color = TextWhite,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(text = "⚡", fontSize = 16.sp)
                                        }

                                        Text(
                                            text = "${shortcuts.count { it.isEnabled }} of ${shortcuts.size} active",
                                            color = NeonCyan,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = "Assign custom trigger phrases to open apps, dial contacts, or send WhatsApp messages instantly with voice.",
                                        color = TextMuted,
                                        fontSize = 12.5.sp,
                                        lineHeight = 17.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Search bar & Add Button
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = shortcutSearchQuery,
                                    onValueChange = { shortcutSearchQuery = it },
                                    placeholder = { Text("Filter aliases...", color = TextSubtle, fontSize = 13.sp) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Search,
                                            contentDescription = "Search",
                                            tint = TextMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = NeonCyan,
                                        unfocusedBorderColor = DarkBorder,
                                        focusedTextColor = TextWhite,
                                        unfocusedTextColor = TextWhite,
                                        focusedContainerColor = DarkSurfaceCard,
                                        unfocusedContainerColor = DarkSurfaceCard
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("shortcut_search_input")
                                )

                                Spacer(modifier = Modifier.width(10.dp))

                                Button(
                                    onClick = { isAddShortcutOpen = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NeonCyan,
                                        contentColor = Color.Black
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .height(52.dp)
                                        .testTag("add_shortcut_main_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Add",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Create",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        if (filteredShortcuts.isEmpty()) {
                            item {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp)
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(text = "✨", fontSize = 36.sp)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "No shortcuts found",
                                            color = TextWhite,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Tap 'Create' to configure your first voice alias.",
                                            color = TextMuted,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        } else {
                            items(filteredShortcuts, key = { it.id }) { shortcut ->
                                ShortcutCard(
                                    shortcut = shortcut,
                                    onExecute = { onExecuteShortcut(shortcut) },
                                    onToggle = { isEnabled -> onToggleShortcut(shortcut, isEnabled) },
                                    onEdit = { editingShortcut = shortcut },
                                    onDelete = { onDeleteShortcut(shortcut) }
                                )
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(20.dp))
                        }
                    }
                }

                // 4. PERSONA & AUDIO TUNING TAB
                DenSubTab.PERSONA -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("persona_settings_list")
                    ) {
                        item {
                            Text(
                                text = "ZOYA PERSONALITY STYLE",
                                color = TextSubtle,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }

                        items(ZoyaPersonaStyle.values()) { style ->
                            val isSelected = uiState.personaStyle == style
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) NeonMagenta.copy(alpha = 0.15f) else DarkSurfaceCard
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) NeonMagenta else DarkBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSetPersonaStyle(style) }
                                    .testTag("persona_style_${style.name.lowercase()}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) NeonMagenta.copy(alpha = 0.25f) else DarkSurfaceElevated)
                                    ) {
                                        Text(
                                            text = when (style) {
                                                ZoyaPersonaStyle.EXTRA_SASSY -> "💅"
                                                ZoyaPersonaStyle.PLAYFUL_FLIRTY -> "✨"
                                                ZoyaPersonaStyle.SHARP_WITTY -> "⚡"
                                                ZoyaPersonaStyle.BOSS_MODE -> "👑"
                                            },
                                            fontSize = 20.sp
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(14.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = style.displayName,
                                            color = TextWhite,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = style.tagline,
                                            color = TextMuted,
                                            fontSize = 12.5.sp
                                        )
                                    }

                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Selected",
                                            tint = NeonMagenta,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "BACKGROUND WAKE-WORD DETECTION",
                                color = TextSubtle,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                                border = BorderStroke(1.dp, DarkBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Wake Phrase: \"Zoya\"",
                                                color = TextWhite,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "Listen for wake-word while running in background service",
                                                color = TextMuted,
                                                fontSize = 12.sp
                                            )
                                        }

                                        Switch(
                                            checked = uiState.isWakeWordEnabled,
                                            onCheckedChange = onToggleWakeWord,
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = Color.Black,
                                                checkedTrackColor = NeonCyan
                                            ),
                                            modifier = Modifier.testTag("wake_word_switch")
                                        )
                                    }

                                    if (uiState.isWakeWordEnabled) {
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "Mic Sensitivity",
                                                color = TextMuted,
                                                fontSize = 13.sp
                                            )
                                            Text(
                                                text = "${(uiState.wakeWordSensitivity * 100).toInt()}%",
                                                color = NeonCyan,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Slider(
                                            value = uiState.wakeWordSensitivity,
                                            onValueChange = onSetWakeWordSensitivity,
                                            valueRange = 0.2f..1.0f,
                                            colors = SliderDefaults.colors(
                                                thumbColor = NeonCyan,
                                                activeTrackColor = NeonCyan,
                                                inactiveTrackColor = DarkSurfaceElevated
                                            ),
                                            modifier = Modifier.testTag("sensitivity_slider")
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(20.dp))
                        }
                    }
                }
            }
        }
    }

    // Modal Sheet for Adding/Editing Shortcut
    if (isAddShortcutOpen || editingShortcut != null) {
        AddEditShortcutDialog(
            initialShortcut = editingShortcut,
            onDismiss = {
                isAddShortcutOpen = false
                editingShortcut = null
            },
            onSave = { shortcut ->
                onSaveShortcut(shortcut)
                isAddShortcutOpen = false
                editingShortcut = null
            }
        )
    }
}
