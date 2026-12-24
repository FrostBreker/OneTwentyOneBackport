package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.block.entity.CrafterBlockEntity;
import fr.frostbreker.onetwentyone.block.entity.TrialSpawnerBlockEntity;
import fr.frostbreker.onetwentyone.block.entity.VaultBlockEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModBlockEntities {
    public static final DeferredRegister<TileEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.TILE_ENTITIES, OneTwentyOneMod.MOD_ID);

    public static final RegistryObject<TileEntityType<CrafterBlockEntity>> CRAFTER =
            BLOCK_ENTITIES.register("crafter", () ->
                    TileEntityType.Builder.of(CrafterBlockEntity::new, ModBlocks.CRAFTER.get()).build(null));

    public static final RegistryObject<TileEntityType<TrialSpawnerBlockEntity>> TRIAL_SPAWNER =
            BLOCK_ENTITIES.register("trial_spawner", () ->
                    TileEntityType.Builder.of(TrialSpawnerBlockEntity::new, ModBlocks.TRIAL_SPAWNER.get()).build(null));

    public static final RegistryObject<TileEntityType<VaultBlockEntity>> VAULT =
            BLOCK_ENTITIES.register("vault", () ->
                    TileEntityType.Builder.of(VaultBlockEntity::new, ModBlocks.VAULT.get()).build(null));

    private ModBlockEntities() {
    }

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
