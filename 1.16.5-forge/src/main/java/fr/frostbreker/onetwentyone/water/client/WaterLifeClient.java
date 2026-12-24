package fr.frostbreker.onetwentyone.water.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.water.WaterLife;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Draws the small and the large ones with the models of the game. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, value = Dist.CLIENT)
public final class WaterLifeClient {
    private static final float YOUNG_MODEL = 0.5F;

    private WaterLifeClient() {
    }

    private static float scale(LivingEntity entity) {
        if (entity instanceof WaterLife.Sized salmon) {
            return WaterLife.salmonScale(salmon.onetwentyone$getSize());
        }
        return entity instanceof WaterMobEntity animal && WaterLife.canBeYoung(animal) && animal.isBaby() ? YOUNG_MODEL : 1.0F;
    }

    /** Last of all listeners: the event of a drawing that was called off has no second half. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void before(RenderLivingEvent.Pre<?, ?> event) {
        float scale = scale(event.getEntity());
        if (scale != 1.0F) {
            event.getMatrixStack().pushPose();
            event.getMatrixStack().scale(scale, scale, scale);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void after(RenderLivingEvent.Post<?, ?> event) {
        if (scale(event.getEntity()) != 1.0F) {
            event.getMatrixStack().popPose();
        }
    }
}
