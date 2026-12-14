package dev.qlx.mixin;

import dev.qlx.Config;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Replaces the first-person swing animation with our own styles. */
@Mixin(HeldItemRenderer.class)
public class HeldItemSwingMixin {

    @Inject(method = "applySwingOffset", at = @At("HEAD"), cancellable = true)
    private void qlx$swing(MatrixStack matrices, Arm arm, float swing, CallbackInfo ci) {
        int style = Config.hand;
        if (style == 0) return;

        int side = arm == Arm.RIGHT ? 1 : -1;
        float sq = MathHelper.sin(MathHelper.sqrt(swing) * (float) Math.PI);

        switch (style) {
            case 1 -> { // Slash
                float f = MathHelper.sin(swing * swing * (float) Math.PI);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * (45f + f * -35f)));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * sq * -40f));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(sq * -95f));
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * -45f));
            }
            case 2 -> { // Smooth
                float e = swing * swing * (3f - 2f * swing);
                float g = MathHelper.sin(e * (float) Math.PI);
                matrices.translate(0f, -0.04f * g, 0f);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * (45f - g * 10f)));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * g * -10f));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(g * -40f));
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * -45f));
            }
            case 3 -> { // Spin
                float e = swing * swing * (3f - 2f * swing);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * 45f));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(e * -360f));
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * -45f));
            }
            default -> {
                return;
            }
        }
        ci.cancel();
    }
}
