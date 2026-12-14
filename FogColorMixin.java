package dev.qlx.mixin;

import dev.qlx.Config;
import dev.qlx.QLXSky;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Makes the horizon fog match the themed sky. */
@Mixin(targets = "net.minecraft.client.render.DimensionEffects$Overworld")
public class FogColorMixin {

    @Inject(method = "adjustFogColor", at = @At("RETURN"), cancellable = true)
    private void qlx$fog(CallbackInfoReturnable<Vec3d> cir) {
        if (Config.sky) cir.setReturnValue(QLXSky.tint(cir.getReturnValue()));
    }
}
