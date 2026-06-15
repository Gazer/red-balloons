package com.redballoons.plugin.settings

import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.openapi.actionSystem.CustomShortcutSet
import com.intellij.openapi.actionSystem.KeyboardShortcut
import com.intellij.openapi.actionSystem.ShortcutSet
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

    // Keybindings configuration
    var selectionModeShortcut: String = "ctrl shift SEMICOLON"
    var vibeModeShortcut: String = "ctrl shift QUOTE"
    var searchModeShortcut: String = "ctrl shift S"
    var killSwitchShortcut: String = "ctrl shift ESCAPE"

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
        ApplicationManager.getApplication().invokeLater {
            applyShortcuts()
        }
    }

    fun applyShortcuts() {
        val actionManager = ActionManager.getInstance()
        
        fun updateShortcut(actionId: String, shortcutStr: String) {
            val action = actionManager.getAction(actionId) ?: return
            if (shortcutStr.isBlank()) {
                action.shortcutSet = CustomShortcutSet.EMPTY
                return
            }
            val keyStroke = KeyStroke.getKeyStroke(shortcutStr)
            if (keyStroke != null) {
                val keyboardShortcut = KeyboardShortcut(keyStroke, null)
                action.shortcutSet = CustomShortcutSet(keyboardShortcut)
            } else {
                action.shortcutSet = CustomShortcutSet.EMPTY
            }
        }

        updateShortcut("RedBalloons.SelectionMode", selectionModeShortcut)
        updateShortcut("RedBalloons.VibeMode", vibeModeShortcut)
        updateShortcut("RedBalloons.SearchMode", searchModeShortcut)
        updateShortcut("RedBalloons.KillSwitch", killSwitchShortcut)
    }

    companion object {
        fun getInstance(): RedBalloonsSettings =
            ApplicationManager.getApplication().getService(RedBalloonsSettings::class.java)

        fun getShortcutSet(shortcutStr: String): ShortcutSet {
            if (shortcutStr.isBlank()) {
                return CustomShortcutSet.EMPTY
            }
            val keyStroke = KeyStroke.getKeyStroke(shortcutStr)
            return if (keyStroke != null) {
                CustomShortcutSet(KeyboardShortcut(keyStroke, null))
            } else {
                CustomShortcutSet.EMPTY
            }
        }
    }
}