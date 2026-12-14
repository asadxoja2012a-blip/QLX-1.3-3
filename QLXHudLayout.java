package dev.qlx;

import net.minecraft.client.MinecraftClient;

/** Positions of the movable HUD elements (default position + user offset). Rect = {x, y, w, h}. */
public final class QLXHudLayout {
    private QLXHudLayout() {}

    public static int[] hotbar(int w, int h) {
        return new int[]{w / 2 - 91 + Config.hotbarDx, h - 22 + Config.hotbarDy, 182, 22};
    }

    public static int[] card(int w, int h) {
        return new int[]{w / 2 + 28 + Config.cardDx, h / 2 + 22 + Config.cardDy, 132, 38};
    }

    public static int[] info(MinecraftClient mc, int w, int h) {
        int ww = mc.textRenderer.getWidth("XYZ: -00000 -000 -00000") + 12;
        return new int[]{5 + Config.infoDx, 24 + Config.infoDy, ww, 38};
    }

    public static int[] armor(int w, int h) {
        return new int[]{w - 32 + Config.armorDx, h / 2 - 44 + Config.armorDy, 26, 88};
    }

    public static int[] watermark(MinecraftClient mc, int w, int h) {
        int ww = mc.textRenderer.getWidth("QLX   00:00   000 FPS") + 12;
        return new int[]{5 + Config.wmDx, 5 + Config.wmDy, ww, 14};
    }
}
