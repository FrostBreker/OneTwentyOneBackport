package fr.frostbreker.onetwentyone.client.particle;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** The small flame that climbs along a trial spawner when it sees a player. It turns to the camera around its vertical axis only. */
@SideOnly(Side.CLIENT)
public class TrialSpawnerDetectionParticle extends ModParticle {
    private final float size;

    public TrialSpawnerDetectionParticle(World level, double x, double y, double z, double xd, double yd, double zd, float scale, TextureAtlasSprite[] sprites) {
        super(level, x, y, z, 0.0D, 0.0D, 0.0D, sprites);
        this.friction = 0.96F;
        this.particleGravity = -0.1F;
        this.speedUpWhenYMotionIsBlocked = true;
        this.motionX = xd;
        this.motionY = this.motionY * 0.9D + yd;
        this.motionZ = zd;
        this.particleScale *= 0.75F * scale;
        this.size = this.particleScale;
        this.particleMaxAge = Math.max((int) (8.0F / MathHelper.nextFloat(this.rand, 0.5F, 1.0F) * scale), 1);
        this.setSpriteFromAge();
    }

    @Override
    public int getBrightnessForRender(float partialTick) {
        return 240;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        this.setSpriteFromAge();
    }

    @Override
    public void renderParticle(BufferBuilder buffer, Entity camera, float partialTick, float x, float z, float yz, float xy, float xz) {
        this.particleScale = this.size * MathHelper.clamp((this.particleAge + partialTick) / this.particleMaxAge * 32.0F, 0.0F, 1.0F);
        super.renderParticle(buffer, camera, partialTick, x, 1.0F, yz, 0.0F, 0.0F);
    }
}
