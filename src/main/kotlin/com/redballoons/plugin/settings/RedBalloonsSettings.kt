package com.redballoons.plugin.settings

import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.openapi.actionSystem.CustomShortcutSet
import com.intellij.openapi.actionSystem.KeyboardShortcut
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.util.xmlb.XmlSerializerUtil
import javax.swing.KeyStroke

@State(
    name = "RedBalloonsSettings",
    storages = [Storage("redballoons-plugin.xml")]
)
class RedBalloonsSettings : PersistentStateComponent<RedBalloonsSettings> {
    var opencodeCliPath: String = "opencode"
    var modelName: String = ""
    var isDebugEnabled: Boolean = false

    // Keyboard Shortcuts
    var keybindingSelectionMode: String = "ctrl shift SEMICOLON"
    var keybindingVibeMode: String = "ctrl shift QUOTE"
    var keybindingSearchMode: String = "ctrl shift S"
    var keybindingKillSwitch: String = "ctrl shift ESCAPE"

    // Extension Files Provider settings
    var extensionFilesProviderEnabled: Boolean = true
    var extensionFilesProviderMaxFiles: Int = 5000
    var extensionFilesProviderExcludePatterns: MutableList<String> = mutableListOf(
        ".env",
        ".env.*",
        "node_modules",
        ".git",
        "dist",
        "build",
        "*.log",
        ".DS_Store",
        "tmp",
        ".cursor"
    )

    override fun getState(): RedBalloonsSettings = this

    override fun loadState(state: RedBalloonsSettings) {
        XmlSerializerUtil.copyBean(state, this)
        try {
            applyKeybindings()
        } catch (e: Exception) {
            // ActionManager might not be initialized yet during early loadState
        }
    }

    fun applyKeybindings() {
        val actionManager = ActionManager.getInstance() ?: return
        applyShortcut(actionManager, "RedBalloons.SelectionMode", keybindingSelectionMode)
        applyShortcut(actionManager, "RedBalloons.VibeMode", keybindingVibeMode)
        applyShortcut(actionManager, "RedBalloons.SearchMode", keybindingSearchMode)
        applyShortcut(actionManager, "RedBalloons.KillSwitch", keybindingKillSwitch)
    }

    fun normalizeShortcut(shortcutString: String): String {
        val parts = shortcutString.trim().split("\\s+".toRegex())
        if (parts.isEmpty() || shortcutString.isBlank()) return ""
        val normalizedParts = parts.mapIndexed { index, part ->
            if (index == parts.lastIndex) {
                part.uppercase()
            } else {
                part.lowercase()
            }
        }
        return normalizedParts.joinToString(" ")
    }

    private fun applyShortcut(
        actionManager: ActionManager,
        actionId: String,
        shortcutString: String
    ) {
        val action = try {
            actionManager.getAction(actionId)
        } catch (e: Exception) {
            null
        } ?: return

        if (shortcutString.isBlank()) {
            action.shortcutSet = CustomShortcutSet.EMPTY
            return
        }

        try {
            val normalizedString = normalizeShortcut(shortcutString)
            if (normalizedString.isEmpty()) return
            val keyStroke = KeyStroke.getKeyStroke(normalizedString)
            if (keyStroke != null) {
                val shortcut = KeyboardShortcut(keyStroke, null)
                action.shortcutSet = CustomShortcutSet(shortcut)
            }
        } catch (e: Exception) {
            // Ignore/log invalid keybinding
        }
    }

    companion object {
        fun getInstance(): RedBalloonsSettings =
            ApplicationManager.getApplication().getService(RedBalloonsSettings::class.java)
    }
}