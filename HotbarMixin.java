package dev.qlx.mixin;

import dev.qlx.Config;
import dev.qlx.QLXHud;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hides the vanilla hotbar; QLX draws its own (movable) one. */
@Mixin(InGameHud.class)
public class HotbarMixin {

    @Inject(method = "renderHotbar", at = @At("HEAD"), cancellable = true)
    private void qlx$hotbar(CallbackInfo ci) {
        if (Config.hotbar) {
            QLXHud.hotbarAt = System.currentTimeMillis();
            ci.cancel();
        }
    }
}
