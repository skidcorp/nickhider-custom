package dev.deftu.streamhider.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.deftu.streamhider.Hider;
import dev.deftu.streamhider.redact.SkinMode;
import java.util.UUID;
import org.polyfrost.compose.minecraft.mc.McPlayerFaces;
import org.polyfrost.compose.minecraft.mc.McSkinLayers;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = McPlayerFaces.class, remap = false)
public class PolyComposeFacesMixin {
    // Heads like EvergreenHUD's download the account's skin by UUID when the game has none
    // loaded, skipping the player list.
    @ModifyReturnValue(method = "layers(Ljava/util/UUID;)Lorg/polyfrost/compose/minecraft/mc/McSkinLayers;", at = @At("RETURN"))
    private static @Nullable McSkinLayers streamhider$hideFace(@Nullable McSkinLayers layers, @Nullable UUID id) {
        if (layers == null || id == null || Hider.skinFor(id, null) != SkinMode.DEFAULT) {
            return layers;
        }
        return McPlayerFaces.defaultLayers(id);
    }
}
