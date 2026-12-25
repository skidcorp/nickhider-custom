package dev.deftu.streamhider.game

import com.mojang.authlib.GameProfile
import com.mojang.authlib.minecraft.MinecraftProfileTexture
import net.minecraft.client.Minecraft
import net.minecraft.client.Session
import net.minecraft.client.resource.skin.SkinManager
import net.minecraft.resources.ResourceLocation

object OwnSkin {
    @Volatile
    private var session: Session? = null

    @JvmStatic
    @Volatile
    var skin: ResourceLocation? = null
        private set

    @JvmStatic
    @Volatile
    var model: String? = null
        private set

    @JvmStatic
    @Volatile
    var cape: ResourceLocation? = null
        private set

    @JvmStatic
    fun request() {
        val minecraft = Minecraft.getInstance()
        val current = minecraft.getSession()
        if (current === session) return
        val account = current.getProfile()
        // Offline sessions have no UUID, and the skin manager needs one.
        val id = account.getId() ?: minecraft.player?.getUuid() ?: return
        session = current
        skin = null
        model = null
        cape = null
        minecraft.getSkinManager().register(GameProfile(id, account.getName()), SkinManager.SkinTextureCallback { type, location, texture ->
            if (session !== current) return@SkinTextureCallback
            when (type) {
                MinecraftProfileTexture.Type.SKIN -> {
                    model = texture.getMetadata("model") ?: "default"
                    skin = location
                }
                MinecraftProfileTexture.Type.CAPE -> cape = location
                else -> {}
            }
        }, false)
    }
}
