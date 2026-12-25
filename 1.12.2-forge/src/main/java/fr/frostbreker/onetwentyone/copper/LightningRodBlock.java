package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.common.block.LaterBlock;
import fr.frostbreker.onetwentyone.common.compat.BlockItemUseContext;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.common.compat.VoxelShape;
import fr.frostbreker.onetwentyone.compat.Cliffs;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.Random;

/** Draws the lightning to itself and gives a redstone signal when it strikes. Caves and Cliffs Backport has the youngest one, and this mod the others. */
public class LightningRodBlock extends LaterBlock {
    public static final PropertyDirection FACING = BlockDirectional.FACING;
    public static final PropertyBool POWERED = PropertyBool.create("powered");
    private static final VoxelShape[] SHAPES = {VoxelShape.box(0.0D, 6.0D, 6.0D, 16.0D, 10.0D, 10.0D), VoxelShape.box(6.0D, 0.0D, 6.0D, 10.0D, 16.0D, 10.0D),
            VoxelShape.box(6.0D, 6.0D, 0.0D, 10.0D, 10.0D, 16.0D)};
    private static final int RANGE = 128;
    private static final int SIGNAL_TIME = 8;

    public LightningRodBlock(Props properties) {
        super(properties);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.UP).withProperty(POWERED, false));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, POWERED);
    }

    @Override
    public IBlockState getStateForPlacement(BlockItemUseContext context) {
        return this.getDefaultState().withProperty(FACING, context.getClickedFace());
    }

    @Override
    public IBlockState withRotation(IBlockState state, Rotation rotation) {
        return state.withProperty(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public IBlockState withMirror(IBlockState state, Mirror mirror) {
        return state.withRotation(mirror.toRotation(state.getValue(FACING)));
    }

    @Override
    public VoxelShape getShape(IBlockState state, IBlockAccess level, BlockPos pos) {
        return SHAPES[state.getValue(FACING).getAxis().ordinal()];
    }

    // ---- signal ----

    @Override
    public boolean canProvidePower(IBlockState state) {
        return true;
    }

    @Override
    public int getWeakPower(IBlockState state, IBlockAccess level, BlockPos pos, EnumFacing side) {
        return state.getValue(POWERED) ? 15 : 0;
    }

    @Override
    public int getStrongPower(IBlockState state, IBlockAccess level, BlockPos pos, EnumFacing side) {
        return state.getValue(FACING) == side ? this.getWeakPower(state, level, pos, side) : 0;
    }

    private void updateNeighbours(IBlockState state, World level, BlockPos pos) {
        level.notifyNeighborsOfStateChange(pos.offset(state.getValue(FACING).getOpposite()), this, false);
    }

    public void onLightningStrike(IBlockState state, World level, BlockPos pos) {
        level.setBlockState(pos, state.withProperty(POWERED, true), 3);
        this.updateNeighbours(state, level, pos);
        level.scheduleUpdate(pos, this, SIGNAL_TIME);
        Cliffs.sparks(level, pos, state.getValue(FACING).getAxis(), 10, 19);
    }

    @Override
    public void tick(IBlockState state, WorldServer level, BlockPos pos, Random random) {
        if (state.getValue(POWERED)) {
            level.setBlockState(pos, state.withProperty(POWERED, false), 3);
            this.updateNeighbours(state, level, pos);
        }
    }

    @Override
    public void onRemove(IBlockState state, World level, BlockPos pos, IBlockState next, boolean moved) {
        if (state.getValue(POWERED)) {
            this.updateNeighbours(state, level, pos);
        }
        super.onRemove(state, level, pos, next, moved);
    }

    @Override
    public void onPlace(IBlockState state, World level, BlockPos pos, IBlockState old, boolean moved) {
        if (!level.isRemote && state.getValue(POWERED) && !level.isUpdateScheduled(pos, this)) {
            level.scheduleUpdate(pos, this, SIGNAL_TIME);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(IBlockState state, World level, BlockPos pos, Random random) {
        if (level.isThundering() && level.rand.nextInt(200) <= level.getTotalWorldTime() % 200L && pos.getY() == level.getPrecipitationHeight(pos).getY() - 1) {
            Cliffs.sparks(level, pos, state.getValue(FACING).getAxis(), 1, 2);
        }
    }

    // ---- lightning ----

    private static boolean isRod(Block block) {
        return block instanceof LightningRodBlock || block != Blocks.AIR && block == Cliffs.block("lightning_rod");
    }

    /** The nearest rod that is the highest block of its column, in the loaded chunks around. */
    public static @Nullable BlockPos findRod(WorldServer level, BlockPos strike) {
        BlockPos best = null;
        double shortest = (double) RANGE * RANGE;
        for (int x = strike.getX() - RANGE >> 4; x <= strike.getX() + RANGE >> 4; x++) {
            for (int z = strike.getZ() - RANGE >> 4; z <= strike.getZ() + RANGE >> 4; z++) {
                Chunk chunk = level.getChunkProvider().getLoadedChunk(x, z);
                for (int i = 0; chunk != null && i < 256; i++) {
                    BlockPos top = chunk.getPrecipitationHeight(new BlockPos((x << 4) + (i & 15), 0, (z << 4) + (i >> 4))).down();
                    double distance = top.distanceSq(strike);
                    if (distance <= shortest && isRod(chunk.getBlockState(top).getBlock())) {
                        best = top;
                        shortest = distance;
                    }
                }
            }
        }
        return best;
    }
}
