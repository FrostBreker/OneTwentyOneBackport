package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.onetwentyone.common.block.PlantBlock;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.common.gen.GenFeatures;
import net.minecraft.block.IGrowable;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.terraingen.TerrainGen;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Random;

/** Four saplings make a pale oak, without heart nor moss. One alone stays small. */
public class PaleOakSaplingBlock extends PlantBlock implements IGrowable {
    public static final PropertyInteger STAGE = PropertyInteger.create("stage", 0, 1);

    public PaleOakSaplingBlock(Props properties) {
        super(properties, new AxisAlignedBB(0.1D, 0.0D, 0.1D, 0.9D, 0.8D, 0.9D));
        this.setDefaultState(this.blockState.getBaseState().withProperty(STAGE, 0));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, STAGE);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(STAGE, meta & 1);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(STAGE);
    }

    @Override
    public void updateTick(World level, BlockPos pos, IBlockState state, Random random) {
        if (!level.isRemote) {
            super.updateTick(level, pos, state, random);
            if (level.isAreaLoaded(pos, 1) && level.getBlockState(pos).getBlock() == this && level.getLightFromNeighbors(pos.up()) >= 9 && random.nextInt(7) == 0) {
                this.grow(level, random, pos, state);
            }
        }
    }

    @Override
    public boolean canGrow(World level, BlockPos pos, IBlockState state, boolean client) {
        return true;
    }

    @Override
    public boolean canUseBonemeal(World level, Random random, BlockPos pos, IBlockState state) {
        return level.rand.nextFloat() < 0.45F;
    }

    @Override
    public void grow(World level, Random random, BlockPos pos, IBlockState state) {
        if (state.getValue(STAGE) == 0) {
            level.setBlockState(pos, state.withProperty(STAGE, 1), 4);
            return;
        }
        BlockPos corner = this.corner(level, pos);
        if (corner == null || !TerrainGen.saplingGrowTree(level, random, pos)) {
            return;
        }
        for (BlockPos one : square(corner)) {
            level.setBlockState(one, Blocks.AIR.getDefaultState(), 4);
        }
        if (!GenFeatures.placeHere("pale_oak_bonemeal", level, random, corner)) {
            for (BlockPos one : square(corner)) {
                level.setBlockState(one, state, 4);
            }
        }
    }

    private static BlockPos[] square(BlockPos corner) {
        return new BlockPos[]{corner, corner.east(), corner.south(), corner.east().south()};
    }

    /** The north west corner of a square of four saplings with this one in it, or null. */
    private @Nullable BlockPos corner(World level, BlockPos pos) {
        for (int x = 0; x >= -1; x--) {
            for (int z = 0; z >= -1; z--) {
                BlockPos corner = pos.add(x, 0, z);
                if (Arrays.stream(square(corner)).allMatch(one -> level.getBlockState(one).getBlock() == this)) {
                    return corner;
                }
            }
        }
        return null;
    }
}
