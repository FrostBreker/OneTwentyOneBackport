package fr.frostbreker.onetwentyone.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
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
public record SpawnChange(HolderSet<Biome> biomes, EntityType<?> type, int weight, int min, int max, Optional<Float> animals) implements BiomeModifier {
    private static final DeferredRegister<Codec<? extends BiomeModifier>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, OneTwentyOneMod.MOD_ID);
    private static final RegistryObject<Codec<SpawnChange>> CODEC = SERIALIZERS.register("set_spawn", () -> RecordCodecBuilder.create(instance -> instance.group(
            Biome.LIST_CODEC.fieldOf("biomes").forGetter(SpawnChange::biomes),
            ForgeRegistries.ENTITY_TYPES.getCodec().fieldOf("entity").forGetter(SpawnChange::type),
            Codec.INT.fieldOf("weight").forGetter(SpawnChange::weight),
            Codec.INT.optionalFieldOf("min", 1).forGetter(SpawnChange::min),
            Codec.INT.optionalFieldOf("max", 1).forGetter(SpawnChange::max),
            Codec.FLOAT.optionalFieldOf("creature_spawn_probability").forGetter(SpawnChange::animals)).apply(instance, SpawnChange::new)));

    public static void register(IEventBus bus) {
        SERIALIZERS.register(bus);
    }

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase == Phase.MODIFY && this.biomes.contains(biome)) {
            builder.getMobSpawnSettings().getSpawner(this.type.getCategory()).removeIf(spawner -> spawner.type == this.type);
            this.animals.ifPresent(builder.getMobSpawnSettings()::creatureGenerationProbability);
            if (this.weight > 0) {
                builder.getMobSpawnSettings().addSpawn(this.type.getCategory(), new MobSpawnSettings.SpawnerData(this.type, this.weight, this.min, this.max));
            }
        }
    }

    @Override
    public Codec<? extends BiomeModifier> codec() {
        return CODEC.get();
    }
}
