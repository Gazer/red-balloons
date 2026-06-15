package com.redballoons.plugin.startup

import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.StartupActivity
import com.redballoons.plugin.settings.RedBalloonsSettings

class KeymapSetupActivity : StartupActivity {
    override fun runActivity(project: Project) {
        try {
            RedBalloonsSettings.getInstance().applyKeybindings()
        } catch (e: Exception) {
            // Log or ignore
        }
    }
}
