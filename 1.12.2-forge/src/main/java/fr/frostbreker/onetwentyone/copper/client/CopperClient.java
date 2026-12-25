package fr.frostbreker.onetwentyone.copper.client;

import fr.frostbreker.onetwentyone.copper.CopperAge;
import fr.frostbreker.onetwentyone.copper.CopperChestBlockEntity;
import fr.frostbreker.onetwentyone.copper.CopperGolem;
import fr.frostbreker.onetwentyone.copper.CopperStatueBlockEntity;
import fr.frostbreker.onetwentyone.copper.ShelfBlockEntity;
import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
import net.minecraft.item.Item;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class CopperClient {
    private CopperClient() {
    }

    public static void preInit() {
        MinecraftForge.EVENT_BUS.register(EndFlash.class);
        RenderingRegistry.registerEntityRenderingHandler(CopperGolem.class, CopperGolemRenderer::new);
    }

    public static void init() {
        CopperChestRenderer chests = new CopperChestRenderer();
        StatueRenderer statues = new StatueRenderer();
        ClientRegistry.bindTileEntitySpecialRenderer(CopperChestBlockEntity.class, chests);
        ClientRegistry.bindTileEntitySpecialRenderer(CopperStatueBlockEntity.class, statues);
        ClientRegistry.bindTileEntitySpecialRenderer(ShelfBlockEntity.class, new ShelfRenderer());
        TileEntityItemStackRenderer items = new CopperItemRenderer(chests, statues);
        CopperAge.CHESTS.all().forEach(block -> Item.getItemFromBlock(block).setTileEntityItemStackRenderer(items));
        CopperAge.STATUES.all().forEach(block -> Item.getItemFromBlock(block).setTileEntityItemStackRenderer(items));
    }
}
