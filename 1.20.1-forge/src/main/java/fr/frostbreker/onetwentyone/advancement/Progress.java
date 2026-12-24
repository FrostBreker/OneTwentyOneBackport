package fr.frostbreker.onetwentyone.advancement;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.advancements.Advancement;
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
        if (player instanceof ServerPlayer serverPlayer) {
            Advancement found = serverPlayer.server.getAdvancements().getAdvancement(OneTwentyOneMod.id(advancement));
            if (found != null) {
                serverPlayer.getAdvancements().award(found, criterion);
            }
        }
    }
}
