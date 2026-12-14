package dev.qlx;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;

/** World-space line helpers (for the RenderLayer.getLines() consumer). */
public final class Draw {
    private Draw() {}

    public static void line(VertexConsumer vc, MatrixStack.Entry e,
                            float x1, float y1, float z1, float x2, float y2, float z2,
                            int c1, int c2, int alpha) {
        float dx = x2 - x1, dy = y2 - y1, dz = z2 - z1;
        float len = MathHelper.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-6f) return;
        dx /= len;
        dy /= len;
        dz /= len;
        Matrix4f m = e.getPositionMatrix();
        vc.vertex(m, x1, y1, z1).color((c1 >> 16) & 255, (c1 >> 8) & 255, c1 & 255, alpha).normal(e, dx, dy, dz);
        vc.vertex(m, x2, y2, z2).color((c2 >> 16) & 255, (c2 >> 8) & 255, c2 & 255, alpha).normal(e, dx, dy, dz);
    }

    public static int col(float x, float y, float z, float phase) {
        return Palette.mix(0.5f + 0.5f * MathHelper.sin(phase + (x + y + z) * 3f));
    }

    /** Gradient line between two points; colour flows along the theme gradient. */
    public static void gline(VertexConsumer vc, MatrixStack.Entry e,
                             float x1, float y1, float z1, float x2, float y2, float z2, float phase, int alpha) {
        line(vc, e, x1, y1, z1, x2, y2, z2, col(x1, y1, z1, phase), col(x2, y2, z2, phase), alpha);
    }

    public static void box(VertexConsumer vc, MatrixStack.Entry e,
                           float x1, float y1, float z1, float x2, float y2, float z2, float phase, int alpha) {
        gline(vc, e, x1, y1, z1, x2, y1, z1, phase, alpha);
        gline(vc, e, x2, y1, z1, x2, y1, z2, phase, alpha);
        gline(vc, e, x2, y1, z2, x1, y1, z2, phase, alpha);
        gline(vc, e, x1, y1, z2, x1, y1, z1, phase, alpha);

        gline(vc, e, x1, y2, z1, x2, y2, z1, phase, alpha);
        gline(vc, e, x2, y2, z1, x2, y2, z2, phase, alpha);
        gline(vc, e, x2, y2, z2, x1, y2, z2, phase, alpha);
        gline(vc, e, x1, y2, z2, x1, y2, z1, phase, alpha);

        gline(vc, e, x1, y1, z1, x1, y2, z1, phase, alpha);
        gline(vc, e, x2, y1, z1, x2, y2, z1, phase, alpha);
        gline(vc, e, x2, y1, z2, x2, y2, z2, phase, alpha);
        gline(vc, e, x1, y1, z2, x1, y2, z2, phase, alpha);
    }

    public static void ring(VertexConsumer vc, MatrixStack.Entry e,
                            float cx, float cy, float cz, float r, float phase, int alpha) {
        int seg = 48;
        for (int i = 0; i < seg; i++) {
            float a0 = (float) (Math.PI * 2 * i / seg);
            float a1 = (float) (Math.PI * 2 * (i + 1) / seg);
            int c0 = Palette.mix(0.5f + 0.5f * MathHelper.sin(phase + a0));
            int c1 = Palette.mix(0.5f + 0.5f * MathHelper.sin(phase + a1));
            line(vc, e,
                    cx + MathHelper.cos(a0) * r, cy, cz + MathHelper.sin(a0) * r,
                    cx + MathHelper.cos(a1) * r, cy, cz + MathHelper.sin(a1) * r,
                    c0, c1, alpha);
        }
    }
}
