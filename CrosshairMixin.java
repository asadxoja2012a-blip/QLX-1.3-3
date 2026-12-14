package dev.qlx.mixin;

import dev.qlx.Config;
import dev.qlx.QLXHud;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hides the vanilla crosshair; QLX draws its own. */
@Mixin(InGameHud.class)
public class CrosshairMixin {

    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void qlx$cross(CallbackInfo ci) {
        if (Config.crosshair) {
            QLXHud.crossAt = System.currentTimeMillis();
            ci.cancel();
        }
    }
}
