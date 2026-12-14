package dev.qlx.mixin;

import dev.qlx.Config;
import dev.qlx.QLXSky;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.class)
public class SkyColorMixin {

    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
    private void qlx$sky(CallbackInfoReturnable<Vec3d> cir) {
        if (Config.sky) cir.setReturnValue(QLXSky.tint(cir.getReturnValue()));
    }

    @Inject(method = "getCloudsColor", at = @At("RETURN"), cancellable = true)
    private void qlx$clouds(CallbackInfoReturnable<Vec3d> cir) {
        if (Config.sky) cir.setReturnValue(QLXSky.tint(cir.getReturnValue()));
    }
}
