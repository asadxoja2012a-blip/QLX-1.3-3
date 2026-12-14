package dev.qlx.mixin;

import dev.qlx.Config;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Dropped items: lie on the floor like in real life, or levitate smoothly. */
@Mixin(ItemEntityRenderer.class)
public class ItemEntityRendererMixin {

    @Inject(method = "render", at = @At("HEAD"))
    private void qlx$items(ItemEntity item, float yaw, float tickDelta, MatrixStack matrices,
                           VertexConsumerProvider vcp, int light, CallbackInfo ci) {
        int mode = Config.ground;
        if (mode == 0) return;
        float t = item.getItemAge() + tickDelta;
        float bob = MathHelper.sin(t / 10f + item.uniqueOffset) * 0.1f + 0.1f; // the vanilla hover we cancel

        if (mode == 1) { // Lying
            if (item.getStack().getItem() instanceof BlockItem) {
                matrices.translate(0f, -bob + 0.07f, 0f);
            } else {
                matrices.translate(0f, 0.035f, 0f);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotation(item.uniqueOffset * 2f));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90f));
                matrices.translate(0f, -bob, 0f);
            }
        } else { // Levitate
            matrices.translate(0f, -bob + 0.22f + 0.05f * MathHelper.sin(t / 14f + item.uniqueOffset), 0f);
        }
    }
}
