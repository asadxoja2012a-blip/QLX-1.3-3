package dev.qlx;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Magic circle on the ground + rising rings + double helix + halo, all in theme colours. */
public final class QLXAura {
    private static final float TAU = (float) (Math.PI * 2);

    private QLXAura() {}

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(QLXAura::render);
    }

    private static void render(WorldRenderContext ctx) {
        if (Config.aura == 0) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        MatrixStack ms = ctx.matrixStack();
        VertexConsumerProvider cons = ctx.consumers();
        if (p == null || ms == null || cons == null || p.isSpectator()) return;

        Palette.update();
        Vec3d cam = ctx.camera().getPos();
        float td = mc.getRenderTickCounter().getTickDelta(false);
        float cx = (float) (MathHelper.lerp(td, p.lastRenderX, p.getX()) - cam.x);
        float cy = (float) (MathHelper.lerp(td, p.lastRenderY, p.getY()) - cam.y);
        float cz = (float) (MathHelper.lerp(td, p.lastRenderZ, p.getZ()) - cam.z);
        VertexConsumer vc = cons.getBuffer(RenderLayer.getLines());
        MatrixStack.Entry e = ms.peek();
        float h = p.getHeight();
        int mode = Config.aura;

        if (mode == 1 || mode == 4) circle(vc, e, cx, cy + 0.03f, cz);
        if (mode == 2 || mode == 4) helix(vc, e, cx, cy, cz, h);
        if (mode == 3 || mode == 4) halo(vc, e, cx, cy, cz, h);
    }

    private static void thickRing(VertexConsumer vc, MatrixStack.Entry e, float cx, float cy, float cz,
                                  float r, float ph, int a) {
        Draw.ring(vc, e, cx, cy, cz, r, ph, a);
        Draw.ring(vc, e, cx, cy + 0.006f, cz, r + 0.012f, ph, a);
    }

    private static void circle(VertexConsumer vc, MatrixStack.Entry e, float cx, float cy, float cz) {
        float rot = Palette.phase(0.5);
        float ph = Palette.phase(1.4);
        float pulse = 1f + 0.03f * MathHelper.sin(Palette.phase(2.0));
        thickRing(vc, e, cx, cy, cz, 1.30f * pulse, ph, 235);
        thickRing(vc, e, cx, cy, cz, 1.04f * pulse, -ph, 235);
        thickRing(vc, e, cx, cy, cz, 0.38f, ph * 2f, 200);

        // rune ticks between the two rings, slowly rotating
        for (int i = 0; i < 24; i++) {
            float a = TAU * i / 24f + rot * 0.5f;
            float r1 = 1.08f * pulse, r2 = (i % 2 == 0 ? 1.26f : 1.18f) * pulse;
            int col = Palette.mix(0.5f + 0.5f * MathHelper.sin(ph + i * 0.5f));
            Draw.line(vc, e, cx + MathHelper.cos(a) * r1, cy, cz + MathHelper.sin(a) * r1,
                    cx + MathHelper.cos(a) * r2, cy, cz + MathHelper.sin(a) * r2, col, col, 230);
        }
        // hexagram (two triangles) turning the other way
        star(vc, e, cx, cy, cz, 0.98f * pulse, -rot, ph);
        star(vc, e, cx, cy, cz, 0.98f * pulse, -rot + TAU / 6f, ph + 1f);
    }

    private static void star(VertexConsumer vc, MatrixStack.Entry e, float cx, float cy, float cz,
                             float r, float rot, float ph) {
        for (int i = 0; i < 3; i++) {
            float a0 = rot + TAU * i / 3f, a1 = rot + TAU * (i + 1) / 3f;
            int c0 = Palette.mix(0.5f + 0.5f * MathHelper.sin(ph + a0));
            int c1 = Palette.mix(0.5f + 0.5f * MathHelper.sin(ph + a1));
            Draw.line(vc, e, cx + MathHelper.cos(a0) * r, cy, cz + MathHelper.sin(a0) * r,
                    cx + MathHelper.cos(a1) * r, cy, cz + MathHelper.sin(a1) * r, c0, c1, 235);
        }
    }

    private static void helix(VertexConsumer vc, MatrixStack.Entry e, float cx, float cy, float cz, float h) {
        int seg = 72;
        float rot = Palette.phase(1.0);
        float ph = Palette.phase(1.3);
        float top = h + 0.25f;
        for (int strand = 0; strand < 2; strand++) {
            float px = 0, py = 0, pz = 0;
            int pc = 0;
            for (int i = 0; i <= seg; i++) {
                float u = i / (float) seg;
                float ang = rot + strand * (TAU / 2f) + u * 2.5f * TAU;
                float rad = 0.85f + 0.06f * MathHelper.sin(u * 9f + ph);
                float x = cx + MathHelper.cos(ang) * rad;
                float z = cz + MathHelper.sin(ang) * rad;
                float y = cy + u * top;
                int col = Palette.mix(0.5f + 0.5f * MathHelper.sin(ph + u * 3f + strand));
                if (i > 0) {
                    Draw.line(vc, e, px, py, pz, x, y, z, pc, col, (int) (255 * (1f - u * 0.55f)));
                }
                px = x;
                py = y;
                pz = z;
                pc = col;
            }
        }
    }

    private static void halo(VertexConsumer vc, MatrixStack.Entry e, float cx, float cy, float cz, float h) {
        float ph = Palette.phase(1.1);
        float base = Palette.phase(0.8) / TAU;
        for (int k = 0; k < 3; k++) {
            float u = (base + k / 3f) % 1f;
            float r = 0.78f * (1f - 0.25f * u);
            Draw.ring(vc, e, cx, cy + u * (h + 0.3f), cz, r, ph + k, (int) (255 * MathHelper.sin(u * (float) Math.PI)));
        }
        // crown above the head
        Draw.ring(vc, e, cx, cy + h + 0.28f, cz, 0.28f, ph, 255);
        Draw.ring(vc, e, cx, cy + h + 0.285f, cz, 0.31f, -ph, 255);
    }
}
