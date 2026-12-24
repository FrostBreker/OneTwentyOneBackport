package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.wind.WindBurst;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The wind charge that a player throws or a dispenser fires. */
public class WindCharge extends AbstractWindCharge {
    private int noDeflectTicks = 5;

    public WindCharge(EntityType<? extends WindCharge> type, Level level) {
        super(type, level);
    }

    public WindCharge(Level level, Player thrower) {
        this(ModEntities.WIND_CHARGE.get(), level);
        this.setOwner(thrower);
        this.setPos(thrower.getX(), thrower.getEyeY(), thrower.getZ());
    }

    public WindCharge(Level level, double x, double y, double z) {
        this(ModEntities.WIND_CHARGE.get(), level);
        this.setPos(x, y, z);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.noDeflectTicks > 0) {
            this.noDeflectTicks--;
        }
    }

    @Override
    protected boolean canBeDeflected() {
        return this.noDeflectTicks <= 0;
    }

    @Override
    protected void burst(Vec3 at) {
        WindBurst.explode((ServerLevel) this.level(), this, at, 1.2F, 1.22F, ModSounds.WIND_CHARGE_WIND_BURST.get());
    }
}
