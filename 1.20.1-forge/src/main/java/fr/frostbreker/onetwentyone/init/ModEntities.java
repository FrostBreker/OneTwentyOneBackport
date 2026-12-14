package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.entity.ArmadilloEntity;
import fr.frostbreker.onetwentyone.entity.BoggedEntity;
import fr.frostbreker.onetwentyone.entity.BreezeEntity;
import fr.frostbreker.onetwentyone.entity.WindChargeProjectile;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, OneTwentyOneMod.MOD_ID);

    public static final RegistryObject<EntityType<WindChargeProjectile>> WIND_CHARGE =
            ENTITIES.register("wind_charge", () -> EntityType.Builder.<WindChargeProjectile>of(WindChargeProjectile::new, MobCategory.MISC)
                    .sized(0.3125F, 0.3125F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("wind_charge"));

    public static final RegistryObject<EntityType<BreezeEntity>> BREEZE =
            ENTITIES.register("breeze", () -> EntityType.Builder.of(BreezeEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.77F)
                    .clientTrackingRange(8)
                    .build("breeze"));

    public static final RegistryObject<EntityType<BoggedEntity>> BOGGED =
            ENTITIES.register("bogged", () -> EntityType.Builder.of(BoggedEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.99F)
                    .clientTrackingRange(8)
                    .build("bogged"));

    public static final RegistryObject<EntityType<ArmadilloEntity>> ARMADILLO =
            ENTITIES.register("armadillo", () -> EntityType.Builder.of(ArmadilloEntity::new, MobCategory.CREATURE)
                    .sized(0.7F, 0.65F)
                    .clientTrackingRange(10)
                    .build("armadillo"));

    private ModEntities() {
    }

    public static void register(IEventBus eventBus) {
        ENTITIES.register(eventBus);
    }
}
