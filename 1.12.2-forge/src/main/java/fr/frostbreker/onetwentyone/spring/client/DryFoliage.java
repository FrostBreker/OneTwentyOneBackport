package fr.frostbreker.onetwentyone.spring.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.init.Biomes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.awt.image.BufferedImage;
import java.io.IOException;

/** The color of leaf litter: from a map of climates, and a few biomes have their own. */
@SideOnly(Side.CLIENT)
public final class DryFoliage implements IResourceManagerReloadListener {
    private static final ResourceLocation MAP = OneTwentyOneMod.id("textures/colormap/dry_foliage.png");
    private static final int DEFAULT = 0x5C3C32;
    private static final int DARK = 0x7B5334;
    private static final int PALE = 0xA0A69C;
    private static int[] pixels = new int[0];

    @Override
    public void onResourceManagerReload(IResourceManager manager) {
        try (IResource resource = manager.getResource(MAP)) {
            BufferedImage image = TextureUtil.readBufferedImage(resource.getInputStream());
            pixels = image.getWidth() == 256 && image.getHeight() == 256 ? image.getRGB(0, 0, 256, 256, null, 0, 256) : new int[0];
        } catch (IOException exception) {
            OneTwentyOneMod.LOGGER.error("Could not read {}", MAP, exception);
            pixels = new int[0];
        }
    }

    static int get(@Nullable IBlockAccess level, @Nullable BlockPos pos) {
        if (level == null || pos == null) {
            return DEFAULT;
        }
        // The mix of the nine columns around, as the game does it for grass.
        int red = 0;
        int green = 0;
        int blue = 0;
        for (BlockPos near : BlockPos.getAllInBoxMutable(pos.add(-1, 0, -1), pos.add(1, 0, 1))) {
            int color = color(level.getBiome(near));
            red += color >> 16 & 255;
            green += color >> 8 & 255;
            blue += color & 255;
        }
        return red / 9 << 16 | green / 9 << 8 | blue / 9;
    }

    private static int color(Biome biome) {
        if (biome == PaleGarden.BIOME.get()) {
            return PALE;
        } else if (biome == Biomes.SWAMPLAND || biome == Biomes.ROOFED_FOREST) {
            return DARK;
        } else if (pixels.length == 0) {
            return DEFAULT;
        }
        double heat = MathHelper.clamp(biome.getDefaultTemperature(), 0.0F, 1.0F);
        double wetness = MathHelper.clamp(biome.getRainfall(), 0.0F, 1.0F) * heat;
        return pixels[(int) ((1.0D - wetness) * 255.0D) << 8 | (int) ((1.0D - heat) * 255.0D)] & 0xFFFFFF;
    }
}
