package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.wind.WindBurst;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/** The wind charge that a player throws or a dispenser fires. */
public class WindCharge extends AbstractWindCharge {
    private int noDeflectTicks = 5;

    public WindCharge(World level) {
        super(level);
    }

    public WindCharge(World level, EntityPlayer thrower) {
        this(level);
        this.setOwner(thrower);
        this.setPosition(thrower.posX, C.getEyeY(thrower), thrower.posZ);
    }

    public WindCharge(World level, double x, double y, double z) {
        this(level);
        this.setPosition(x, y, z);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.noDeflectTicks > 0) {
            this.noDeflectTicks--;
        }
    }

    @Override
    protected boolean canBeDeflected() {
        return this.noDeflectTicks <= 0;
    }

    @Override
    protected void burst(Vec3d at) {
        WindBurst.explode((WorldServer) this.world, this, at, 1.2F, 1.22F, ModSounds.WIND_CHARGE_WIND_BURST.get());
    }
}
