package fr.frostbreker.onetwentyone.client.particle;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** The flame of a copper torch: it moves like the flame of the game. */
@SideOnly(Side.CLIENT)
public class FlameParticle extends ModParticle {
    private final float size;

    public FlameParticle(World level, double x, double y, double z, double xd, double yd, double zd, TextureAtlasSprite[] sprites) {
        super(level, x, y, z, xd, yd, zd, sprites);
        this.friction = 0.96F;
        this.motionX = this.motionX * 0.01D + xd;
        this.motionY = this.motionY * 0.01D + yd;
        this.motionZ = this.motionZ * 0.01D + zd;
        this.posX += (this.rand.nextFloat() - this.rand.nextFloat()) * 0.05F;
        this.posY += (this.rand.nextFloat() - this.rand.nextFloat()) * 0.05F;
        this.posZ += (this.rand.nextFloat() - this.rand.nextFloat()) * 0.05F;
        this.size = this.particleScale;
        this.particleMaxAge = (int) (8.0D / (Math.random() * 0.8D + 0.2D)) + 4;
    }

    @Override
    public void move(double x, double y, double z) {
        this.setBoundingBox(this.getBoundingBox().offset(x, y, z));
        this.resetPositionToBB();
    }

    @Override
    public void renderParticle(BufferBuilder buffer, Entity camera, float partialTick, float x, float z, float yz, float xy, float xz) {
        float age = (this.particleAge + partialTick) / this.particleMaxAge;
        this.particleScale = this.size * (1.0F - age * age * 0.5F);
        super.renderParticle(buffer, camera, partialTick, x, z, yz, xy, xz);
    }

    @Override
    public int getBrightnessForRender(float partialTick) {
        float age = MathHelper.clamp((this.particleAge + partialTick) / this.particleMaxAge, 0.0F, 1.0F);
        int light = super.getBrightnessForRender(partialTick);
        return Math.min((light & 255) + (int) (age * 15.0F * 16.0F), 240) | light >> 16 << 16;
    }
}
