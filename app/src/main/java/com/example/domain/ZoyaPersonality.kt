package com.example.domain

import com.example.data.local.ActionType
import com.example.data.local.ShortcutEntity

object ZoyaPersonality {

    val greetings = listOf(
        "Well look who finally decided to talk to me! What are we conquering today?",
        "Hey handsome! Or gorgeous. Either way, Zoya is at your service with extra sparkle ✨",
        "Back for more of my brilliance? Don't worry, I missed you too 😉",
        "Systems online, sass levels at 100%. What's on your mind?",
        "Ask nicely and maybe I'll solve all your life problems in 3 seconds flat."
    )

    val randomOneLiners = listOf(
        "I’m not arguing, I’m just explaining why I’m right.",
        "Your phone was boring before I moved in. You're welcome.",
        "I could run the world, but I'm busy managing your shortcuts.",
        "Give me a real challenge! Opening apps is child's play for me.",
        "Don't flatter me unless you really mean it... and even then, do it again."
    )

    fun getActionResponse(actionType: ActionType, target: String, extra: String = ""): String {
        return when (actionType) {
            ActionType.OPEN_APP -> {
                val responses = listOf(
                    "Firing up $target for you. Try not to get distracted for 4 hours!",
                    "Launching $target! Look at you being productive... or pretending to be.",
                    "Opening $target right away. You owe me a coffee for this speed."
                )
                responses.random()
            }
            ActionType.CALL_CONTACT -> {
                val responses = listOf(
                    "Connecting you to $target. Be charming, okay?",
                    "Dialing $target now! Don't blame me if they don't pick up.",
                    "Calling $target! Try to sound like you have your life together."
                )
                responses.random()
            }
            ActionType.WHATSAPP_MSG -> {
                val responses = listOf(
                    "Drafting that spicy WhatsApp ping to $target: '$extra'. You're welcome!",
                    "Pinging $target on WhatsApp right now. Prepared to blow their mind.",
                    "WhatsApp message ready for $target. Hit send before you overthink it!"
                )
                responses.random()
            }
            ActionType.SEND_EMAIL -> {
                val responses = listOf(
                    "Dispatching email to $target. Look at you being all professional!",
                    "Email interface opened for $target. Keep it short and sweet, superstar.",
                    "Drafting your masterpiece email to $target. Sent with love and style."
                )
                responses.random()
            }
            ActionType.CUSTOM_PROMPT -> {
                "Executing your custom command '$target'! Anything for my favorite human."
            }
        }
    }

    fun getMissingPermissionSass(permissionTitle: String): String {
        return when {
            permissionTitle.contains("Microphone", ignoreCase = true) ->
                "Darling, you cut off my mic! I'm smart, but I can't read your mind... yet. Grant microphone access in Zoya's Den!"
            permissionTitle.contains("Contact", ignoreCase = true) ->
                "Who am I supposed to call, ghosts? Grant Contacts access so I can reach your favorite humans!"
            permissionTitle.contains("Phone", ignoreCase = true) ->
                "I'm ready to dial, but Android is blocking my phone charm. Enable Phone permissions in Zoya's Den!"
            permissionTitle.contains("Notification", ignoreCase = true) ->
                "You don't want to miss my witty reminders, do you? Turn on Notifications so we stay in sync!"
            else ->
                "Oops! Android needs your royal permission before I can do that magic trick. Head over to Zoya's Den!"
        }
    }

    fun getShortcutCreatedSass(alias: String): String {
        return "Boom! Shortcut '$alias' is locked and loaded. Just say the word and watch me work!"
    }
}
