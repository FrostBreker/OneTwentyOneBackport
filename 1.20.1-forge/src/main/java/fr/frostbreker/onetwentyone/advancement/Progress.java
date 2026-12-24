package fr.frostbreker.onetwentyone.advancement;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Gives the advancements of 1.21 whose conditions the older game cannot read from a file. */
public final class Progress {
    private Progress() {
    }

    /** Gives an advancement that has only one condition, named like the advancement. */
    public static void grant(Player player, String advancement) {
        grant(player, advancement, advancement.substring(advancement.indexOf('/') + 1));
    }

    public static void grant(Player player, String advancement, String criterion) {
        grant(player, OneTwentyOneMod.id(advancement), criterion);
    }

    /** The same for an advancement of the game, whose condition does not know the blocks of the mod. */
    public static void grantVanilla(Player player, String advancement) {
        grant(player, new ResourceLocation(advancement), advancement.substring(advancement.indexOf('/') + 1));
    }

    private static void grant(Player player, ResourceLocation advancement, String criterion) {
        if (player instanceof ServerPlayer serverPlayer) {
            Advancement found = serverPlayer.server.getAdvancements().getAdvancement(advancement);
            if (found != null) {
                serverPlayer.getAdvancements().award(found, criterion);
            }
        }
    }
}
