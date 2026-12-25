package dev.deftu.streamhider.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.deftu.streamhider.redact.LegacyText;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// A text field cuts the trimmed text at the cursor, which could split a colour code in half.
// Fields can't hold codes of their own, so any found here came from a coloured name.
@Mixin(EditBox.class)
public class TextFieldNameMixin {
    @ModifyExpressionValue(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;trim(Ljava/lang/String;I)Ljava/lang/String;"))
    private String streamhider$dropCodes(String text) {
        return LegacyText.INSTANCE.strip(text);
    }

    @ModifyExpressionValue(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;trim(Ljava/lang/String;IZ)Ljava/lang/String;"))
    private String streamhider$dropCodesFromTail(String text) {
        return LegacyText.INSTANCE.strip(text);
    }
}
