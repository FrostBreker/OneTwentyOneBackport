package fr.frostbreker.onetwentyone.garden;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.item.BoatEntity;
import net.minecraft.item.Item;
import net.minecraft.network.IPacket;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.NetworkHooks;

/** Pale oak boat. The list of the boat woods of this version is closed, so it is an entity of its own. */
public class PaleOakBoat extends BoatEntity {
    public PaleOakBoat(EntityType<? extends BoatEntity> type, World level) {
        super(type, level);
    }

    @Override
    public Item getDropItem() {
        return PaleGarden.PALE_OAK_BOAT.get();
    }

    @Override
    public IPacket<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
