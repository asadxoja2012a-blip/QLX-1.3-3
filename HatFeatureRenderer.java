package dev.qlx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** Chinese (conical) hat with an animated theme gradient, float / spin / orbiting gems. */
public class HatFeatureRenderer
        extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {

    static final Identifier WHITE = Identifier.of("qlx", "textures/misc/white.png");
    private static final int SEG = 32;
    private static final float TAU = (float) (Math.PI * 2);
    private static final float[] R = {0.64f, 0.50f, 0.34f, 0.17f, 0.0f};
    private static final float[] H = {0.00f, 0.08f, 0.17f, 0.26f, 0.34f};
    private static final float BASE_Y = -0.46f; // model space: y grows DOWN, head top = -0.5

    public HatFeatureRenderer(
            FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vcp, int light,
                       AbstractClientPlayerEntity player, float limbAngle, float limbDistance,
                       float tickDelta, float animationProgress, float headYaw, float headPitch) {
        if (!Config.hat || player.isInvisible()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (player != mc.player && !Config.hatOthers) return;

        Palette.update();
        matrices.push();
        this.getContextModel().head.rotate(matrices);

        // ---- animation ----
        switch (Config.hatAnim) {
            case 1, 3 -> matrices.translate(0f, -0.045f + MathHelper.sin(Palette.phase(2.0)) * 0.025f, 0f);
            case 2 -> matrices.multiply(RotationAxis.POSITIVE_Y.rotation(Palette.phase(1.6)));
            default -> { }
        }

        VertexConsumer vc = vcp.getBuffer(RenderLayer.getEntityTranslucent(WHITE));
        MatrixStack.Entry e = matrices.peek();
        float ph = Palette.phase(1.5);
        int full = LightmapTextureManager.MAX_LIGHT_COORDINATE;

        // cone body
        for (int ring = 0; ring < R.length - 1; ring++) {
            for (int i = 0; i < SEG; i++) {
                float a0 = TAU * i / SEG;
                float a1 = TAU * (i + 1) / SEG;
                coneVert(vc, e, ring, a0, ph, full);
                coneVert(vc, e, ring, a1, ph, full);
                coneVert(vc, e, ring + 1, a1, ph, full);
                coneVert(vc, e, ring + 1, a0, ph, full);
            }
        }

        // bright rim
        float rimH = 0.035f;
        for (int i = 0; i < SEG; i++) {
            float a0 = TAU * i / SEG;
            float a1 = TAU * (i + 1) / SEG;
            int c0 = Palette.lighten(Palette.mix(0.5f + 0.5f * MathHelper.sin(ph + a0)), 0.35f);
            int c1 = Palette.lighten(Palette.mix(0.5f + 0.5f * MathHelper.sin(ph + a1)), 0.35f);
            float x0 = MathHelper.cos(a0), z0 = MathHelper.sin(a0);
            float x1 = MathHelper.cos(a1), z1 = MathHelper.sin(a1);
            put(vc, e, x0 * R[0], BASE_Y, z0 * R[0], c0, 235, full, x0, 0f, z0);
            put(vc, e, x1 * R[0], BASE_Y, z1 * R[0], c1, 235, full, x1, 0f, z1);
            put(vc, e, x1 * R[0], BASE_Y + rimH, z1 * R[0], c1, 235, full, x1, 0f, z1);
            put(vc, e, x0 * R[0], BASE_Y + rimH, z0 * R[0], c0, 235, full, x0, 0f, z0);
        }

        // gem on the tip
        float tipY = BASE_Y - H[H.length - 1] - 0.04f;
        int gem = Palette.lighten(Palette.mix(0.5f + 0.5f * MathHelper.sin(ph * 2f)), 0.55f);
        gem(vc, e, 0f, tipY, 0f, 0.045f, 0.055f, gem, 0f, full);

        // orbiting gems
        if (Config.hatAnim == 3) {
            float orb = Palette.phase(1.3);
            for (int k = 0; k < 3; k++) {
                float a = orb + k * TAU / 3f;
                int col = Palette.lighten(Palette.mix(0.5f + 0.5f * MathHelper.sin(ph + k * 2f)), 0.45f);
                gem(vc, e, MathHelper.cos(a) * 0.82f, BASE_Y - 0.07f + MathHelper.sin(a * 2f) * 0.04f,
                        MathHelper.sin(a) * 0.82f, 0.04f, 0.05f, col, a * 2f, full);
            }
        }

        matrices.pop();
    }

    private static void gem(VertexConsumer vc, MatrixStack.Entry e, float cx, float cy, float cz,
                            float gr, float gh, int rgb, float spin, int light) {
        for (int i = 0; i < 4; i++) {
            float a0 = spin + TAU * i / 4f, a1 = spin + TAU * (i + 1) / 4f;
            float x0 = cx + MathHelper.cos(a0) * gr, z0 = cz + MathHelper.sin(a0) * gr;
            float x1 = cx + MathHelper.cos(a1) * gr, z1 = cz + MathHelper.sin(a1) * gr;
            put(vc, e, cx, cy - gh, cz, rgb, 250, light, 0f, -1f, 0f);
            put(vc, e, x0, cy, z0, rgb, 250, light, 0f, -1f, 0f);
            put(vc, e, x1, cy, z1, rgb, 250, light, 0f, -1f, 0f);
            put(vc, e, cx, cy - gh, cz, rgb, 250, light, 0f, -1f, 0f);

            put(vc, e, cx, cy + gh, cz, rgb, 250, light, 0f, 1f, 0f);
            put(vc, e, x1, cy, z1, rgb, 250, light, 0f, 1f, 0f);
            put(vc, e, x0, cy, z0, rgb, 250, light, 0f, 1f, 0f);
            put(vc, e, cx, cy + gh, cz, rgb, 250, light, 0f, 1f, 0f);
        }
    }

    private static void coneVert(VertexConsumer vc, MatrixStack.Entry e, int ring, float ang, float ph, int light) {
        float r = R[ring];
        float c = MathHelper.cos(ang);
        float s = MathHelper.sin(ang);
        float k = 0.5f + 0.5f * MathHelper.sin(ph + ang + ring * 0.6f);
        float shade = 0.78f + 0.22f * ring / (R.length - 1);
        int rgb = Palette.shade(Palette.mix(k), shade);
        put(vc, e, c * r, BASE_Y - H[ring], s * r, rgb, 215, light, c * 0.45f, -0.89f, s * 0.45f);
    }

    static void put(VertexConsumer vc, MatrixStack.Entry e, float x, float y, float z,
                    int rgb, int alpha, int light, float nx, float ny, float nz) {
        vc.vertex(e.getPositionMatrix(), x, y, z)
                .color((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, alpha)
                .texture(0.5f, 0.5f)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(light)
                .normal(e, nx, ny, nz);
    }
}
