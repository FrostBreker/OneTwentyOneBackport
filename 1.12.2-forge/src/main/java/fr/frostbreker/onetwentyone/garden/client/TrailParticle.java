package fr.frostbreker.onetwentyone.garden.client;

import fr.frostbreker.onetwentyone.client.particle.ModParticle;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.ParticleType;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** A bright grain that reaches its target at the end of its life. */
@SideOnly(Side.CLIENT)
public class TrailParticle extends ModParticle {
    private final Vec3d target;

    public TrailParticle(World level, double x, double y, double z, double xd, double yd, double zd, ParticleType option, TextureAtlasSprite[] sprites) {
        super(level, x, y, z, xd, yd, zd, sprites);
        float[] args = option.args;
        this.target = args.length < 5 ? new Vec3d(x, y, z) : new Vec3d(args[0], args[1], args[2]);
        int color = args.length < 5 ? 0xFFFFFF : (int) args[3];
        this.setRBGColorF(this.shade(color >> 16), this.shade(color >> 8), this.shade(color));
        this.setQuadSize(0.26F);
        this.setMaxAge(args.length < 5 ? 1 : (int) args[4]);
    }

    private float shade(int channel) {
        return Math.min((channel & 255) / 255.0F * (0.875F + this.rand.nextFloat() * 0.25F), 1.0F);
    }

    @Override
    public void onUpdate() {
        this.savePosition();
        if (this.particleAge++ >= this.particleMaxAge) {
            this.setExpired();
            return;
        }
        int left = this.particleMaxAge - this.particleAge;
        double part = left <= 0 ? 1.0D : 1.0D / left;
        this.posX = C.lerp(part, this.posX, this.target.x);
        this.posY = C.lerp(part, this.posY, this.target.y);
        this.posZ = C.lerp(part, this.posZ, this.target.z);
    }

    @Override
    public int getBrightnessForRender(float partialTick) {
        return Later.FULL_BRIGHT;
    }
}
