package fr.frostbreker.onetwentyone.advancement;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.advancements.Advancement;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ResourceLocation;

/** Gives the advancements of 1.21 whose conditions the older game cannot read from a file. */
public final class Progress {
    private Progress() {
    }

    /** Gives an advancement that has only one condition, named like the advancement. */
    public static void grant(EntityPlayer player, String advancement) {
        grant(player, advancement, advancement.substring(advancement.indexOf('/') + 1));
    }

    public static void grant(EntityPlayer player, String advancement, String criterion) {
        grant(player, OneTwentyOneMod.id(advancement), criterion);
    }

    /** The same for an advancement of Caves and Cliffs Backport, whose conditions do not know the blocks of the mod. */
    public static void grantCliffs(EntityPlayer player, String advancement) {
        if (player instanceof EntityPlayerMP serverPlayer) {
            Advancement found = serverPlayer.server.getAdvancementManager().getAdvancement(new ResourceLocation("cavesandcliffs", advancement));
            if (found != null) {
                for (String criterion : serverPlayer.getAdvancements().getProgress(found).getRemaningCriteria()) {
                    if (serverPlayer.getAdvancements().getProgress(found).isDone()) {
                        return;
                    }
                    serverPlayer.getAdvancements().grantCriterion(found, criterion);
                }
            }
        }
    }

    private static void grant(EntityPlayer player, ResourceLocation advancement, String criterion) {
        if (player instanceof EntityPlayerMP serverPlayer) {
            Advancement found = serverPlayer.server.getAdvancementManager().getAdvancement(advancement);
            if (found != null) {
                serverPlayer.getAdvancements().grantCriterion(found, criterion);
            }
        }
    }
}
