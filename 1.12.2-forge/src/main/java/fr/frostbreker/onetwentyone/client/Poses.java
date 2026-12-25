package fr.frostbreker.onetwentyone.client;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Turns around a point other than the origin. */
@SideOnly(Side.CLIENT)
public final class Poses {
    private Poses() {
    }

    public static void aroundX(float degrees, float x, float y, float z) {
        around(degrees, 1.0F, 0.0F, x, y, z);
    }

    public static void aroundY(float degrees, float x, float y, float z) {
        around(degrees, 0.0F, 1.0F, x, y, z);
    }

    private static void around(float degrees, float axisX, float axisY, float x, float y, float z) {
        GlStateManager.translate(x, y, z);
        GlStateManager.rotate(degrees, axisX, axisY, 0.0F);
        GlStateManager.translate(-x, -y, -z);
    }
}
