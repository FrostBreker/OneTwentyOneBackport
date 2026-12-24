package fr.frostbreker.onetwentyone.garden.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwentyone.compat.Cliffs;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.item.DyeColor;
import net.minecraft.tileentity.SignTileEntity;
import net.minecraft.util.IReorderingProcessor;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.List;

/** Writes on a hanging sign. When OneTwenty Backport is there it knows both sides, otherwise a sign only has a front. */
final class SignText {
    static final int LINES = 4;
    static final int LINE_HEIGHT = 9;
    static final int WIDTH = 60;
    private static final int BLACK_OUTLINE = 0xF0EBCC;
    private static final MethodHandle TWO_SIDES = find();

    private SignText() {
    }

    private static MethodHandle find() {
        try {
            Class<?> writer = Class.forName("fr.frostbreker.onetwenty.client.SignText");
            return MethodHandles.lookup().findStatic(writer, "render",
                    MethodType.methodType(void.class, SignTileEntity.class, boolean.class, MatrixStack.class, IRenderTypeBuffer.class, int.class));
        } catch (ReflectiveOperationException missing) {
            return null;
        }
    }

    static void render(SignTileEntity sign, boolean front, MatrixStack pose, IRenderTypeBuffer buffers, int light) {
        if (TWO_SIDES != null) {
            try {
                TWO_SIDES.invokeExact(sign, front, pose, buffers, light);
            } catch (Throwable failure) {
                throw new IllegalStateException("Cannot write on a hanging sign", failure);
            }
        } else if (front) {
            renderFront(sign, pose, buffers, light);
        }
    }

    private static void renderFront(SignTileEntity sign, MatrixStack pose, IRenderTypeBuffer buffers, int light) {
        Minecraft minecraft = Minecraft.getInstance();
        FontRenderer font = minecraft.font;
        boolean glows = Cliffs.isGlowing(sign);
        DyeColor dye = sign.getColor();
        int bright = dye.getTextColor();
        int dark = glows && dye == DyeColor.BLACK ? BLACK_OUTLINE : darken(bright);
        for (int i = 0; i < LINES; i++) {
            IReorderingProcessor line = sign.getRenderMessage(i, text -> {
                List<IReorderingProcessor> parts = font.split(text, WIDTH);
                return parts.isEmpty() ? IReorderingProcessor.EMPTY : parts.get(0);
            });
            if (line == null) {
                continue;
            }
            float x = -font.width(line) / 2;
            float y = (i - 2) * LINE_HEIGHT;
            if (glows) {
                for (int side = 0; side < 9; side++) {
                    if (side != 4) {
                        font.drawInBatch(line, x + side % 3 - 1, y + side / 3 - 1, dark, false, pose.last().pose(), buffers, false, 0, Later.FULL_BRIGHT);
                    }
                }
                font.drawInBatch(line, x, y, bright, false, pose.last().pose(), buffers, false, 0, Later.FULL_BRIGHT);
            } else {
                font.drawInBatch(line, x, y, dark, false, pose.last().pose(), buffers, false, 0, light);
            }
        }
    }

    private static int darken(int color) {
        return (int) ((color >> 16 & 255) * 0.4D) << 16 | (int) ((color >> 8 & 255) * 0.4D) << 8 | (int) ((color & 255) * 0.4D);
    }
}
