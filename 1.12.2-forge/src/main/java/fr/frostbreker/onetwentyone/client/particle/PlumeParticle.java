package fr.frostbreker.onetwentyone.client.particle;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** The pale smoke of a dispenser that fires a wind charge, and the dust that leaves a decorated pot. */
@SideOnly(Side.CLIENT)
public class PlumeParticle extends ModParticle {
    private static final float RED = 0xBA / 255.0F;
    private static final float GREEN = 0xB1 / 255.0F;
    private static final float BLUE = 0xC2 / 255.0F;
    private final boolean dust;
    private final float size;

    private PlumeParticle(World level, double x, double y, double z, double share, double shareY, double xd, double yd, double zd, TextureAtlasSprite[] sprites, int time, float gravity,
                          boolean dust) {
        super(level, x, y, z, 0.0D, 0.0D, 0.0D, sprites);
        this.dust = dust;
        this.friction = 0.96F;
        this.particleGravity = gravity;
        this.speedUpWhenYMotionIsBlocked = true;
        this.motionX = this.motionX * share + xd;
        this.motionY = this.motionY * shareY + yd;
        this.motionZ = this.motionZ * share + zd;
        this.particleScale *= 0.75F;
        this.size = this.particleScale;
        this.particleMaxAge = Math.max((int) (time / (this.rand.nextFloat() * 0.8F + 0.2F)), 1);
        this.canCollide = !dust;
        float darker = dust ? this.rand.nextFloat() * 0.2F : 0.0F;
        this.setRBGColorF(RED - darker, GREEN - darker, BLUE - darker);
        this.setSpriteFromAge();
    }

    public static PlumeParticle whiteSmoke(World level, double x, double y, double z, double xd, double yd, double zd, TextureAtlasSprite[] sprites) {
        return new PlumeParticle(level, x, y, z, 0.1D, 0.1D, xd, yd, zd, sprites, 8, -0.1F, false);
    }

    public static PlumeParticle dust(World level, double x, double y, double z, double xd, double yd, double zd, TextureAtlasSprite[] sprites) {
        return new PlumeParticle(level, x, y, z, 0.7D, 0.6D, xd, yd + 0.15D, zd, sprites, 7, 0.5F, true);
    }

    @Override
    public void onUpdate() {
        if (this.dust) {
            this.particleGravity *= 0.88F;
            this.friction *= 0.92F;
        }
        super.onUpdate();
        this.setSpriteFromAge();
    }

    @Override
    public void renderParticle(BufferBuilder buffer, Entity camera, float partialTick, float x, float z, float yz, float xy, float xz) {
        this.particleScale = this.size * MathHelper.clamp((this.particleAge + partialTick) / this.particleMaxAge * 32.0F, 0.0F, 1.0F);
        super.renderParticle(buffer, camera, partialTick, x, z, yz, xy, xz);
    }
}
