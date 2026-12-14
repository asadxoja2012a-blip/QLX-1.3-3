package dev.qlx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;

/** Small card with skin / name / HP of the entity you hit or that hit you. */
public final class QLXTargetCard {
    private static Entity lastT;
    private static float shown, trail, appear;
    private static long last = System.nanoTime();

    private QLXTargetCard() {}

    public static void render(DrawContext ctx, MinecraftClient mc) {
        if (!Config.targetCard || !Config.target) return;
        Entity t = QLXTarget.current();
        long nowN = System.nanoTime();
        float dt = Math.min((nowN - last) / 1.0e9f, 0.1f);
        last = nowN;
        if (!(t instanceof LivingEntity le)) {
            appear = 0f;
            return;
        }
        float hp = Math.max(0f, le.getHealth());
        float max = Math.max(1f, le.getMaxHealth());
        if (t != lastT) {
            lastT = t;
            shown = hp;
            trail = hp;
            appear = 0f;
        }
        appear += (1f - appear) * (1f - (float) Math.exp(-dt * 9f));
        shown += (hp - shown) * (1f - (float) Math.exp(-dt * 12f));
        trail += (hp - trail) * (1f - (float) Math.exp(-dt * 2.5f));
        float vis = Math.min(appear, QLXTarget.fade());
        if (vis < 0.06f) return;

        TextRenderer tr = mc.textRenderer;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        int[] r = QLXHudLayout.card(w, h);
        int x = r[0] + Math.round((1f - vis) * 30f);
        int y = r[1];
        int al = (int) (0xD0 * vis);
        int a = Palette.a(), b = Palette.b();

        Ui.roundA(ctx, x, y, x + r[2], y + r[3], (al << 24) | 0x0E0E16);
        Ui.hGradientA(ctx, x + 2, y, x + r[2] - 2, y + 1, a, b, (int) (255 * vis));

        // face
        int fx = x + 6, fy = y + 7;
        if (t instanceof AbstractClientPlayerEntity ap) {
            Identifier tex = ap.getSkinTextures().texture();
            ctx.drawTexture(tex, fx, fy, 24, 24, 8f, 8f, 8, 8, 64, 64);
            ctx.drawTexture(tex, fx, fy, 24, 24, 40f, 8f, 8, 8, 64, 64);
        } else {
            Ui.hGradientA(ctx, fx, fy, fx + 24, fy + 24, a, b, (int) (255 * vis));
            String letter = t.getName().getString();
            letter = letter.isEmpty() ? "?" : letter.substring(0, 1).toUpperCase();
            ctx.drawText(tr, letter, fx + 12 - tr.getWidth(letter) / 2, fy + 8, 0xFFFFFFFF, true);
        }

        String name = tr.trimToWidth(t.getName().getString(), 88);
        ctx.drawText(tr, name, x + 36, y + 6, 0xFFFFFFFF, true);
        ctx.drawText(tr, String.format("%.1f / %.0f", hp, max), x + 36, y + 16, 0xFFB8B8CC, false);

        int bx = x + 36, by = y + 28, bw = 88;
        ctx.fill(bx, by, bx + bw, by + 4, 0xFF1A1A24);
        ctx.fill(bx, by, bx + Math.round(bw * Math.min(1f, trail / max)), by + 4, 0xFFE8E8F4);
        Ui.hGradient(ctx, bx, by, bx + Math.max(1, Math.round(bw * Math.min(1f, shown / max))), by + 4, a, b);
    }
}
