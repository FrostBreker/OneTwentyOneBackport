package fr.frostbreker.onetwentyone.client.particle;

import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.init.ModParticles;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** A puff of wind that plays its frames once. */
@SideOnly(Side.CLIENT)
public class GustParticle extends ModParticle {
    public GustParticle(World level, double x, double y, double z, TextureAtlasSprite[] sprites, float scale) {
        super(level, x, y, z, sprites);
        this.particleMaxAge = 12 + this.rand.nextInt(4);
        this.setSpriteFromAge();
        this.setSize(1.0F, 1.0F);
        this.setQuadSize(scale);
    }

    @Override
    public int getBrightnessForRender(float partialTick) {
        return 0xF000F0;
    }

    @Override
    public void onUpdate() {
        this.savePosition();
        if (this.particleAge++ >= this.particleMaxAge) {
            this.setExpired();
        } else {
            this.setSpriteFromAge();
        }
    }

    /** Shows nothing itself: scatters gusts around it while it lives. */
    public static class Emitter extends ModParticle {
        private final double spread;
        private final int pause;

        public Emitter(World level, double x, double y, double z, double spread, int time, int pause) {
            super(level, x, y, z, new TextureAtlasSprite[0]);
            this.spread = spread;
            this.particleMaxAge = time;
            this.pause = pause;
        }

        @Override
        public void onUpdate() {
            if (this.particleAge % (this.pause + 1) == 0) {
                for (int i = 0; i < 3; i++) {
                    C.addAlwaysVisibleParticle(this.world, ModParticles.GUST, this.posX + this.scatter(), this.posY + this.scatter(), this.posZ + this.scatter(), 0.0D, 0.0D, 0.0D);
                }
            }
            if (this.particleAge++ == this.particleMaxAge) {
                this.setExpired();
            }
        }

        private double scatter() {
            return (this.rand.nextDouble() - this.rand.nextDouble()) * this.spread;
        }

        @Override
        public void renderParticle(BufferBuilder buffer, Entity camera, float partialTick, float x, float z, float yz, float xy, float xz) {
        }
    }
}
