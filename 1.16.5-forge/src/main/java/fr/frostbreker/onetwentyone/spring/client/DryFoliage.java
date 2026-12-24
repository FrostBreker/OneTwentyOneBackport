package fr.frostbreker.onetwentyone.spring.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.NativeImage;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.resources.IResource;
import net.minecraft.resources.IResourceManager;
import net.minecraft.resources.IResourceManagerReloadListener;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.IBlockDisplayReader;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;

import javax.annotation.Nullable;
import java.io.IOException;

/** The color of leaf litter: from a map of climates, and a few biomes have their own. */
public final class DryFoliage implements IResourceManagerReloadListener {
    private static final ResourceLocation MAP = OneTwentyOneMod.id("textures/colormap/dry_foliage.png");
    private static final int DEFAULT = 0x5C3C32;
    private static final int DARK = 0x7B5334;
    private static final int PALE = 0xA0A69C;
    private static int[] pixels = new int[0];

    @Override
    public void onResourceManagerReload(IResourceManager manager) {
        try (IResource resource = manager.getResource(MAP); NativeImage image = NativeImage.read(resource.getInputStream())) {
            pixels = image.getWidth() == 256 && image.getHeight() == 256 ? image.makePixelArray() : new int[0];
        } catch (IOException exception) {
            OneTwentyOneMod.LOGGER.error("Could not read {}", MAP, exception);
            pixels = new int[0];
        }
    }

    static int get(@Nullable IBlockDisplayReader level, @Nullable BlockPos pos) {
        ClientWorld world = Minecraft.getInstance().level;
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
            int color = color(world.getBiome(near));
            red += color >> 16 & 255;
            green += color >> 8 & 255;
            blue += color & 255;
        }
        return red / count << 16 | green / count << 8 | blue / count;
    }

    private static int color(Biome biome) {
        ClientWorld level = Minecraft.getInstance().level;
        RegistryKey<Biome> key = level == null ? null : level.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY).getResourceKey(biome).orElse(null);
        if (key == PaleGarden.BIOME) {
            return PALE;
        } else if (key == Biomes.SWAMP || key == Biomes.DARK_FOREST) {
            return DARK;
        } else if (pixels.length == 0) {
            return DEFAULT;
        }
        double heat = MathHelper.clamp(biome.getBaseTemperature(), 0.0F, 1.0F);
        double wetness = MathHelper.clamp(biome.getDownfall(), 0.0F, 1.0F) * heat;
        return pixels[(int) ((1.0D - wetness) * 255.0D) << 8 | (int) ((1.0D - heat) * 255.0D)] & 0xFFFFFF;
    }
}
