package com.redballoons.plugin.settings

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import javax.swing.KeyStroke

class RedBalloonsSettingsTest {

    @Test
    fun testDefaultShortcutsParsing() {
        val selectionKey = KeyStroke.getKeyStroke("ctrl shift SEMICOLON")
        assertNotNull(selectionKey, "ctrl shift SEMICOLON should parse correctly")

        val vibeKey = KeyStroke.getKeyStroke("ctrl shift QUOTE")
        assertNotNull(vibeKey, "ctrl shift QUOTE should parse correctly")

        val searchKey = KeyStroke.getKeyStroke("ctrl shift S")
        assertNotNull(searchKey, "ctrl shift S should parse correctly")

        val killSwitchKey = KeyStroke.getKeyStroke("ctrl shift ESCAPE")
        assertNotNull(killSwitchKey, "ctrl shift ESCAPE should parse correctly")
    }

    @Test
    fun testGetShortcutSet() {
        val shortcutSet = RedBalloonsSettings.getShortcutSet("ctrl shift S")
        assertNotNull(shortcutSet, "ShortcutSet should not be null")
        assertFalse(shortcutSet.shortcuts.isEmpty(), "Should contain shortcuts")
    }

    @Test
    fun testEmptyAndInvalidShortcuts() {
        val emptyShortcutSet = RedBalloonsSettings.getShortcutSet("")
        assertTrue(emptyShortcutSet.shortcuts.isEmpty(), "Empty string should return empty ShortcutSet")

        val invalidShortcutSet = RedBalloonsSettings.getShortcutSet("invalid_key_string")
        assertTrue(invalidShortcutSet.shortcuts.isEmpty(), "Invalid string should return empty ShortcutSet")
    }
}
