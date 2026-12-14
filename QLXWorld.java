package dev.qlx;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class QLXWorld {
    private static long hitboxCancelledAt;

    private QLXWorld() {}

    /** Called by the mixin each time it hides a vanilla hitbox. */
    public static void markHitboxCancelled() {
        hitboxCancelledAt = System.currentTimeMillis();
    }

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(QLXWorld::render);
    }

    private static void render(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientWorld world = ctx.world();
        MatrixStack matrices = ctx.matrixStack();
        VertexConsumerProvider consumers = ctx.consumers();
        if (world == null || matrices == null || consumers == null || mc.player == null) return;

        boolean boxes = Config.hitbox
                && System.currentTimeMillis() - hitboxCancelledAt < 1000L
                && mc.getEntityRenderDispatcher().shouldRenderHitboxes();
        Entity target = Config.target ? QLXTarget.current() : null;
        if (!boxes && target == null) return;

        Palette.update();
        Camera camera = ctx.camera();
        Vec3d cam = camera.getPos();
        float td = mc.getRenderTickCounter().getTickDelta(false);
        VertexConsumer vc = consumers.getBuffer(RenderLayer.getLines());
        MatrixStack.Entry entry = matrices.peek();
        float ph = Palette.phase(1.8);

        if (boxes) {
            for (Entity en : world.getEntities()) {
                if (en.isInvisible()) continue;
                if (en == camera.getFocusedEntity() && !camera.isThirdPerson()) continue;
                if (en.squaredDistanceTo(cam) > 64.0 * 64.0) continue;
                double dx = MathHelper.lerp(td, en.lastRenderX, en.getX()) - en.getX() - cam.x;
                double dy = MathHelper.lerp(td, en.lastRenderY, en.getY()) - en.getY() - cam.y;
                double dz = MathHelper.lerp(td, en.lastRenderZ, en.getZ()) - en.getZ() - cam.z;
                Box b = en.getBoundingBox().offset(dx, dy, dz);
                Draw.box(vc, entry, (float) b.minX, (float) b.minY, (float) b.minZ,
                        (float) b.maxX, (float) b.maxY, (float) b.maxZ, ph, 235);
                // eye-height line in a lighter colour
                float ey = (float) (b.minY + (en.getEyeY() - en.getY()));
                int light = Palette.lighten(Palette.mix(0.5f + 0.5f * MathHelper.sin(ph)), 0.6f);
                float x1 = (float) b.minX, x2 = (float) b.maxX, z1 = (float) b.minZ, z2 = (float) b.maxZ;
                Draw.line(vc, entry, x1, ey, z1, x2, ey, z1, light, light, 255);
                Draw.line(vc, entry, x2, ey, z1, x2, ey, z2, light, light, 255);
                Draw.line(vc, entry, x2, ey, z2, x1, ey, z2, light, light, 255);
                Draw.line(vc, entry, x1, ey, z2, x1, ey, z1, light, light, 255);
            }
        }

        if (target != null) {
            float fade = QLXTarget.fade();
            int alpha = (int) (255 * fade);
            float cx = (float) (MathHelper.lerp(td, target.lastRenderX, target.getX()) - cam.x);
            float cy = (float) (MathHelper.lerp(td, target.lastRenderY, target.getY()) - cam.y);
            float cz = (float) (MathHelper.lerp(td, target.lastRenderZ, target.getZ()) - cam.z);
            float r = Math.max(target.getWidth() * 0.8f, 0.5f);
            float pulse = 1f + 0.06f * MathHelper.sin(ph * 3f);
            Draw.ring(vc, entry, cx, cy + 0.03f, cz, r * pulse, ph, alpha);
            Draw.ring(vc, entry, cx, cy + 0.06f, cz, r * 0.8f * pulse, -ph, alpha);
            // scanner ring that travels up the body
            float k = (float) ((System.nanoTime() / 1.0e9 % 1.4) / 1.4);
            Draw.ring(vc, entry, cx, cy + k * target.getHeight(), cz, r * (0.9f + 0.1f * MathHelper.sin(k * 6f)), ph, (int) (alpha * 0.7f));
        }
    }
}
