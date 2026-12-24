package fr.frostbreker.onetwentyone.copper.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.copper.CopperAge;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.TickableSound;
import net.minecraft.client.gui.screen.WinGameScreen;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldVertexBufferUploader;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Random;

/** One purple flash in the sky of the End every 30 seconds. The time of the world gives its place and its length, so all players see the same one. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, value = Dist.CLIENT)
public final class EndFlash {
    private static final ResourceLocation TEXTURE = OneTwentyOneMod.id("textures/environment/celestial/end_flash.png");
    private static final long INTERVAL = 600L;
    private static final int SOUND_DELAY = 30;
    private static long current = -1L;
    private static int offset;
    private static int duration;
    private static float pitch;
    private static float yaw;
    private static float before;
    private static float intensity;

    private EndFlash() {
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        Minecraft game = Minecraft.getInstance();
        ClientWorld level = game.level;
        if (event.phase != TickEvent.Phase.END || game.isPaused()) {
            return;
        }
        before = intensity;
        if (level == null || level.dimension() != World.END || !BackportCapabilities.isFeatureEnabled(CopperAge.FEATURE)) {
            intensity = 0.0F;
            return;
        }
        long time = level.getGameTime();
        if (time / INTERVAL != current) {
            current = time / INTERVAL;
            Random random = new Random(current);
            random.nextFloat();
            offset = MathHelper.nextInt(random, 0, 200);
            duration = MathHelper.nextInt(random, 100, Math.min(380, (int) INTERVAL - offset));
            pitch = MathHelper.nextFloat(random, -60.0F, 10.0F);
            yaw = MathHelper.nextFloat(random, -180.0F, 180.0F);
        }
        long since = time % INTERVAL - offset;
        intensity = since >= 0 && since <= duration ? MathHelper.sin(since * (float) Math.PI / duration) : 0.0F;
        if (intensity > 0.0F && before <= 0.0F && !(game.screen instanceof WinGameScreen)) {
            game.getSoundManager().playDelayed(new Thunder(game.gameRenderer.getMainCamera(), pitch, yaw), SOUND_DELAY);
        }
    }

    public static float getIntensity(float partialTick) {
        return MathHelper.lerp(partialTick, before, intensity);
    }

    /** Called for each value of the light map of the End. */
    public static void brighten(float partialTick, Vector3f color) {
        Minecraft game = Minecraft.getInstance();
        float light = getIntensity(partialTick);
        if (light > 0.0F) {
            if (game.gui.getBossOverlay().shouldCreateWorldFog()) {
                light /= 3.0F;
            }
            color.add(0.898F * light, 0.502F * light, light);
            color.set(MathHelper.clamp(color.x(), 0.0F, 1.0F), MathHelper.clamp(color.y(), 0.0F, 1.0F), MathHelper.clamp(color.z(), 0.0F, 1.0F));
        }
    }

    public static void render(MatrixStack pose) {
        float light = getIntensity(Minecraft.getInstance().getFrameTime());
        if (light <= 1.0E-5F) {
            return;
        }
        pose.pushPose();
        pose.mulPose(Vector3f.YP.rotationDegrees(180.0F - yaw));
        pose.mulPose(Vector3f.XP.rotationDegrees(-90.0F - pitch));
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        RenderSystem.depthMask(false);
        RenderSystem.color4f(light, light, light, light);
        Minecraft.getInstance().getTextureManager().bind(TEXTURE);
        Matrix4f matrix = pose.last().pose();
        BufferBuilder buffer = Tessellator.getInstance().getBuilder();
        buffer.begin(7, DefaultVertexFormats.POSITION_TEX);
        buffer.vertex(matrix, -60.0F, 100.0F, -60.0F).uv(0.0F, 0.0F).endVertex();
        buffer.vertex(matrix, 60.0F, 100.0F, -60.0F).uv(1.0F, 0.0F).endVertex();
        buffer.vertex(matrix, 60.0F, 100.0F, 60.0F).uv(1.0F, 1.0F).endVertex();
        buffer.vertex(matrix, -60.0F, 100.0F, 60.0F).uv(0.0F, 1.0F).endVertex();
        buffer.end();
        WorldVertexBufferUploader.end(buffer);
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        pose.popPose();
    }

    /** Stays in the direction of the flash, wherever the camera goes. */
    private static final class Thunder extends TickableSound {
        private final ActiveRenderInfo camera;
        private final Vector3d direction;

        private Thunder(ActiveRenderInfo camera, float pitch, float yaw) {
            super(ModSounds.WEATHER_END_FLASH.get(), SoundCategory.WEATHER);
            this.camera = camera;
            this.direction = Vector3d.directionFromRotation(pitch, yaw).scale(10.0D);
            this.attenuation = AttenuationType.NONE;
            this.tick();
        }

        @Override
        public void tick() {
            Vector3d at = this.camera.getPosition().add(this.direction);
            this.x = at.x;
            this.y = at.y;
            this.z = at.z;
        }
    }
}
