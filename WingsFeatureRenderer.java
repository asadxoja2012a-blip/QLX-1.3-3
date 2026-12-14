package dev.qlx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** Faceted crystal wings on the back (like on the QLX logo). */
public class WingsFeatureRenderer
        extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {

    private static final float[] ANG = {14f, 34f, 54f, 74f, 94f};
    private static final float[] LEN = {0.64f, 0.56f, 0.47f, 0.39f, 0.31f};

    public WingsFeatureRenderer(
            FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vcp, int light,
                       AbstractClientPlayerEntity player, float limbAngle, float limbDistance,
                       float tickDelta, float animationProgress, float headYaw, float headPitch) {
        if (Config.wings == 0 || player.isInvisible()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (Config.wings == 1 && player != mc.player) return;
        if (player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) return;

        Palette.update();
        matrices.push();
        this.getContextModel().body.rotate(matrices);
        matrices.translate(0f, 0.10f, 0.14f);

        VertexConsumer vc = vcp.getBuffer(RenderLayer.getEntityTranslucent(HatFeatureRenderer.WHITE));
        int full = LightmapTextureManager.MAX_LIGHT_COORDINATE;
        float ph = Palette.phase(1.2);
        float flap = MathHelper.sin(Palette.phase(1.8)) * 4f; // soft idle flutter

        for (int side = -1; side <= 1; side += 2) {
            matrices.push();
            matrices.translate(side * 0.07f, 0f, 0f);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-side * (32f + flap)));
            MatrixStack.Entry e = matrices.peek();
            for (int k = 0; k < ANG.length; k++) {
                feather(vc, e, side, k, ph, full);
            }
            matrices.pop();
        }
        matrices.pop();
    }

    private static void feather(VertexConsumer vc, MatrixStack.Entry e, int side, int k, float ph, int light) {
        float a = (float) Math.toRadians(ANG[k]);
        float len = LEN[k];
        float wd = 0.075f - k * 0.008f;
        float dx = side * MathHelper.sin(a), dy = -MathHelper.cos(a);
        float px = -dy, py = dx;              // perpendicular in the wing plane
        float z = k * 0.004f;                 // tiny layering so shards don't z-fight
        float mx = dx * len * 0.58f, my = dy * len * 0.58f;
        float tx = dx * len, ty = dy * len;
        float lx = mx + px * wd, ly = my + py * wd;
        float rx = mx - px * wd, ry = my - py * wd;

        int base = Palette.mix(0.5f + 0.5f * MathHelper.sin(ph + k * 0.7f));
        int c1 = Palette.shade(base, 0.80f);
        int c2 = Palette.lighten(base, 0.15f);
        int c3 = base;
        int c4 = Palette.lighten(base, 0.40f);
        tri(vc, e, 0f, 0f, z, lx, ly, z, mx, my, z, c1, light);
        tri(vc, e, 0f, 0f, z, mx, my, z, rx, ry, z, c2, light);
        tri(vc, e, lx, ly, z, tx, ty, z, mx, my, z, c3, light);
        tri(vc, e, mx, my, z, tx, ty, z, rx, ry, z, c4, light);
    }

    private static void tri(VertexConsumer vc, MatrixStack.Entry e,
                            float x1, float y1, float z1, float x2, float y2, float z2,
                            float x3, float y3, float z3, int rgb, int light) {
        HatFeatureRenderer.put(vc, e, x1, y1, z1, rgb, 205, light, 0f, 0f, 1f);
        HatFeatureRenderer.put(vc, e, x2, y2, z2, rgb, 205, light, 0f, 0f, 1f);
        HatFeatureRenderer.put(vc, e, x3, y3, z3, rgb, 205, light, 0f, 0f, 1f);
        HatFeatureRenderer.put(vc, e, x3, y3, z3, rgb, 205, light, 0f, 0f, 1f);
    }
}
