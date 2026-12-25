package fr.frostbreker.onetwentyone.client.particle;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Particle with sprites, a friction of its own and the size rules of the later versions. */
@SideOnly(Side.CLIENT)
public abstract class ModParticle extends Particle {
    protected final TextureAtlasSprite[] sprites;
    protected float friction = 0.98F;
    protected boolean speedUpWhenYMotionIsBlocked;

    /** Starts with no motion. */
    protected ModParticle(World level, double x, double y, double z, TextureAtlasSprite[] sprites) {
        super(level, x, y, z);
        this.sprites = sprites;
        this.pickSprite();
    }

    /** Starts with this motion and the random one of the vanilla particles. */
    protected ModParticle(World level, double x, double y, double z, double xd, double yd, double zd, TextureAtlasSprite[] sprites) {
        super(level, x, y, z, xd, yd, zd);
        this.sprites = sprites;
        this.pickSprite();
    }

    @Override
    public int getFXLayer() {
        return 1;
    }

    protected final void pickSprite() {
        if (this.sprites.length > 0) {
            this.setParticleTexture(this.sprites[this.rand.nextInt(this.sprites.length)]);
        }
    }

    protected final void setSpriteFromAge() {
        if (this.sprites.length > 0) {
            int age = Math.min(this.particleAge, this.particleMaxAge);
            this.setParticleTexture(this.sprites[age * (this.sprites.length - 1) / Math.max(1, this.particleMaxAge)]);
        }
    }

    /** Half of the side of the quad, in blocks. */
    protected final float getQuadSize() {
        return this.particleScale * 0.1F;
    }

    protected final void setQuadSize(float size) {
        this.particleScale = size * 10.0F;
    }

    protected final void savePosition() {
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
    }

    @Override
    public void onUpdate() {
        this.savePosition();
        if (this.particleAge++ >= this.particleMaxAge) {
            this.setExpired();
            return;
        }
        this.motionY -= 0.04D * this.particleGravity;
        this.move(this.motionX, this.motionY, this.motionZ);
        if (this.speedUpWhenYMotionIsBlocked && this.posY == this.prevPosY) {
            this.motionX *= 1.1D;
            this.motionZ *= 1.1D;
        }
        this.motionX *= this.friction;
        this.motionY *= this.friction;
        this.motionZ *= this.friction;
        if (this.onGround) {
            this.motionX *= 0.7D;
            this.motionZ *= 0.7D;
        }
    }
}
