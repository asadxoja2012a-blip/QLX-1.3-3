package dev.qlx.mixin;

import dev.qlx.Config;
import dev.qlx.QLXWorld;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hides the white F3+B hitbox; QLX draws a coloured one instead. */
@Mixin(EntityRenderDispatcher.class)
public class HitboxMixin {

    @Inject(method = "renderHitbox", at = @At("HEAD"), cancellable = true)
    private static void qlx$hitbox(CallbackInfo ci) {
        if (Config.hitbox) {
            QLXWorld.markHitboxCancelled();
            ci.cancel();
        }
    }
}
