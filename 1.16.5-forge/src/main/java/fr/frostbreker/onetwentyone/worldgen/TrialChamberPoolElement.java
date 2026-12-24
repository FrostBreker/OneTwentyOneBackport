package fr.frostbreker.onetwentyone.worldgen;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import fr.frostbreker.onetwentyone.init.ModStructures;
import fr.frostbreker.onetwentyone.mixin.PlacementSettingsAccessor;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MutableBoundingBox;
import net.minecraft.world.gen.feature.jigsaw.IJigsawDeserializer;
import net.minecraft.world.gen.feature.jigsaw.JigsawPattern;
import net.minecraft.world.gen.feature.jigsaw.SingleJigsawPiece;
import net.minecraft.world.gen.feature.template.PlacementSettings;
import net.minecraft.world.gen.feature.template.StructureProcessorList;
import net.minecraft.world.gen.feature.template.Template;
import net.minecraft.world.gen.feature.template.TemplateManager;

import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

/**
 * One room of the Trial Chambers. Two things of 1.21 are missing in the single pool element of this version:
 * the water of the terrain does not stay in the blocks of the room, and the jigsaws with the highest
 * {@code selection_priority} come first.
 */
public class TrialChamberPoolElement extends SingleJigsawPiece {
    public static final Codec<TrialChamberPoolElement> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(templateCodec(), processorsCodec(), projectionCodec()).apply(instance, TrialChamberPoolElement::new));

    protected TrialChamberPoolElement(Either<ResourceLocation, Template> template, Supplier<StructureProcessorList> processors,
                                      JigsawPattern.PlacementBehaviour projection) {
        super(template, processors, projection);
    }

    @Override
    public List<Template.BlockInfo> getShuffledJigsawBlocks(TemplateManager templates, BlockPos pos,
                                                                              Rotation rotation, Random random) {
        List<Template.BlockInfo> jigsaws = super.getShuffledJigsawBlocks(templates, pos, rotation, random);
        jigsaws.sort(Comparator.comparingInt((Template.BlockInfo info) ->
                info.nbt == null ? 0 : info.nbt.getInt("selection_priority")).reversed());
        return jigsaws;
    }

    @Override
    protected PlacementSettings getSettings(Rotation rotation, MutableBoundingBox box, boolean keepJigsaws) {
        PlacementSettings settings = super.getSettings(rotation, box, keepJigsaws);
        ((PlacementSettingsAccessor) settings).onetwentyone$setKeepLiquids(false);
        return settings;
    }

    @Override
    public IJigsawDeserializer<?> getType() {
        return ModStructures.TRIAL_CHAMBER_ELEMENT;
    }
}
