package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.common.compat.Tag;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;

public final class ModTags {
    public static final Tag<Block> BLOCKS_WIND_CHARGE_EXPLOSIONS = block("blocks_wind_charge_explosions");
    public static final Tag<Block> ARMADILLO_SPAWNABLE_ON = block("armadillo_spawnable_on");
    public static final Tag<Item> ARMADILLO_FOOD = item("armadillo_food");
    public static final Tag<Entity> DEFLECTS_PROJECTILES = entity("deflects_projectiles");
    public static final Tag<Entity> REDIRECTABLE_PROJECTILE = entity("redirectable_projectile");
    public static final Tag<Entity> NO_ANGER_FROM_WIND_CHARGE = entity("no_anger_from_wind_charge");
    public static final Tag<Entity> IMMUNE_TO_INFESTED = entity("immune_to_infested");
    public static final Tag<Entity> IMMUNE_TO_OOZING = entity("immune_to_oozing");

    public static final Tag<Block> PALE_OAK_LOGS = block("pale_oak_logs");

    private ModTags() {
    }

    private static Tag<Block> block(String name) {
        return Tag.block(name);
    }

    private static Tag<Item> item(String name) {
        return Tag.item(name);
    }

    private static Tag<Entity> entity(String name) {
        return Tag.entity(name);
    }
}
