package dev.qlx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;

/** Remembers the entity you hit (or the one that probably hit you) to draw a ring around it. */
public final class QLXTarget {
    private static Entity target;
    private static long until;
    private static int prevHurt;

    private QLXTarget() {}

    public static void set(Entity e) {
        if (!Config.target || e == null) return;
        target = e;
        until = System.currentTimeMillis() + 4000L;
    }

    public static Entity current() {
        if (target == null) return null;
        if (!target.isAlive() || System.currentTimeMillis() > until) {
            target = null;
            return null;
        }
        return target;
    }

    public static float fade() {
        float f = (until - System.currentTimeMillis()) / 700f;
        return Math.max(0f, Math.min(1f, f));
    }

    public static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) {
            target = null;
            prevHurt = 0;
            return;
        }
        int hurt = mc.player.hurtTime;
        if (Config.target && hurt > 0 && prevHurt == 0) {
            LivingEntity best = null;
            double bd = 49.0;
            for (LivingEntity e : mc.world.getEntitiesByClass(LivingEntity.class,
                    mc.player.getBoundingBox().expand(7.0),
                    x -> x != mc.player && x.isAlive() && (x instanceof Monster || x instanceof PlayerEntity))) {
                double d = e.squaredDistanceTo(mc.player);
                if (d < bd) {
                    bd = d;
                    best = e;
                }
            }
            if (best != null) set(best);
        }
        prevHurt = hurt;
    }
}
