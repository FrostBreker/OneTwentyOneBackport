package fr.frostbreker.onetwentyone.ghast;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;

/** Only used on the client. */
final class GhastClientHelper {
    private GhastClientHelper() {
    }

    /** The player can land on a ghast before the server has made it stop. */
    static boolean isLocalPlayerAbove(HappyGhast ghast) {
        EntityPlayerSP player = Minecraft.getMinecraft().player;
        return player != null && player.getRidingEntity() != ghast && player.posY >= ghast.getEntityBoundingBox().maxY;
    }
}
