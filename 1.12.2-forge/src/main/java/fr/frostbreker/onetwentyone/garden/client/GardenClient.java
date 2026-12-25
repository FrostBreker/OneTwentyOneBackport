package fr.frostbreker.onetwentyone.garden.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.J8;
import fr.frostbreker.onetwentyone.common.compat.RegistryObject;
import fr.frostbreker.onetwentyone.garden.Creaking;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import fr.frostbreker.onetwentyone.garden.PaleOakBoat;
import fr.frostbreker.onetwentyone.garden.PaleOakChestBoat;
import fr.frostbreker.onetwentyone.garden.sign.HangingSignBlockEntity;
import fr.frostbreker.onetwentyone.garden.sign.PaleOakSignBlock;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import fr.frostbreker.onetwentyone.network.OpenBoatPacket;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.statemap.StateMapperBase;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, value = Side.CLIENT)
public final class GardenClient {
    private static final int FOG_COLOR = 8484720;
    private static final int FOG_REACH = 8;

    private GardenClient() {
    }

    public static void preInit() {
        RenderingRegistry.registerEntityRenderingHandler(Creaking.class, CreakingRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(PaleOakBoat.class, manager -> new PaleOakBoatRenderer(manager, false));
        RenderingRegistry.registerEntityRenderingHandler(PaleOakChestBoat.class, manager -> new PaleOakBoatRenderer(manager, true));
        ClientRegistry.bindTileEntitySpecialRenderer(PaleOakSignBlock.SignTile.class, sign());
        ClientRegistry.bindTileEntitySpecialRenderer(HangingSignBlockEntity.class, sign());
    }

    @SuppressWarnings("unchecked")
    private static <T extends TileEntitySign> TileEntitySpecialRenderer<T> sign() {
        return (TileEntitySpecialRenderer<T>) new PaleSignRenderer();
    }

    /** The signs have no model. */
    @SubscribeEvent
    public static void onModels(ModelRegistryEvent event) {
        StateMapperBase nothing = new StateMapperBase() {
            @Override
            protected ModelResourceLocation getModelResourceLocation(IBlockState state) {
                return new ModelResourceLocation("minecraft:sign", "normal");
            }
        };
        for (RegistryObject<Block> sign : J8.listOf(PaleGarden.PALE_OAK_SIGN, PaleGarden.PALE_OAK_WALL_SIGN, PaleGarden.PALE_OAK_HANGING_SIGN, PaleGarden.PALE_OAK_WALL_HANGING_SIGN)) {
            ModelLoader.setCustomStateMapper(sign.get(), nothing);
        }
    }

    /** No music in the pale garden. */
    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (event.phase == TickEvent.Phase.START && minecraft.world != null && minecraft.player != null && minecraft.player.ticksExisted % 20 == 0
                && isPale(minecraft.world, new BlockPos(minecraft.player))) {
            minecraft.getSoundHandler().stop("", SoundCategory.MUSIC);
        }
    }

    private static boolean isPale(World level, BlockPos pos) {
        return level.getBiome(pos) == PaleGarden.BIOME.get();
    }

    /** The gray fog comes little by little at the edge of the biome. */
    @SubscribeEvent
    public static void onFog(EntityViewRenderEvent.FogColors event) {
        World level = event.getEntity().world;
        BlockPos pos = new BlockPos(event.getEntity());
        if (!level.provider.isSurfaceWorld() || event.getState().getMaterial().isLiquid()) {
            return;
        }
        int pale = 0;
        int all = 0;
        for (int x = -FOG_REACH; x <= FOG_REACH; x += 4) {
            for (int z = -FOG_REACH; z <= FOG_REACH; z += 4) {
                all++;
                pale += isPale(level, pos.add(x, 0, z)) ? 1 : 0;
            }
        }
        if (pale > 0) {
            float share = (float) pale / all;
            Vec3d usual = level.provider.getFogColor(level.getCelestialAngle((float) event.getRenderPartialTicks()), (float) event.getRenderPartialTicks());
            float light = (float) MathHelper.clamp(usual.z / 0.9999D, 0.0D, 1.0D);
            event.setRed(C.lerp(share, event.getRed(), (FOG_COLOR >> 16 & 255) / 255.0F * light));
            event.setGreen(C.lerp(share, event.getGreen(), (FOG_COLOR >> 8 & 255) / 255.0F * light));
            event.setBlue(C.lerp(share, event.getBlue(), (FOG_COLOR & 255) / 255.0F * light));
        }
    }

    /** The inventory key opens the chest of the boat. */
    @SubscribeEvent
    public static void onInventory(GuiOpenEvent event) {
        EntityPlayer player = Minecraft.getMinecraft().player;
        if (event.getGui() instanceof GuiInventory && player != null && player.getRidingEntity() instanceof PaleOakChestBoat) {
            event.setCanceled(true);
            ModNetwork.sendToServer(new OpenBoatPacket());
        }
    }
}
