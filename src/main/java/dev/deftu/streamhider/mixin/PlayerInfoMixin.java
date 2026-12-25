package dev.deftu.streamhider.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.deftu.streamhider.Hider;
import dev.deftu.streamhider.game.OwnSkin;
import dev.deftu.streamhider.redact.SkinMode;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resource.skin.DefaultSkinUtils;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.Nullable;

@Mixin(PlayerInfo.class)
public class PlayerInfoMixin {
    @Shadow
    @Final
    private GameProfile profile;

    @ModifyReturnValue(method = "getSkinTexture", at = @At("RETURN"))
    private ResourceLocation streamhider$swapSkin(ResourceLocation skin) {
        SkinMode mode = Hider.skinFor(this.profile.getId(), this.profile.getName());
        if (mode == SkinMode.REAL) {
            OwnSkin.request();
            ResourceLocation own = OwnSkin.getSkin();
            return own != null ? own : skin;
        }
        if (mode == SkinMode.DEFAULT) {
            return DefaultSkinUtils.getDefaultSkin(this.profile.getId());
        }
        return skin;
    }

    @ModifyReturnValue(method = "getModelType", at = @At("RETURN"))
    private @Nullable String streamhider$swapModel(@Nullable String model) {
        SkinMode mode = Hider.skinFor(this.profile.getId(), this.profile.getName());
        if (mode == SkinMode.REAL) {
            return OwnSkin.getSkin() != null ? OwnSkin.getModel() : model;
        }
        if (mode == SkinMode.DEFAULT) {
            return DefaultSkinUtils.getDefaultModelType(this.profile.getId());
        }
        return model;
    }

    @ModifyReturnValue(method = "getCapeTexture", at = @At("RETURN"))
    private @Nullable ResourceLocation streamhider$swapCape(@Nullable ResourceLocation cape) {
        SkinMode mode = Hider.skinFor(this.profile.getId(), this.profile.getName());
        if (mode == SkinMode.REAL) {
            return OwnSkin.getSkin() != null ? OwnSkin.getCape() : cape;
        }
        if (mode == SkinMode.DEFAULT) {
            return null;
        }
        return cape;
    }
}
