package dev.qlx;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Re-colours sky / fog / clouds with the theme while keeping day-night brightness. */
public final class QLXSky {
    private QLXSky() {}

    public static Vec3d tint(Vec3d v) {
        Palette.update();
        double lum = Math.max(v.x, Math.max(v.y, v.z));
        int rgb = Palette.mix(0.5f + 0.5f * MathHelper.sin(Palette.phase(0.25)));
        return new Vec3d(((rgb >> 16) & 255) / 255.0 * lum, ((rgb >> 8) & 255) / 255.0 * lum, (rgb & 255) / 255.0 * lum);
    }
}
