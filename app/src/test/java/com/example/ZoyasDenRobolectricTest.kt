package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.ActionType
import com.example.data.local.ShortcutDao
import com.example.data.local.ShortcutEntity
import com.example.data.local.ZoyaDatabase
import com.example.data.repository.ShortcutRepository
import com.example.domain.DeviceActionManager
import com.example.domain.ZoyaPersonality
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ZoyasDenRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: ZoyaDatabase
    private lateinit var dao: ShortcutDao
    private lateinit var repository: ShortcutRepository
    private lateinit var deviceManager: DeviceActionManager

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, ZoyaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.shortcutDao()
        repository = ShortcutRepository(dao)
        deviceManager = DeviceActionManager(context)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun testPermissionsManagementList() {
        val permissions = deviceManager.getAllPermissionStates()
        // Must contain microphone, contacts, phone, notifications
        assertEquals(4, permissions.size)
        val permIds = permissions.map { it.id }
        assertTrue(permIds.contains("microphone"))
        assertTrue(permIds.contains("contacts"))
        assertTrue(permIds.contains("phone"))
        assertTrue(permIds.contains("notifications"))

        // Rationale and sassy quotes exist
        permissions.forEach { perm ->
            assertTrue(perm.title.isNotBlank())
            assertTrue(perm.description.isNotBlank())
            assertTrue(perm.sassyDeniedQuote.isNotBlank())
        }
    }

    @Test
    fun testAppIntegrationsDirectory() {
        val apps = deviceManager.getKnownAppIntegrations()
        assertTrue(apps.isNotEmpty())
        assertTrue(apps.size >= 8)

        val appNames = apps.map { it.appName }
        assertTrue(appNames.contains("WhatsApp"))
        assertTrue(appNames.contains("YouTube"))
        assertTrue(appNames.contains("Spotify"))
        assertTrue(appNames.contains("Gmail"))

        apps.forEach { app ->
            assertTrue(app.packageName.isNotBlank())
            assertTrue(app.capabilities.isNotEmpty())
        }
    }

    @Test
    fun testCustomShortcutCrudOperations() = runBlocking {
        // Seed default shortcuts
        repository.seedDefaultsIfEmpty()
        val initialList = repository.allShortcuts.first()
        assertTrue(initialList.isNotEmpty())

        // Insert new custom shortcut
        val custom = ShortcutEntity(
            aliasPhrase = "Work Focus",
            actionType = ActionType.OPEN_APP,
            targetValue = "com.spotify.music",
            payloadExtra = "",
            category = "Productivity",
            colorHex = 0xFF00F5D4
        )
        val id = repository.insertShortcut(custom)
        assertTrue(id > 0)

        // Find matching shortcut by voice alias
        val matched = repository.findMatchingShortcut("Hey Zoya, turn on work focus please")
        assertNotNull(matched)
        assertEquals("Work Focus", matched?.aliasPhrase)

        // Toggle enabled state
        repository.toggleEnabled(id, false)
        val updatedList = repository.allShortcuts.first()
        val found = updatedList.find { it.id == id }
        assertNotNull(found)
        assertFalse(found!!.isEnabled)

        // Record usage
        repository.recordUsage(id)
        val afterUsage = repository.allShortcuts.first().find { it.id == id }
        assertEquals(1, afterUsage?.usageCount)

        // Delete shortcut
        repository.deleteShortcut(id)
        val afterDelete = repository.allShortcuts.first().find { it.id == id }
        assertTrue(afterDelete == null)
    }

    @Test
    fun testZoyaPersonalityResponses() {
        val actionSuccessSass = ZoyaPersonality.getActionSuccessSass("WhatsApp", "Friend")
        assertTrue(actionSuccessSass.isNotBlank())

        val missingPermSass = ZoyaPersonality.getMissingPermissionSass("Microphone")
        assertTrue(missingPermSass.contains("Microphone") || missingPermSass.contains("permission") || missingPermSass.isNotBlank())

        val shortcutSass = ZoyaPersonality.getShortcutCreatedSass("Chill Vibes")
        assertTrue(shortcutSass.contains("Chill Vibes"))
    }
}
