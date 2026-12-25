package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.compat.SyncedTileEntity;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** Keeps the name of the golem. */
public class CopperStatueBlockEntity extends SyncedTileEntity {
    private @Nullable String name;

    public void setCustomName(@Nullable String name) {
        this.name = name == null || name.isEmpty() ? null : name;
        this.markDirty();
    }

    public @Nullable String getCustomName() {
        return this.name;
    }

    /** The name stays when the statue only changes of age or of wax. */
    @Override
    public boolean shouldRefresh(World level, BlockPos pos, IBlockState old, IBlockState now) {
        return !(now.getBlock() instanceof CopperStatueBlock);
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        if (this.name != null) {
            tag.setString("CustomName", this.name);
        }
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.name = tag.hasKey("CustomName") ? tag.getString("CustomName") : null;
    }
}
