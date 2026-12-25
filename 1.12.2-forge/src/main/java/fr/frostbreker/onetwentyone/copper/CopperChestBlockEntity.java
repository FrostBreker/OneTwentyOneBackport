package fr.frostbreker.onetwentyone.copper;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryLargeChest;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** The chest of the game with the sounds of copper. */
public class CopperChestBlockEntity extends TileEntityChest {
    private static final int RECOUNT = 200;
    private int ticks;

    public CopperChestBlockEntity() {
        super(CopperChestBlock.COPPER);
    }

    /** The other half of a large chest, or null. */
    public static @Nullable TileEntityChest otherHalf(TileEntityChest chest) {
        chest.checkForAdjacentChests();
        return chest.adjacentChestXNeg != null ? chest.adjacentChestXNeg : chest.adjacentChestXPos != null ? chest.adjacentChestXPos
                : chest.adjacentChestZNeg != null ? chest.adjacentChestZNeg : chest.adjacentChestZPos;
    }

    /** One of the two halves acts for both. */
    static boolean isFirstHalf(TileEntityChest chest) {
        chest.checkForAdjacentChests();
        return chest.adjacentChestXNeg == null && chest.adjacentChestZNeg == null;
    }

    public static boolean isInUse(TileEntityChest chest) {
        TileEntityChest other = otherHalf(chest);
        return chest.numPlayersUsing > 0 || other != null && other.numPlayersUsing > 0;
    }

    @Override
    public String getName() {
        return this.hasCustomName() ? super.getName() : "container.chest";
    }

    /** The chest keeps its content while it changes of age or of wax. */
    @Override
    public boolean shouldRefresh(World level, BlockPos pos, IBlockState old, IBlockState now) {
        return !(now.getBlock() instanceof CopperChestBlock);
    }

    private void recount() {
        this.numPlayersUsing = 0;
        for (EntityPlayer player : this.world.getEntitiesWithinAABB(EntityPlayer.class, new AxisAlignedBB(this.pos).grow(5.0D))) {
            if (player.openContainer instanceof ContainerChest open) {
                IInventory chest = open.getLowerChestInventory();
                if (chest == this || chest instanceof InventoryLargeChest large && large.isPartOfLargeChest(this)) {
                    this.numPlayersUsing++;
                }
            }
        }
    }

    private void play(boolean open) {
        if (this.adjacentChestZNeg == null && this.adjacentChestXNeg == null && this.world.getBlockState(this.pos).getBlock() instanceof CopperChestBlock block) {
            double x = this.pos.getX() + (this.adjacentChestXPos == null ? 0.5D : 1.0D);
            double z = this.pos.getZ() + (this.adjacentChestZPos == null ? 0.5D : 1.0D);
            this.world.playSound(null, x, this.pos.getY() + 0.5D, z, block.getSound(open), SoundCategory.BLOCKS, 0.5F, this.world.rand.nextFloat() * 0.1F + 0.9F);
        }
    }

    @Override
    public void update() {
        this.checkForAdjacentChests();
        this.ticks++;
        if (!this.world.isRemote && this.numPlayersUsing != 0 && (this.ticks + this.pos.getX() + this.pos.getY() + this.pos.getZ()) % RECOUNT == 0) {
            this.recount();
        }
        this.prevLidAngle = this.lidAngle;
        boolean open = this.numPlayersUsing > 0;
        if (open && this.lidAngle == 0.0F) {
            this.play(true);
        }
        this.lidAngle = MathHelper.clamp(this.lidAngle + (open ? 0.1F : -0.1F), 0.0F, 1.0F);
        if (this.lidAngle < 0.5F && this.prevLidAngle >= 0.5F) {
            this.play(false);
        }
    }
}
