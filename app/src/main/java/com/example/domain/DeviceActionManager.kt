package com.example.domain

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.provider.ContactsContract
import androidx.core.content.ContextCompat
import com.example.data.local.ActionType
import com.example.data.local.ShortcutEntity

class DeviceActionManager(private val context: Context) {

    fun checkPermission(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    }

    fun getAllPermissionStates(): List<PermissionItem> {
        val hasMic = checkPermission(Manifest.permission.RECORD_AUDIO)
        val hasContacts = checkPermission(Manifest.permission.READ_CONTACTS)
        val hasPhone = checkPermission(Manifest.permission.CALL_PHONE)
        val hasNotification = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            checkPermission(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            true
        }

        return listOf(
            PermissionItem(
                id = "microphone",
                permissionKey = Manifest.permission.RECORD_AUDIO,
                title = "Microphone Access",
                description = "Required for live voice listening, wake-word detection, and continuous speech.",
                sassyDeniedQuote = "I can't hear your gorgeous voice without this! Turn it on already.",
                isGranted = hasMic
            ),
            PermissionItem(
                id = "contacts",
                permissionKey = Manifest.permission.READ_CONTACTS,
                title = "Contacts Directory",
                description = "Enables voice dialing and sending WhatsApp/SMS messages to your contact list.",
                sassyDeniedQuote = "How am I supposed to call your bestie if I don't know who they are?",
                isGranted = hasContacts
            ),
            PermissionItem(
                id = "phone",
                permissionKey = Manifest.permission.CALL_PHONE,
                title = "Phone Calling",
                description = "Allows Zoya to directly place outgoing voice calls on your behalf.",
                sassyDeniedQuote = "I'm ready to place calls, but Android is putting me on mute. Grant it!",
                isGranted = hasPhone
            ),
            PermissionItem(
                id = "notifications",
                permissionKey = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Manifest.permission.POST_NOTIFICATIONS
                } else {
                    "android.permission.POST_NOTIFICATIONS"
                },
                title = "Notifications & Alerts",
                description = "Keeps Zoya active in the background and delivers witty reminders and status.",
                sassyDeniedQuote = "You don't want to miss my witty alerts, do you? Tap to enable!",
                isGranted = hasNotification
            )
        )
    }

    fun getKnownAppIntegrations(): List<AppIntegrationInfo> {
        val pm = context.packageManager

        val knownApps = listOf(
            AppIntegrationInfo(
                packageName = "com.whatsapp",
                appName = "WhatsApp",
                category = "Communication",
                description = "Direct voice messaging, quick chats, and contact pings",
                capabilities = listOf("Send Instant Message", "Open Chat by Contact", "Voice Note Trigger"),
                isInstalled = isAppInstalled(pm, "com.whatsapp"),
                deepLinkAction = "whatsapp://send"
            ),
            AppIntegrationInfo(
                packageName = "com.google.android.youtube",
                appName = "YouTube",
                category = "Media & Entertainment",
                description = "Search videos, play music, and browse trending content",
                capabilities = listOf("Play Video by Voice", "Search Channel", "Trending Feed"),
                isInstalled = isAppInstalled(pm, "com.google.android.youtube"),
                deepLinkAction = "https://www.youtube.com"
            ),
            AppIntegrationInfo(
                packageName = "com.spotify.music",
                appName = "Spotify",
                category = "Media & Entertainment",
                description = "Stream playlists, favorite tracks, and artist radio",
                capabilities = listOf("Play Playlist", "Voice Search Music", "Resume Playback"),
                isInstalled = isAppInstalled(pm, "com.spotify.music"),
                deepLinkAction = "spotify://"
            ),
            AppIntegrationInfo(
                packageName = "com.google.android.gm",
                appName = "Gmail",
                category = "Productivity",
                description = "Draft professional emails, search messages, and check inboxes",
                capabilities = listOf("Voice Email Compose", "Quick Recipient Fill", "Subject Preset"),
                isInstalled = isAppInstalled(pm, "com.google.android.gm"),
                deepLinkAction = "mailto:"
            ),
            AppIntegrationInfo(
                packageName = "com.instagram.android",
                appName = "Instagram",
                category = "Social",
                description = "Open feed, check direct messages, and browse reels",
                capabilities = listOf("Launch Camera/Stories", "Open Direct Messages", "Quick Feed"),
                isInstalled = isAppInstalled(pm, "com.instagram.android"),
                deepLinkAction = "instagram://"
            ),
            AppIntegrationInfo(
                packageName = "com.google.android.apps.maps",
                appName = "Google Maps",
                category = "Navigation",
                description = "Turn-by-turn directions, place search, and traffic conditions",
                capabilities = listOf("Navigate to Address", "Find Nearby Cafes", "Traffic Route"),
                isInstalled = isAppInstalled(pm, "com.google.android.apps.maps"),
                deepLinkAction = "geo:0,0"
            ),
            AppIntegrationInfo(
                packageName = "com.google.android.calculator",
                appName = "Calculator",
                category = "System Tools",
                description = "Perform complex math or quick expense calculations",
                capabilities = listOf("Quick Math", "Launch Tools", "Unit Converter"),
                isInstalled = isAppInstalled(pm, "com.google.android.calculator") || isAppInstalled(pm, "com.android.calculator2"),
                deepLinkAction = "calc"
            ),
            AppIntegrationInfo(
                packageName = "com.google.android.calendar",
                appName = "Google Calendar",
                category = "Productivity",
                description = "Schedule meetings, view daily agenda, and add reminders",
                capabilities = listOf("View Day Schedule", "Create New Event", "Set Reminders"),
                isInstalled = isAppInstalled(pm, "com.google.android.calendar"),
                deepLinkAction = "content://com.android.calendar/time"
            ),
            AppIntegrationInfo(
                packageName = "com.google.android.dialer",
                appName = "Phone Dialer",
                category = "Communication",
                description = "Native voice calling, speed dial, and voicemail",
                capabilities = listOf("Direct Number Dial", "Open Keypad", "Call History"),
                isInstalled = true,
                deepLinkAction = "tel:"
            ),
            AppIntegrationInfo(
                packageName = "com.google.android.contacts",
                appName = "Contacts",
                category = "Communication",
                description = "Lookup phone numbers, emails, and address book",
                capabilities = listOf("Lookup Contact", "Create Contact", "Group Lists"),
                isInstalled = true,
                deepLinkAction = "content://contacts/people"
            )
        )

        return knownApps
    }

    private fun isAppInstalled(pm: PackageManager, packageName: String): Boolean {
        return try {
            pm.getPackageInfo(packageName, 0)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun openApp(packageName: String): Result<String> {
        return try {
            val pm = context.packageManager
            val intent = pm.getLaunchIntentForPackage(packageName)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                val appLabel = pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString()
                Result.success("Successfully launched $appLabel")
            } else {
                // Try fallback market intent or generic intent
                val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(marketIntent)
                Result.success("Opening store for $packageName")
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun searchAndCallContact(contactQuery: String): Result<String> {
        val phoneNumber = if (contactQuery.all { it.isDigit() || it == '+' || it == '-' || it == ' ' }) {
            contactQuery.trim()
        } else {
            lookupContactNumber(contactQuery) ?: contactQuery
        }

        return try {
            val hasCallPermission = checkPermission(Manifest.permission.CALL_PHONE)
            val intent = if (hasCallPermission) {
                Intent(Intent.ACTION_CALL, Uri.parse("tel:$phoneNumber")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            } else {
                Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumber")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            context.startActivity(intent)
            Result.success("Calling $contactQuery ($phoneNumber)")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun lookupContactNumber(name: String): String? {
        if (!checkPermission(Manifest.permission.READ_CONTACTS)) return null
        return try {
            val uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
            )
            val selection = "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ?"
            val selectionArgs = arrayOf("%$name%")
            val cursor: Cursor? = context.contentResolver.query(uri, projection, selection, selectionArgs, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val numberIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                    if (numberIndex != -1) {
                        return it.getString(numberIndex)
                    }
                }
            }
            null
        } catch (e: Exception) {
            null
        }
    }

    fun sendWhatsAppMessage(contactNameOrPhone: String, message: String): Result<String> {
        return try {
            val cleanNumber = contactNameOrPhone.filter { it.isDigit() }
            val intent = if (cleanNumber.isNotEmpty() && cleanNumber.length >= 7) {
                val url = "https://api.whatsapp.com/send?phone=$cleanNumber&text=${Uri.encode(message)}"
                Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                    setPackage("com.whatsapp")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            } else {
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    setPackage("com.whatsapp")
                    putExtra(Intent.EXTRA_TEXT, message)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            context.startActivity(intent)
            Result.success("Sending message to $contactNameOrPhone on WhatsApp")
        } catch (e: Exception) {
            // Fallback to generic send
            try {
                val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, message)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(Intent.createChooser(fallbackIntent, "Send message via").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                })
                Result.success("Shared message: '$message'")
            } catch (err: Exception) {
                Result.failure(err)
            }
        }
    }

    fun sendEmail(recipient: String, subject: String = "", body: String = ""): Result<String> {
        return try {
            val mailtoUri = Uri.parse("mailto:$recipient?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}")
            val emailIntent = Intent(Intent.ACTION_SENDTO, mailtoUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(emailIntent)
            Result.success("Composing email to $recipient")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun executeShortcut(shortcut: ShortcutEntity): String {
        return when (shortcut.actionType) {
            ActionType.OPEN_APP -> {
                openApp(shortcut.targetValue)
                ZoyaPersonality.getActionResponse(ActionType.OPEN_APP, shortcut.aliasPhrase)
            }
            ActionType.CALL_CONTACT -> {
                searchAndCallContact(shortcut.targetValue)
                ZoyaPersonality.getActionResponse(ActionType.CALL_CONTACT, shortcut.targetValue)
            }
            ActionType.WHATSAPP_MSG -> {
                sendWhatsAppMessage(shortcut.targetValue, shortcut.payloadExtra)
                ZoyaPersonality.getActionResponse(ActionType.WHATSAPP_MSG, shortcut.targetValue, shortcut.payloadExtra)
            }
            ActionType.SEND_EMAIL -> {
                sendEmail(shortcut.targetValue, subject = "Message via Zoya", body = shortcut.payloadExtra)
                ZoyaPersonality.getActionResponse(ActionType.SEND_EMAIL, shortcut.targetValue)
            }
            ActionType.CUSTOM_PROMPT -> {
                ZoyaPersonality.getActionResponse(ActionType.CUSTOM_PROMPT, shortcut.aliasPhrase)
            }
        }
    }
}
