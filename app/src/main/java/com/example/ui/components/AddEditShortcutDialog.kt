package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ActionType
import com.example.data.local.ShortcutEntity
import com.example.ui.theme.DarkBgMain
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.StatusError
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSubtle
import com.example.ui.theme.TextWhite

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditShortcutDialog(
    initialShortcut: ShortcutEntity? = null,
    onDismiss: () -> Unit,
    onSave: (ShortcutEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var aliasPhrase by remember { mutableStateOf(initialShortcut?.aliasPhrase ?: "") }
    var selectedActionType by remember { mutableStateOf(initialShortcut?.actionType ?: ActionType.OPEN_APP) }
    var targetValue by remember { mutableStateOf(initialShortcut?.targetValue ?: "") }
    var payloadExtra by remember { mutableStateOf(initialShortcut?.payloadExtra ?: "") }
    var selectedCategory by remember { mutableStateOf(initialShortcut?.category ?: "Communication") }
    var selectedColor by remember { mutableStateOf(initialShortcut?.colorHex ?: 0xFF00F5D4) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val categories = listOf("Communication", "Media", "Productivity", "System Tools", "Custom")
    val colorOptions = listOf(
        0xFF00F5D4, // Neon Cyan
        0xFFF72585, // Neon Magenta
        0xFFFFBE0B, // Radiant Gold
        0xFF4361EE, // Electric Violet
        0xFF7209B7, // Neon Purple
        0xFF10B981  // Emerald
    )

    val quickAppPresets = listOf(
        Pair("WhatsApp", "com.whatsapp"),
        Pair("YouTube", "com.google.android.youtube"),
        Pair("Spotify", "com.spotify.music"),
        Pair("Gmail", "com.google.android.gm"),
        Pair("Instagram", "com.instagram.android"),
        Pair("Maps", "com.google.android.apps.maps"),
        Pair("Calculator", "com.google.android.calculator")
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DarkSurfaceCard,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(NeonCyan.copy(alpha = 0.15f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.FlashOn,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (initialShortcut == null) "Configure Voice Shortcut" else "Edit Voice Shortcut",
                        color = TextWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Trigger Phrase Input
            Text(
                text = "VOICE TRIGGER ALIAS",
                color = TextSubtle,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = aliasPhrase,
                onValueChange = {
                    aliasPhrase = it
                    errorMessage = null
                },
                placeholder = { Text("e.g., Chill Vibes, Call Boss, Work Mode", color = TextSubtle) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = DarkBorder,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedContainerColor = DarkBgMain,
                    unfocusedContainerColor = DarkBgMain
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shortcut_alias_input")
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Action Type Selector
            Text(
                text = "ACTION TYPE",
                color = TextSubtle,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ActionType.values().forEach { actionType ->
                    val isSelected = selectedActionType == actionType
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) NeonCyan.copy(alpha = 0.2f) else DarkSurfaceElevated)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) NeonCyan else DarkBorder,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                selectedActionType = actionType
                                if (actionType == ActionType.OPEN_APP && targetValue.isEmpty()) {
                                    targetValue = "com.spotify.music"
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("action_type_${actionType.name}")
                    ) {
                        Text(
                            text = actionType.title,
                            color = if (isSelected) NeonCyan else TextMuted,
                            fontSize = 12.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Target Value
            val targetLabel = when (selectedActionType) {
                ActionType.OPEN_APP -> "PACKAGE NAME OR SELECT PRESET"
                ActionType.CALL_CONTACT -> "CONTACT NAME OR PHONE NUMBER"
                ActionType.WHATSAPP_MSG -> "WHATSAPP RECIPIENT (NAME OR NUMBER)"
                ActionType.SEND_EMAIL -> "RECIPIENT EMAIL ADDRESS"
                ActionType.CUSTOM_PROMPT -> "VOICE COMMAND PROMPT"
            }

            Text(
                text = targetLabel,
                color = TextSubtle,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = targetValue,
                onValueChange = {
                    targetValue = it
                    errorMessage = null
                },
                placeholder = {
                    val placeholderText = when (selectedActionType) {
                        ActionType.OPEN_APP -> "com.spotify.music or com.whatsapp"
                        ActionType.CALL_CONTACT -> "Mom, Sarah, +1 555 1234"
                        ActionType.WHATSAPP_MSG -> "Bestie or +1234567890"
                        ActionType.SEND_EMAIL -> "boss@company.com"
                        ActionType.CUSTOM_PROMPT -> "Give me a 30-second motivation boost"
                    }
                    Text(placeholderText, color = TextSubtle)
                },
                singleLine = selectedActionType != ActionType.CUSTOM_PROMPT,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = DarkBorder,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedContainerColor = DarkBgMain,
                    unfocusedContainerColor = DarkBgMain
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shortcut_target_input")
            )

            // Quick App Presets for OPEN_APP
            if (selectedActionType == ActionType.OPEN_APP) {
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    quickAppPresets.forEach { (name, pkg) ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(DarkSurfaceElevated)
                                .clickable {
                                    targetValue = pkg
                                    if (aliasPhrase.isEmpty()) aliasPhrase = "Open $name"
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(text = "+ $name", color = NeonCyan, fontSize = 11.5.sp)
                        }
                    }
                }
            }

            // Payload Extra for WhatsApp / Email
            if (selectedActionType == ActionType.WHATSAPP_MSG || selectedActionType == ActionType.SEND_EMAIL) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = if (selectedActionType == ActionType.WHATSAPP_MSG) "MESSAGE TEXT TO SEND" else "EMAIL BODY / NOTES",
                    color = TextSubtle,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = payloadExtra,
                    onValueChange = { payloadExtra = it },
                    placeholder = { Text("e.g., Hey! Heading over now ✨", color = TextSubtle) },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedContainerColor = DarkBgMain,
                        unfocusedContainerColor = DarkBgMain
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shortcut_payload_input")
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Category Selector
            Text(
                text = "CATEGORY",
                color = TextSubtle,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                categories.forEach { cat ->
                    val isCatSelected = selectedCategory == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isCatSelected) NeonMagenta.copy(alpha = 0.25f) else DarkSurfaceElevated)
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = cat,
                            color = if (isCatSelected) NeonMagenta else TextMuted,
                            fontSize = 12.sp,
                            fontWeight = if (isCatSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Accent Color
            Text(
                text = "ACCENT COLOR",
                color = TextSubtle,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                colorOptions.forEach { colorHex ->
                    val isColorSelected = selectedColor == colorHex
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(colorHex))
                            .clickable { selectedColor = colorHex }
                    ) {
                        if (isColorSelected) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black)
                            )
                        }
                    }
                }
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = errorMessage ?: "",
                    color = StatusError,
                    fontSize = 12.5.sp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Save Button
            Button(
                onClick = {
                    if (aliasPhrase.trim().isEmpty()) {
                        errorMessage = "Please enter a voice trigger alias phrase"
                        return@Button
                    }
                    if (targetValue.trim().isEmpty()) {
                        errorMessage = "Please enter an action target value"
                        return@Button
                    }

                    val shortcut = ShortcutEntity(
                        id = initialShortcut?.id ?: 0,
                        aliasPhrase = aliasPhrase.trim(),
                        actionType = selectedActionType,
                        targetValue = targetValue.trim(),
                        payloadExtra = payloadExtra.trim(),
                        category = selectedCategory,
                        colorHex = selectedColor,
                        isEnabled = initialShortcut?.isEnabled ?: true,
                        usageCount = initialShortcut?.usageCount ?: 0
                    )
                    onSave(shortcut)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonCyan,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_shortcut_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = "Save",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (initialShortcut == null) "Create Shortcut" else "Save Changes",
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
