package fr.frostbreker.onetwentyone.compat;

import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** A block entity whose data goes to the players who see it. */
public abstract class SyncedTileEntity extends TileEntity {
    @Override
    public NBTTagCompound getUpdateTag() {
        return this.writeToNBT(new NBTTagCompound());
    }

    @Override
    public SPacketUpdateTileEntity getUpdatePacket() {
        return new SPacketUpdateTileEntity(this.pos, 0, this.getUpdateTag());
    }

    @Override
    public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity packet) {
        this.readFromNBT(packet.getNbtCompound());
    }

    /** The block entity stays while only the state of its block changes. */
    @Override
    public boolean shouldRefresh(World level, BlockPos pos, IBlockState old, IBlockState now) {
        return old.getBlock() != now.getBlock();
    }
}
