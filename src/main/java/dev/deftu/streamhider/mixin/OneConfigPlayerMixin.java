package dev.deftu.streamhider.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.deftu.streamhider.Hider;
import dev.deftu.streamhider.redact.SkinMode;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.client.resource.skin.DefaultSkinUtils;

@Pseudo
@Mixin(targets = "org.polyfrost.oneconfig.api.platform.v1.internal.PlayerPlatformImpl", remap = false)
public class OneConfigPlayerMixin {
    @ModifyReturnValue(method = "displayName", at = @At("RETURN"))
    private @Nullable String streamhider$hideDisplayName(@Nullable String name) {
        return Hider.uncolored(name);
    }

    @ModifyReturnValue(method = "overridesSkin", at = @At("RETURN"))
    private boolean streamhider$overridesSkin(boolean overrides, UUID id) {
        return overrides || streamhider$showsDefault(id);
    }

    @ModifyReturnValue(method = "displaySkinTexture", at = @At("RETURN"))
    private String streamhider$hideSkin(String texture, UUID id) {
        if (!streamhider$showsDefault(id)) {
            return texture;
        }

        return DefaultSkinUtils.getDefaultSkin(id).toString();
    }

    @ModifyReturnValue(method = "displaySlimSkin", at = @At("RETURN"))
    private boolean streamhider$hideModel(boolean slim, UUID id) {
        if (!streamhider$showsDefault(id)) {
            return slim;
        }

        return "slim".equals(DefaultSkinUtils.getDefaultModelType(id));
    }

    @ModifyReturnValue(method = "displayCapeTexture", at = @At("RETURN"))
    private @Nullable String streamhider$hideCape(@Nullable String texture, UUID id) {
        return streamhider$showsDefault(id) ? null : texture;
    }

    @ModifyReturnValue(method = "revision", at = @At("RETURN"))
    private int streamhider$addRevision(int revision) {
        return revision + Hider.INSTANCE.getRevision();
    }

    @Unique
    private static boolean streamhider$showsDefault(UUID id) {
        return Hider.skinFor(id, null) == SkinMode.DEFAULT;
    }
}
