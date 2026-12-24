package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ITag;
import net.minecraft.tags.ItemTags;

public final class ModTags {
    public static final ITag.INamedTag<Block> BLOCKS_WIND_CHARGE_EXPLOSIONS = block("blocks_wind_charge_explosions");
    public static final ITag.INamedTag<Block> ARMADILLO_SPAWNABLE_ON = block("armadillo_spawnable_on");
    public static final ITag.INamedTag<Item> ARMADILLO_FOOD = item("armadillo_food");
    public static final ITag.INamedTag<EntityType<?>> DEFLECTS_PROJECTILES = entity("deflects_projectiles");
    public static final ITag.INamedTag<EntityType<?>> REDIRECTABLE_PROJECTILE = entity("redirectable_projectile");
    public static final ITag.INamedTag<EntityType<?>> NO_ANGER_FROM_WIND_CHARGE = entity("no_anger_from_wind_charge");
    public static final ITag.INamedTag<EntityType<?>> IMMUNE_TO_INFESTED = entity("immune_to_infested");
    public static final ITag.INamedTag<EntityType<?>> IMMUNE_TO_OOZING = entity("immune_to_oozing");

    public static final ITag.INamedTag<Block> PALE_OAK_LOGS = block("pale_oak_logs");

    private ModTags() {
    }

    private static ITag.INamedTag<Block> block(String name) {
        return BlockTags.createOptional(OneTwentyOneMod.id(name));
    }

    private static ITag.INamedTag<Item> item(String name) {
        return ItemTags.createOptional(OneTwentyOneMod.id(name));
    }

    private static ITag.INamedTag<EntityType<?>> entity(String name) {
        return EntityTypeTags.createOptional(OneTwentyOneMod.id(name));
    }
}
