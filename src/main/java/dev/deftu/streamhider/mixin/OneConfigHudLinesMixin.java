package dev.deftu.streamhider.mixin;

import dev.deftu.streamhider.game.HudText;
import java.util.List;
import kotlin.jvm.functions.Function0;
import org.polyfrost.oneconfig.api.hud.v1.TextRun;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

// OneConfig HUDs can draw with their own text renderer, skipping Minecraft's font entirely.
@Pseudo
@Mixin(targets = "org.polyfrost.oneconfig.api.hud.v1.RunTextNode", remap = false)
public class OneConfigHudLinesMixin {
    @ModifyVariable(method = "setLines", at = @At("HEAD"), argsOnly = true)
    private @Nullable Function0<List<List<TextRun>>> streamhider$redactLines(@Nullable Function0<List<List<TextRun>>> lines) {
        return HudText.lines(lines);
    }

    @ModifyVariable(method = "setCells", at = @At("HEAD"), argsOnly = true)
    private @Nullable Function0<List<List<List<TextRun>>>> streamhider$redactCells(@Nullable Function0<List<List<List<TextRun>>>> cells) {
        return HudText.cells(cells);
    }
}
