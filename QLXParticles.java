package dev.qlx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class QLXParticles {
    private static int t;

    private QLXParticles() {}

    private static int pick() {
        if (Config.shape != 3) return Config.shape;
        double r = Math.random();
        return r < 0.45 ? 0 : (r < 0.8 ? 1 : 2);
    }

    private static float sizeFor(int shape) {
        return switch (shape) {
            case 0 -> 0.17f;
            case 1 -> 0.12f;
            default -> 0.21f;
        };
    }

    public static void tick(MinecraftClient mc) {
        if (Config.particles == 0 || mc.world == null || mc.player == null || mc.isPaused()) return;
        t++;
        Palette.update();
        ClientPlayerEntity p = mc.player;
        double x = p.getX(), y = p.getY(), z = p.getZ();
        double h = p.getHeight();

        switch (Config.particles) {
            case 1 -> { // Aura: sparkles rising around the body
                for (int i = 0; i < 2; i++) {
                    double a = Math.random() * Math.PI * 2;
                    double r = 0.55 + Math.random() * 0.4;
                    int s = pick();
                    QLXParticle.spawn(x + Math.cos(a) * r, y + Math.random() * h, z + Math.sin(a) * r,
                            0, 0.02 + Math.random() * 0.02, 0, s, sizeFor(s), 24 + (int) (Math.random() * 14));
                }
            }
            case 2 -> { // Orbit: sparkles circling the player and following him
                if (t % 3 == 0) {
                    for (int i = 0; i < 2; i++) {
                        int s = pick();
                        double a = t * 0.05 + i * Math.PI;
                        QLXParticle.orbit(p, a, 0.13, 0.9, h * (0.3 + 0.4 * Math.random()), s, sizeFor(s), 40);
                    }
                }
            }
            case 3 -> { // Trail: left behind while moving
                Vec3d v = p.getVelocity();
                if (v.x * v.x + v.z * v.z > 0.0025) {
                    for (int i = 0; i < 2; i++) {
                        int s = pick();
                        QLXParticle.spawn(x + (Math.random() - 0.5) * 0.4, y + 0.1 + Math.random() * 0.25,
                                z + (Math.random() - 0.5) * 0.4, 0, 0.005, 0, s, sizeFor(s), 20);
                    }
                }
            }
            default -> { }
        }
    }

    /** Pretty trail behind thrown pearls, snowballs, arrows, tridents... */
    public static void trail(MinecraftClient mc) {
        if (!Config.trail || mc.world == null || mc.player == null || mc.isPaused()) return;
        Palette.update();
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof ThrownItemEntity) && !(e instanceof PersistentProjectileEntity)) continue;
            if (e.squaredDistanceTo(mc.player) > 80.0 * 80.0) continue;
            if (e.getVelocity().lengthSquared() < 0.02) continue;
            for (int i = 0; i < 4; i++) {
                double f = i / 4.0;
                double x = MathHelper.lerp(f, e.prevX, e.getX());
                double y = MathHelper.lerp(f, e.prevY, e.getY()) + e.getHeight() * 0.5;
                double z = MathHelper.lerp(f, e.prevZ, e.getZ());
                QLXParticle.spawn(x, y, z, 0, 0, 0, 2, 0.30f, 14);              // soft glow
                if (Math.random() < 0.5) {                                        // drifting sparks
                    QLXParticle.spawn(x + (Math.random() - 0.5) * 0.15, y + (Math.random() - 0.5) * 0.15,
                            z + (Math.random() - 0.5) * 0.15,
                            (Math.random() - 0.5) * 0.03, (Math.random() - 0.5) * 0.03, (Math.random() - 0.5) * 0.03,
                            Math.random() < 0.5 ? 0 : 1, 0.12f, 20);
                }
            }
        }
    }

    /** Sparks rising from the aura circle. */
    public static void aura(MinecraftClient mc) {
        if (Config.aura == 0 || mc.world == null || mc.player == null || mc.isPaused()) return;
        Palette.update();
        ClientPlayerEntity p = mc.player;
        for (int i = 0; i < 2; i++) {
            double a = Math.random() * Math.PI * 2;
            double r = 1.1 + Math.random() * 0.2;
            QLXParticle.spawn(p.getX() + Math.cos(a) * r, p.getY() + 0.05, p.getZ() + Math.sin(a) * r,
                    0, 0.03 + Math.random() * 0.02, 0, Math.random() < 0.5 ? 0 : 1, 0.13f, 26);
        }
    }

    /** Sparkles around levitating dropped items. */
    public static void items(MinecraftClient mc) {
        if (Config.ground != 2 || mc.world == null || mc.player == null || mc.isPaused()) return;
        Palette.update();
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof ItemEntity)) continue;
            if (e.squaredDistanceTo(mc.player) > 400.0 || Math.random() > 0.1) continue;
            QLXParticle.spawn(e.getX() + (Math.random() - 0.5) * 0.5, e.getY() + 0.2 + Math.random() * 0.4,
                    e.getZ() + (Math.random() - 0.5) * 0.5, 0, 0.012, 0, Math.random() < 0.5 ? 0 : 1, 0.09f, 22);
        }
    }
}
