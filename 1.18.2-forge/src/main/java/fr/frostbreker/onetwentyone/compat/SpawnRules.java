package fr.frostbreker.onetwentyone.compat;

import fr.frostbreker.onetwentyone.mixin.SpawnPlacementsAccessor;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;

/** Says where a mob appears by itself, also for a mob that has rules already. */
public final class SpawnRules {
    private SpawnRules() {
    }

    /** @param place  null to keep the kind of place the mob has now
     *  @param height null to keep the height the mob appears at now */
    public static <T extends Mob> void register(EntityType<T> type, SpawnPlacements.Type place, Heightmap.Types height, SpawnPlacements.SpawnPredicate<T> rule) {
        SpawnPlacements.Type newPlace = place != null ? place : SpawnPlacements.getPlacementType(type);
        Heightmap.Types newHeight = height != null ? height : SpawnPlacements.getHeightmapType(type);
        SpawnPlacementsAccessor.getRules().remove(type);
        SpawnPlacements.register(type, newPlace, newHeight, rule);
    }
}
