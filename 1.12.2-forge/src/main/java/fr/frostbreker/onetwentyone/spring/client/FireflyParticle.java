package fr.frostbreker.onetwentyone.spring.client;

import fr.frostbreker.onetwentyone.client.particle.ModParticle;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** A light that wanders, and fades in and out. */
@SideOnly(Side.CLIENT)
public class FireflyParticle extends ModParticle {
    public FireflyParticle(World level, double x, double y, double z, double yd, TextureAtlasSprite[] sprites) {
        super(level, x, y, z, 0.5D - level.rand.nextDouble(), level.rand.nextBoolean() ? yd : -yd, 0.5D - level.rand.nextDouble(), sprites);
        this.speedUpWhenYMotionIsBlocked = true;
        this.friction = 0.96F;
        this.particleScale *= 0.75F * 1.5F;
        this.setSize(0.3F, 0.3F);
        this.motionX *= 0.8D;
        this.motionY *= 0.8D;
        this.motionZ *= 0.8D;
        this.particleMaxAge = 200 + this.rand.nextInt(101);
        this.setAlphaF(0.0F);
    }

    @Override
    public boolean shouldDisableDepth() {
        return true;
    }

    @Override
    public int getBrightnessForRender(float partialTick) {
        return (int) (240.0F * fade(this.progress(this.particleAge + partialTick), 0.1F, 0.3F));
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.world.getBlockState(new BlockPos(this.posX, this.posY, this.posZ)).getMaterial() != Material.AIR) {
            this.setExpired();
            return;
        }
        this.setAlphaF(fade(this.progress(this.particleAge), 0.3F, 0.5F));
        if (this.rand.nextFloat() > 0.95F || this.particleAge == 1) {
            this.motionX = -0.05D + 0.1D * this.rand.nextFloat();
            this.motionY = -0.05D + 0.1D * this.rand.nextFloat();
            this.motionZ = -0.05D + 0.1D * this.rand.nextFloat();
        }
    }

    private float progress(float age) {
        return MathHelper.clamp(age / this.particleMaxAge, 0.0F, 1.0F);
    }

    private static float fade(float progress, float out, float in) {
        return progress >= 1.0F - out ? (1.0F - progress) / out : progress <= in ? progress / in : 1.0F;
    }
}
