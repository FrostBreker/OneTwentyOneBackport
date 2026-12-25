package fr.frostbreker.onetwentyone.ghast.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.ghast.HappyGhast;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

import javax.annotation.Nullable;

@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, value = Side.CLIENT)
public final class GhastClient {
    private static final double USUAL_DISTANCE = 4.0D;
    private static final double GHAST_DISTANCE = 8.0D;
    private static @Nullable Entity last;

    private GhastClient() {
    }

    public static void preInit() {
        RenderingRegistry.registerEntityRenderingHandler(HappyGhast.class, HappyGhastRenderer::new);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        EntityPlayerSP player = Minecraft.getMinecraft().player;
        if (event.phase == TickEvent.Phase.END) {
            Entity vehicle = player == null ? null : player.getRidingEntity();
            if (vehicle != last && vehicle instanceof HappyGhast ghast) {
                Minecraft.getMinecraft().getSoundHandler().playSound(new GhastRidingSound(player, ghast));
            }
            last = vehicle;
        }
    }

    /** The camera goes further back from a player on a happy ghast. */
    @SubscribeEvent
    public static void onCamera(EntityViewRenderEvent.CameraSetup event) {
        Minecraft minecraft = Minecraft.getMinecraft();
        int view = minecraft.gameSettings.thirdPersonView;
        Entity viewer = event.getEntity();
        if (view == 0 || minecraft.gameSettings.debugCamEnable || !(viewer.getRidingEntity() instanceof HappyGhast)) {
            return;
        }
        Vec3d eyes = viewer.getPositionEyes((float) event.getRenderPartialTicks());
        Vec3d back = Vec3d.fromPitchYaw(viewer.rotationPitch, viewer.rotationYaw).scale(view == 2 ? 1.0D : -1.0D);
        float more = (float) (room(minecraft, eyes, back, GHAST_DISTANCE) - room(minecraft, eyes, back, USUAL_DISTANCE));
        GlStateManager.translate(0.0F, 0.0F, view == 2 ? more : -more);
    }

    /** How far the camera can go that way. */
    private static double room(Minecraft minecraft, Vec3d eyes, Vec3d way, double distance) {
        double free = distance;
        for (int i = 0; i < 8; i++) {
            double x = ((i & 1) * 2 - 1) * 0.1D;
            double y = ((i >> 1 & 1) * 2 - 1) * 0.1D;
            double z = ((i >> 2 & 1) * 2 - 1) * 0.1D;
            RayTraceResult hit = minecraft.world.rayTraceBlocks(eyes.add(x, y, z), eyes.add(way.scale(distance)).add(x + z, y, z));
            if (hit != null) {
                free = Math.min(free, hit.hitVec.distanceTo(eyes));
            }
        }
        return free;
    }
}
