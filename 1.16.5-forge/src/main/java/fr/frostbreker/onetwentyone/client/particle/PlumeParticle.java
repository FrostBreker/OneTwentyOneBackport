package fr.frostbreker.onetwentyone.client.particle;

import net.minecraft.client.particle.IAnimatedSprite;
import net.minecraft.client.particle.RisingParticle;
import net.minecraft.client.world.ClientWorld;

/** The pale smoke of a dispenser that fires a wind charge, and the dust that leaves a decorated pot. */
public class PlumeParticle extends RisingParticle {
    private float friction = 0.96F;
    private static final float RED = 0xBA / 255.0F;
    private static final float GREEN = 0xB1 / 255.0F;
    private static final float BLUE = 0xC2 / 255.0F;

    private final boolean dust;

    private PlumeParticle(ClientWorld level, double x, double y, double z, float xMul, float yMul, double xd, double yd, double zd,
                          IAnimatedSprite sprites, float shade, int lifetime, float gravity, boolean physics, boolean dust) {
        super(level, x, y, z, xMul, yMul, xMul, xd, yd, zd, 1.0F, sprites, shade, lifetime, gravity, physics);
        this.dust = dust;
        float darker = dust ? (float) Math.random() * 0.2F : 0.0F;
        this.rCol = RED - darker;
        this.gCol = GREEN - darker;
        this.bCol = BLUE - darker;
    }

    public static PlumeParticle whiteSmoke(ClientWorld level, double x, double y, double z, double xd, double yd, double zd, IAnimatedSprite sprites) {
        return new PlumeParticle(level, x, y, z, 0.1F, 0.1F, xd, yd, zd, sprites, 0.3F, 8, -0.1F, true, false);
    }

    public static PlumeParticle dust(ClientWorld level, double x, double y, double z, double xd, double yd, double zd, IAnimatedSprite sprites) {
        return new PlumeParticle(level, x, y, z, 0.7F, 0.6F, xd, yd + 0.15F, zd, sprites, 0.5F, 7, 0.5F, false, true);
    }

    @Override
    public void tick() {
        if (this.dust) {
            this.gravity *= 0.88F;
            this.friction *= 0.92F;
        }
        super.tick();
        this.xd *= this.friction / 0.96F;
        this.yd *= this.friction / 0.96F;
        this.zd *= this.friction / 0.96F;
    }
}
