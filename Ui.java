package dev.qlx;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;

/** Tiny drawing helpers for our custom (non-vanilla) look. */
public final class Ui {
    private Ui() {}

    /** Rectangle with softly cut corners. Use opaque colours. */
    public static void round(DrawContext c, int x1, int y1, int x2, int y2, int argb) {
        c.fill(x1 + 2, y1, x2 - 2, y2, argb);
        c.fill(x1 + 1, y1 + 1, x2 - 1, y2 - 1, argb);
        c.fill(x1, y1 + 2, x2, y2 - 2, argb);
    }

    /** Horizontal gradient between two RGB colours. */
    public static void hGradient(DrawContext c, int x1, int y1, int x2, int y2, int rgb1, int rgb2) {
        int w = x2 - x1;
        for (int i = 0; i < w; i++) {
            int col = Palette.lerp(rgb1, rgb2, i / (float) Math.max(1, w - 1));
            c.fill(x1 + i, y1, x1 + i + 1, y2, 0xFF000000 | col);
        }
    }

    /** Text whose letters flow through the theme gradient. */
    public static void gradientText(DrawContext c, TextRenderer tr, String s, int x, int y, float phase, boolean shadow) {
        int cx = x;
        for (int i = 0; i < s.length(); i++) {
            String ch = String.valueOf(s.charAt(i));
            float k = 0.5f + 0.5f * MathHelper.sin(phase + i * 0.55f);
            c.drawText(tr, ch, cx, y, 0xFF000000 | Palette.mix(k), shadow);
            cx += tr.getWidth(ch);
        }
    }

    /** Same as round() but without overlapping fills, so it is safe with translucent colours. */
    public static void roundA(DrawContext c, int x1, int y1, int x2, int y2, int argb) {
        c.fill(x1 + 2, y1, x2 - 2, y2, argb);
        c.fill(x1 + 1, y1 + 1, x1 + 2, y2 - 1, argb);
        c.fill(x2 - 2, y1 + 1, x2 - 1, y2 - 1, argb);
        c.fill(x1, y1 + 2, x1 + 1, y2 - 2, argb);
        c.fill(x2 - 1, y1 + 2, x2, y2 - 2, argb);
    }

    public static void hGradientA(DrawContext c, int x1, int y1, int x2, int y2, int rgb1, int rgb2, int alpha) {
        int w = x2 - x1;
        for (int i = 0; i < w; i++) {
            int col = Palette.lerp(rgb1, rgb2, i / (float) Math.max(1, w - 1));
            c.fill(x1 + i, y1, x1 + i + 1, y2, (alpha << 24) | col);
        }
    }
}
