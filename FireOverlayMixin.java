package dev.qlx.mixin;

import dev.qlx.Config;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hides the huge vanilla first-person fire; QLX draws a small one at the bottom instead. */
@Mixin(InGameOverlayRenderer.class)
public class FireOverlayMixin {

    @Inject(method = "renderFireOverlay", at = @At("HEAD"), cancellable = true)
    private static void qlx$fire(CallbackInfo ci) {
        if (Config.lowFire) ci.cancel();
    }
}
