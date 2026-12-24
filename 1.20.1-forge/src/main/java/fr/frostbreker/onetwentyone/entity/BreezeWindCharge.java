package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.wind.WindBurst;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The wind charge that a Breeze shoots. It bursts wider and works no blocks when mobs may not change the world. */
public class BreezeWindCharge extends AbstractWindCharge {
    public BreezeWindCharge(EntityType<? extends BreezeWindCharge> type, Level level) {
        super(type, level);
    }

    public BreezeWindCharge(BreezeEntity breeze) {
        this(ModEntities.BREEZE_WIND_CHARGE.get(), breeze.level());
        this.setOwner(breeze);
        this.setPos(breeze.getX(), breeze.getSnoutY(), breeze.getZ());
    }

    @Override
    protected void burst(Vec3 at) {
        WindBurst.explode((ServerLevel) this.level(), this, at, 3.0F, 1.0F, ModSounds.BREEZE_WIND_BURST.get());
    }
}
