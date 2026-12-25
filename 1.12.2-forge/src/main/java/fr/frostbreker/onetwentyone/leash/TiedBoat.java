package fr.frostbreker.onetwentyone.leash;

import fr.frostbreker.onetwentyone.common.entity.Extras;
import fr.frostbreker.onetwentyone.network.BoatLeashPacket;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;

import javax.annotation.Nullable;

/** The leash of a boat, which this version does not know at all. */
final class TiedBoat extends Tied {
    TiedBoat(EntityBoat boat) {
        super(boat);
    }

    @Override
    public @Nullable Entity getHolder() {
        return Extras.of(this.entity).getBoatHolder();
    }

    private void change(@Nullable Entity holder) {
        Entity before = this.getHolder();
        Extras extras = Extras.of(this.entity);
        extras.leashSpin = 0.0D;
        extras.savedHolder = null;
        extras.setBoatHolder(holder);
        if (!this.entity.world.isRemote) {
            ModNetwork.sendToTracking(this.entity, new BoatLeashPacket(this.entity.getEntityId(), holder == null ? BoatLeashPacket.NOBODY : holder.getEntityId()));
        }
        if (before != holder) {
            Leashes.released(before);
        }
    }

    @Override
    public void tieTo(Entity holder) {
        this.change(holder);
    }

    @Override
    public void untie(boolean dropLead) {
        if (dropLead && !this.entity.world.isRemote) {
            this.entity.dropItem(Items.LEAD, 1);
        }
        this.change(null);
    }

    @Override
    public boolean canBeTied(EntityPlayer player) {
        return true;
    }
}
