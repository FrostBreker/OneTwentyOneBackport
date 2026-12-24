package fr.frostbreker.onetwentyone.client.particle;

import fr.frostbreker.onetwentyone.init.ModParticles;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.NoRenderParticle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;

/** A puff of wind that plays its frames once. */
public class GustParticle extends TextureSheetParticle {
    private final SpriteSet sprites;

    public GustParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites, float scale) {
        super(level, x, y, z);
        this.sprites = sprites;
        this.setSpriteFromAge(sprites);
        this.lifetime = 12 + this.random.nextInt(4);
        this.quadSize = 1.0F;
        this.setSize(1.0F, 1.0F);
        if (scale != 1.0F) {
            this.scale(scale);
        }
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_LIT;
    }

    @Override
    public int getLightColor(float partialTick) {
        return 0xF000F0;
    }

    @Override
    public void tick() {
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            this.setSpriteFromAge(this.sprites);
        }
    }

    /** Shows nothing itself: scatters gusts around it while it lives. */
    public static class Emitter extends NoRenderParticle {
        private final double spread;
        private final int pause;

        public Emitter(ClientLevel level, double x, double y, double z, double spread, int lifetime, int pause) {
            super(level, x, y, z, 0.0D, 0.0D, 0.0D);
            this.spread = spread;
            this.lifetime = lifetime;
            this.pause = pause;
        }

        @Override
        public void tick() {
            if (this.age % (this.pause + 1) == 0) {
                for (int i = 0; i < 3; i++) {
                    this.level.addParticle(ModParticles.GUST.get(), this.x + this.scatter(), this.y + this.scatter(), this.z + this.scatter(),
                            (float) this.age / this.lifetime, 0.0D, 0.0D);
                }
            }
            if (this.age++ == this.lifetime) {
                this.remove();
            }
        }

        private double scatter() {
            return (this.random.nextDouble() - this.random.nextDouble()) * this.spread;
        }
    }
}
