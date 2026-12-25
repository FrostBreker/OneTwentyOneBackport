package fr.frostbreker.onetwentyone.util;

import fr.frostbreker.onetwentyone.common.item.ModSpawnEgg;
import net.minecraft.item.ItemMonsterPlacer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;

/** Reads the mob of a spawn egg of the game or of this mod. */
public final class SpawnEggs {
    private SpawnEggs() {
    }

    @Nullable
    public static ResourceLocation mobOf(ItemStack stack) {
        if (stack.getItem() instanceof ModSpawnEgg egg) {
            return egg.mob();
        }
        return stack.getItem() instanceof ItemMonsterPlacer ? ItemMonsterPlacer.getNamedIdFrom(stack) : null;
    }
}
