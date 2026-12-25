package dev.deftu.streamhider.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.deftu.streamhider.Hider;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "org.polyfrost.oneconfig.internal.ui.shell.ShellSession", remap = false)
public class OneConfigShellMixin {
    @ModifyReturnValue(method = "getPlayerName", at = @At("RETURN"), remap = false)
    private @Nullable String streamhider$hidePlayerName(@Nullable String name) {
        return Hider.uncolored(name);
    }
}
