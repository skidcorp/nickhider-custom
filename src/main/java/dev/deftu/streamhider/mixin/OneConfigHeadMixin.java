package dev.deftu.streamhider.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.deftu.streamhider.Hider;
import dev.deftu.streamhider.redact.SkinMode;
import java.util.UUID;
import org.polyfrost.compose.render.PolyBitmap;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "org.polyfrost.oneconfig.api.ui.v1.internal.OneConfigUIPlayerHeadBridgeImpl", remap = false)
public abstract class OneConfigHeadMixin {
    @Shadow
    public abstract PolyBitmap defaultHead(UUID id);

    // OneConfig loads heads from the account's skin, not the player list.
    @ModifyReturnValue(method = "head", at = @At("RETURN"))
    private PolyBitmap streamhider$hideHead(PolyBitmap head, UUID id) {
        return id != null && Hider.skinFor(id, null) == SkinMode.DEFAULT ? this.defaultHead(id) : head;
    }

    @ModifyReturnValue(method = "localPlayerName", at = @At("RETURN"))
    private @Nullable String streamhider$hideName(@Nullable String name) {
        return Hider.uncolored(name);
    }
}
