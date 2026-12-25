package fr.frostbreker.onetwentyone.menu;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.block.entity.CrafterBlockEntity;
import fr.frostbreker.onetwentyone.mounts.nautilus.AbstractNautilus;
import fr.frostbreker.onetwentyone.mounts.nautilus.NautilusMenu;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

import javax.annotation.Nullable;

/** Opens the screens of the mod. */
public final class GuiHandler implements IGuiHandler {
    public static final int CRAFTER = 0;
    /** The first coordinate is the number of the entity. */
    public static final int NAUTILUS = 1;

    @Nullable
    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World level, int x, int y, int z) {
        if (id == CRAFTER) {
            return level.getTileEntity(new BlockPos(x, y, z)) instanceof CrafterBlockEntity crafter ? new CrafterMenu(player.inventory, crafter) : null;
        }
        return id == NAUTILUS && level.getEntityByID(x) instanceof AbstractNautilus nautilus ? new NautilusMenu(player.inventory, nautilus) : null;
    }

    @Nullable
    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World level, int x, int y, int z) {
        Object menu = this.getServerGuiElement(id, player, level, x, y, z);
        return menu == null ? null : OneTwentyOneMod.proxy.screen(menu, player);
    }
}
