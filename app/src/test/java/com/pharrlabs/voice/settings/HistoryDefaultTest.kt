package com.pharrlabs.voice.settings

import org.junit.Assert.*
import org.junit.Test

class HistoryDefaultTest {
    @Test fun freshInstallDefaultsHistoryOff() {
        assertFalse(HistoryDefault.enabled(false, 100L, 100L))
    }

    @Test fun legacyBackupWithoutHistorySettingRetainsOldEnabledDefault() {
        val settings = Backup.decode(Backup.encode(mapOf("model" to "old")), Prefs.BACKUP_KEYS)!!
        assertEquals(true, HistoryDefault.backupEnabled(settings))
    }

    @Test fun upgradesAndRestoredPreferencesPreserveLegacyEnabledDefault() {
        assertTrue(HistoryDefault.enabled(false, 100L, 200L))
        assertTrue(HistoryDefault.enabled(true, 100L, 100L))
    }

    @Test fun unknownInstallTimesPreserveLegacyEnabledDefault() {
        assertTrue(HistoryDefault.enabled(false, 0L, 0L))
        assertTrue(HistoryDefault.enabled(false, 100L, 0L))
        assertTrue(HistoryDefault.enabled(false, 0L, 100L))
    }

    @Test fun backupExplicitHistoryChoicesAreHonored() {
        assertEquals(false, HistoryDefault.backupEnabled(mapOf("history_enabled" to false)))
        assertEquals(true, HistoryDefault.backupEnabled(mapOf("history_enabled" to true)))
    }

    @Test fun malformedBackupValueIsIgnored() {
        assertNull(HistoryDefault.backupEnabled(mapOf("history_enabled" to "false")))
    }
}
