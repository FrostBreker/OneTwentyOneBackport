package fr.frostbreker.onetwentyone.block;

import fr.frostbreker.onetwentyone.common.block.ModDoor;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** A door of metal that opens by hand, with sounds of its own. */
public class CopperDoorBlock extends ModDoor {
    public CopperDoorBlock(Props properties) {
        super(properties);
    }

    static void play(@Nullable EntityPlayer player, World level, BlockPos pos, SoundEvent sound) {
        level.playSound(player, pos, sound, SoundCategory.BLOCKS, 1.0F, level.rand.nextFloat() * 0.1F + 0.9F);
    }

    private static void swing(@Nullable EntityPlayer player, World level, BlockPos pos, boolean open) {
        play(player, level, pos, open ? ModSounds.COPPER_DOOR_OPEN.get() : ModSounds.COPPER_DOOR_CLOSE.get());
        GameEvent.post(level, player, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
    }

    /** Puts another door in the place of both halves, with the same hinge and position. */
    public static void replace(World level, BlockPos pos, Block next) {
        BlockPos lower = level.getBlockState(pos).getValue(HALF) == EnumDoorHalf.UPPER ? pos.down() : pos;
        IBlockState bottom = level.getBlockState(lower);
        IBlockState top = level.getBlockState(lower.up());
        if (bottom.getBlock() instanceof BlockDoor && top.getBlock() instanceof BlockDoor) {
            level.setBlockState(lower, Later.withPropertiesOf(next, bottom), 18);
            level.setBlockState(lower.up(), Later.withPropertiesOf(next, top), 18);
        }
    }

    private void open(@Nullable EntityPlayer player, World level, BlockPos lower, IBlockState state, boolean open, int flags) {
        level.setBlockState(lower, state.withProperty(OPEN, open), flags);
        level.markBlockRangeForRenderUpdate(lower, lower.up());
        swing(player, level, lower, open);
    }

    @Override
    public boolean onBlockActivated(World level, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float x, float y, float z) {
        BlockPos lower = state.getValue(HALF) == EnumDoorHalf.LOWER ? pos : pos.down();
        IBlockState bottom = level.getBlockState(lower);
        if (bottom.getBlock() != this) {
            return false;
        }
        this.open(player, level, lower, bottom, !bottom.getValue(OPEN), 10);
        return true;
    }

    /** Villagers open it this way. */
    @Override
    public void toggleDoor(World level, BlockPos pos, boolean open) {
        IBlockState state = level.getBlockState(pos);
        if (state.getBlock() == this) {
            BlockPos lower = state.getValue(HALF) == EnumDoorHalf.LOWER ? pos : pos.down();
            IBlockState bottom = level.getBlockState(lower);
            if (bottom.getBlock() == this && bottom.getValue(OPEN) != open) {
                this.open(null, level, lower, bottom, open, 10);
            }
        }
    }

    @Override
    public void neighborChanged(IBlockState state, World level, BlockPos pos, Block neighbor, BlockPos from) {
        if (state.getValue(HALF) == EnumDoorHalf.UPPER) {
            IBlockState below = level.getBlockState(pos.down());
            if (below.getBlock() != this) {
                level.setBlockToAir(pos);
            } else if (neighbor != this) {
                below.neighborChanged(level, pos.down(), neighbor, from);
            }
            return;
        }
        IBlockState top = level.getBlockState(pos.up());
        boolean whole = top.getBlock() == this;
        if (!whole || !level.getBlockState(pos.down()).isSideSolid(level, pos.down(), EnumFacing.UP)) {
            level.setBlockToAir(pos);
            if (whole) {
                level.setBlockToAir(pos.up());
            }
            if (!level.isRemote) {
                this.dropBlockAsItem(level, pos, state, 0);
            }
            return;
        }
        boolean powered = level.isBlockPowered(pos) || level.isBlockPowered(pos.up());
        if (neighbor != this && (powered || neighbor.getDefaultState().canProvidePower()) && powered != top.getValue(POWERED)) {
            level.setBlockState(pos.up(), top.withProperty(POWERED, powered), 2);
            if (powered != state.getValue(OPEN)) {
                this.open(null, level, pos, state, powered, 2);
            }
        }
    }
}
