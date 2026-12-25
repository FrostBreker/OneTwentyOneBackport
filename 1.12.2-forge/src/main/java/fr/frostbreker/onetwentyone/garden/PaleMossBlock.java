package fr.frostbreker.onetwentyone.garden;

import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.EnumPlantType;
import net.minecraft.world.IBlockAccess;
import net.minecraft.util.EnumFacing;
import fr.frostbreker.onetwentyone.common.block.LaterBlock;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.common.gen.GenFeatures;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

/** Bone meal spreads pale moss with its plants. */
public class PaleMossBlock extends LaterBlock implements IGrowable {
    public PaleMossBlock(Props properties) {
        super(properties);
    }

    @Override
    public boolean canGrow(World level, BlockPos pos, IBlockState state, boolean client) {
        return level.getBlockState(pos.up()).getMaterial() == Material.AIR;
    }

    @Override
    public boolean canUseBonemeal(World level, Random random, BlockPos pos, IBlockState state) {
        return true;
    }

    /** Grass and flowers stand on moss as on dirt. */
    @Override
    public boolean canSustainPlant(IBlockState state, IBlockAccess level, BlockPos pos, EnumFacing side, IPlantable plant) {
        return side == EnumFacing.UP && plant.getPlantType(level, pos.up()) == EnumPlantType.Plains || super.canSustainPlant(state, level, pos, side, plant);
    }

    @Override
    public void grow(World level, Random random, BlockPos pos, IBlockState state) {
        GenFeatures.placeHere("pale_moss_patch_bonemeal", level, random, pos.up());
    }
}
