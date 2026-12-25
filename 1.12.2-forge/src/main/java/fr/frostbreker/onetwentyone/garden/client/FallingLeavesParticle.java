package fr.frostbreker.onetwentyone.garden.client;

import fr.frostbreker.onetwentyone.client.particle.ModParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** A leaf that swirls while it falls. */
@SideOnly(Side.CLIENT)
public class FallingLeavesParticle extends ModParticle {
    private static final int LIFE = 300;
    private static final float WIND = 10.0F;
    private final float spin;
    private final double swirl;
    private float rotationSpeed;

    public FallingLeavesParticle(World level, double x, double y, double z, TextureAtlasSprite[] sprites) {
        super(level, x, y, z, sprites);
        this.rotationSpeed = (float) Math.toRadians(this.rand.nextBoolean() ? -30.0D : 30.0D);
        this.spin = (float) Math.toRadians(this.rand.nextBoolean() ? -5.0D : 5.0D);
        this.swirl = Math.toRadians(1000.0F + this.rand.nextFloat() * 3000.0F);
        this.particleMaxAge = LIFE;
        this.particleGravity = 0.07F * 1.2F * 0.0025F;
        float size = 2.0F * (this.rand.nextBoolean() ? 0.05F : 0.075F);
        this.setQuadSize(size);
        this.setSize(size, size);
        this.motionY = -0.021F;
    }

    @Override
    public void onUpdate() {
        this.savePosition();
        if (this.particleAge++ >= LIFE) {
            this.setExpired();
            return;
        }
        float age = Math.min((float) this.particleAge / LIFE, 1.0F);
        this.motionX += age * Math.cos(age * this.swirl) * WIND * 0.0025F;
        this.motionZ += age * Math.sin(age * this.swirl) * WIND * 0.0025F;
        this.motionY -= this.particleGravity;
        this.rotationSpeed += this.spin / 20.0F;
        this.prevParticleAngle = this.particleAngle;
        this.particleAngle += this.rotationSpeed / 20.0F;
        this.move(this.motionX, this.motionY, this.motionZ);
        if (this.onGround || this.particleAge > 1 && (this.motionX == 0.0D || this.motionZ == 0.0D)) {
            this.setExpired();
        }
    }
}
