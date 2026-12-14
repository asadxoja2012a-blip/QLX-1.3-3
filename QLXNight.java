package dev.qlx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

/** Local night vision: only you see better, the server knows nothing about it. */
public final class QLXNight {
    private static boolean added;

    private QLXNight() {}

    public static void tick(MinecraftClient mc) {
        if (mc.player == null) {
            added = false;
            return;
        }
        if (Config.nightVision) {
            StatusEffectInstance cur = mc.player.getStatusEffect(StatusEffects.NIGHT_VISION);
            if (cur == null || (added && cur.getDuration() < 300)) {
                mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 600, 0, false, false, false));
                added = true;
            }
        } else if (added) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            added = false;
        }
    }
}
