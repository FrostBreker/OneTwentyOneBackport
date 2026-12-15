package fr.frostbreker.onetwentyone.block;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Optional;
import java.util.Random;

public class BlockCopperGrate extends Block {
    private final boolean canOxidize;

    public BlockCopperGrate(String name, boolean canOxidize) {
        super(Material.IRON);
        this.canOxidize = canOxidize;
        this.setRegistryName(OneTwentyOneMod.id(name));
        this.setTranslationKey(OneTwentyOneMod.MOD_ID + "." + name);
        this.setCreativeTab(OneTwentyOneMod.TAB);
        this.setHardness(3.0F);
        this.setResistance(6.0F);
        this.setSoundType(fr.frostbreker.onetwentyone.init.ModSounds.COPPER_GRATE_SOUND);
        this.setHarvestLevel("pickaxe", 1);
        this.setTickRandomly(canOxidize);
    }

    @Override
    public void randomTick(World world, BlockPos pos, IBlockState state, Random random) {
        if (!world.isRemote && canOxidize && random.nextFloat() < 0.05688889F) {
            Optional<Block> next = CopperWeatheringHelper.getNextOxidation(this);
            next.ifPresent(b -> world.setBlockState(pos, b.getDefaultState(), 3));
        }
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) { return false; }

    @Override
    public boolean isFullCube(IBlockState state) { return false; }

    @SideOnly(Side.CLIENT)
    @Override
    public BlockRenderLayer getRenderLayer() { return BlockRenderLayer.CUTOUT; }
}
