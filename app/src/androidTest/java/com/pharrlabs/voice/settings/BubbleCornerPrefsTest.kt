package com.pharrlabs.voice.settings

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BubbleCornerPrefsTest {
    @Test fun rightCornerRoundTripsAndLegacyCornerDefaultsToLeft() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val sp = context.getSharedPreferences("pharr_voice", 0)
        val saved = sp.all.toMap()
        val prefs = Prefs(context)
        try {
            sp.edit().clear().commit()
            assertFalse(prefs.bubbleCornerRight)
            prefs.bubbleCorner = true
            prefs.bubbleCornerRight = true
            val exported = prefs.exportBackup()
            prefs.bubbleCornerRight = false
            assertNotNull(prefs.importBackup(exported))
            assertTrue(prefs.bubbleCornerRight)

            val legacy = Backup.encode(mapOf("bubble_corner" to true))
            assertNotNull(prefs.importBackup(legacy))
            assertTrue(prefs.bubbleCorner)
            assertFalse(prefs.bubbleCornerRight)

            val malformed = Backup.encode(mapOf("bubble_corner_right" to "not a boolean"))
            assertNotNull(prefs.importBackup(malformed))
            assertFalse(prefs.bubbleCornerRight)
        } finally {
            val edit = sp.edit().clear()
            saved.forEach { (key, value) ->
                when (value) {
                    is String -> edit.putString(key, value)
                    is Int -> edit.putInt(key, value)
                    is Boolean -> edit.putBoolean(key, value)
                    is Float -> edit.putFloat(key, value)
                    is Long -> edit.putLong(key, value)
                    is Set<*> -> edit.putStringSet(key, value.filterIsInstance<String>().toSet())
                }
            }
            edit.commit()
        }
    }
}
