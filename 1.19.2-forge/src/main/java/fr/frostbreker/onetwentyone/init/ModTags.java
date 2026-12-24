package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.core.Registry;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class ModTags {
    public static final TagKey<Block> BLOCKS_WIND_CHARGE_EXPLOSIONS = block("blocks_wind_charge_explosions");
    public static final TagKey<Block> ARMADILLO_SPAWNABLE_ON = block("armadillo_spawnable_on");
    public static final TagKey<Item> ARMADILLO_FOOD = item("armadillo_food");
    public static final TagKey<EntityType<?>> DEFLECTS_PROJECTILES = entity("deflects_projectiles");
    public static final TagKey<EntityType<?>> REDIRECTABLE_PROJECTILE = entity("redirectable_projectile");
    public static final TagKey<EntityType<?>> NO_ANGER_FROM_WIND_CHARGE = entity("no_anger_from_wind_charge");
    public static final TagKey<EntityType<?>> IMMUNE_TO_INFESTED = entity("immune_to_infested");
    public static final TagKey<EntityType<?>> IMMUNE_TO_OOZING = entity("immune_to_oozing");

    public static final TagKey<Block> PALE_OAK_LOGS = block("pale_oak_logs");

    private ModTags() {
    }

    private static TagKey<Block> block(String name) {
        return TagKey.create(Registry.BLOCK_REGISTRY, OneTwentyOneMod.id(name));
    }

    private static TagKey<Item> item(String name) {
        return TagKey.create(Registry.ITEM_REGISTRY, OneTwentyOneMod.id(name));
    }

    private static TagKey<EntityType<?>> entity(String name) {
        return TagKey.create(Registry.ENTITY_TYPE_REGISTRY, OneTwentyOneMod.id(name));
    }
}
