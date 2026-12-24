package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.spring.SheepColors;
import fr.frostbreker.onetwentyone.spring.SpringToLife;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Random;

/** The wool follows the climate of the biome. */
@Mixin(SheepEntity.class)
public abstract class SheepMixin {
    @Redirect(method = "finalizeSpawn", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/passive/SheepEntity;getRandomSheepColor(Ljava/util/Random;)Lnet/minecraft/item/DyeColor;"))
    private DyeColor onetwentyone$color(Random random, IServerWorld level, DifficultyInstance difficulty, SpawnReason reason, ILivingEntityData data, CompoundNBT tag) {
        return BackportCapabilities.isFeatureEnabled(SpringToLife.FEATURE)
                ? SheepColors.pick(Later.biomeAt(level, ((SheepEntity) (Object) this).blockPosition()), random) : SheepEntity.getRandomSheepColor(random);
    }
}
