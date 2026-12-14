package fr.frostbreker.onetwentyone.block;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.block.tile.TileEntityTrialSpawner;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

public class BlockTrialSpawner extends Block {
    public static final PropertyBool ACTIVE = PropertyBool.create("active");
    public static final PropertyBool OMINOUS = PropertyBool.create("ominous");

    public BlockTrialSpawner() {
        super(Material.IRON);
        this.setRegistryName(OneTwentyOneMod.id("trial_spawner"));
        this.setTranslationKey(OneTwentyOneMod.MOD_ID + ".trial_spawner");
        this.setCreativeTab(OneTwentyOneMod.TAB);
        this.setHardness(50.0F);
        this.setResistance(50.0F);
        this.setSoundType(SoundType.METAL);
        this.setDefaultState(this.blockState.getBaseState().withProperty(ACTIVE, false).withProperty(OMINOUS, false));
    }

    @Override
    public int getLightValue(IBlockState state, IBlockAccess world, BlockPos pos) {
        return state.getValue(ACTIVE) ? 8 : 4;
    }

    @Override
    public boolean hasTileEntity(IBlockState state) { return true; }

    @Nullable
    @Override
    public TileEntity createTileEntity(World world, IBlockState state) { return new TileEntityTrialSpawner(); }

    @Override
    public boolean isOpaqueCube(IBlockState state) { return false; }

    @SideOnly(Side.CLIENT)
    @Override
    public BlockRenderLayer getRenderLayer() { return BlockRenderLayer.CUTOUT; }

    @Override
    protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, ACTIVE, OMINOUS); }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(ACTIVE, (meta & 1) != 0).withProperty(OMINOUS, (meta & 2) != 0);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return (state.getValue(ACTIVE) ? 1 : 0) | (state.getValue(OMINOUS) ? 2 : 0);
    }
}
