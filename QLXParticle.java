package dev.qlx;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Our own glowing particle: star / diamond / glow / ring, gradient over its life. */
public class QLXParticle extends Particle {
    private static final Identifier TEX = Identifier.of("qlx", "textures/particle/qlx_sprites.png");

    private static final ParticleTextureSheet SHEET = new ParticleTextureSheet() {
        @Override
        public BufferBuilder begin(Tessellator tessellator, TextureManager textureManager) {
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(GameRenderer::getParticleProgram);
            RenderSystem.setShaderTexture(0, TEX);
            return tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR_LIGHT);
        }

        @Override
        public String toString() {
            return "QLX_SHEET";
        }
    };

    private int shape;      // 0 star, 1 diamond, 2 glow, 3 ring
    private float size = 0.15f;
    private float roll, prevRoll, rollSpeed;
    private int c1 = 0xFFFFFF, c2 = 0xFFFFFF;
    private Entity follow;
    private double ang, angSpeed, radius, height;

    private QLXParticle(ClientWorld world, double x, double y, double z) {
        super(world, x, y, z);
        this.collidesWithWorld = false;
        this.gravityStrength = 0f;
        this.velocityMultiplier = 0.9f;
    }

    public static void spawn(double x, double y, double z, double vx, double vy, double vz,
                             int shape, float size, int life) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) return;
        QLXParticle p = new QLXParticle(mc.world, x, y, z);
        p.velocityX = vx;
        p.velocityY = vy;
        p.velocityZ = vz;
        p.shape = shape;
        p.size = size;
        p.maxAge = life;
        p.c1 = Palette.a();
        p.c2 = Palette.b();
        p.rollSpeed = shape == 2 ? 0f : (float) ((Math.random() - 0.5) * 0.35);
        mc.particleManager.addParticle(p);
    }

    /** A particle that circles around an entity and follows it. */
    public static void orbit(Entity follow, double angle, double speed, double radius, double height,
                             int shape, float size, int life) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) return;
        QLXParticle p = new QLXParticle(mc.world, follow.getX(), follow.getY() + height, follow.getZ());
        p.follow = follow;
        p.ang = angle;
        p.angSpeed = speed;
        p.radius = radius;
        p.height = height;
        p.shape = shape;
        p.size = size;
        p.maxAge = life;
        p.c1 = Palette.a();
        p.c2 = Palette.b();
        p.rollSpeed = shape == 2 ? 0f : 0.12f;
        mc.particleManager.addParticle(p);
    }

    @Override
    public void tick() {
        prevRoll = roll;
        roll += rollSpeed;
        if (follow != null) {
            this.prevPosX = this.x;
            this.prevPosY = this.y;
            this.prevPosZ = this.z;
            if (this.age++ >= this.maxAge || !follow.isAlive()) {
                this.markDead();
                return;
            }
            ang += angSpeed;
            this.x = follow.getX() + Math.cos(ang) * radius;
            this.z = follow.getZ() + Math.sin(ang) * radius;
            this.y = follow.getY() + height + Math.sin(ang * 1.7) * 0.15;
        } else {
            super.tick();
        }
        float life = Math.min(1f, this.age / (float) this.maxAge);
        int rgb = Palette.lerp(c1, c2, life);
        this.red = ((rgb >> 16) & 255) / 255f;
        this.green = ((rgb >> 8) & 255) / 255f;
        this.blue = (rgb & 255) / 255f;
        this.alpha = life < 0.15f ? life / 0.15f : (life > 0.55f ? (1f - life) / 0.45f : 1f);
    }

    @Override
    public void buildGeometry(VertexConsumer vc, Camera camera, float tickDelta) {
        Vec3d cam = camera.getPos();
        float px = (float) (MathHelper.lerp(tickDelta, this.prevPosX, this.x) - cam.x);
        float py = (float) (MathHelper.lerp(tickDelta, this.prevPosY, this.y) - cam.y);
        float pz = (float) (MathHelper.lerp(tickDelta, this.prevPosZ, this.z) - cam.z);
        float life = Math.min(1f, (this.age + tickDelta) / (float) this.maxAge);
        float s = shape == 3 ? size * (0.3f + 1.4f * life) : size * (1.0f - 0.55f * life);
        float rot = MathHelper.lerp(tickDelta, prevRoll, roll);

        Quaternionf q = new Quaternionf(camera.getRotation());
        q.rotateZ(rot);
        Vector3f[] v = {
                new Vector3f(-1f, -1f, 0f), new Vector3f(-1f, 1f, 0f),
                new Vector3f(1f, 1f, 0f), new Vector3f(1f, -1f, 0f)
        };
        for (Vector3f c : v) {
            c.rotate(q).mul(s).add(px, py, pz);
        }

        float u0 = (shape % 2) * 0.5f, u1 = u0 + 0.5f;
        float v0 = (shape / 2) * 0.5f, v1 = v0 + 0.5f;
        int light = LightmapTextureManager.MAX_LIGHT_COORDINATE;
        vc.vertex(v[0].x(), v[0].y(), v[0].z()).texture(u1, v1).color(red, green, blue, alpha).light(light);
        vc.vertex(v[1].x(), v[1].y(), v[1].z()).texture(u1, v0).color(red, green, blue, alpha).light(light);
        vc.vertex(v[2].x(), v[2].y(), v[2].z()).texture(u0, v0).color(red, green, blue, alpha).light(light);
        vc.vertex(v[3].x(), v[3].y(), v[3].z()).texture(u0, v1).color(red, green, blue, alpha).light(light);
    }

    @Override
    public ParticleTextureSheet getType() {
        return SHEET;
    }
}
