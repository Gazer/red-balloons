package com.redballoons.plugin.settings

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import javax.swing.KeyStroke

class RedBalloonsSettingsTest {

    @Test
    fun testDefaultKeybindings() {
        val settings = RedBalloonsSettings()
        assertEquals("ctrl shift SEMICOLON", settings.keybindingSelectionMode)
        assertEquals("ctrl shift QUOTE", settings.keybindingVibeMode)
        assertEquals("ctrl shift S", settings.keybindingSearchMode)
        assertEquals("ctrl shift ESCAPE", settings.keybindingKillSwitch)
    }

    @Test
    fun testKeyStrokeParsing() {
        val settings = RedBalloonsSettings()
        // Test parsing "ctrl shift SEMICOLON"
        val ks1 = KeyStroke.getKeyStroke("ctrl shift SEMICOLON")
        assertNotNull(ks1)

        // Test with different case to verify Java's built-in parser works or if normalize is needed.
        // java's KeyStroke.getKeyStroke("ctrl shift SEMICOLON") requires "ctrl shift SEMICOLON" (VK_ constant must be uppercase).
        // Let's verify we can normalize it using our logic:
        val shortcutString = "ctrl shift semicolon"
        val normalizedString = settings.normalizeShortcut(shortcutString)
        assertEquals("ctrl shift SEMICOLON", normalizedString)

        val ks2 = KeyStroke.getKeyStroke(normalizedString)
        assertNotNull(ks2)
        assertEquals(ks1, ks2)
    }

    @Test
    fun testNormalizeShortcutEdgeCases() {
        val settings = RedBalloonsSettings()
        assertEquals("", settings.normalizeShortcut(""))
        assertEquals("", settings.normalizeShortcut("   "))
        assertEquals("ctrl shift S", settings.normalizeShortcut("ctrl shift s"))
        assertEquals("A", settings.normalizeShortcut("a"))
        assertEquals("ctrl alt S", settings.normalizeShortcut("ctrl alt s"))
    }
}
