package fr.frostbreker.onetwentyone.garden;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.MossBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Bone meal spreads pale moss with its plants. */
public class PaleMossBlock extends MossBlock {
    public PaleMossBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).getOrThrow(PaleGarden.PALE_MOSS_PATCH_BONEMEAL)
                .place(level, level.getChunkSource().getGenerator(), random, pos.above());
    }
}
