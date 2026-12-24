package fr.frostbreker.onetwentyone.garden.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;

/** A leaf that swirls while it falls. */
public class FallingLeavesParticle extends TextureSheetParticle {
    private static final float WIND = 10.0F;
    private final float spin;
    private final double swirl;
    private float rotationSpeed;

    public FallingLeavesParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z);
        this.pickSprite(sprites);
        this.rotationSpeed = (float) Math.toRadians(this.random.nextBoolean() ? -30.0D : 30.0D);
        this.spin = (float) Math.toRadians(this.random.nextBoolean() ? -5.0D : 5.0D);
        this.swirl = Math.toRadians(1000.0F + this.random.nextFloat() * 3000.0F);
        this.lifetime = 300;
        this.gravity = 0.07F * 1.2F * 0.0025F;
        this.quadSize = 2.0F * (this.random.nextBoolean() ? 0.05F : 0.075F);
        this.setSize(this.quadSize, this.quadSize);
        this.friction = 1.0F;
        this.yd = -0.021F;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.lifetime-- <= 0) {
            this.remove();
            return;
        }
        float age = Math.min((300 - this.lifetime) / 300.0F, 1.0F);
        this.xd += age * Math.cos(age * this.swirl) * WIND * 0.0025F;
        this.zd += age * Math.sin(age * this.swirl) * WIND * 0.0025F;
        this.yd -= this.gravity;
        this.rotationSpeed += this.spin / 20.0F;
        this.oRoll = this.roll;
        this.roll += this.rotationSpeed / 20.0F;
        this.move(this.xd, this.yd, this.zd);
        if (this.onGround || this.lifetime < 299 && (this.xd == 0.0D || this.zd == 0.0D)) {
            this.remove();
        }
    }
}
