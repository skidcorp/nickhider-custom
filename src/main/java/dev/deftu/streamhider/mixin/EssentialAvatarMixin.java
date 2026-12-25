package dev.deftu.streamhider.mixin;

import dev.deftu.streamhider.Hider;
import dev.deftu.streamhider.redact.SkinMode;
import java.util.UUID;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "gg.essential.util.CachedAvatarImage", remap = false)
public class EssentialAvatarMixin {
    @Unique
    private static final UUID streamhider$NOBODY = new UUID(0L, 0L);

    // Essential fetches heads from its own servers by UUID, skipping the player list. No account
    // owns the nil UUID, so Essential falls back to its placeholder head.
    @ModifyVariable(
        method = "create(Ljava/util/UUID;Lgg/essential/network/connectionmanager/cosmetics/AssetLoader$Priority;Z)Lgg/essential/elementa/UIComponent;",
        at = @At("HEAD"),
        argsOnly = true
    )
    private static UUID streamhider$hideAvatar(UUID id) {
        return id != null && Hider.skinFor(id, null) == SkinMode.DEFAULT ? streamhider$NOBODY : id;
    }
}
