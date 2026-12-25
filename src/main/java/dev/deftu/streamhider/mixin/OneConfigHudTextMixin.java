package dev.deftu.streamhider.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.deftu.streamhider.Hider;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "org.polyfrost.oneconfig.api.hud.v1.TextHud$DisplayTextProvider", remap = false)
public class OneConfigHudTextMixin {
    @ModifyReturnValue(method = "invoke()Ljava/lang/String;", at = @At("RETURN"))
    private @Nullable String streamhider$redactText(@Nullable String text) {
        return Hider.uncolored(text);
    }
}
