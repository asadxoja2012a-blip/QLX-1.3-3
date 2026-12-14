package dev.qlx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

/** Hit sounds, crit bursts and kill effects. Purely cosmetic (client side). */
public final class QLXFx {
    public static long hitAt, killAt;
    private static Entity lastHit;
    private static long lastHitTime;

    private QLXFx() {}

    private static void play(SoundEvent s, float pitch, float vol) {
        MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.master(s, pitch, vol));
    }

    public static void onAttack(PlayerEntity player, Entity e) {
        long now = System.currentTimeMillis();
        hitAt = now;
        boolean crit = e instanceof LivingEntity && player.fallDistance > 0f && !player.isOnGround()
                && !player.isClimbing() && !player.isTouchingWater() && !player.hasVehicle()
                && !player.isSprinting() && player.getAttackCooldownProgress(0.5f) > 0.9f;
        Palette.update();
        Vec3d c = new Vec3d(e.getX(), e.getY() + e.getHeight() * 0.6, e.getZ());

        if (Config.sounds) {
            if (crit) {
                play(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 1.9f, 0.8f);
                play(SoundEvents.ENTITY_ARROW_HIT_PLAYER, 1.4f, 0.4f);
            } else {
                play(SoundEvents.ENTITY_ARROW_HIT_PLAYER, 1.2f + (float) Math.random() * 0.2f, 0.45f);
            }
        }
        if (Config.crit && crit) {
            burst(c, 30, 0.20, 0.22f);
        } else if (Config.killFx) {
            burst(c, 6, 0.10, 0.13f);
        }
        lastHit = e;
        lastHitTime = now;
    }

    public static void tick(MinecraftClient mc) {
        if (lastHit == null) return;
        if (System.currentTimeMillis() - lastHitTime > 6000L) {
            lastHit = null;
            return;
        }
        if (lastHit instanceof LivingEntity le && (le.isDead() || le.getHealth() <= 0f)) {
            onKill(le);
            lastHit = null;
        }
    }

    private static void onKill(LivingEntity e) {
        killAt = System.currentTimeMillis();
        if (Config.sounds) {
            play(SoundEvents.ENTITY_PLAYER_LEVELUP, 1.35f, 0.5f);
            play(SoundEvents.BLOCK_AMETHYST_CLUSTER_BREAK, 1.2f, 0.9f);
        }
        if (Config.killFx) {
            Palette.update();
            burst(new Vec3d(e.getX(), e.getY() + e.getHeight() * 0.5, e.getZ()), 60, 0.28, 0.2f);
        }
    }

    /** Sphere of sparkles + expanding ring and flash. */
    public static void burst(Vec3d c, int count, double speed, float size) {
        for (int i = 0; i < count; i++) {
            double th = Math.random() * Math.PI * 2;
            double ph = Math.acos(2 * Math.random() - 1);
            double sp = speed * (0.4 + 0.6 * Math.random());
            QLXParticle.spawn(c.x, c.y, c.z,
                    Math.sin(ph) * Math.cos(th) * sp, Math.cos(ph) * sp + 0.03, Math.sin(ph) * Math.sin(th) * sp,
                    Math.random() < 0.5 ? 0 : 1, size * (0.7f + (float) Math.random() * 0.6f),
                    22 + (int) (Math.random() * 16));
        }
        QLXParticle.spawn(c.x, c.y, c.z, 0, 0, 0, 3, size * 3.0f, 12);
        QLXParticle.spawn(c.x, c.y, c.z, 0, 0, 0, 2, size * 3.0f, 10);
    }
}
