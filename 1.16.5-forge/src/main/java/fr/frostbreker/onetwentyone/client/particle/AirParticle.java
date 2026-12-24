package fr.frostbreker.onetwentyone.client.particle;

import net.minecraft.client.particle.SpriteTexturedParticle;
import net.minecraft.client.world.ClientWorld;

/** A particle with a drag of its own, which later versions of the game have in all of them. */
public abstract class AirParticle extends SpriteTexturedParticle {
    private static final float USUAL = 0.98F;
    protected float friction = USUAL;
    protected boolean speedUpWhenYMotionIsBlocked;

    protected AirParticle(ClientWorld level, double x, double y, double z) {
        super(level, x, y, z);
    }

    protected AirParticle(ClientWorld level, double x, double y, double z, double xd, double yd, double zd) {
        super(level, x, y, z, xd, yd, zd);
    }

    protected void setParticleSpeed(double x, double y, double z) {
        this.xd = x;
        this.yd = y;
        this.zd = z;
    }

    @Override
    public void tick() {
        super.tick();
        double drag = this.friction / USUAL;
        double side = this.speedUpWhenYMotionIsBlocked && this.y == this.yo ? 1.1D * drag : drag;
        this.xd *= side;
        this.yd *= drag;
        this.zd *= side;
    }
}
