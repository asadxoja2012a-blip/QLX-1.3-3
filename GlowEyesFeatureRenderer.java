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
import net.minecraft.util.math.MathHelper;

/** Glowing, full-bright eyes drawn on the face of the skin. */
public class GlowEyesFeatureRenderer
        extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {

    public GlowEyesFeatureRenderer(
            FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vcp, int light,
                       AbstractClientPlayerEntity player, float limbAngle, float limbDistance,
                       float tickDelta, float animationProgress, float headYaw, float headPitch) {
        if (Config.eyes == 0 || player.isInvisible()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (Config.eyes == 1 && player != mc.player) return;

        Palette.update();
        matrices.push();
        this.getContextModel().head.rotate(matrices);

        VertexConsumer vc = vcp.getBuffer(RenderLayer.getEntityTranslucent(HatFeatureRenderer.WHITE));
        MatrixStack.Entry e = matrices.peek();
        int full = LightmapTextureManager.MAX_LIGHT_COORDINATE;
        float ph = Palette.phase(1.6);
        float pulse = 0.8f + 0.2f * MathHelper.sin(Palette.phase(3.0));
        int core = Palette.lighten(Palette.mix(0.5f + 0.5f * MathHelper.sin(ph)), 0.45f);
        int halo = Palette.mix(0.5f + 0.5f * MathHelper.sin(ph));

        for (int side = -1; side <= 1; side += 2) {
            float cx = side * 2f; // eye centres at +-2 px
            // soft halo (a bit bigger, faint)
            face(vc, e, cx - 1.7f, cx + 1.7f, -4.6f, -2.4f, -4.55f, halo, (int) (90 * pulse), full);
            // bright core: the 2x1 px eye
            face(vc, e, cx - 1f, cx + 1f, -4f, -3f, -4.62f, core, 255, full);
        }
        matrices.pop();
    }

    /** A flat rectangle on the front of the face. Coordinates are in pixels (1/16 block). */
    private static void face(VertexConsumer vc, MatrixStack.Entry e,
                             float x1, float x2, float y1, float y2, float z, int rgb, int a, int light) {
        float s = 1f / 16f;
        HatFeatureRenderer.put(vc, e, x1 * s, y1 * s, z * s, rgb, a, light, 0f, 0f, -1f);
        HatFeatureRenderer.put(vc, e, x2 * s, y1 * s, z * s, rgb, a, light, 0f, 0f, -1f);
        HatFeatureRenderer.put(vc, e, x2 * s, y2 * s, z * s, rgb, a, light, 0f, 0f, -1f);
        HatFeatureRenderer.put(vc, e, x1 * s, y2 * s, z * s, rgb, a, light, 0f, 0f, -1f);
    }
}
