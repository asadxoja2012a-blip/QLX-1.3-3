package dev.qlx.mixin;

import dev.qlx.QLXZoom;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Smooth zoom: divides the field of view while the zoom key is held. */
@Mixin(GameRenderer.class)
public class ZoomMixin {

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void qlx$zoom(CallbackInfoReturnable<Double> cir) {
        cir.setReturnValue(QLXZoom.apply(cir.getReturnValue()));
    }
}
