package fr.frostbreker.onetwentyone.garden.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.SignBlockEntity;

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
                    MethodType.methodType(void.class, SignBlockEntity.class, boolean.class, PoseStack.class, MultiBufferSource.class, int.class));
        } catch (ReflectiveOperationException missing) {
            return null;
        }
    }

    static void render(SignBlockEntity sign, boolean front, PoseStack pose, MultiBufferSource buffers, int light) {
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

    private static void renderFront(SignBlockEntity sign, PoseStack pose, MultiBufferSource buffers, int light) {
        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;
        boolean glows = sign.hasGlowingText();
        DyeColor dye = sign.getColor();
        int bright = dye.getTextColor();
        int dark = glows && dye == DyeColor.BLACK ? BLACK_OUTLINE : darken(bright);
        FormattedCharSequence[] lines = sign.getRenderMessages(minecraft.isTextFilteringEnabled(), text -> {
            List<FormattedCharSequence> parts = font.split(text, WIDTH);
            return parts.isEmpty() ? FormattedCharSequence.EMPTY : parts.get(0);
        });
        for (int i = 0; i < LINES; i++) {
            float x = -font.width(lines[i]) / 2;
            float y = (i - 2) * LINE_HEIGHT;
            if (glows) {
                font.drawInBatch8xOutline(lines[i], x, y, bright, dark, pose.last().pose(), buffers, LightTexture.FULL_BRIGHT);
            } else {
                font.drawInBatch(lines[i], x, y, dark, false, pose.last().pose(), buffers, false, 0, light);
            }
        }
    }

    private static int darken(int color) {
        return (int) ((color >> 16 & 255) * 0.4D) << 16 | (int) ((color >> 8 & 255) * 0.4D) << 8 | (int) ((color & 255) * 0.4D);
    }
}
