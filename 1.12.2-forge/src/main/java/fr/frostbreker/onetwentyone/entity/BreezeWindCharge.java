package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.wind.WindBurst;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/** The wind charge that a Breeze shoots. It bursts wider and works no blocks when mobs may not change the world. */
public class BreezeWindCharge extends AbstractWindCharge {
    public BreezeWindCharge(World level) {
        super(level);
    }

    public BreezeWindCharge(BreezeEntity breeze) {
        this(breeze.world);
        this.setOwner(breeze);
        this.setPosition(breeze.posX, breeze.getSnoutY(), breeze.posZ);
    }

    @Override
    protected void burst(Vec3d at) {
        WindBurst.explode((WorldServer) this.world, this, at, 3.0F, 1.0F, ModSounds.BREEZE_WIND_BURST.get());
    }
}
