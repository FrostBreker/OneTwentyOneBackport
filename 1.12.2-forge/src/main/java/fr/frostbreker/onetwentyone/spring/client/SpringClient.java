package fr.frostbreker.onetwentyone.spring.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.compat.Cliffs;
import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.spring.ClimateEgg;
import fr.frostbreker.onetwentyone.spring.DesertSounds;
import fr.frostbreker.onetwentyone.spring.SpringToLife;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderSheep;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ColorizerGrass;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeColorHelper;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

import javax.annotation.Nullable;
import java.util.Random;

/** The client side of {@link SpringToLife}. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, value = Side.CLIENT)
public final class SpringClient {
    private static final float LEAF_CHANCE = 0.01F;
    private static final int AZALEA_LEAF = 0x70922D;

    private SpringClient() {
    }

    public static void preInit() {
        RenderingRegistry.registerEntityRenderingHandler(EntityPig.class, FarmRenderers.PigOfClimate::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityCow.class, FarmRenderers.CowOfClimate::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityMooshroom.class, FarmRenderers.Mooshroom::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityChicken.class, FarmRenderers.ChickenOfClimate::new);
        RenderingRegistry.registerEntityRenderingHandler(ClimateEgg.class, manager -> new RenderSnowball<ClimateEgg>(manager, Items.EGG, Minecraft.getMinecraft().getRenderItem()) {
            @Override
            public ItemStack getStackToRender(ClimateEgg egg) {
                return egg.getItem();
            }
        });
    }

    public static void init() {
        Minecraft minecraft = Minecraft.getMinecraft();
        ((IReloadableResourceManager) minecraft.getResourceManager()).registerReloadListener(new DryFoliage());
        if ((Object) minecraft.getRenderManager().entityRenderMap.get(EntitySheep.class) instanceof RenderSheep sheep) {
            sheep.addLayer(new WoolUndercoatLayer(sheep));
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        Minecraft minecraft = Minecraft.getMinecraft();
        Entity viewer = minecraft.getRenderViewEntity();
        if (event.phase == TickEvent.Phase.END && minecraft.world != null && viewer != null && !minecraft.isGamePaused()) {
            DesertSounds.tick(minecraft.world, viewer);
        }
    }

    /** Lets a leaf fall from a tree of the game now and then. The three speeds of the particle are its color. */
    public static void dropLeaf(IBlockState leaves, World level, BlockPos pos, Random random) {
        if (random.nextFloat() >= LEAF_CHANCE) {
            return;
        }
        boolean azalea = C.is(leaves, Cliffs.block("azalea_leaves")) || C.is(leaves, Cliffs.block("flowering_azalea_leaves"));
        boolean usual = leaves.getBlock() == Blocks.LEAVES || leaves.getBlock() == Blocks.LEAVES2;
        if (!azalea && !usual || C.isFaceSturdy(level.getBlockState(pos.down()), level, pos.down(), EnumFacing.UP)) {
            return;
        }
        int color = azalea ? AZALEA_LEAF : Minecraft.getMinecraft().getBlockColors().colorMultiplier(leaves, level, pos, 0);
        C.addParticle(level, ModParticles.TINTED_LEAVES.get(), pos.getX() + random.nextDouble(), pos.getY() - 0.05D, pos.getZ() + random.nextDouble(),
                (color >> 16 & 255) / 255.0D, (color >> 8 & 255) / 255.0D, (color & 255) / 255.0D);
    }

    @SubscribeEvent
    public static void onBlockColors(ColorHandlerEvent.Block event) {
        event.getBlockColors().registerBlockColorHandler((state, level, pos, tint) -> grass(level, pos), SpringToLife.BUSH.get());
        event.getBlockColors().registerBlockColorHandler((state, level, pos, tint) -> tint == 0 ? -1 : grass(level, pos), SpringToLife.WILDFLOWERS.get());
        event.getBlockColors().registerBlockColorHandler((state, level, pos, tint) -> DryFoliage.get(level, pos), SpringToLife.LEAF_LITTER.get());
    }

    private static int grass(@Nullable IBlockAccess level, @Nullable BlockPos pos) {
        return level != null && pos != null ? BiomeColorHelper.getGrassColorAtPos(level, pos) : ColorizerGrass.getGrassColor(0.5D, 1.0D);
    }

    @SubscribeEvent
    public static void onItemColors(ColorHandlerEvent.Item event) {
        event.getItemColors().registerItemColorHandler((stack, tint) -> ColorizerGrass.getGrassColor(0.5D, 1.0D), SpringToLife.BUSH.get());
    }
}
