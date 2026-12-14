package dev.qlx;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.BeaconScreen;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.MerchantScreen;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.math.MathHelper;

/** Animated glow + gradient border around inventory-like screens. */
public final class QLXFrame {
    private QLXFrame() {}

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof HandledScreen<?> && !(screen instanceof MerchantScreen) && !(screen instanceof BeaconScreen)) {
                ScreenEvents.beforeRender(screen).register((s, ctx, mx, my, delta) -> draw((HandledScreen<?>) s, ctx));
            }
        });
    }

    private static void draw(HandledScreen<?> s, DrawContext ctx) {
        if (!Config.skin) return;
        try {
            int maxRel = 0;
            for (Slot sl : s.getScreenHandler().slots) maxRel = Math.max(maxRel, sl.y);
            int bw = s instanceof CreativeInventoryScreen ? 195 : 176;
            int bh = maxRel + 24;
            int x0 = (s.width - bw) / 2, y0 = (s.height - bh) / 2;
            Palette.update();
            int a = Palette.a(), b = Palette.b();
            float ph = Palette.phase(1.0);
            for (int i = 9; i >= 1; i--) {
                int col = Palette.mix(0.5f + 0.5f * MathHelper.sin(ph + i * 0.2f));
                ctx.fill(x0 - i, y0 - i, x0 + bw + i, y0 + bh + i, (0x10 << 24) | col);
            }
            Ui.hGradient(ctx, x0 - 2, y0 - 2, x0 + bw + 2, y0, a, b);
            Ui.hGradient(ctx, x0 - 2, y0 + bh, x0 + bw + 2, y0 + bh + 2, b, a);
            ctx.fillGradient(x0 - 2, y0, x0, y0 + bh, 0xFF000000 | a, 0xFF000000 | b);
            ctx.fillGradient(x0 + bw, y0, x0 + bw + 2, y0 + bh, 0xFF000000 | b, 0xFF000000 | a);
        } catch (Exception ignored) {
            // never break a screen because of decoration
        }
    }
}
