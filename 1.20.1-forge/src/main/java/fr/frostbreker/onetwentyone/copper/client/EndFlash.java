package fr.frostbreker.onetwentyone.copper.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.copper.CopperAge;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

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
        ClientLevel level = game.level;
        if (event.phase != TickEvent.Phase.END || game.isPaused()) {
            return;
        }
        before = intensity;
        if (level == null || level.dimension() != Level.END || !BackportCapabilities.isFeatureEnabled(CopperAge.FEATURE)) {
            intensity = 0.0F;
            return;
        }
        long time = level.getGameTime();
        if (time / INTERVAL != current) {
            current = time / INTERVAL;
            RandomSource random = RandomSource.create(current);
            random.nextFloat();
            offset = Mth.randomBetweenInclusive(random, 0, 200);
            duration = Mth.randomBetweenInclusive(random, 100, Math.min(380, (int) INTERVAL - offset));
            pitch = Mth.randomBetween(random, -60.0F, 10.0F);
            yaw = Mth.randomBetween(random, -180.0F, 180.0F);
        }
        long since = time % INTERVAL - offset;
        intensity = since >= 0 && since <= duration ? Mth.sin(since * Mth.PI / duration) : 0.0F;
        if (intensity > 0.0F && before <= 0.0F && !(game.screen instanceof WinScreen)) {
            game.getSoundManager().playDelayed(new Thunder(game.gameRenderer.getMainCamera(), pitch, yaw), SOUND_DELAY);
        }
    }

    public static float getIntensity(float partialTick) {
        return Mth.lerp(partialTick, before, intensity);
    }

    /** Called for each value of the light map of the End. */
    public static void brighten(float partialTick, Vector3f color) {
        Minecraft game = Minecraft.getInstance();
        float light = getIntensity(partialTick);
        if (light > 0.0F && !game.options.hideLightningFlash().get()) {
            if (game.gui.getBossOverlay().shouldCreateWorldFog()) {
                light /= 3.0F;
            }
            color.add(0.898F * light, 0.502F * light, light);
            color.set(Mth.clamp(color.x, 0.0F, 1.0F), Mth.clamp(color.y, 0.0F, 1.0F), Mth.clamp(color.z, 0.0F, 1.0F));
        }
    }

    public static void render(PoseStack pose) {
        float light = getIntensity(Minecraft.getInstance().getFrameTime());
        if (light <= 1.0E-5F) {
            return;
        }
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        pose.mulPose(Axis.XP.rotationDegrees(-90.0F - pitch));
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(light, light, light, light);
        RenderSystem.setShaderTexture(0, TEXTURE);
        Matrix4f matrix = pose.last().pose();
        BufferBuilder buffer = Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        buffer.vertex(matrix, -60.0F, 100.0F, -60.0F).uv(0.0F, 0.0F).endVertex();
        buffer.vertex(matrix, 60.0F, 100.0F, -60.0F).uv(1.0F, 0.0F).endVertex();
        buffer.vertex(matrix, 60.0F, 100.0F, 60.0F).uv(1.0F, 1.0F).endVertex();
        buffer.vertex(matrix, -60.0F, 100.0F, 60.0F).uv(0.0F, 1.0F).endVertex();
        BufferUploader.drawWithShader(buffer.end());
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        pose.popPose();
    }

    /** Stays in the direction of the flash, wherever the camera goes. */
    private static final class Thunder extends AbstractTickableSoundInstance {
        private final Camera camera;
        private final Vec3 direction;

        private Thunder(Camera camera, float pitch, float yaw) {
            super(ModSounds.WEATHER_END_FLASH.get(), SoundSource.WEATHER, RandomSource.create());
            this.camera = camera;
            this.direction = Vec3.directionFromRotation(pitch, yaw).scale(10.0D);
            this.attenuation = Attenuation.NONE;
            this.tick();
        }

        @Override
        public void tick() {
            Vec3 at = this.camera.getPosition().add(this.direction);
            this.x = at.x;
            this.y = at.y;
            this.z = at.z;
        }
    }
}
