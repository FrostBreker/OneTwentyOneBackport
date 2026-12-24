package fr.frostbreker.onetwentyone.garden.sign;

import fr.frostbreker.onetwentyone.garden.PaleGarden;
import net.minecraft.tileentity.SignTileEntity;
import net.minecraft.tileentity.TileEntityType;

public class HangingSignBlockEntity extends SignTileEntity {
    @Override
    public TileEntityType<?> getType() {
        return PaleGarden.HANGING_SIGN_ENTITY.get();
    }
}
