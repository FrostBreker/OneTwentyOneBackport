package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.spring.SheepColors;
import fr.frostbreker.onetwentyone.spring.SpringToLife;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The wool follows the climate of the biome. */
@Mixin(Sheep.class)
public abstract class SheepMixin {
    @Redirect(method = "finalizeSpawn", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/animal/Sheep;getRandomSheepColor(Lnet/minecraft/util/RandomSource;)Lnet/minecraft/world/item/DyeColor;"))
    private DyeColor onetwentyone$color(RandomSource random, ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData data, CompoundTag tag) {
        return BackportCapabilities.isFeatureEnabled(SpringToLife.FEATURE)
                ? SheepColors.pick(level.getBiome(((Sheep) (Object) this).blockPosition()), random) : Sheep.getRandomSheepColor(random);
    }
}
