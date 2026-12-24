package fr.frostbreker.onetwentyone.garden;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Pale oak boat. The list of the boat woods of this version is closed, so it is an entity of its own. */
public class PaleOakBoat extends Boat {
    public PaleOakBoat(EntityType<? extends Boat> type, Level level) {
        super(type, level);
    }

    @Override
    public Item getDropItem() {
        return PaleGarden.PALE_OAK_BOAT.get();
    }
}
