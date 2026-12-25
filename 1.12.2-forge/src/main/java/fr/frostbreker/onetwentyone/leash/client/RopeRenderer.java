package fr.frostbreker.onetwentyone.leash.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.entity.Extras;
import fr.frostbreker.onetwentyone.leash.LeashHolder;
import fr.frostbreker.onetwentyone.leash.LeashShapes;
import fr.frostbreker.onetwentyone.leash.Tied;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.opengl.GL11;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Draws the slack rope of a boat, and four tight ones under a happy ghast. The game draws the other ropes. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, value = Side.CLIENT)
public final class RopeRenderer {
    private static final int STEPS = 24;
    private static final float WIDTH = 0.05F;
    /** The mobs whose own rope the game must not draw now, with their holders. */
    private static final Map<EntityLiving, Entity> HIDDEN = new LinkedHashMap<>();

    private RopeRenderer() {
    }

    private static boolean hasFourRopes(Entity entity, @Nullable Entity holder) {
        return holder instanceof LeashHolder && LeashShapes.hasFourRopes(entity);
    }

    private static void setHolder(EntityLiving mob, @Nullable Entity holder) {
        ReflectionHelper.setPrivateValue(EntityLiving.class, mob, holder, "leashHolder", "field_110168_bw");
    }

    /** The game draws its rope right after this event. */
    @SubscribeEvent
    public static void onDrawn(RenderLivingEvent.Post<EntityLivingBase> event) {
        if (event.getEntity() instanceof EntityLiving mob && hasFourRopes(mob, mob.getLeashHolder())) {
            HIDDEN.put(mob, mob.getLeashHolder());
            setHolder(mob, null);
        }
    }

    @SubscribeEvent
    public static void onLast(RenderWorldLastEvent event) {
        HIDDEN.forEach(RopeRenderer::setHolder);
        HIDDEN.clear();
        Minecraft minecraft = Minecraft.getMinecraft();
        List<Tied> tied = new ArrayList<>();
        for (Entity entity : minecraft.world.loadedEntityList) {
            if (entity instanceof EntityBoat boat && Extras.of(boat).getBoatHolder() != null || entity instanceof EntityLiving mob && hasFourRopes(mob, mob.getLeashHolder())) {
                tied.add(Tied.of(entity));
            }
        }
        if (tied.isEmpty()) {
            return;
        }
        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        minecraft.entityRenderer.enableLightmap();
        tied.forEach(one -> render(one.entity(), one.getHolder(), event.getPartialTicks()));
        minecraft.entityRenderer.disableLightmap();
        GlStateManager.enableCull();
        GlStateManager.enableTexture2D();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }

    private static Vec3d position(Entity entity, float partialTick) {
        return new Vec3d(C.lerp((double) partialTick, entity.lastTickPosX, entity.posX), C.lerp((double) partialTick, entity.lastTickPosY, entity.posY),
                C.lerp((double) partialTick, entity.lastTickPosZ, entity.posZ));
    }

    private static void render(Entity entity, Entity holder, float partialTick) {
        Vec3d position = position(entity, partialTick);
        float turn = -bodyYaw(entity, partialTick) * Later.DEG_TO_RAD;
        if (hasFourRopes(entity, holder)) {
            Vec3d[] starts = LeashShapes.four(entity);
            Vec3d[] ends = LeashShapes.four(holder);
            float holderTurn = -bodyYaw(holder, partialTick) * Later.DEG_TO_RAD;
            for (int i = 0; i < starts.length; i++) {
                rope(entity, holder, position.add(starts[i].rotateYaw(turn)), position(holder, partialTick).add(ends[i].rotateYaw(holderTurn)), false);
            }
        } else {
            rope(entity, holder, position.add(LeashShapes.one(entity, partialTick).rotateYaw(turn)), hand(holder, partialTick), true);
        }
    }

    /** Where the rope ends: a hand, a knot or the neck of an animal. */
    private static Vec3d hand(Entity holder, float partialTick) {
        Vec3d place = position(holder, partialTick);
        if (holder instanceof EntityHanging) {
            return place;
        } else if (holder instanceof EntityPlayer player) {
            double side = player.getPrimaryHand() == EnumHandSide.RIGHT ? -0.35D : 0.35D;
            return place.add(new Vec3d(side, player.getEyeHeight() * 0.6D, 0.3D).rotateYaw(-bodyYaw(player, partialTick) * Later.DEG_TO_RAD));
        }
        return place.add(0.0D, holder.getEyeHeight() * 0.7D, 0.0D);
    }

    private static float bodyYaw(Entity entity, float partialTick) {
        return entity instanceof EntityLivingBase living ? C.rotLerp(partialTick, living.prevRenderYawOffset, living.renderYawOffset) : C.rotLerp(partialTick, entity.prevRotationYaw, entity.rotationYaw);
    }

    private static void rope(Entity entity, Entity holder, Vec3d start, Vec3d end, boolean slack) {
        Vec3d way = end.subtract(start);
        float x = (float) way.x;
        float y = (float) way.y;
        float z = (float) way.z;
        float side = WIDTH / 2.0F / Math.max(MathHelper.sqrt(x * x + z * z), 0.001F);
        int first = entity.getBrightnessForRender();
        int last = holder.getBrightnessForRender();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, ((first & 0xFFFF) + (last & 0xFFFF)) / 2.0F, ((first >> 16 & 0xFFFF) + (last >> 16 & 0xFFFF)) / 2.0F);
        GlStateManager.pushMatrix();
        GlStateManager.translate(start.x - TileEntityRendererDispatcher.staticPlayerX, start.y - TileEntityRendererDispatcher.staticPlayerY, start.z - TileEntityRendererDispatcher.staticPlayerZ);
        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        for (int pass = 0; pass < 2; pass++) {
            float lift = pass == 0 ? WIDTH : 0.0F;
            buffer.begin(GL11.GL_TRIANGLE_STRIP, DefaultVertexFormats.POSITION_COLOR);
            for (int i = 0; i <= STEPS; i++) {
                float part = (float) i / STEPS;
                float shade = i % 2 == pass ? 0.7F : 1.0F;
                float height = !slack ? y * part : y > 0.0F ? y * part * part : y - y * (1.0F - part) * (1.0F - part);
                buffer.pos(x * part - z * side, height + lift, z * part + x * side).color(0.5F * shade, 0.4F * shade, 0.3F * shade, 1.0F).endVertex();
                buffer.pos(x * part + z * side, height + WIDTH - lift, z * part - x * side).color(0.5F * shade, 0.4F * shade, 0.3F * shade, 1.0F).endVertex();
            }
            Tessellator.getInstance().draw();
        }
        GlStateManager.popMatrix();
    }
}
