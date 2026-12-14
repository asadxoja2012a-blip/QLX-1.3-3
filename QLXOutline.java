package dev.qlx;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import org.joml.Matrix4f;

import java.util.function.Consumer;

/** Gradient block outline with transparent fill. It glides smoothly from one block to the next. */
public final class QLXOutline {
    private static final int FILL_ALPHA = 56;
    private static double[] cur;
    private static long lastNs, lastSeenMs;

    private QLXOutline() {}

    public static void register() {
        WorldRenderEvents.BLOCK_OUTLINE.register(QLXOutline::onOutline);
    }

    private static boolean onOutline(WorldRenderContext ctx, WorldRenderContext.BlockOutlineContext oc) {
        if (!Config.outline) return true;
        VertexConsumerProvider consumers = ctx.consumers();
        MatrixStack matrices = ctx.matrixStack();
        ClientWorld world = ctx.world();
        if (consumers == null || matrices == null || world == null) return true;

        BlockPos pos = oc.blockPos();
        BlockState state = oc.blockState();
        VoxelShape shape = state.getOutlineShape(world, pos, ShapeContext.of(oc.entity()));
        if (shape.isEmpty()) return true;

        Palette.update();
        Vec3d cam = ctx.camera().getPos();

        // ---- glide between blocks ----
        long nowNs = System.nanoTime();
        float dt = Math.min((nowNs - lastNs) / 1.0e9f, 0.1f);
        lastNs = nowNs;
        long nowMs = System.currentTimeMillis();
        Box bb = shape.getBoundingBox();
        double[] tg = {pos.getX() + bb.minX, pos.getY() + bb.minY, pos.getZ() + bb.minZ,
                pos.getX() + bb.maxX, pos.getY() + bb.maxY, pos.getZ() + bb.maxZ};
        if (cur == null || nowMs - lastSeenMs > 300L) cur = tg.clone();
        lastSeenMs = nowMs;
        double k = 1.0 - Math.exp(-dt * 14.0);
        double diff = 0;
        for (int i = 0; i < 6; i++) {
            cur[i] += (tg[i] - cur[i]) * k;
            diff = Math.max(diff, Math.abs(tg[i] - cur[i]));
        }
        boolean moving = diff > 0.004;
        if (!moving) System.arraycopy(tg, 0, cur, 0, 6);

        VertexConsumer vc = consumers.getBuffer(RenderLayer.getLines());
        MatrixStack.Entry entry = matrices.peek();
        final Matrix4f m = entry.getPositionMatrix();
        final float seed = pos.getX() * 0.4f + pos.getZ() * 0.3f;
        final float ph = Palette.phase(2.2) + seed;

        if (moving) {
            final float bx1 = (float) (cur[0] - cam.x), by1 = (float) (cur[1] - cam.y), bz1 = (float) (cur[2] - cam.z);
            final float bx2 = (float) (cur[3] - cam.x), by2 = (float) (cur[4] - cam.y), bz2 = (float) (cur[5] - cam.z);
            Draw.box(vc, entry, bx1, by1, bz1, bx2, by2, bz2, ph, 245);
            final float g = 0.002f;
            fill(b -> cube(b, m, bx1 - g, by1 - g, bz1 - g, bx2 + g, by2 + g, bz2 + g, ph));
        } else {
            final float ox = (float) (pos.getX() - cam.x);
            final float oy = (float) (pos.getY() - cam.y);
            final float oz = (float) (pos.getZ() - cam.z);
            shape.forEachEdge((x1, y1, z1, x2, y2, z2) -> {
                float dx = (float) (x2 - x1), dy = (float) (y2 - y1), dz = (float) (z2 - z1);
                float len = MathHelper.sqrt(dx * dx + dy * dy + dz * dz);
                if (len == 0f) return;
                dx /= len;
                dy /= len;
                dz /= len;
                int c1 = Palette.mix(0.5f + 0.5f * MathHelper.sin(ph + (float) (x1 + y1 + z1) * 3f));
                int c2 = Palette.mix(0.5f + 0.5f * MathHelper.sin(ph + (float) (x2 + y2 + z2) * 3f));
                vc.vertex(m, ox + (float) x1, oy + (float) y1, oz + (float) z1)
                        .color((c1 >> 16) & 255, (c1 >> 8) & 255, c1 & 255, 245).normal(entry, dx, dy, dz);
                vc.vertex(m, ox + (float) x2, oy + (float) y2, oz + (float) z2)
                        .color((c2 >> 16) & 255, (c2 >> 8) & 255, c2 & 255, 245).normal(entry, dx, dy, dz);
            });
            final float g = 0.002f;
            fill(b -> shape.forEachBox((x1, y1, z1, x2, y2, z2) -> cube(b, m,
                    ox + (float) x1 - g, oy + (float) y1 - g, oz + (float) z1 - g,
                    ox + (float) x2 + g, oy + (float) y2 + g, oz + (float) z2 + g, ph)));
        }
        return false; // hide the vanilla outline
    }

    private static void fill(Consumer<BufferBuilder> body) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        BufferBuilder bb = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        body.accept(bb);
        BuiltBuffer built = bb.endNullable();
        if (built != null) BufferRenderer.drawWithGlobalProgram(built);
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static void cube(BufferBuilder bb, Matrix4f m,
                             float x1, float y1, float z1, float x2, float y2, float z2, float ph) {
        quad(bb, m, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2, ph);
        quad(bb, m, x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1, ph);
        quad(bb, m, x1, y1, z1, x1, y2, z1, x2, y2, z1, x2, y1, z1, ph);
        quad(bb, m, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, ph);
        quad(bb, m, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1, ph);
        quad(bb, m, x2, y1, z1, x2, y2, z1, x2, y2, z2, x2, y1, z2, ph);
    }

    private static void quad(BufferBuilder bb, Matrix4f m,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz, float ph) {
        v(bb, m, ax, ay, az, ph);
        v(bb, m, bx, by, bz, ph);
        v(bb, m, cx, cy, cz, ph);
        v(bb, m, dx, dy, dz, ph);
    }

    private static void v(BufferBuilder bb, Matrix4f m, float x, float y, float z, float ph) {
        int c = Palette.mix(0.5f + 0.5f * MathHelper.sin(ph + (x + y + z) * 2.5f));
        bb.vertex(m, x, y, z).color((c >> 16) & 255, (c >> 8) & 255, c & 255, FILL_ALPHA);
    }
}
