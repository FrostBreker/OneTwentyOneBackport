package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.common.compat.DeferredRegister;
import fr.frostbreker.onetwentyone.common.compat.EntityType;
import fr.frostbreker.onetwentyone.common.compat.RegistryObject;
import fr.frostbreker.onetwentyone.entity.ArmadilloEntity;
import fr.frostbreker.onetwentyone.entity.BoggedEntity;
import fr.frostbreker.onetwentyone.entity.BreezeEntity;
import fr.frostbreker.onetwentyone.entity.BreezeWindCharge;
import fr.frostbreker.onetwentyone.entity.OminousItemSpawner;
import fr.frostbreker.onetwentyone.entity.WindCharge;
import fr.frostbreker.onetwentyone.mannequin.Mannequin;
import net.minecraft.entity.EnumCreatureType;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(EntityType.class);

    public static final RegistryObject<EntityType<WindCharge>> WIND_CHARGE =
            ENTITIES.register("wind_charge", () -> EntityType.Builder.<WindCharge>of(WindCharge.class, WindCharge::new, null)
                    .sized(0.3125F, 0.3125F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("wind_charge"));

    public static final RegistryObject<EntityType<BreezeWindCharge>> BREEZE_WIND_CHARGE =
            ENTITIES.register("breeze_wind_charge", () -> EntityType.Builder.<BreezeWindCharge>of(BreezeWindCharge.class, BreezeWindCharge::new, null)
                    .sized(0.3125F, 0.3125F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("breeze_wind_charge"));

    public static final RegistryObject<EntityType<OminousItemSpawner>> OMINOUS_ITEM_SPAWNER =
            ENTITIES.register("ominous_item_spawner", () -> EntityType.Builder.<OminousItemSpawner>of(OminousItemSpawner.class, OminousItemSpawner::new, null)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(8)
                    .build("ominous_item_spawner"));

    public static final RegistryObject<EntityType<BreezeEntity>> BREEZE =
            ENTITIES.register("breeze", () -> EntityType.Builder.of(BreezeEntity.class, BreezeEntity::new, EnumCreatureType.MONSTER)
                    .sized(0.6F, 1.77F)
                    .clientTrackingRange(8)
                    .build("breeze"));

    public static final RegistryObject<EntityType<BoggedEntity>> BOGGED =
            ENTITIES.register("bogged", () -> EntityType.Builder.of(BoggedEntity.class, BoggedEntity::new, EnumCreatureType.MONSTER)
                    .sized(0.6F, 1.99F)
                    .clientTrackingRange(8)
                    .build("bogged"));

    public static final RegistryObject<EntityType<ArmadilloEntity>> ARMADILLO =
            ENTITIES.register("armadillo", () -> EntityType.Builder.of(ArmadilloEntity.class, ArmadilloEntity::new, EnumCreatureType.CREATURE)
                    .sized(0.7F, 0.65F)
                    .clientTrackingRange(10)
                    .build("armadillo"));

    public static final RegistryObject<EntityType<Mannequin>> MANNEQUIN =
            ENTITIES.register("mannequin", () -> EntityType.Builder.<Mannequin>of(Mannequin.class, Mannequin::new, null)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(32)
                    .updateInterval(2)
                    .build("mannequin"));

    private ModEntities() {
    }
}
