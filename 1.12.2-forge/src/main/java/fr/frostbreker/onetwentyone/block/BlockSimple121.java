package fr.frostbreker.onetwentyone.block;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Optional;
import java.util.Random;

public class BlockSimple121 extends Block {
    private final boolean canOxidize;

    public BlockSimple121(String name, Material mat, SoundType sound, float hardness, float resistance, boolean canOxidize) {
        super(mat);
        this.canOxidize = canOxidize;
        this.setRegistryName(OneTwentyOneMod.id(name));
        this.setTranslationKey(OneTwentyOneMod.MOD_ID + "." + name);
        this.setCreativeTab(OneTwentyOneMod.TAB);
        this.setHardness(hardness);
        this.setResistance(resistance);
        this.setSoundType(sound);
        this.setHarvestLevel("pickaxe", mat == Material.IRON ? 1 : 0);
        this.setTickRandomly(canOxidize);
    }

    @Override
    public void randomTick(World world, BlockPos pos, IBlockState state, Random random) {
        if (!world.isRemote && canOxidize && random.nextFloat() < 0.05688889F) {
            Optional<Block> next = CopperWeatheringHelper.getNextOxidation(this);
            next.ifPresent(b -> world.setBlockState(pos, b.getDefaultState(), 3));
        }
    }
}
