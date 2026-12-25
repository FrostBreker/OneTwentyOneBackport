package fr.frostbreker.onetwentyone.copper.client;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.Draw;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.copper.CopperAge;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.client.gui.GuiWinGame;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.DimensionType;
import net.minecraftforge.client.IRenderHandler;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Random;

/** One purple flash in the sky of the End every 30 seconds. The time of the world gives its place and its length, so all players see the same one. */
@SideOnly(Side.CLIENT)
public final class EndFlash {
    private static final ResourceLocation TEXTURE = OneTwentyOneMod.id("textures/environment/celestial/end_flash.png");
    private static final ResourceLocation SKY = new ResourceLocation("textures/environment/end_sky.png");
    /** The six sides of the sky: an angle, and the axis X or Z. */
    private static final float[][] TURNS = {{0.0F, 1.0F, 0.0F}, {90.0F, 1.0F, 0.0F}, {-90.0F, 1.0F, 0.0F}, {180.0F, 1.0F, 0.0F}, {90.0F, 0.0F, 1.0F}, {-90.0F, 0.0F, 1.0F}};
    private static final long INTERVAL = 600L;
    private static final int SOUND_DELAY = 30;
    private static long current = -1L;
    private static int offset;
    private static int duration;
    private static float pitch;
    private static float yaw;
    private static float before;
    private static float intensity;
    /** The light map as the last flash left it. */
    private static @Nullable int[] lit;

    private EndFlash() {
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        Minecraft game = Minecraft.getMinecraft();
        WorldClient level = game.world;
        if (event.phase != TickEvent.Phase.END || game.isGamePaused()) {
            return;
        }
        before = intensity;
        if (level != null && level.provider.getDimensionType() == DimensionType.THE_END && level.provider.getSkyRenderer() == null) {
            level.provider.setSkyRenderer(new Sky());
        }
        if (level == null || level.provider.getDimensionType() != DimensionType.THE_END || !BackportCapabilities.isFeatureEnabled(CopperAge.FEATURE)) {
            intensity = 0.0F;
            return;
        }
        long time = level.getTotalWorldTime();
        if (time / INTERVAL != current) {
            current = time / INTERVAL;
            Random random = new Random(current);
            random.nextFloat();
            offset = MathHelper.getInt(random, 0, 200);
            duration = MathHelper.getInt(random, 100, Math.min(380, (int) INTERVAL - offset));
            pitch = MathHelper.nextFloat(random, -60.0F, 10.0F);
            yaw = MathHelper.nextFloat(random, -180.0F, 180.0F);
        }
        long since = time % INTERVAL - offset;
        intensity = since >= 0 && since <= duration ? MathHelper.sin(since * (float) Math.PI / duration) : 0.0F;
        if (intensity > 0.0F && before <= 0.0F && !(game.currentScreen instanceof GuiWinGame)) {
            game.getSoundHandler().playDelayedSound(new Thunder(pitch, yaw), SOUND_DELAY);
        }
    }

    public static float getIntensity(float partialTick) {
        return C.lerp(partialTick, before, intensity);
    }

    /** The game has just filled its light map: the flash makes every value of it lighter. */
    @SubscribeEvent
    public static void onCamera(EntityViewRenderEvent.CameraSetup event) {
        float light = getIntensity((float) event.getRenderPartialTicks());
        if (light <= 0.0F) {
            lit = null;
            return;
        }
        Minecraft game = Minecraft.getMinecraft();
        int[] colors = ReflectionHelper.getPrivateValue(EntityRenderer.class, game.entityRenderer, "lightmapColors", "field_78504_Q");
        if (lit != null && Arrays.equals(lit, colors)) {
            return;
        }
        if (game.ingameGUI.getBossOverlay().shouldCreateFog()) {
            light /= 3.0F;
        }
        for (int i = 0; i < colors.length; i++) {
            colors[i] = 0xFF000000 | brighten(colors[i] >> 16, 0.898F * light) << 16 | brighten(colors[i] >> 8, 0.502F * light) << 8 | brighten(colors[i], light);
        }
        lit = colors.clone();
        DynamicTexture map = ReflectionHelper.getPrivateValue(EntityRenderer.class, game.entityRenderer, "lightmapTexture", "field_78513_d");
        GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        map.updateDynamicTexture();
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
    }

    private static int brighten(int channel, float light) {
        return Math.min((channel & 255) + (int) (light * 255.0F), 255);
    }

    /** The sky of the game, and the flash in front of it. */
    private static final class Sky extends IRenderHandler {
        @Override
        public void render(float partialTick, WorldClient level, Minecraft game) {
            GlStateManager.disableFog();
            GlStateManager.disableAlpha();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
                    GlStateManager.DestFactor.ZERO);
            RenderHelper.disableStandardItemLighting();
            GlStateManager.depthMask(false);
            Draw.bind(SKY);
            for (float[] turn : TURNS) {
                GlStateManager.pushMatrix();
                GlStateManager.rotate(turn[0], turn[1], 0.0F, turn[2]);
                square(100.0F, -100.0F, 16.0F, 40);
                GlStateManager.popMatrix();
            }
            float light = getIntensity(partialTick);
            if (light > 1.0E-5F) {
                GlStateManager.pushMatrix();
                GlStateManager.rotate(180.0F - yaw, 0.0F, 1.0F, 0.0F);
                GlStateManager.rotate(-90.0F - pitch, 1.0F, 0.0F, 0.0F);
                GlStateManager.disableCull();
                GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
                Draw.bind(TEXTURE);
                square(60.0F, 100.0F, 1.0F, (int) (light * 255.0F));
                GlStateManager.enableCull();
                GlStateManager.popMatrix();
            }
            GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
                    GlStateManager.DestFactor.ZERO);
            GlStateManager.depthMask(true);
            GlStateManager.enableTexture2D();
            GlStateManager.enableAlpha();
        }

        private static void square(float half, float height, float repeat, int shade) {
            int alpha = height < 0.0F ? 255 : shade;
            BufferBuilder buffer = Tessellator.getInstance().getBuffer();
            buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
            buffer.pos(-half, height, -half).tex(0.0D, 0.0D).color(shade, shade, shade, alpha).endVertex();
            buffer.pos(-half, height, half).tex(0.0D, repeat).color(shade, shade, shade, alpha).endVertex();
            buffer.pos(half, height, half).tex(repeat, repeat).color(shade, shade, shade, alpha).endVertex();
            buffer.pos(half, height, -half).tex(repeat, 0.0D).color(shade, shade, shade, alpha).endVertex();
            Tessellator.getInstance().draw();
        }
    }

    /** Stays in the direction of the flash, wherever the camera goes. */
    private static final class Thunder extends MovingSound {
        private final Vec3d direction;

        private Thunder(float pitch, float yaw) {
            super(ModSounds.WEATHER_END_FLASH.get(), SoundCategory.WEATHER);
            this.direction = Vec3d.fromPitchYaw(pitch, yaw).scale(10.0D);
            this.attenuationType = ISound.AttenuationType.NONE;
            this.update();
        }

        @Override
        public void update() {
            Entity camera = Minecraft.getMinecraft().getRenderViewEntity();
            if (camera != null) {
                Vec3d at = camera.getPositionEyes(1.0F).add(this.direction);
                this.xPosF = (float) at.x;
                this.yPosF = (float) at.y;
                this.zPosF = (float) at.z;
            }
        }
    }
}
