package fr.frostbreker.onetwentyone.water.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.water.WaterLife;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Draws the young ones with the models of the game. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, value = Side.CLIENT)
public final class WaterLifeClient {
    private WaterLifeClient() {
    }

    /** Last of all listeners: the event of a drawing that was called off has no second half. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void before(RenderLivingEvent.Pre<EntityLivingBase> event) {
        float scale = WaterLife.scale(event.getEntity());
        if (scale != 1.0F) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(event.getX(), event.getY(), event.getZ());
            GlStateManager.scale(scale, scale, scale);
            GlStateManager.translate(-event.getX(), -event.getY(), -event.getZ());
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void after(RenderLivingEvent.Post<EntityLivingBase> event) {
        if (WaterLife.scale(event.getEntity()) != 1.0F) {
            GlStateManager.popMatrix();
        }
    }
}
