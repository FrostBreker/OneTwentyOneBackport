package fr.frostbreker.onetwentyone.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.util.math.vector.Quaternion;

public final class Poses {
    private Poses() {
    }

    /** Turns around a point other than the origin. */
    public static void rotateAround(MatrixStack pose, Quaternion turn, float x, float y, float z) {
        pose.translate(x, y, z);
        pose.mulPose(turn);
        pose.translate(-x, -y, -z);
    }
}
