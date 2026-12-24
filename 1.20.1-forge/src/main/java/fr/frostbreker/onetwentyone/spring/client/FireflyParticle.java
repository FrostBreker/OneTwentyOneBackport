package fr.frostbreker.onetwentyone.spring.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

/** A light that wanders, and fades in and out. */
public class FireflyParticle extends TextureSheetParticle {
    public FireflyParticle(ClientLevel level, double x, double y, double z, double yd, SpriteSet sprites) {
        super(level, x, y, z, 0.5D - level.random.nextDouble(), level.random.nextBoolean() ? yd : -yd, 0.5D - level.random.nextDouble());
        this.pickSprite(sprites);
        this.speedUpWhenYMotionIsBlocked = true;
        this.friction = 0.96F;
        this.quadSize *= 0.75F * 1.5F;
        this.setSize(0.3F, 0.3F);
        this.xd *= 0.8D;
        this.yd *= 0.8D;
        this.zd *= 0.8D;
        this.lifetime = this.random.nextIntBetweenInclusive(200, 300);
        this.setAlpha(0.0F);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public int getLightColor(float partialTick) {
        return (int) (255.0F * fade(this.progress(this.age + partialTick), 0.1F, 0.3F));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level.getBlockState(BlockPos.containing(this.x, this.y, this.z)).isAir()) {
            this.remove();
            return;
        }
        this.setAlpha(fade(this.progress(this.age), 0.3F, 0.5F));
        if (this.random.nextFloat() > 0.95F || this.age == 1) {
            this.setParticleSpeed(-0.05D + 0.1D * this.random.nextFloat(), -0.05D + 0.1D * this.random.nextFloat(), -0.05D + 0.1D * this.random.nextFloat());
        }
    }

    private float progress(float age) {
        return Mth.clamp(age / this.lifetime, 0.0F, 1.0F);
    }

    private static float fade(float progress, float out, float in) {
        return progress >= 1.0F - out ? (1.0F - progress) / out : progress <= in ? progress / in : 1.0F;
    }
}
