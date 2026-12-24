package fr.frostbreker.onetwentyone.client.particle;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.particle.IAnimatedSprite;
import net.minecraft.client.particle.IParticleRenderType;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Quaternion;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.vector.Vector3f;

/** The small flame that climbs along a trial spawner when it sees a player. It turns to the camera around its vertical axis only. */
public class TrialSpawnerDetectionParticle extends AirParticle {
    private final IAnimatedSprite sprites;

    public TrialSpawnerDetectionParticle(ClientWorld level, double x, double y, double z, double xd, double yd, double zd, float scale, IAnimatedSprite sprites) {
        super(level, x, y, z, 0.0D, 0.0D, 0.0D);
        this.sprites = sprites;
        this.friction = 0.96F;
        this.gravity = -0.1F;
        this.speedUpWhenYMotionIsBlocked = true;
        this.xd = xd;
        this.yd = this.yd * 0.9D + yd;
        this.zd = zd;
        this.quadSize *= 0.75F * scale;
        this.lifetime = Math.max((int) (8.0F / MathHelper.nextFloat(this.random, 0.5F, 1.0F) * scale), 1);
        this.setSpriteFromAge(sprites);
        this.hasPhysics = true;
    }

    @Override
    public IParticleRenderType getRenderType() {
        return IParticleRenderType.PARTICLE_SHEET_OPAQUE;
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
        return this.quadSize * MathHelper.clamp((this.age + partialTick) / this.lifetime * 32.0F, 0.0F, 1.0F);
    }

    @Override
    public void render(IVertexBuilder buffer, ActiveRenderInfo camera, float partialTick) {
        Vector3d eye = camera.getPosition();
        float px = (float) (MathHelper.lerp(partialTick, this.xo, this.x) - eye.x());
        float py = (float) (MathHelper.lerp(partialTick, this.yo, this.y) - eye.y());
        float pz = (float) (MathHelper.lerp(partialTick, this.zo, this.z) - eye.z());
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
