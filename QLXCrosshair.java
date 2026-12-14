package dev.qlx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.hit.HitResult;

/** Themed crosshair: reacts to enemies, hit marker, attack cooldown bar. */
public final class QLXCrosshair {
    private static float enemy = 0f;
    private static long last = System.nanoTime();

    private QLXCrosshair() {}

    private static void bar(DrawContext c, int x1, int y1, int x2, int y2, int rgb) {
        c.fill(x1 - 1, y1 - 1, x2 + 1, y2 + 1, 0x80000000);
        c.fill(x1, y1, x2, y2, 0xFF000000 | rgb);
    }

    public static void render(DrawContext ctx, MinecraftClient mc) {
        if (mc.player == null || !mc.options.getPerspective().isFirstPerson()) return;
        int cx = ctx.getScaledWindowWidth() / 2;
        int cy = ctx.getScaledWindowHeight() / 2;
        long nowN = System.nanoTime();
        float dt = Math.min((nowN - last) / 1.0e9f, 0.1f);
        last = nowN;

        HitResult hr = mc.crosshairTarget;
        boolean ent = hr != null && hr.getType() == HitResult.Type.ENTITY;
        enemy += ((ent ? 1f : 0f) - enemy) * (1f - (float) Math.exp(-dt * 14f));
        long now = System.currentTimeMillis();
        float hit = Math.max(0f, 1f - (now - QLXFx.hitAt) / 220f);
        float kill = Math.max(0f, 1f - (now - QLXFx.killAt) / 500f);

        int gap = 3 + Math.round(enemy * 2f + hit * 3f);
        int len = 4;
        int c1 = Palette.lerp(0xFFFFFF, Palette.a(), 0.55f + 0.45f * enemy);
        int c2 = Palette.lerp(0xFFFFFF, Palette.b(), 0.55f + 0.45f * enemy);

        bar(ctx, cx - gap - len, cy, cx - gap, cy + 1, c1);           // left
        bar(ctx, cx, cy - gap - len, cx + 1, cy - gap, c1);           // top
        bar(ctx, cx + 1 + gap, cy, cx + 1 + gap + len, cy + 1, c2);   // right
        bar(ctx, cx, cy + 1 + gap, cx + 1, cy + 1 + gap + len, c2);   // bottom
        bar(ctx, cx, cy, cx + 1, cy + 1, Palette.lerp(0xFFFFFF, c1, enemy));

        // hit marker (diagonal X); bigger and themed on a kill
        float m = Math.max(hit, kill);
        if (m > 0f) {
            int al = (int) (255 * m);
            int col = kill > 0f ? Palette.lighten(Palette.a(), 0.5f) : 0xFFFFFF;
            int arm = kill > 0f ? 6 : 4;
            for (int i = 0; i < arm; i++) {
                int o = gap + 3 + i;
                int argb = (al << 24) | col;
                ctx.fill(cx + o, cy + o, cx + o + 1, cy + o + 1, argb);
                ctx.fill(cx - o, cy + o, cx - o + 1, cy + o + 1, argb);
                ctx.fill(cx + o, cy - o, cx + o + 1, cy - o + 1, argb);
                ctx.fill(cx - o, cy - o, cx - o + 1, cy - o + 1, argb);
            }
        }

        // attack cooldown bar under the crosshair
        float cd = mc.player.getAttackCooldownProgress(0f);
        if (cd < 1f) {
            int y = cy + gap + len + 6;
            ctx.fill(cx - 8, y - 1, cx + 8, y + 2, 0x80000000);
            Ui.hGradient(ctx, cx - 7, y, cx - 7 + Math.max(1, Math.round(14 * cd)), y + 1, Palette.a(), Palette.b());
        }
    }
}
