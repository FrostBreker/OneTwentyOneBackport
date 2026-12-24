package fr.frostbreker.onetwentyone.client.renderer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/** Wind: a translucent texture that slides over its model. The shader knows no light, so the colour carries it. */
public abstract class WindRenderType extends RenderType {
    private WindRenderType(String name, VertexFormat format, VertexFormat.Mode mode, int size, boolean crumbling, boolean sort, Runnable setup, Runnable clear) {
        super(name, format, mode, size, crumbling, sort, setup, clear);
    }

    public static RenderType wind(ResourceLocation texture, float u) {
        return create("onetwentyone_breeze_wind", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256, false, true,
                RenderType.CompositeState.builder()
                        .setShaderState(RENDERTYPE_ENERGY_SWIRL_SHADER)
                        .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                        .setTexturingState(new RenderStateShard.OffsetTexturingStateShard(u, 0.0F))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setCullState(NO_CULL)
                        .setLightmapState(LIGHTMAP)
                        .setOverlayState(NO_OVERLAY)
                        .createCompositeState(false));
    }

    public static float brightness(Entity entity, int packedLight) {
        int light = Math.max(LightTexture.block(packedLight), LightTexture.sky(packedLight) - entity.level().getSkyDarken());
        return LightTexture.getBrightness(entity.level().dimensionType(), Math.max(0, light)) * 0.8F + 0.2F;
    }
}
