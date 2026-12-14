package fr.frostbreker.onetwentyone.gui;

import fr.frostbreker.onetwentyone.block.tile.TileEntityCrafter;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

import javax.annotation.Nullable;

public class ModGuiHandler implements IGuiHandler {
    public static final int CRAFTER_GUI_ID = 0;

    @Nullable
    @Override
    public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        if (ID == CRAFTER_GUI_ID) {
            TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
            if (te instanceof TileEntityCrafter) return new ContainerCrafter(player.inventory, (TileEntityCrafter) te);
        }
        return null;
    }

    @Nullable
    @Override
    public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        if (ID == CRAFTER_GUI_ID) {
            TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
            if (te instanceof TileEntityCrafter) return new GuiCrafter(new ContainerCrafter(player.inventory, (TileEntityCrafter) te));
        }
        return null;
    }
}
