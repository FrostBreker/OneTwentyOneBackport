package fr.frostbreker.onetwentyone.advancement;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.advancements.Advancement;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.ResourceLocation;

/** Gives the advancements of 1.21 whose conditions the older game cannot read from a file. */
public final class Progress {
    private Progress() {
    }

    /** Gives an advancement that has only one condition, named like the advancement. */
    public static void grant(PlayerEntity player, String advancement) {
        grant(player, advancement, advancement.substring(advancement.indexOf('/') + 1));
    }

    public static void grant(PlayerEntity player, String advancement, String criterion) {
        grant(player, OneTwentyOneMod.id(advancement), criterion);
    }

    /** The same for an advancement of Caves and Cliffs Backport, whose conditions do not know the blocks of the mod. */
    public static void grantCliffs(PlayerEntity player, String advancement) {
        if (player instanceof ServerPlayerEntity serverPlayer) {
            Advancement found = serverPlayer.server.getAdvancements().getAdvancement(new ResourceLocation("cavesandcliffs", advancement));
            if (found != null) {
                for (String criterion : serverPlayer.getAdvancements().getOrStartProgress(found).getRemainingCriteria()) {
                    if (serverPlayer.getAdvancements().getOrStartProgress(found).isDone()) {
                        return;
                    }
                    serverPlayer.getAdvancements().award(found, criterion);
                }
            }
        }
    }

    private static void grant(PlayerEntity player, ResourceLocation advancement, String criterion) {
        if (player instanceof ServerPlayerEntity serverPlayer) {
            Advancement found = serverPlayer.server.getAdvancements().getAdvancement(advancement);
            if (found != null) {
                serverPlayer.getAdvancements().award(found, criterion);
            }
        }
    }
}
