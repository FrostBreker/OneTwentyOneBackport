package fr.frostbreker.onetwentyone.spring.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.garden.client.FallingLeavesParticle;
import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.spring.SpringToLife;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.entity.SheepRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Set;

@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class SpringClient {
    private static final float LEAF_CHANCE = 0.01F;
    private static final int AZALEA_LEAF = 0x70922D;
    private static final Set<Block> TINTED = Set.of(Blocks.OAK_LEAVES, Blocks.SPRUCE_LEAVES, Blocks.BIRCH_LEAVES, Blocks.JUNGLE_LEAVES, Blocks.ACACIA_LEAVES,
            Blocks.DARK_OAK_LEAVES, Blocks.MANGROVE_LEAVES);

    private SpringClient() {
    }

    /** Lets a leaf fall from a tree of the game now and then. The three speeds of the particle are its color. */
    public static void dropLeaf(BlockState leaves, Level level, BlockPos pos, RandomSource random) {
        boolean azalea = leaves.is(Blocks.AZALEA_LEAVES) || leaves.is(Blocks.FLOWERING_AZALEA_LEAVES);
        if (!azalea && !TINTED.contains(leaves.getBlock()) || random.nextFloat() >= LEAF_CHANCE
                || Block.isFaceFull(level.getBlockState(pos.below()).getCollisionShape(level, pos.below()), Direction.UP)) {
            return;
        }
        int color = azalea ? AZALEA_LEAF : Minecraft.getInstance().getBlockColors().getColor(leaves, level, pos, 0);
        level.addParticle(ModParticles.TINTED_LEAVES.get(), pos.getX() + random.nextDouble(), pos.getY() - 0.05D, pos.getZ() + random.nextDouble(),
                (color >> 16 & 255) / 255.0D, (color >> 8 & 255) / 255.0D, (color & 255) / 255.0D);
    }

    @SubscribeEvent
    public static void onLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(FarmModels.COLD_PIG, FarmModels::coldPig);
        event.registerLayerDefinition(FarmModels.COW, FarmModels::cow);
        event.registerLayerDefinition(FarmModels.WARM_COW, FarmModels::warmCow);
        event.registerLayerDefinition(FarmModels.COLD_COW, FarmModels::coldCow);
        event.registerLayerDefinition(FarmModels.COLD_CHICKEN, FarmModels::coldChicken);
    }

    @SubscribeEvent
    public static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(EntityType.PIG, FarmRenderers.PigOfClimate::new);
        event.registerEntityRenderer(EntityType.COW, FarmRenderers.CowOfClimate::new);
        event.registerEntityRenderer(EntityType.MOOSHROOM, FarmRenderers.Mooshroom::new);
        event.registerEntityRenderer(EntityType.CHICKEN, FarmRenderers.ChickenOfClimate::new);
    }

    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        if (event.getRenderer(EntityType.SHEEP) instanceof SheepRenderer sheep) {
            sheep.addLayer(new WoolUndercoatLayer(sheep, event.getEntityModels()));
        }
    }

    @SubscribeEvent
    public static void onParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.FIREFLY.get(), sprites -> (type, level, x, y, z, xd, yd, zd) -> new FireflyParticle(level, x, y, z, yd, sprites));
        event.registerSpriteSet(ModParticles.TINTED_LEAVES.get(), sprites -> (type, level, x, y, z, red, green, blue) -> {
            FallingLeavesParticle leaf = new FallingLeavesParticle(level, x, y, z, sprites);
            leaf.setColor((float) red, (float) green, (float) blue);
            return leaf;
        });
    }

    @SubscribeEvent
    public static void onReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new DryFoliage());
    }

    @SubscribeEvent
    public static void onColorResolvers(RegisterColorHandlersEvent.ColorResolvers event) {
        event.register(DryFoliage.RESOLVER);
    }

    @SubscribeEvent
    public static void onBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tint) -> level != null && pos != null ? BiomeColors.getAverageGrassColor(level, pos) : GrassColor.getDefaultColor(),
                SpringToLife.BUSH.get());
        event.register((state, level, pos, tint) -> tint == 0 ? -1 : level != null && pos != null ? BiomeColors.getAverageGrassColor(level, pos)
                : GrassColor.getDefaultColor(), SpringToLife.WILDFLOWERS.get());
        event.register((state, level, pos, tint) -> DryFoliage.get(level, pos), SpringToLife.LEAF_LITTER.get());
    }

    @SubscribeEvent
    public static void onItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tint) -> GrassColor.get(0.5D, 1.0D), SpringToLife.BUSH.get());
    }
}
