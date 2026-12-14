package fr.frostbreker.onetwentyone.block;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.block.Block;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Optional;
import java.util.Random;

public class BlockCopperTrapdoor extends BlockTrapDoor {
    private final boolean canOxidize;

    public BlockCopperTrapdoor(String name, boolean canOxidize) {
        super(Material.WOOD); // WOOD allows hand opening just like 1.21 Copper Trapdoor!
        this.canOxidize = canOxidize;
        this.setRegistryName(OneTwentyOneMod.id(name));
        this.setTranslationKey(OneTwentyOneMod.MOD_ID + "." + name);
        this.setCreativeTab(OneTwentyOneMod.TAB);
        this.setHardness(3.0F);
        this.setResistance(6.0F);
        this.setSoundType(SoundType.METAL);
        this.setHarvestLevel("pickaxe", 1);
        this.setTickRandomly(canOxidize);
    }

    @Override
    public void randomTick(World world, BlockPos pos, IBlockState state, Random random) {
        if (!world.isRemote && canOxidize && random.nextFloat() < 0.05688889F) {
            Optional<Block> next = CopperWeatheringHelper.getNextOxidation(this);
            next.ifPresent(b -> world.setBlockState(pos, CopperWeatheringHelper.copyMeta(state, b), 3));
        }
    }
}
