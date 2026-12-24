package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.wind.WindBurst;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

/** The wind charge that a player throws or a dispenser fires. */
public class WindCharge extends AbstractWindCharge {
    private int noDeflectTicks = 5;

    public WindCharge(EntityType<? extends WindCharge> type, World level) {
        super(type, level);
    }

    public WindCharge(World level, PlayerEntity thrower) {
        this(ModEntities.WIND_CHARGE.get(), level);
        this.setOwner(thrower);
        this.setPos(thrower.getX(), thrower.getEyeY(), thrower.getZ());
    }

    public WindCharge(World level, double x, double y, double z) {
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
    protected void burst(Vector3d at) {
        WindBurst.explode((ServerWorld) this.level, this, at, 1.2F, 1.22F, ModSounds.WIND_CHARGE_WIND_BURST.get());
    }
}
