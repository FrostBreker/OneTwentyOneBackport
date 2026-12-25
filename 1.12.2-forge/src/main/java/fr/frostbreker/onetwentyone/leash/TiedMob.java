package fr.frostbreker.onetwentyone.leash;

import fr.frostbreker.onetwentyone.common.entity.Extras;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.passive.AbstractHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

import javax.annotation.Nullable;
import java.lang.reflect.Field;

/** The leash of a mob. The game holds it, but its own rules for it are switched off, see {@link LeashEvents}. */
final class TiedMob extends Tied {
    private static final Field IS_LEASHED = ReflectionHelper.findField(EntityLiving.class, "isLeashed", "field_110169_bv");
    private final EntityLiving mob;

    TiedMob(EntityLiving mob) {
        super(mob);
        this.mob = mob;
    }

    /** Makes the game believe that nobody holds the mob, or the contrary. */
    static void setLeashed(EntityLiving mob, boolean leashed) {
        try {
            IS_LEASHED.setBoolean(mob, leashed);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public @Nullable Entity getHolder() {
        return this.mob.getLeashHolder();
    }

    @Override
    public void tieTo(Entity holder) {
        Entity before = this.getHolder();
        this.setSpin(0.0D);
        Extras.of(this.mob).savedHolder = null;
        this.mob.setLeashHolder(holder, true);
        if (before != holder) {
            Leashes.released(before);
        }
    }

    @Override
    public void untie(boolean dropLead) {
        Entity before = this.getHolder();
        setLeashed(this.mob, true);
        this.setSpin(0.0D);
        Extras.of(this.mob).savedHolder = null;
        this.mob.clearLeashed(true, dropLead);
        if (this.mob instanceof EntityCreature creature) {
            creature.detachHome();
        }
        Leashes.released(before);
    }

    @Override
    public boolean canBeTied(EntityPlayer player) {
        boolean leashed = this.mob.getLeashed();
        setLeashed(this.mob, false);
        boolean allowed = this.mob.canBeLeashedTo(player) || this.mob instanceof AbstractHorse;
        setLeashed(this.mob, leashed);
        return allowed;
    }
}
