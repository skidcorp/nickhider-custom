package dev.deftu.streamhider.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.deftu.streamhider.Hider;
import dev.deftu.streamhider.redact.SkinMode;
import java.util.UUID;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resource.skin.DefaultSkinUtils;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.Nullable;

// Skin and cosmetic mods change the player's skin after the player list hands it over. PolyPlus,
// for one, puts back the skin you set in OneClient at priority 1500. Running later keeps a
// default skin default.
@Mixin(value = AbstractClientPlayer.class, priority = 2000)
public abstract class ClientPlayerSkinMixin {
    @ModifyReturnValue(method = "getSkinTextureLocation()Lnet/minecraft/resources/ResourceLocation;", at = @At("RETURN"))
    private ResourceLocation streamhider$keepDefaultSkin(ResourceLocation skin) {
        return this.streamhider$showsDefault() ? DefaultSkinUtils.getDefaultSkin(this.streamhider$id()) : skin;
    }

    @ModifyReturnValue(method = "getModelType", at = @At("RETURN"))
    private String streamhider$keepDefaultModel(String model) {
        return this.streamhider$showsDefault() ? DefaultSkinUtils.getDefaultModelType(this.streamhider$id()) : model;
    }

    // PolyPlus wraps this whole method for its capes, so only a wrapper of our own runs after it.
    @WrapMethod(method = "getCapeTextureLocation")
    private @Nullable ResourceLocation streamhider$hideCape(Operation<ResourceLocation> original) {
        ResourceLocation cape = original.call();
        return this.streamhider$showsDefault() ? null : cape;
    }

    @Unique
    private UUID streamhider$id() {
        return ((AbstractClientPlayer) (Object) this).getUuid();
    }

    @Unique
    private boolean streamhider$showsDefault() {
        AbstractClientPlayer self = (AbstractClientPlayer) (Object) this;
        return Hider.skinFor(self.getUuid(), self.getGameProfile().getName()) == SkinMode.DEFAULT;
    }
}
