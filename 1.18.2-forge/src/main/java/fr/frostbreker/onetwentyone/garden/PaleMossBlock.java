package fr.frostbreker.onetwentyone.garden;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.MossBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Random;

/** Bone meal spreads pale moss with its plants. */
public class PaleMossBlock extends MossBlock {
    public PaleMossBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void performBonemeal(ServerLevel level, Random random, BlockPos pos, BlockState state) {
        level.registryAccess().registryOrThrow(Registry.CONFIGURED_FEATURE_REGISTRY).getOrThrow(PaleGarden.PALE_MOSS_PATCH_BONEMEAL)
                .place(level, level.getChunkSource().getGenerator(), random, pos.above());
    }
}
