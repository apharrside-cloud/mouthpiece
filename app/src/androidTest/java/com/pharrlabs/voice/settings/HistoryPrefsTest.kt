package com.pharrlabs.voice.settings

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class HistoryPrefsTest {
    @Test fun explicitHistoryChoiceSurvivesPrefsReconstruction() {
        val base = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "history_test_" + UUID.randomUUID().toString()
        val context = object : ContextWrapper(base) {
            override fun getApplicationContext(): Context = this
            override fun getSharedPreferences(ignored: String?, mode: Int): SharedPreferences =
                base.getSharedPreferences(name, mode)
        }
        val sp = context.getSharedPreferences("ignored", Context.MODE_PRIVATE)
        try {
            sp.edit().putBoolean("history_enabled", false).putString("model", "kept").commit()
            assertFalse(Prefs(context).historyEnabled)
            assertEquals("kept", sp.getString("model", null))
            sp.edit().putBoolean("history_enabled", true).commit()
            assertTrue(Prefs(context).historyEnabled)
        } finally {
            base.deleteSharedPreferences(name)
        }
    }

    @Test fun legacyImportAndExplicitBackupChoicesPreserveHistoryData() {
        val base = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "history_test_" + UUID.randomUUID().toString()
        val context = object : ContextWrapper(base) {
            override fun getApplicationContext(): Context = this
            override fun getSharedPreferences(ignored: String?, mode: Int): SharedPreferences =
                base.getSharedPreferences(name, mode)
        }
        val sp = context.getSharedPreferences("ignored", Context.MODE_PRIVATE)
        try {
            sp.edit().putString("model", "existing").putString("history", "saved-data").commit()
            val prefs = Prefs(context)
            assertTrue(prefs.historyEnabled)
            prefs.historyEnabled = false
            val backup = prefs.exportBackup()
            prefs.historyEnabled = true
            assertNotNull(prefs.importBackup(backup))
            assertFalse(prefs.historyEnabled)
            assertNotNull(prefs.importBackup(Backup.encode(mapOf("model" to "legacy"))))
            assertTrue(prefs.historyEnabled)
            prefs.historyEnabled = false
            assertNotNull(prefs.importBackup(Backup.encode(mapOf("history_enabled" to "bad"))))
            assertFalse(prefs.historyEnabled)
            val malformedRaw = """{"app":"mouthpiece","version":1,"settings":{"history_enabled":{"t":"bool","v":"false"}}}"""
            assertNotNull(prefs.importBackup(malformedRaw))
            assertFalse(prefs.historyEnabled)
            prefs.historyEnabled = true
            assertNotNull(prefs.importBackup(malformedRaw))
            assertTrue(prefs.historyEnabled)
            assertEquals("saved-data", sp.getString("history", null))
            assertEquals("legacy", prefs.modelName)
        } finally {
            base.deleteSharedPreferences(name)
        }
    }
}
