package fr.frostbreker.onetwentyone.locator.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.screen.GuiGraphics;
import fr.frostbreker.onetwentyone.locator.Waypoint;
import fr.frostbreker.onetwentyone.mounts.CamelMount;
import fr.frostbreker.onetwentyone.mounts.nautilus.AbstractNautilus;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.awt.Color;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

/** Takes the place of the experience bar while there is somebody to show, except just after the player wins experience. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, value = Side.CLIENT)
public final class LocatorBarOverlay {
    private static final int WIDTH = 182;
    private static final int HEIGHT = 5;
    private static final int DOT = 9;
    private static final int ARROW_WIDTH = 7;
    private static final double VISIBLE_DEGREES = 60.0D;
    private static final int EXPERIENCE_TICKS = 100;
    private static final int LEVEL_COLOR = 0x80FF20;
    private static final Method FIELD_OF_VIEW = ObfuscationReflectionHelper.findMethod(EntityRenderer.class, "func_78481_a", float.class, float.class, boolean.class);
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
    public static void onLeave(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        waypoints = Collections.emptyList();
        lastProgress = -1.0F;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        EntityPlayerSP player = Minecraft.getMinecraft().player;
        if (event.phase == TickEvent.Phase.END && player != null) {
            float progress = player.experienceLevel + player.experience;
            if (progress != lastProgress) {
                experienceUntil = lastProgress < 0.0F ? 0 : player.ticksExisted + EXPERIENCE_TICKS;
                lastProgress = progress;
            } else if (experienceUntil > player.ticksExisted + EXPERIENCE_TICKS) {
                experienceUntil = 0;
            }
        }
    }

    private static boolean isShown() {
        Minecraft minecraft = Minecraft.getMinecraft();
        EntityPlayerSP player = minecraft.player;
        if (waypoints.isEmpty() || player == null || minecraft.playerController == null || minecraft.gameSettings.hideGUI) {
            return false;
        }
        if (player.isRidingHorse() && player.getHorseJumpPower() > 0.0F || dashCooldown(player.getRidingEntity()) > 0) {
            return false;
        }
        return !minecraft.playerController.gameIsSurvivalOrAdventure() || experienceUntil <= player.ticksExisted;
    }

    @SubscribeEvent
    public static void onOverlay(RenderGameOverlayEvent.Pre event) {
        boolean experience = event.getType() == RenderGameOverlayEvent.ElementType.EXPERIENCE;
        if ((experience || event.getType() == RenderGameOverlayEvent.ElementType.JUMPBAR) && isShown()) {
            event.setCanceled(true);
            if (experience) {
                render(new GuiGraphics(), event.getPartialTicks());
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
        Minecraft minecraft = Minecraft.getMinecraft();
        int left = (graphics.guiWidth() - WIDTH) / 2;
        int top = graphics.guiHeight() - 24 - HEIGHT;
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        ResourceLocation background = texture("background");
        graphics.blit(background, left, top, 0.0F, 0.0F, 5, HEIGHT, 12, HEIGHT);
        graphics.blit(background, left + 5, top, WIDTH - 10, HEIGHT, 5.0F, 0.0F, 2, HEIGHT, 12, HEIGHT);
        graphics.blit(background, left + WIDTH - 5, top, 7.0F, 0.0F, 5, HEIGHT, 12, HEIGHT);
        if (minecraft.playerController.gameIsSurvivalOrAdventure() && minecraft.player.experienceLevel > 0) {
            renderLevel(graphics, minecraft);
        }
        View camera = new View(minecraft, partialTick);
        double halfView = Math.tan(fieldOfView(minecraft.entityRenderer, partialTick) * Later.DEG_TO_RAD / 2.0D);
        for (Waypoint waypoint : waypoints) {
            renderWaypoint(graphics, minecraft, camera, halfView, waypoint, MathHelper.ceil((graphics.guiWidth() - DOT) / 2.0F), top, partialTick);
        }
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
        minecraft.getTextureManager().bindTexture(Gui.ICONS);
    }

    private static float fieldOfView(EntityRenderer renderer, float partialTick) {
        try {
            return (Float) FIELD_OF_VIEW.invoke(renderer, partialTick, true);
        } catch (ReflectiveOperationException e) {
            return Minecraft.getMinecraft().gameSettings.fovSetting;
        }
    }

    /** From where and where to the picture is taken. */
    private static final class View {
        private final Vec3d position;
        private final float yaw;
        private final float pitch;

        private View(Minecraft minecraft, float partialTick) {
            Entity entity = minecraft.getRenderViewEntity() == null ? minecraft.player : minecraft.getRenderViewEntity();
            boolean fromFront = minecraft.gameSettings.thirdPersonView == 2;
            float turn = entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * partialTick;
            float tilt = entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * partialTick;
            this.position = ActiveRenderInfo.projectViewFromEntity(entity, partialTick);
            this.yaw = fromFront ? turn + 180.0F : turn;
            this.pitch = fromFront ? -tilt : tilt;
        }
    }

    private static void renderWaypoint(GuiGraphics graphics, Minecraft minecraft, View camera, double halfView, Waypoint waypoint, int middle, int top, float partialTick) {
        Vec3d way = null;
        double yaw = waypoint.angle();
        float distance = Float.POSITIVE_INFINITY;
        if (waypoint.kind() != Waypoint.Kind.DIRECTION) {
            Vec3d place = place(minecraft, waypoint, camera, partialTick);
            way = place.subtract(camera.position);
            yaw = MathHelper.atan2(way.z, way.x) * Later.RAD_TO_DEG - 90.0D;
            distance = (float) minecraft.player.getPositionVector().distanceTo(place);
        }
        double side = MathHelper.wrapDegrees(yaw - camera.yaw);
        if (side <= -VISIBLE_DEGREES || side > VISIBLE_DEGREES) {
            return;
        }
        int x = middle + MathHelper.floor(side * (WIDTH - DOT) / 2.0D / VISIBLE_DEGREES);
        int color = waypoint.color() != null ? waypoint.color() : colorOf(waypoint);
        GlStateManager.color((color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F, 1.0F);
        graphics.blit(texture(waypoint.style().icon(distance)), x, top - 2, 0.0F, 0.0F, DOT, DOT, DOT, DOT);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        double height = waypoint.kind() == Waypoint.Kind.BLOCK ? heightOnScreen(camera, way, halfView) : Math.tan(MathHelper.clamp(camera.pitch, -89.9F, 89.9F) * Later.DEG_TO_RAD) / halfView;
        if (Math.abs(height) > 1.0D) {
            // The arrow has two frames: ten ticks, then four ticks.
            int frame = minecraft.ingameGUI.getUpdateCounter() % 14 < 10 ? 0 : HEIGHT;
            graphics.blit(texture(height > 0.0D ? "arrow_up" : "arrow_down"), x + 1, top + (height > 0.0D ? -6 : 6), 0.0F, frame, ARROW_WIDTH, HEIGHT, ARROW_WIDTH, 2 * HEIGHT);
        }
    }

    private static Vec3d place(Minecraft minecraft, Waypoint waypoint, View camera, float partialTick) {
        if (waypoint.kind() == Waypoint.Kind.CHUNK) {
            return new Vec3d(waypoint.x() + 0.5D, camera.position.y, waypoint.z() + 0.5D);
        }
        EntityPlayer player = minecraft.world.getPlayerEntityByUUID(waypoint.id());
        return player != null ? player.getPositionEyes(partialTick) : new Vec3d(waypoint.x() + 0.5D, waypoint.y() + 0.5D, waypoint.z() + 0.5D);
    }

    /** Above 1 is over the top of the screen, under -1 is below its bottom. */
    private static double heightOnScreen(View camera, Vec3d way, double halfView) {
        double depth = way.dotProduct(Vec3d.fromPitchYaw(camera.pitch, camera.yaw));
        double up = way.dotProduct(Vec3d.fromPitchYaw(camera.pitch - 90.0F, camera.yaw));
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
        int x = (graphics.guiWidth() - minecraft.fontRenderer.getStringWidth(level)) / 2;
        int y = graphics.guiHeight() - 35;
        graphics.drawString(minecraft.fontRenderer, level, x + 1, y, 0, false);
        graphics.drawString(minecraft.fontRenderer, level, x - 1, y, 0, false);
        graphics.drawString(minecraft.fontRenderer, level, x, y + 1, 0, false);
        graphics.drawString(minecraft.fontRenderer, level, x, y - 1, 0, false);
        graphics.drawString(minecraft.fontRenderer, level, x, y, LEVEL_COLOR, false);
    }
}
