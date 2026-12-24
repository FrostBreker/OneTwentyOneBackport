package fr.frostbreker.onetwentyone.ghast;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/** Only used on the client. */
final class GhastClientHelper {
    private GhastClientHelper() {
    }

    /** The player can land on a ghast before the server has made it stop. */
    static boolean isLocalPlayerAbove(HappyGhast ghast) {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && player.getVehicle() != ghast && player.getY() >= ghast.getBoundingBox().maxY;
    }
}
