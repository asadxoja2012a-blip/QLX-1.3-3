package dev.qlx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

/** Your armor with durability bars, in a small movable column. */
public final class QLXArmor {
    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private QLXArmor() {}

    public static void render(DrawContext ctx, MinecraftClient mc) {
        if (!Config.armorHud || mc.player == null) return;
        int[] r = QLXHudLayout.armor(ctx.getScaledWindowWidth(), ctx.getScaledWindowHeight());
        int a = Palette.a(), b = Palette.b();
        Ui.roundA(ctx, r[0], r[1], r[0] + r[2], r[1] + r[3], 0xAA0B0B14);
        Ui.hGradient(ctx, r[0] + 2, r[1], r[0] + r[2] - 2, r[1] + 1, a, b);

        for (int i = 0; i < SLOTS.length; i++) {
            ItemStack s = mc.player.getEquippedStack(SLOTS[i]);
            int iy = r[1] + 4 + i * 21;
            if (s.isEmpty()) {
                ctx.fill(r[0] + 8, iy + 6, r[0] + 18, iy + 10, 0x33FFFFFF);
                continue;
            }
            ctx.drawItem(s, r[0] + 5, iy);
            if (s.isDamageable() && s.getMaxDamage() > 0) {
                float f = 1f - s.getDamage() / (float) s.getMaxDamage();
                ctx.fill(r[0] + 4, iy + 17, r[0] + 22, iy + 19, 0xFF1A1A24);
                Ui.hGradient(ctx, r[0] + 4, iy + 17, r[0] + 4 + Math.max(1, Math.round(18 * f)), iy + 19, a, b);
            }
        }
    }
}
