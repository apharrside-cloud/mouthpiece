package com.pharrlabs.voice.settings

/** Preserve legacy behavior unless this is confidently an untouched fresh install. */
internal object HistoryDefault {
    @JvmStatic
    fun enabled(hasPreferences: Boolean, firstInstallTime: Long, lastUpdateTime: Long): Boolean =
        hasPreferences || firstInstallTime <= 0L || lastUpdateTime <= 0L || firstInstallTime != lastUpdateTime

    /** Missing in pre-migration backups meant enabled; invalid values do not change the setting. */
    @JvmStatic
    fun backupEnabled(settings: Map<String, Any?>): Boolean? =
        if (!settings.containsKey("history_enabled")) true else settings["history_enabled"] as? Boolean
}
