package fr.frostbreker.onetwentyone.garden.sign;

import fr.frostbreker.onetwentyone.garden.PaleGarden;
import net.minecraft.tileentity.SignTileEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.math.AxisAlignedBB;

public class HangingSignBlockEntity extends SignTileEntity {
    @Override
    public TileEntityType<?> getType() {
        return PaleGarden.HANGING_SIGN_ENTITY.get();
    }

    /** The game takes the shape of collisions, which a sign does not have: then it may vanish when the player looks along an axis. */
    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return new AxisAlignedBB(this.worldPosition);
    }
}
