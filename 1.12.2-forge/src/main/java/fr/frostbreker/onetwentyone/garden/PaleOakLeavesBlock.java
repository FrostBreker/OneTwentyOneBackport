package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.J8;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.init.ModParticles;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;
import java.util.Random;

/** Leaves that fall slowly. */
public class PaleOakLeavesBlock extends BlockLeaves {
    private static final float[] SAPLING_CHANCES = {0.05F, 0.0625F, 0.083333336F, 0.1F};
    private static final float[] STICK_CHANCES = {0.02F, 0.022222223F, 0.025F, 0.033333335F, 0.1F};
    private final MapColor color;

    public PaleOakLeavesBlock(Props properties) {
        this.color = properties.color;
        this.setDefaultState(this.blockState.getBaseState().withProperty(DECAYABLE, true).withProperty(CHECK_DECAY, false));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, DECAYABLE, CHECK_DECAY);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(DECAYABLE, (meta & 4) == 0).withProperty(CHECK_DECAY, (meta & 8) != 0);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return (state.getValue(DECAYABLE) ? 0 : 4) | (state.getValue(CHECK_DECAY) ? 8 : 0);
    }

    /** Placed by a player: they do not decay. */
    @Override
    public IBlockState getStateForPlacement(World level, BlockPos pos, EnumFacing facing, float x, float y, float z, int meta, EntityLivingBase placer) {
        return this.getDefaultState().withProperty(DECAYABLE, false);
    }

    @Override
    public MapColor getMapColor(IBlockState state, IBlockAccess level, BlockPos pos) {
        return this.color;
    }

    @Override
    public BlockPlanks.EnumType getWoodType(int meta) {
        return BlockPlanks.EnumType.OAK;
    }

    @Override
    public Item getItemDropped(IBlockState state, Random random, int fortune) {
        return Item.getItemFromBlock(PaleGarden.PALE_OAK_SAPLING.get());
    }

    @Override
    public int damageDropped(IBlockState state) {
        return 0;
    }

    @Override
    protected ItemStack getSilkTouchDrop(IBlockState state) {
        return new ItemStack(this);
    }

    @Override
    public ItemStack getItem(World level, BlockPos pos, IBlockState state) {
        return new ItemStack(this);
    }

    @Override
    public List<ItemStack> onSheared(ItemStack item, IBlockAccess level, BlockPos pos, int fortune) {
        return J8.listOf(new ItemStack(this));
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess level, BlockPos pos, IBlockState state, int fortune) {
        Random random = level instanceof World world ? world.rand : RANDOM;
        if (random.nextFloat() < SAPLING_CHANCES[Math.min(fortune, SAPLING_CHANCES.length - 1)]) {
            drops.add(new ItemStack(PaleGarden.PALE_OAK_SAPLING.get()));
        }
        if (random.nextFloat() < STICK_CHANCES[Math.min(fortune, STICK_CHANCES.length - 1)]) {
            drops.add(new ItemStack(Items.STICK, 1 + random.nextInt(2)));
        }
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return Blocks.LEAVES.getDefaultState().isOpaqueCube();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public BlockRenderLayer getRenderLayer() {
        return Blocks.LEAVES.getRenderLayer();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean shouldSideBeRendered(IBlockState state, IBlockAccess level, BlockPos pos, EnumFacing side) {
        this.setGraphicsLevel(!Blocks.LEAVES.getDefaultState().isOpaqueCube());
        return super.shouldSideBeRendered(state, level, pos, side);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(IBlockState state, World level, BlockPos pos, Random random) {
        super.randomDisplayTick(state, level, pos, random);
        BlockPos below = pos.down();
        if (random.nextFloat() < 0.02F && level.getBlockState(below).getBlockFaceShape(level, below, EnumFacing.UP) != BlockFaceShape.SOLID) {
            C.addParticle(level, ModParticles.PALE_OAK_LEAVES, pos.getX() + random.nextDouble(), pos.getY() - 0.05D, pos.getZ() + random.nextDouble(), 0.0D, 0.0D, 0.0D);
        }
    }
}
