package fr.frostbreker.onetwentyone.spring.client;

import com.mojang.blaze3d.platform.NativeImage;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

import javax.annotation.Nullable;
import java.io.IOException;

/** The color of leaf litter: from a map of climates, and a few biomes have their own. */
public final class DryFoliage implements ResourceManagerReloadListener {
    private static final ResourceLocation MAP = OneTwentyOneMod.id("textures/colormap/dry_foliage.png");
    private static final int DEFAULT = 0x5C3C32;
    private static final int DARK = 0x7B5334;
    private static final int PALE = 0xA0A69C;
    private static int[] pixels = new int[0];

    @Override
    public void onResourceManagerReload(ResourceManager manager) {
        try (Resource resource = manager.getResource(MAP); NativeImage image = NativeImage.read(resource.getInputStream())) {
            pixels = image.getWidth() == 256 && image.getHeight() == 256 ? image.makePixelArray() : new int[0];
        } catch (IOException exception) {
            OneTwentyOneMod.LOGGER.error("Could not read {}", MAP, exception);
            pixels = new int[0];
        }
    }

    static int get(@Nullable BlockAndTintGetter level, @Nullable BlockPos pos) {
        ClientLevel world = Minecraft.getInstance().level;
        if (level == null || pos == null || world == null) {
            return DEFAULT;
        }
        // The game only mixes the colors of its own resolvers, so the mix of the biomes around is made here.
        int radius = Minecraft.getInstance().options.biomeBlendRadius;
        int count = (radius * 2 + 1) * (radius * 2 + 1);
        int red = 0;
        int green = 0;
        int blue = 0;
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-radius, 0, -radius), pos.offset(radius, 0, radius))) {
            int color = color(world.getBiome(near).value());
            red += color >> 16 & 255;
            green += color >> 8 & 255;
            blue += color & 255;
        }
        return red / count << 16 | green / count << 8 | blue / count;
    }

    private static int color(Biome biome) {
        ClientLevel level = Minecraft.getInstance().level;
        ResourceKey<Biome> key = level == null ? null : level.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY).getResourceKey(biome).orElse(null);
        if (key == PaleGarden.BIOME) {
            return PALE;
        } else if (key == Biomes.SWAMP || key == Biomes.DARK_FOREST) {
            return DARK;
        } else if (pixels.length == 0) {
            return DEFAULT;
        }
        double heat = Mth.clamp(biome.getBaseTemperature(), 0.0F, 1.0F);
        double wetness = Mth.clamp(biome.getDownfall(), 0.0F, 1.0F) * heat;
        return pixels[(int) ((1.0D - wetness) * 255.0D) << 8 | (int) ((1.0D - heat) * 255.0D)] & 0xFFFFFF;
    }
}
