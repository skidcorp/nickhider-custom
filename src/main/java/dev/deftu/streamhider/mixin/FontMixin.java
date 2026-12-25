package dev.deftu.streamhider.mixin;

import dev.deftu.streamhider.Hider;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import net.minecraft.client.gui.Font;

// Argentum answers width from a cancelling HEAD inject. A lower priority puts the hidden
// text in place before it measures.
@Mixin(value = Font.class, priority = 900)
public class FontMixin {
    // PolyNametag draws nametag shadows through drawLayer directly, skipping draw.
    @ModifyVariable(method = "drawLayer(Ljava/lang/String;FFIZ)I", at = @At("HEAD"), argsOnly = true)
    private @Nullable String streamhider$hideDrawn(@Nullable String text) {
        return Hider.string(text);
    }

    @ModifyVariable(method = "width(Ljava/lang/String;)I", at = @At("HEAD"), argsOnly = true)
    private @Nullable String streamhider$hideMeasured(@Nullable String text) {
        return Hider.string(text);
    }

    @ModifyVariable(method = "split(Ljava/lang/String;I)Ljava/util/List;", at = @At("HEAD"), argsOnly = true)
    private @Nullable String streamhider$hideWrapped(@Nullable String text) {
        return Hider.string(text);
    }

    @ModifyVariable(method = "trim(Ljava/lang/String;IZ)Ljava/lang/String;", at = @At("HEAD"), argsOnly = true)
    private @Nullable String streamhider$hideTrimmed(@Nullable String text) {
        return Hider.string(text);
    }

}
