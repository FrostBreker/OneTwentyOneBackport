package fr.frostbreker.onetwentyone.worldgen;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import fr.frostbreker.onetwentyone.init.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElementType;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import java.util.Comparator;
import java.util.List;

/**
 * One room of the Trial Chambers. Two things of 1.21 are missing in the single pool element of this version:
 * the water of the terrain does not stay in the blocks of the room, and the jigsaws with the highest
 * {@code selection_priority} come first.
 */
public class TrialChamberPoolElement extends SinglePoolElement {
    public static final Codec<TrialChamberPoolElement> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(templateCodec(), processorsCodec(), projectionCodec()).apply(instance, TrialChamberPoolElement::new));

    protected TrialChamberPoolElement(Either<ResourceLocation, StructureTemplate> template, Holder<StructureProcessorList> processors,
                                      StructureTemplatePool.Projection projection) {
        super(template, processors, projection);
    }

    @Override
    public List<StructureTemplate.StructureBlockInfo> getShuffledJigsawBlocks(StructureTemplateManager templates, BlockPos pos,
                                                                              Rotation rotation, RandomSource random) {
        List<StructureTemplate.StructureBlockInfo> jigsaws = super.getShuffledJigsawBlocks(templates, pos, rotation, random);
        jigsaws.sort(Comparator.comparingInt((StructureTemplate.StructureBlockInfo info) ->
                info.nbt() == null ? 0 : info.nbt().getInt("selection_priority")).reversed());
        return jigsaws;
    }

    @Override
    protected StructurePlaceSettings getSettings(Rotation rotation, BoundingBox box, boolean keepJigsaws) {
        return super.getSettings(rotation, box, keepJigsaws).setKeepLiquids(false);
    }

    @Override
    public StructurePoolElementType<?> getType() {
        return ModStructures.TRIAL_CHAMBER_ELEMENT.get();
    }
}
