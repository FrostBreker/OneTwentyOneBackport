package fr.frostbreker.onetwentyone.client;

import fr.frostbreker.onetwentyone.client.particle.ParticleSprites;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.item.WolfArmorItem;
import fr.frostbreker.onetwentyone.mounts.client.HeldSpearModel;
import fr.frostbreker.onetwentyone.mounts.spear.SpearItem;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Sprites, colors and models that the client asks for while it loads. */
@SideOnly(Side.CLIENT)
public final class ClientEvents {
    private ClientEvents() {
    }

    @SubscribeEvent
    public static void onStitch(TextureStitchEvent.Pre event) {
        ParticleSprites.stitch(event.getMap());
    }

    @SubscribeEvent
    public static void onItemColors(ColorHandlerEvent.Item event) {
        event.getItemColors().registerItemColorHandler((stack, tint) -> tint > 0 && WolfArmorItem.hasColor(stack) ? WolfArmorItem.getColor(stack) : -1, ModItems.WOLF_ARMOR.get());
    }

    /** A spear has two models: a flat one and a long one for the hands. */
    @SubscribeEvent
    public static void onBake(ModelBakeEvent event) {
        for (Item item : ForgeRegistries.ITEMS) {
            if (item instanceof SpearItem) {
                ModelResourceLocation flat = new ModelResourceLocation(item.getRegistryName(), "inventory");
                IBakedModel held = event.getModelRegistry().getObject(new ModelResourceLocation(item.getRegistryName() + "_in_hand", "inventory"));
                IBakedModel usual = event.getModelRegistry().getObject(flat);
                if (usual != null && held != null) {
                    event.getModelRegistry().putObject(flat, new HeldSpearModel(usual, held));
                }
            }
        }
    }
}
