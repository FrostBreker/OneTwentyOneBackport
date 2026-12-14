package fr.frostbreker.onetwentyone.block;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Optional;
import java.util.Random;

public class BlockCopperBulb extends Block {
    public static final PropertyBool LIT = PropertyBool.create("lit");
    public static final PropertyBool POWERED = PropertyBool.create("powered");

    private final int litLight;
    private final boolean canOxidize;

    public BlockCopperBulb(String name, int litLight, boolean canOxidize) {
        super(Material.IRON);
        this.litLight = litLight;
        this.canOxidize = canOxidize;
        this.setRegistryName(OneTwentyOneMod.id(name));
        this.setTranslationKey(OneTwentyOneMod.MOD_ID + "." + name);
        this.setCreativeTab(OneTwentyOneMod.TAB);
        this.setHardness(3.0F);
        this.setResistance(6.0F);
        this.setSoundType(SoundType.METAL);
        this.setHarvestLevel("pickaxe", 1);
        this.setTickRandomly(canOxidize);
        this.setDefaultState(this.blockState.getBaseState().withProperty(LIT, false).withProperty(POWERED, false));
    }

    @Override
    public int getLightValue(IBlockState state, IBlockAccess world, BlockPos pos) {
        return state.getValue(LIT) ? this.litLight : 0;
    }

    @Override
    public void randomTick(World world, BlockPos pos, IBlockState state, Random random) {
        if (!world.isRemote && canOxidize && random.nextFloat() < 0.05688889F) {
            Optional<Block> next = CopperWeatheringHelper.getNextOxidation(this);
            next.ifPresent(b -> world.setBlockState(pos, CopperWeatheringHelper.copyMeta(state, b), 3));
        }
    }

    @Override
    public void neighborChanged(IBlockState state, World world, BlockPos pos, Block blockIn, BlockPos fromPos) {
        if (!world.isRemote) {
            boolean hasSignal = world.isBlockPowered(pos);
            if (hasSignal != state.getValue(POWERED)) {
                IBlockState updated = state;
                if (!state.getValue(POWERED)) {
                    updated = state.cycleProperty(LIT);
                    world.playSound(null, pos, ModSounds.COPPER_BULB_TOGGLE, SoundCategory.BLOCKS, 1.0F, updated.getValue(LIT) ? 1.1F : 0.85F);
                }
                world.setBlockState(pos, updated.withProperty(POWERED, hasSignal), 3);
            }
        }
    }

    @Override
    public boolean hasComparatorInputOverride(IBlockState state) { return true; }

    @Override
    public int getComparatorInputOverride(IBlockState state, World world, BlockPos pos) {
        return state.getValue(LIT) ? 15 : 0;
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, LIT, POWERED);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(LIT, (meta & 1) != 0).withProperty(POWERED, (meta & 2) != 0);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return (state.getValue(LIT) ? 1 : 0) | (state.getValue(POWERED) ? 2 : 0);
    }
}
