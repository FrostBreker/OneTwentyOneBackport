package fr.frostbreker.onetwentyone.garden.client;

import fr.frostbreker.onetwentyone.garden.TrailParticleOption;
import net.minecraft.client.particle.IAnimatedSprite;
import net.minecraft.client.particle.IParticleRenderType;
import net.minecraft.client.particle.SpriteTexturedParticle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;

/** A bright grain that reaches its target at the end of its life. */
public class TrailParticle extends SpriteTexturedParticle {
    private final Vector3d target;

    public TrailParticle(ClientWorld level, double x, double y, double z, double xd, double yd, double zd, TrailParticleOption option, IAnimatedSprite sprites) {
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
    public IParticleRenderType getRenderType() {
        return IParticleRenderType.PARTICLE_SHEET_OPAQUE;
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
        this.x = MathHelper.lerp(part, this.x, this.target.x);
        this.y = MathHelper.lerp(part, this.y, this.target.y);
        this.z = MathHelper.lerp(part, this.z, this.target.z);
    }

    @Override
    protected int getLightColor(float partialTick) {
        return 15728880;
    }
}
