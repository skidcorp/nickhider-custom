package dev.deftu.streamhider

import dev.deftu.streamhider.config.StreamHiderConfig
import dev.deftu.streamhider.redact.ColorCodes
import dev.deftu.streamhider.redact.HideSettings
import dev.deftu.streamhider.redact.LegacyText
import dev.deftu.streamhider.redact.OwnName
import dev.deftu.streamhider.redact.Pseudonyms
import dev.deftu.streamhider.redact.Rules
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ColoredNameTest {
    private fun hide(text: String, custom: String, own: String = "RealName"): String {
        val settings = HideSettings(ownName = own, ownMode = OwnName.CUSTOM, nicknames = listOf("Nicked"), customName = custom)
        return LegacyText.redact(text, Rules.build(settings, Pseudonyms()))
    }

    @Test
    fun `colours the name and gives the text after it its old colour back`() {
        assertEquals("§7[VIP] §cYou§r§7: hi", hide("§7[VIP] RealName: hi", "&cYou"))
        assertEquals("§7§l§cYou§r§7§l: hi", hide("§7§lNicked: hi", "&cYou"))
        assertEquals("§cYou§r joined", hide("RealName joined", "&cYou"))
    }

    @Test
    fun `codes inside the hidden name still apply after it`() {
        assertEquals("§aYou§r§b!", hide("Real§bName!", "&aYou"))
    }

    @Test
    fun `supports several codes and keeps a plain ampersand`() {
        assertEquals("§6Two§e§lTone§r", hide("RealName", "&6Two&e&lTone"))
        assertEquals("R & Z&z", hide("RealName", "R & Z&z"))
    }

    @Test
    fun `can colour your real name`() {
        assertEquals("§bRealName§r", hide("RealName", "&bRealName"))
    }

    @Test
    fun `a second pass changes nothing`() {
        for (custom in listOf("&bRealName", "&b&lRealName", "&bReal&cName", "&cYou")) {
            val once = hide("§7Hi RealName, RealName§f!", custom)
            assertEquals(once, hide(once, custom))
        }
    }

    @Test
    fun `alts and other players take codes too`() {
        val settings = HideSettings(ownName = "Me", alts = listOf("AltA", "AltB"), altName = "&eAlt", hideOthers = true, otherPrefix = "&7Player", others = listOf("Steve"))
        val rules = Rules.build(settings, Pseudonyms())
        assertEquals("§eAlt§r §eAlt 2§r §7Player 1§r", LegacyText.redact("AltA AltB Steve", rules))
    }

    @Test
    fun `codes don't count towards the length limit`() {
        val name = "&a" + "x".repeat(16)
        assertEquals(name, ColorCodes.take(name, 16))
        assertEquals(name, ColorCodes.take(name + "y", 16))
        val regex = Regex(StreamHiderConfig.NAME_REGEX)
        assertTrue(regex.matches(name))
        assertTrue(regex.matches("&6Two&eTone"))
        assertFalse(regex.matches(name + "y"))
        assertFalse(regex.matches("&a"))
        assertFalse(regex.matches("&a&b".repeat(40) + "y".repeat(17)))
    }
}
