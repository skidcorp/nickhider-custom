package dev.deftu.streamhider.redact

object Nicknames {
    private val announcements = arrayOf(
        Regex("""(?i)^You are (?:now|currently|still) nicked as (\w{1,16})"""),
        Regex("""(?i)^Your nick(?:name)? (?:is now|has been set to|was set to|has been changed to) ~?(\w{1,16})"""),
        Regex("""(?i)^You are now known as ~?(\w{1,16})"""),
    )

    // Every announcement above says "nick" or "known as".
    fun detect(plain: String): String? {
        if (!plain.contains("nick", ignoreCase = true) && !plain.contains("known as", ignoreCase = true)) return null
        val text = plain.trim()
        for (announcement in announcements) announcement.find(text)?.let { return it.groupValues[1] }
        return null
    }

    fun add(list: String, nickname: String): String? {
        val existing = CustomRules.names(list)
        if (existing.any { it.equals(nickname, ignoreCase = true) }) return null
        return (existing + nickname).joinToString("\n")
    }
}
