package dev.deftu.streamhider.game

import net.minecraft.client.Minecraft
import java.util.UUID

object GameState {
    private val minecraft: Minecraft
        get() = Minecraft.getInstance()

    fun ownName(): String? = minecraft.getSession().getUsername()

    fun ownId(): UUID? =
        minecraft.getSession().getProfile().getId()
            ?: ownName()?.let { UUID.nameUUIDFromBytes("OfflinePlayer:$it".toByteArray(Charsets.UTF_8)) }

    fun onlinePlayers(): List<String> =
        minecraft.connection?.onlinePlayers?.mapNotNull { it.getProfile().getName() }.orEmpty()

    fun rewrapChat() {
        minecraft.gui.getChat().rescaleChat()
    }
}
