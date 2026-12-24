package fr.frostbreker.onetwentyone.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ModifiableBiomeInfo;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Optional;

/** Sets how an animal or monster of the game spawns in some biomes, and maybe how likely new land has animals at all. A weight of 0 stops it. */
public record SpawnChange(HolderSet<Biome> biomes, ResourceLocation entity, int weight, int min, int max, Optional<Float> animals) implements BiomeModifier {
    private static final DeferredRegister<Codec<? extends BiomeModifier>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, OneTwentyOneMod.MOD_ID);
    private static final RegistryObject<Codec<SpawnChange>> CODEC = SERIALIZERS.register("set_spawn", () -> RecordCodecBuilder.create(instance -> instance.group(
            Biome.LIST_CODEC.fieldOf("biomes").forGetter(SpawnChange::biomes),
            ResourceLocation.CODEC.fieldOf("entity").forGetter(SpawnChange::entity),
            Codec.INT.fieldOf("weight").forGetter(SpawnChange::weight),
            Codec.INT.optionalFieldOf("min", 1).forGetter(SpawnChange::min),
            Codec.INT.optionalFieldOf("max", 1).forGetter(SpawnChange::max),
            Codec.FLOAT.optionalFieldOf("creature_spawn_probability").forGetter(SpawnChange::animals)).apply(instance, SpawnChange::new)));

    public static void register(IEventBus bus) {
        SERIALIZERS.register(bus);
    }

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        // The animal of another backport may not be there.
        if (phase == Phase.MODIFY && this.biomes.contains(biome) && ForgeRegistries.ENTITY_TYPES.containsKey(this.entity)) {
            EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(this.entity);
            builder.getMobSpawnSettings().getSpawner(type.getCategory()).removeIf(spawner -> spawner.type == type);
            this.animals.ifPresent(builder.getMobSpawnSettings()::creatureGenerationProbability);
            if (this.weight > 0) {
                builder.getMobSpawnSettings().addSpawn(type.getCategory(), new MobSpawnSettings.SpawnerData(type, this.weight, this.min, this.max));
            }
        }
    }

    @Override
    public Codec<? extends BiomeModifier> codec() {
        return CODEC.get();
    }
}
