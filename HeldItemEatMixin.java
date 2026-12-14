package dev.qlx.mixin;

import dev.qlx.Config;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Extra motion layered on top of the vanilla eat / drink animation. */
@Mixin(HeldItemRenderer.class)
public class HeldItemEatMixin {

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void qlx$eat(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
                         float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
                         VertexConsumerProvider vcp, int light, CallbackInfo ci) {
        if (Config.eat == 0) return;
        if (!player.isUsingItem() || player.getActiveHand() != hand) return;
        UseAction ua = item.getUseAction();
        if (ua != UseAction.EAT && ua != UseAction.DRINK) return;

        float e = player.getItemUseTime() + tickDelta;           // ticks since you started eating
        Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        int side = arm == Arm.RIGHT ? 1 : -1;

        switch (Config.eat) {
            case 1 -> { // Chomp: quick little bites
                float bite = MathHelper.sin(e * 1.7f);
                matrices.translate(side * -0.015f, 0.025f * Math.abs(bite), 0.01f * bite);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 5f * bite));
            }
            case 2 -> { // Float: slow dreamy bob
                float s = MathHelper.sin(e * 0.35f);
                matrices.translate(0f, 0.04f * s, 0f);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 3f * MathHelper.sin(e * 0.25f)));
                float sc = 1f + 0.03f * s;
                matrices.scale(sc, sc, sc);
            }
            case 3 -> { // Wobble: playful sway
                float s = MathHelper.sin(e * 0.9f);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 11f * s));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(5f * MathHelper.sin(e * 0.9f + 1.2f)));
            }
            default -> { }
        }
    }
}
