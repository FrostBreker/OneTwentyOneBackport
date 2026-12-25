package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.block.entity.CrafterBlockEntity;
import fr.frostbreker.onetwentyone.block.entity.TrialSpawnerBlockEntity;
import fr.frostbreker.onetwentyone.block.entity.VaultBlockEntity;
import fr.frostbreker.onetwentyone.common.compat.TileEntityType;
import net.minecraft.tileentity.TileEntity;

public final class ModBlockEntities {
    private ModBlockEntities() {
    }

    /** The game registers them by class, without an event. */
    public static <T extends TileEntity> void add(String name, Class<T> type) {
        TileEntityType<T> made = TileEntityType.of(type);
        made.setRegistryName(OneTwentyOneMod.id(name));
        made.add();
    }

    public static void register() {
        add("crafter", CrafterBlockEntity.class);
        add("trial_spawner", TrialSpawnerBlockEntity.class);
        add("vault", VaultBlockEntity.class);
    }
}
