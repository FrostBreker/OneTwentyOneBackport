package fr.frostbreker.onetwentyone.spring.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.compat.Cliffs;
import fr.frostbreker.onetwentyone.compat.model.EntityRenderersEvent;
import fr.frostbreker.onetwentyone.compat.model.RegisterClientReloadListenersEvent;
import fr.frostbreker.onetwentyone.garden.client.FallingLeavesParticle;
import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.spring.SpringToLife;
import fr.frostbreker.onetwentyone.util.J8;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.SheepRenderer;
import net.minecraft.entity.EntityType;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GrassColors;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeColors;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.client.event.ParticleFactoryRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Random;
import java.util.Set;

@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class SpringClient {
    private static final float LEAF_CHANCE = 0.01F;
    private static final int AZALEA_LEAF = 0x70922D;
    private static final Set<Block> TINTED = J8.setOf(Blocks.OAK_LEAVES, Blocks.SPRUCE_LEAVES, Blocks.BIRCH_LEAVES, Blocks.JUNGLE_LEAVES, Blocks.ACACIA_LEAVES,
            Blocks.DARK_OAK_LEAVES);

    private SpringClient() {
    }

    /** Lets a leaf fall from a tree of the game now and then. The three speeds of the particle are its color. */
    public static void dropLeaf(BlockState leaves, World level, BlockPos pos, Random random) {
        boolean azalea = leaves.is(Cliffs.block("azalea_leaves")) || leaves.is(Cliffs.block("flowering_azalea_leaves"));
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
    public static void onParticles(ParticleFactoryRegisterEvent event) {
        Minecraft.getInstance().particleEngine.register(ModParticles.FIREFLY.get(), sprites -> (type, level, x, y, z, xd, yd, zd) -> new FireflyParticle(level, x, y, z, yd, sprites));
        Minecraft.getInstance().particleEngine.register(ModParticles.TINTED_LEAVES.get(), sprites -> (type, level, x, y, z, red, green, blue) -> {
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
    public static void onBlockColors(ColorHandlerEvent.Block event) {
        event.getBlockColors().register((state, level, pos, tint) -> level != null && pos != null ? BiomeColors.getAverageGrassColor(level, pos) : GrassColors.get(0.5D, 1.0D),
                SpringToLife.BUSH.get());
        event.getBlockColors().register((state, level, pos, tint) -> tint == 0 ? -1 : level != null && pos != null ? BiomeColors.getAverageGrassColor(level, pos)
                : GrassColors.get(0.5D, 1.0D), SpringToLife.WILDFLOWERS.get());
        event.getBlockColors().register((state, level, pos, tint) -> DryFoliage.get(level, pos), SpringToLife.LEAF_LITTER.get());
    }

    @SubscribeEvent
    public static void onItemColors(ColorHandlerEvent.Item event) {
        event.getItemColors().register((stack, tint) -> GrassColors.get(0.5D, 1.0D), SpringToLife.BUSH.get());
    }
}
