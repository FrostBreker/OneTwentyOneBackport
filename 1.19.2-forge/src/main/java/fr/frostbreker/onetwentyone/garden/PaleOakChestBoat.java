package fr.frostbreker.onetwentyone.garden;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class PaleOakChestBoat extends ChestBoat {
    public PaleOakChestBoat(EntityType<? extends Boat> type, Level level) {
        super(type, level);
    }

    @Override
    public Item getDropItem() {
        return PaleGarden.PALE_OAK_CHEST_BOAT.get();
    }
}
