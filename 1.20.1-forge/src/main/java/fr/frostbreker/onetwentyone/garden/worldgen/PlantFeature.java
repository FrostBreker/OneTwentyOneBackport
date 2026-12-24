package fr.frostbreker.onetwentyone.garden.worldgen;

import com.mojang.serialization.Codec;
import fr.frostbreker.onetwentyone.garden.EyeblossomBlock;
import fr.frostbreker.onetwentyone.garden.MossyCarpetBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;

/** The simple block feature, with pale moss carpets that climb on the walls. */
public class PlantFeature extends Feature<SimpleBlockConfiguration> {
    public PlantFeature(Codec<SimpleBlockConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<SimpleBlockConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos pos = context.origin();
        BlockState state = context.config().toPlace().getState(context.random(), pos);
        if (!state.canSurvive(level, pos)) {
            return false;
        }
        if (state.getBlock() instanceof MossyCarpetBlock) {
            MossyCarpetBlock.placeAt(level, pos, context.random(), 2);
        } else if (state.getBlock() instanceof DoublePlantBlock) {
            if (!level.isEmptyBlock(pos.above())) {
                return false;
            }
            DoublePlantBlock.placeAt(level, state, pos, 2);
        } else {
            level.setBlock(pos, state, 2);
            if (state.getBlock() instanceof EyeblossomBlock) {
                level.scheduleTick(pos, state.getBlock(), 1);
            }
        }
        return true;
    }
}
