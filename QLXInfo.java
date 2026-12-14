package dev.qlx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;

/** Small movable panel: coordinates, facing, ping. */
public final class QLXInfo {
    private QLXInfo() {}

    public static void render(DrawContext ctx, MinecraftClient mc) {
        if (!Config.infoHud || mc.player == null) return;
        ClientPlayerEntity p = mc.player;
        TextRenderer tr = mc.textRenderer;
        int[] r = QLXHudLayout.info(mc, ctx.getScaledWindowWidth(), ctx.getScaledWindowHeight());

        int ping = 0;
        if (mc.getNetworkHandler() != null) {
            PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(p.getUuid());
            if (e != null) ping = e.getLatency();
        }
        String dir = Lang.t(p.getHorizontalFacing().asString());

        Ui.roundA(ctx, r[0], r[1], r[0] + r[2], r[1] + r[3], 0xAA0B0B14);
        Ui.hGradient(ctx, r[0] + 2, r[1], r[0] + r[2] - 2, r[1] + 1, Palette.a(), Palette.b());
        ctx.drawText(tr, "XYZ: " + p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ(), r[0] + 6, r[1] + 5, 0xFFE6E6F2, false);
        ctx.drawText(tr, Lang.t("Facing") + ": " + dir, r[0] + 6, r[1] + 15, 0xFFB8B8CC, false);
        ctx.drawText(tr, Lang.t("Ping") + ": " + ping + " ms", r[0] + 6, r[1] + 25, 0xFFB8B8CC, false);
    }
}
