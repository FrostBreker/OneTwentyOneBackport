package fr.frostbreker.onetwentyone.locator.client;

import com.mojang.blaze3d.systems.RenderSystem;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.screen.GuiGraphics;
import fr.frostbreker.onetwentyone.locator.Waypoint;
import fr.frostbreker.onetwentyone.mixin.GameRendererInvoker;
import fr.frostbreker.onetwentyone.mounts.CamelMount;
import fr.frostbreker.onetwentyone.mounts.nautilus.AbstractNautilus;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.awt.Color;
import java.util.Collections;
import java.util.List;

/** Takes the place of the experience bar while there is somebody to show, except just after the player wins experience. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, value = Dist.CLIENT)
public final class LocatorBarOverlay {
    private static final int WIDTH = 182;
    private static final int HEIGHT = 5;
    private static final int DOT = 9;
    private static final int ARROW_WIDTH = 7;
    private static final double VISIBLE_DEGREES = 60.0D;
    private static final int EXPERIENCE_TICKS = 100;
    private static final int LEVEL_COLOR = 0x80FF20;
    private static List<Waypoint> waypoints = Collections.emptyList();
    private static float lastProgress = -1.0F;
    private static int experienceUntil;

    private LocatorBarOverlay() {
    }

    public static void setWaypoints(List<Waypoint> next) {
        waypoints = next;
    }

    public static List<Waypoint> getWaypoints() {
        return waypoints;
    }

    @SubscribeEvent
    public static void onLeave(ClientPlayerNetworkEvent.LoggedOutEvent event) {
        waypoints = Collections.emptyList();
        lastProgress = -1.0F;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        ClientPlayerEntity player = Minecraft.getInstance().player;
        if (event.phase == TickEvent.Phase.END && player != null) {
            float progress = player.experienceLevel + player.experienceProgress;
            if (progress != lastProgress) {
                experienceUntil = lastProgress < 0.0F ? 0 : player.tickCount + EXPERIENCE_TICKS;
                lastProgress = progress;
            } else if (experienceUntil > player.tickCount + EXPERIENCE_TICKS) {
                experienceUntil = 0;
            }
        }
    }

    private static boolean isShown() {
        Minecraft minecraft = Minecraft.getInstance();
        ClientPlayerEntity player = minecraft.player;
        if (waypoints.isEmpty() || player == null || minecraft.gameMode == null || minecraft.options.hideGui) {
            return false;
        }
        if (player.isRidingJumpable() && player.getJumpRidingScale() > 0.0F || dashCooldown(player.getVehicle()) > 0) {
            return false;
        }
        return !minecraft.gameMode.hasExperience() || experienceUntil <= player.tickCount;
    }

    @SubscribeEvent
    public static void onOverlay(RenderGameOverlayEvent.Pre event) {
        boolean experience = event.getType() == RenderGameOverlayEvent.ElementType.EXPERIENCE;
        if ((experience || event.getType() == RenderGameOverlayEvent.ElementType.JUMPBAR) && isShown()) {
            event.setCanceled(true);
            if (experience) {
                render(new GuiGraphics(event.getMatrixStack()), event.getPartialTicks());
            }
        }
    }

    private static int dashCooldown(Entity vehicle) {
        return vehicle instanceof CamelMount camel ? camel.getDashCooldown() : vehicle instanceof AbstractNautilus nautilus ? nautilus.getDashCooldown() : 0;
    }

    private static ResourceLocation texture(String name) {
        return OneTwentyOneMod.id("textures/gui/locator_bar/" + name + ".png");
    }

    private static void render(GuiGraphics graphics, float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        int left = (graphics.guiWidth() - WIDTH) / 2;
        int top = graphics.guiHeight() - 24 - HEIGHT;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        ResourceLocation background = texture("background");
        graphics.blit(background, left, top, 0.0F, 0.0F, 5, HEIGHT, 12, HEIGHT);
        graphics.blit(background, left + 5, top, WIDTH - 10, HEIGHT, 5.0F, 0.0F, 2, HEIGHT, 12, HEIGHT);
        graphics.blit(background, left + WIDTH - 5, top, 7.0F, 0.0F, 5, HEIGHT, 12, HEIGHT);
        if (minecraft.gameMode.hasExperience() && minecraft.player.experienceLevel > 0) {
            renderLevel(graphics, minecraft);
        }
        ActiveRenderInfo camera = minecraft.gameRenderer.getMainCamera();
        double halfView = Math.tan(((GameRendererInvoker) minecraft.gameRenderer).invokeGetFov(camera, partialTick, true) * Later.DEG_TO_RAD / 2.0D);
        for (Waypoint waypoint : waypoints) {
            renderWaypoint(graphics, minecraft, camera, halfView, waypoint, MathHelper.ceil((graphics.guiWidth() - DOT) / 2.0F), top, partialTick);
        }
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static void renderWaypoint(GuiGraphics graphics, Minecraft minecraft, ActiveRenderInfo camera, double halfView, Waypoint waypoint, int middle, int top, float partialTick) {
        Vector3d way = null;
        double yaw = waypoint.angle();
        float distance = Float.POSITIVE_INFINITY;
        if (waypoint.kind() != Waypoint.Kind.DIRECTION) {
            Vector3d place = place(minecraft, waypoint, camera, partialTick);
            way = place.subtract(camera.getPosition());
            yaw = MathHelper.atan2(way.z, way.x) * Later.RAD_TO_DEG - 90.0D;
            distance = (float) Math.sqrt(minecraft.player.distanceToSqr(place));
        }
        double side = MathHelper.wrapDegrees(yaw - camera.getYRot());
        if (side <= -VISIBLE_DEGREES || side > VISIBLE_DEGREES) {
            return;
        }
        int x = middle + MathHelper.floor(side * (WIDTH - DOT) / 2.0D / VISIBLE_DEGREES);
        int color = waypoint.color() != null ? waypoint.color() : colorOf(waypoint);
        graphics.setColor((color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F, 1.0F);
        graphics.blit(texture(waypoint.style().icon(distance)), x, top - 2, 0.0F, 0.0F, DOT, DOT, DOT, DOT);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        double height = waypoint.kind() == Waypoint.Kind.BLOCK ? heightOnScreen(camera, way, halfView) : Math.tan(MathHelper.clamp(camera.getXRot(), -89.9F, 89.9F) * Later.DEG_TO_RAD) / halfView;
        if (Math.abs(height) > 1.0D) {
            // The arrow has two frames: ten ticks, then four ticks.
            int frame = minecraft.gui.getGuiTicks() % 14 < 10 ? 0 : HEIGHT;
            graphics.blit(texture(height > 0.0D ? "arrow_up" : "arrow_down"), x + 1, top + (height > 0.0D ? -6 : 6), 0.0F, frame, ARROW_WIDTH, HEIGHT, ARROW_WIDTH, 2 * HEIGHT);
        }
    }

    private static Vector3d place(Minecraft minecraft, Waypoint waypoint, ActiveRenderInfo camera, float partialTick) {
        if (waypoint.kind() == Waypoint.Kind.CHUNK) {
            return new Vector3d(waypoint.x() + 0.5D, camera.getPosition().y, waypoint.z() + 0.5D);
        }
        PlayerEntity player = minecraft.level.getPlayerByUUID(waypoint.id());
        return player != null ? player.getEyePosition(partialTick) : new Vector3d(waypoint.x() + 0.5D, waypoint.y() + 0.5D, waypoint.z() + 0.5D);
    }

    /** Above 1 is over the top of the screen, under -1 is below its bottom. */
    private static double heightOnScreen(ActiveRenderInfo camera, Vector3d way, double halfView) {
        double depth = way.x * camera.getLookVector().x() + way.y * camera.getLookVector().y() + way.z * camera.getLookVector().z();
        double up = way.x * camera.getUpVector().x() + way.y * camera.getUpVector().y() + way.z * camera.getUpVector().z();
        if (depth <= 0.0D) {
            return up > 0.0D ? 2.0D : -2.0D;
        }
        return up / depth / halfView;
    }

    private static int colorOf(Waypoint waypoint) {
        int hash = waypoint.id().hashCode();
        float[] hsb = Color.RGBtoHSB(hash >> 16 & 255, hash >> 8 & 255, hash & 255, null);
        return Color.HSBtoRGB(hsb[0], hsb[1], 0.9F);
    }

    private static void renderLevel(GuiGraphics graphics, Minecraft minecraft) {
        String level = Integer.toString(minecraft.player.experienceLevel);
        int x = (graphics.guiWidth() - minecraft.font.width(level)) / 2;
        int y = graphics.guiHeight() - 35;
        graphics.drawString(minecraft.font, level, x + 1, y, 0, false);
        graphics.drawString(minecraft.font, level, x - 1, y, 0, false);
        graphics.drawString(minecraft.font, level, x, y + 1, 0, false);
        graphics.drawString(minecraft.font, level, x, y - 1, 0, false);
        graphics.drawString(minecraft.font, level, x, y, LEVEL_COLOR, false);
    }
}
