package fr.frostbreker.onetwentyone.common.worldgen;

import com.github.bsideup.jabel.Desugar;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fr.frostbreker.onetwentyone.common.gen.FeaturePlaceContext;
import fr.frostbreker.onetwentyone.common.gen.Gen;
import fr.frostbreker.onetwentyone.common.gen.GenFeature;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 26.x "template" feature: places a random structure template, random rotation, centred on the origin in X and Z.
 * (26.x optional processors are not used by the mod's features and are left out.)
 */
public class TemplateFeature extends GenFeature<TemplateFeature.Config> {
    @Desugar
    public record Entry(ResourceLocation template, List<Rotation> rotations, int weight) {
    }

    @Desugar
    public record Config(List<Entry> templates) {
        static Config parse(JsonObject o) {
            List<Entry> entries = new ArrayList<>();
            for (JsonElement element : o.getAsJsonArray("templates")) {
                JsonObject weighted = element.getAsJsonObject();
                JsonObject data = weighted.getAsJsonObject("data");
                List<Rotation> rotations = new ArrayList<>();
                if (data.has("rotations")) {
                    JsonArray names = data.getAsJsonArray("rotations");
                    names.forEach(name -> rotations.add(rotation(name.getAsString())));
                } else {
                    java.util.Collections.addAll(rotations, Rotation.values());
                }
                entries.add(new Entry(new ResourceLocation(data.get("id").getAsString()), rotations, Gen.getInt(weighted, "weight", 1)));
            }
            return new Config(entries);
        }
    }

    public TemplateFeature() {
        super(Config::parse);
    }

    private static Rotation rotation(String name) {
        return switch (name) {
            case "clockwise_90" -> Rotation.CLOCKWISE_90;
            case "180" -> Rotation.CLOCKWISE_180;
            case "counterclockwise_90" -> Rotation.COUNTERCLOCKWISE_90;
            default -> Rotation.NONE;
        };
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        World level = context.level();
        Random random = context.random();
        int total = context.config().templates().stream().mapToInt(Entry::weight).sum();
        if (total <= 0) {
            return false;
        }
        int roll = random.nextInt(total);
        Entry entry = null;
        for (Entry candidate : context.config().templates()) {
            roll -= candidate.weight();
            if (roll < 0) {
                entry = candidate;
                break;
            }
        }
        Rotation rotation = entry.rotations().get(random.nextInt(entry.rotations().size()));
        FlatTemplate template = FlatTemplate.get(entry.template());
        BlockPos size = template.size();
        BlockPos pos = context.origin().offset(rotation.rotate(EnumFacing.WEST), size.getX() / 2)
                .offset(rotation.rotate(EnumFacing.NORTH), size.getZ() / 2);
        template.place(level, pos, rotation, random, true);
        return true;
    }
}
