package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.onetwentyone.common.block.LaterBlock;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.common.compat.VoxelShape;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.init.ModTags;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import java.util.Random;

/** Moss that hangs under the pale oaks. Bone meal makes the string longer. */
public class HangingMossBlock extends LaterBlock implements IGrowable {
    public static final PropertyBool TIP = PropertyBool.create("tip");
    private static final VoxelShape STRING = VoxelShape.box(1.0D, 0.0D, 1.0D, 15.0D, 16.0D, 15.0D);
    private static final VoxelShape END = VoxelShape.box(1.0D, 2.0D, 1.0D, 15.0D, 16.0D, 15.0D);

    public HangingMossBlock(Props properties) {
        super(properties);
        this.setDefaultState(this.blockState.getBaseState().withProperty(TIP, true));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, TIP);
    }

    @Override
    public VoxelShape getShape(IBlockState state, IBlockAccess level, BlockPos pos) {
        return state.getValue(TIP) ? END : STRING;
    }

    @Override
    public void randomDisplayTick(IBlockState state, World level, BlockPos pos, Random random) {
        if (random.nextInt(500) == 0) {
            IBlockState above = level.getBlockState(pos.up());
            if (C.is(above, ModTags.PALE_OAK_LOGS) || above.getBlock() == PaleGarden.PALE_OAK_LEAVES.get()) {
                level.playSound(pos.getX(), pos.getY(), pos.getZ(), ModSounds.PALE_HANGING_MOSS_IDLE.get(), SoundCategory.AMBIENT, 1.0F, 1.0F, false);
            }
        }
    }

    @Override
    public boolean canSurvive(IBlockState state, World level, BlockPos pos) {
        IBlockState above = level.getBlockState(pos.up());
        return above.getBlock() == this || Later.canAttachTo(level, EnumFacing.UP, pos.up(), above);
    }

    @Override
    public IBlockState updateShape(IBlockState state, EnumFacing direction, IBlockState neighbor, World level, BlockPos pos, BlockPos neighborPos) {
        if (!this.canSurvive(state, level, pos)) {
            level.scheduleUpdate(pos, this, 1);
        }
        return state.withProperty(TIP, level.getBlockState(pos.down()).getBlock() != this);
    }

    @Override
    public void tick(IBlockState state, WorldServer level, BlockPos pos, Random random) {
        if (!this.canSurvive(state, level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    private BlockPos belowTip(IBlockAccess level, BlockPos pos) {
        BlockPos below = pos.down();
        while (level.getBlockState(below).getBlock() == this) {
            below = below.down();
        }
        return below;
    }

    @Override
    public boolean canGrow(World level, BlockPos pos, IBlockState state, boolean clientSide) {
        return level.getBlockState(this.belowTip(level, pos)).getMaterial() == Material.AIR;
    }

    @Override
    public boolean canUseBonemeal(World level, Random random, BlockPos pos, IBlockState state) {
        return true;
    }

    @Override
    public void grow(World level, Random random, BlockPos pos, IBlockState state) {
        BlockPos below = this.belowTip(level, pos);
        if (level.getBlockState(below).getMaterial() == Material.AIR) {
            level.setBlockState(below, state.withProperty(TIP, true));
        }
    }
}
