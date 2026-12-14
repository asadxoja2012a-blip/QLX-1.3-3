package dev.qlx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Our own hotbar: glass panel, theme gradient, sliding selector, sparks. Can be dragged in the HUD editor. */
public final class QLXHotbar {
    private static float sel = Float.NaN;
    private static float appear = 0f;
    private static long last = System.nanoTime();
    private static long lastDraw = 0L;
    private static final List<float[]> sparks = new ArrayList<>();

    private QLXHotbar() {}

    public static void render(DrawContext ctx, MinecraftClient mc) {
        PlayerEntity p = mc.player;
        TextRenderer tr = mc.textRenderer;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();

        long nowN = System.nanoTime();
        float dt = Math.min((nowN - last) / 1.0e9f, 0.1f);
        last = nowN;
        if (nowN - lastDraw > 800_000_000L) appear = 0f;      // slide in again after a pause
        lastDraw = nowN;
        appear += (1f - appear) * (1f - (float) Math.exp(-dt * 7f));
        float td = mc.getRenderTickCounter().getTickDelta(false);

        int[] r = QLXHudLayout.hotbar(w, h);
        int x0 = r[0];
        int y0 = r[1] + Math.round((1f - appear) * 34f);

        int slot = p.getInventory().selectedSlot;
        float target = slot * 20f;
        if (Float.isNaN(sel)) sel = target;
        float prev = sel;
        sel += (target - sel) * (1f - (float) Math.exp(-dt * 20f));

        int a = Palette.a(), b = Palette.b();
        float ph = Palette.phase(1.2);
        int sx = x0 + 1 + Math.round(sel);

        // glass panel
        Ui.roundA(ctx, x0, y0, x0 + 182, y0 + 22, 0xD0101018);
        ctx.fillGradient(x0 + 2, y0 + 1, x0 + 180, y0 + 11, 0x18FFFFFF, 0x00FFFFFF);
        Ui.hGradient(ctx, x0 + 3, y0, x0 + 179, y0 + 1, a, b);
        Ui.hGradient(ctx, x0 + 3, y0 + 21, x0 + 179, y0 + 22, b, a);
        for (int i = 0; i < 9; i++) {
            int cx = x0 + 1 + i * 20;
            ctx.fill(cx + 1, y0 + 2, cx + 19, y0 + 20, 0x22FFFFFF);
        }

        // sliding selector + soft glow above it
        ctx.fillGradient(sx - 2, y0 - 6, sx + 22, y0 + 1, a & 0xFFFFFF, (0x50 << 24) | a);
        Ui.hGradientA(ctx, sx + 1, y0 + 2, sx + 19, y0 + 20, a, b, 0x90);
        int bc = 0xFF000000 | Palette.lighten(Palette.mix(0.5f + 0.5f * MathHelper.sin(ph)), 0.4f);
        ctx.fill(sx, y0 + 1, sx + 20, y0 + 2, bc);
        ctx.fill(sx, y0 + 20, sx + 20, y0 + 21, bc);
        ctx.fill(sx, y0 + 2, sx + 1, y0 + 20, bc);
        ctx.fill(sx + 19, y0 + 2, sx + 20, y0 + 20, bc);

        // items
        for (int i = 0; i < 9; i++) {
            item(ctx, tr, p, p.getInventory().getStack(i), x0 + 3 + i * 20, y0 + 3 - (i == slot ? 1 : 0), i + 1, td);
        }

        // offhand
        ItemStack off = p.getOffHandStack();
        if (!off.isEmpty()) {
            int ox = p.getMainArm() == Arm.RIGHT ? x0 - 26 : x0 + 186;
            Ui.roundA(ctx, ox, y0, ox + 22, y0 + 22, 0xD0101018);
            Ui.hGradient(ctx, ox + 3, y0, ox + 19, y0 + 1, a, b);
            item(ctx, tr, p, off, ox + 3, y0 + 3, 10, td);
        }

        sparks(ctx, dt, sx + 10, y0, Math.abs(sel - prev) > 0.4f, ph);
    }

    private static void sparks(DrawContext ctx, float dt, int cx, int y0, boolean moved, float ph) {
        int emit = moved ? 3 : (Math.random() < 0.35 ? 1 : 0);
        for (int i = 0; i < emit && sparks.size() < 90; i++) {
            sparks.add(new float[]{
                    cx + (float) (Math.random() - 0.5) * 16f, y0 + 2 + (float) Math.random() * 4f,
                    (float) (Math.random() - 0.5) * 14f, -(14f + (float) Math.random() * 26f),
                    0f, 0.5f + (float) Math.random() * 0.6f, (float) Math.random()});
        }
        Iterator<float[]> it = sparks.iterator();
        while (it.hasNext()) {
            float[] s = it.next();
            s[0] += s[2] * dt;
            s[1] += s[3] * dt;
            s[4] += dt;
            if (s[4] >= s[5]) {
                it.remove();
                continue;
            }
            float lf = s[4] / s[5];
            int al = (int) (255 * (1f - lf));
            int col = Palette.mix(0.5f + 0.5f * MathHelper.sin(ph + s[6] * 6f));
            int px = (int) s[0], py = (int) s[1];
            ctx.fill(px - 1, py - 1, px + 3, py + 3, ((al / 5) << 24) | col);
            ctx.fill(px, py, px + 2, py + 2, (al << 24) | Palette.lighten(col, 0.4f));
        }
    }

    private static void item(DrawContext ctx, TextRenderer tr, PlayerEntity p, ItemStack stack,
                             int x, int y, int seed, float td) {
        if (stack.isEmpty()) return;
        float f = stack.getBobbingAnimationTime() - td;
        MatrixStack m = ctx.getMatrices();
        if (f > 0f) {
            float g = 1f + f / 5f;
            m.push();
            m.translate(x + 8, y + 12, 0f);
            m.scale(1f / g, (g + 1f) / 2f, 1f);
            m.translate(-(x + 8), -(y + 12), 0f);
        }
        ctx.drawItem(p, stack, x, y, seed);
        if (f > 0f) m.pop();
        ctx.drawStackOverlay(tr, stack, x, y);
    }
}
