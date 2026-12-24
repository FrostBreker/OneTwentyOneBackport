package fr.frostbreker.onetwentyone.garden.client;

import fr.frostbreker.onetwentyone.garden.TrailParticleOption;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** A bright grain that reaches its target at the end of its life. */
public class TrailParticle extends TextureSheetParticle {
    private final Vec3 target;

    public TrailParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd, TrailParticleOption option, SpriteSet sprites) {
        super(level, x, y, z, xd, yd, zd);
        this.pickSprite(sprites);
        this.rCol = this.shade(option.color() >> 16);
        this.gCol = this.shade(option.color() >> 8);
        this.bCol = this.shade(option.color());
        this.quadSize = 0.26F;
        this.target = option.target();
        this.setLifetime(option.duration());
    }

    private float shade(int channel) {
        return Math.min((channel & 255) / 255.0F * (0.875F + this.random.nextFloat() * 0.25F), 1.0F);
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
        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }
        int left = this.lifetime - this.age;
        double part = left <= 0 ? 1.0D : 1.0D / left;
        this.x = Mth.lerp(part, this.x, this.target.x);
        this.y = Mth.lerp(part, this.y, this.target.y);
        this.z = Mth.lerp(part, this.z, this.target.z);
    }

    @Override
    protected int getLightColor(float partialTick) {
        return 15728880;
    }
}
