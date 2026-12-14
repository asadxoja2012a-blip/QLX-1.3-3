package dev.qlx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class QLXHud {
    /** Set by the mixins every time vanilla crosshair / hotbar were hidden (so we never draw two). */
    public static long crossAt, hotbarAt;
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");

    private QLXHud() {}

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        Palette.update();
        fire(ctx, mc);
        flash(ctx);
        long now = System.currentTimeMillis();
        if (Config.hotbar && now - hotbarAt < 1000L) QLXHotbar.render(ctx, mc);
        if (Config.crosshair && now - crossAt < 1000L) QLXCrosshair.render(ctx, mc);
        QLXTargetCard.render(ctx, mc);
        watermark(ctx, mc);
        QLXInfo.render(ctx, mc);
        QLXArmor.render(ctx, mc);
    }

    private static void flash(DrawContext ctx) {
        float f = 1f - (System.currentTimeMillis() - QLXFx.killAt) / 260f;
        if (f <= 0f) return;
        ctx.fill(0, 0, ctx.getScaledWindowWidth(), ctx.getScaledWindowHeight(),
                ((int) (f * 46) << 24) | Palette.lighten(Palette.a(), 0.5f));
    }

    private static void watermark(DrawContext ctx, MinecraftClient mc) {
        if (!Config.watermark) return;
        TextRenderer tr = mc.textRenderer;
        int[] r = QLXHudLayout.watermark(mc, ctx.getScaledWindowWidth(), ctx.getScaledWindowHeight());
        String rest = "  " + LocalTime.now().format(CLOCK) + "  " + mc.getCurrentFps() + " FPS";
        int w = tr.getWidth("QLX") + tr.getWidth(rest) + 10;
        int x = r[0], y = r[1];
        ctx.fill(x, y, x + w, y + 14, 0xAA0B0B14);
        Ui.hGradient(ctx, x, y, x + w, y + 1, Palette.a(), Palette.b());
        Ui.gradientText(ctx, tr, "QLX", x + 5, y + 3, Palette.phase(1.4), true);
        ctx.drawText(tr, rest, x + 5 + tr.getWidth("QLX"), y + 3, 0xFFB4B4C8, false);
    }

    /** Small themed flames along the bottom edge instead of the huge vanilla fire overlay. */
    private static void fire(DrawContext ctx, MinecraftClient mc) {
        if (!Config.lowFire || !mc.player.isOnFire() || mc.player.isSpectator()) return;
        if (!mc.options.getPerspective().isFirstPerson()) return;
        int w = ctx.getScaledWindowWidth();
        int h = ctx.getScaledWindowHeight();
        double t = System.nanoTime() / 1.0e9;
        int base = Math.max(16, h / 8);
        int a = Palette.a(), b = Palette.b();
        int hot = Palette.lighten(b, 0.55f);
        for (int x = 0; x < w; x += 3) {
            double n = Math.sin(x * 0.045 + t * 5.0) * 0.5 + Math.sin(x * 0.11 - t * 7.3) * 0.3
                    + Math.sin(x * 0.021 + t * 2.1) * 0.2;
            int fh = (int) (base * (0.65 + 0.35 * n));
            ctx.fillGradient(x, h - fh, x + 3, h, a & 0xFFFFFF, 0xD0000000 | b);
            int ih = (int) (fh * 0.5);
            ctx.fillGradient(x, h - ih, x + 3, h, hot & 0xFFFFFF, 0xE0000000 | hot);
        }
    }
}
