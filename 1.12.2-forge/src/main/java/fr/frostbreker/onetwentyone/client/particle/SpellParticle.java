package fr.frostbreker.onetwentyone.client.particle;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** A bubble of an effect, with the sprites of the mod. */
@SideOnly(Side.CLIENT)
public class SpellParticle extends ModParticle {
    public SpellParticle(World level, double x, double y, double z, double xd, double yd, double zd, TextureAtlasSprite[] sprites) {
        super(level, x, y, z, 0.5D - level.rand.nextDouble(), yd, 0.5D - level.rand.nextDouble(), sprites);
        this.friction = 0.96F;
        this.particleGravity = -0.1F;
        this.speedUpWhenYMotionIsBlocked = true;
        this.motionY *= 0.2D;
        if (xd == 0.0D && zd == 0.0D) {
            this.motionX *= 0.1D;
            this.motionZ *= 0.1D;
        }
        this.particleScale *= 0.75F;
        this.particleMaxAge = (int) (8.0D / (Math.random() * 0.8D + 0.2D));
        this.canCollide = false;
        this.setSpriteFromAge();
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        this.setSpriteFromAge();
    }

    @Override
    public boolean shouldDisableDepth() {
        return true;
    }
}
