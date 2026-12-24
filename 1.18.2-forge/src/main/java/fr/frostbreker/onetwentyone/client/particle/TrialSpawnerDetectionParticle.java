package fr.frostbreker.onetwentyone.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** The small flame that climbs along a trial spawner when it sees a player. It turns to the camera around its vertical axis only. */
public class TrialSpawnerDetectionParticle extends TextureSheetParticle {
    private final SpriteSet sprites;

    public TrialSpawnerDetectionParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd, float scale, SpriteSet sprites) {
        super(level, x, y, z, 0.0D, 0.0D, 0.0D);
        this.sprites = sprites;
        this.friction = 0.96F;
        this.gravity = -0.1F;
        this.speedUpWhenYMotionIsBlocked = true;
        this.xd = xd;
        this.yd = this.yd * 0.9D + yd;
        this.zd = zd;
        this.quadSize *= 0.75F * scale;
        this.lifetime = Math.max((int) (8.0F / Mth.randomBetween(this.random, 0.5F, 1.0F) * scale), 1);
        this.setSpriteFromAge(sprites);
        this.hasPhysics = true;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    @Override
    public int getLightColor(float partialTick) {
        return 240;
    }

    @Override
    public void tick() {
        super.tick();
        this.setSpriteFromAge(this.sprites);
    }

    @Override
    public float getQuadSize(float partialTick) {
        return this.quadSize * Mth.clamp((this.age + partialTick) / this.lifetime * 32.0F, 0.0F, 1.0F);
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTick) {
        Vec3 eye = camera.getPosition();
        float px = (float) (Mth.lerp(partialTick, this.xo, this.x) - eye.x());
        float py = (float) (Mth.lerp(partialTick, this.yo, this.y) - eye.y());
        float pz = (float) (Mth.lerp(partialTick, this.zo, this.z) - eye.z());
        Quaternion upright = new Quaternion(0.0F, camera.rotation().j(), 0.0F, camera.rotation().r());
        upright.normalize();
        float size = this.getQuadSize(partialTick);
        int light = this.getLightColor(partialTick);
        float[][] corners = {{-1.0F, -1.0F, this.getU1(), this.getV1()}, {-1.0F, 1.0F, this.getU1(), this.getV0()},
                {1.0F, 1.0F, this.getU0(), this.getV0()}, {1.0F, -1.0F, this.getU0(), this.getV1()}};
        for (float[] corner : corners) {
            Vector3f at = new Vector3f(corner[0], corner[1], 0.0F);
            at.transform(upright);
            at.mul(size);
            at.add(px, py, pz);
            buffer.vertex(at.x(), at.y(), at.z()).uv(corner[2], corner[3])
                    .color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(light).endVertex();
        }
    }
}
