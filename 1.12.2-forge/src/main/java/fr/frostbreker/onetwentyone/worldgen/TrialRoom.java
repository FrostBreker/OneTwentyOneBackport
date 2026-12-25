package fr.frostbreker.onetwentyone.worldgen;

import com.github.bsideup.jabel.Desugar;
import fr.frostbreker.onetwentyone.common.worldgen.FlatTemplate;
import fr.frostbreker.onetwentyone.compat.WeatheringCopper.WeatherState;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/** A room of the Trial Chambers at its place in the world. */
@Desugar
record TrialRoom(TrialPools.Element element, BlockPos origin, Rotation rotation, StructureBoundingBox box) {
    static TrialRoom of(TrialPools.Element element, BlockPos origin, Rotation rotation) {
        return new TrialRoom(element, origin, rotation, element.template().bounds(origin, rotation));
    }

    TrialRoom lift(int height) {
        return of(this.element, this.origin.up(height), this.rotation);
    }

    /** The connections with the highest priority first, the others by chance. */
    List<FlatTemplate.Jigsaw> jigsaws(Random random) {
        List<FlatTemplate.Jigsaw> jigsaws = new ArrayList<>();
        this.element.template().jigsaws().forEach(jigsaw -> jigsaws.add(jigsaw.rotate(this.rotation)));
        Collections.shuffle(jigsaws, random);
        jigsaws.sort(Comparator.comparingInt(FlatTemplate.Jigsaw::selectionPriority).reversed());
        return jigsaws;
    }

    /** Some of the bulbs are older than the others. */
    private static IBlockState age(IBlockState state, Random random) {
        if (state.getBlock() != ModBlocks.COPPER_BULBS.waxed(WeatherState.UNAFFECTED)) {
            return state;
        }
        WeatherState age = random.nextFloat() < 0.1F ? WeatherState.OXIDIZED : random.nextFloat() < 0.33333334F ? WeatherState.WEATHERED
                : random.nextFloat() < 0.5F ? WeatherState.EXPOSED : WeatherState.UNAFFECTED;
        return Later.withPropertiesOf(ModBlocks.COPPER_BULBS.waxed(age), state);
    }

    void place(World level, StructureBoundingBox area) {
        if (this.box.intersectsWith(area)) {
            this.element.template().place(level, this.origin, this.rotation, area, this.element.ages() ? TrialRoom::age : (state, random) -> state);
        }
    }
}
