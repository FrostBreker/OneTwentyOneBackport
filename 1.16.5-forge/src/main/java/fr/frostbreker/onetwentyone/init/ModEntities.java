package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.entity.ArmadilloEntity;
import fr.frostbreker.onetwentyone.entity.BoggedEntity;
import fr.frostbreker.onetwentyone.entity.BreezeEntity;
import fr.frostbreker.onetwentyone.entity.BreezeWindCharge;
import fr.frostbreker.onetwentyone.entity.OminousItemSpawner;
import fr.frostbreker.onetwentyone.entity.WindCharge;
import fr.frostbreker.onetwentyone.mannequin.Mannequin;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITIES, OneTwentyOneMod.MOD_ID);

    public static final RegistryObject<EntityType<WindCharge>> WIND_CHARGE =
            ENTITIES.register("wind_charge", () -> EntityType.Builder.<WindCharge>of(WindCharge::new, EntityClassification.MISC)
                    .sized(0.3125F, 0.3125F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("wind_charge"));

    public static final RegistryObject<EntityType<BreezeWindCharge>> BREEZE_WIND_CHARGE =
            ENTITIES.register("breeze_wind_charge", () -> EntityType.Builder.<BreezeWindCharge>of(BreezeWindCharge::new, EntityClassification.MISC)
                    .sized(0.3125F, 0.3125F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("breeze_wind_charge"));

    public static final RegistryObject<EntityType<OminousItemSpawner>> OMINOUS_ITEM_SPAWNER =
            ENTITIES.register("ominous_item_spawner", () -> EntityType.Builder.<OminousItemSpawner>of(OminousItemSpawner::new, EntityClassification.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(8)
                    .build("ominous_item_spawner"));

    public static final RegistryObject<EntityType<BreezeEntity>> BREEZE =
            ENTITIES.register("breeze", () -> EntityType.Builder.of(BreezeEntity::new, EntityClassification.MONSTER)
                    .sized(0.6F, 1.77F)
                    .clientTrackingRange(8)
                    .build("breeze"));

    public static final RegistryObject<EntityType<BoggedEntity>> BOGGED =
            ENTITIES.register("bogged", () -> EntityType.Builder.of(BoggedEntity::new, EntityClassification.MONSTER)
                    .sized(0.6F, 1.99F)
                    .clientTrackingRange(8)
                    .build("bogged"));

    public static final RegistryObject<EntityType<ArmadilloEntity>> ARMADILLO =
            ENTITIES.register("armadillo", () -> EntityType.Builder.of(ArmadilloEntity::new, EntityClassification.CREATURE)
                    .sized(0.7F, 0.65F)
                    .clientTrackingRange(10)
                    .build("armadillo"));

    public static final RegistryObject<EntityType<Mannequin>> MANNEQUIN =
            ENTITIES.register("mannequin", () -> EntityType.Builder.<Mannequin>of(Mannequin::new, EntityClassification.MISC)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(32)
                    .updateInterval(2)
                    .build("mannequin"));

    private ModEntities() {
    }

    public static void register(IEventBus eventBus) {
        ENTITIES.register(eventBus);
    }
}
