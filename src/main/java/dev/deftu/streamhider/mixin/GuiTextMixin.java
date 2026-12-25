package dev.deftu.streamhider.mixin;

import dev.deftu.streamhider.Hider;
import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.client.gui.Font;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

// HUD mods can take text over here and draw it without Font, so the font hooks never see it.
// The lower priority swaps the text in before a cancelling inject at the head of draw.
@Mixin(value = Font.class, priority = 900)
public class GuiTextMixin {
    @ModifyVariable(method = "draw(Ljava/lang/String;FFIZ)I", at = @At("HEAD"), argsOnly = true)
    private @Nullable String streamhider$hideString(@Nullable String text) {
        return Hider.string(text);
    }
}
