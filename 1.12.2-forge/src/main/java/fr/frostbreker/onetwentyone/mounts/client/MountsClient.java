package fr.frostbreker.onetwentyone.mounts.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.mounts.CamelHusk;
import fr.frostbreker.onetwentyone.mounts.Parched;
import fr.frostbreker.onetwentyone.mounts.ZombieHorse;
import fr.frostbreker.onetwentyone.mounts.nautilus.AbstractNautilus;
import fr.frostbreker.onetwentyone.mounts.nautilus.Nautilus;
import fr.frostbreker.onetwentyone.mounts.nautilus.ZombieNautilus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderSkeleton;
import net.minecraft.client.renderer.entity.layers.LayerCustomHead;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.AbstractSkeleton;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

import javax.annotation.Nullable;

/** The client side of {@link MountsOfMayhem}. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, value = Side.CLIENT)
public final class MountsClient {
    private static @Nullable Entity last;

    private MountsClient() {
    }

    public static void preInit() {
        RenderingRegistry.registerEntityRenderingHandler(CamelHusk.class, CamelHuskRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(Parched.class, ParchedRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(Nautilus.class, NautilusRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ZombieNautilus.class, NautilusRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ZombieHorse.class, ZombieHorseRenderer::new);
    }

    private static final class CamelHuskRenderer extends RenderLiving<CamelHusk> {
        private static final ResourceLocation TEXTURE = OneTwentyOneMod.id("textures/entity/camel/camel_husk.png");

        private CamelHuskRenderer(RenderManager manager) {
            super(manager, new CamelModel(CamelModel.createBodyLayer().bakeRoot()), 0.7F);
        }

        @Override
        protected ResourceLocation getEntityTexture(CamelHusk camel) {
            return TEXTURE;
        }
    }

    private static final class ParchedRenderer extends RenderSkeleton {
        private static final ResourceLocation TEXTURE = OneTwentyOneMod.id("textures/entity/skeleton/parched.png");

        private ParchedRenderer(RenderManager manager) {
            super(manager);
            ModelBiped model = new ParchedModel();
            this.mainModel = model;
            // The layer of the game holds the head of the model that it was made with.
            this.layerRenderers.removeIf(layer -> (Object) layer instanceof LayerCustomHead);
            this.addLayer(new LayerCustomHead(model.bipedHead));
        }

        @Override
        protected ResourceLocation getEntityTexture(AbstractSkeleton skeleton) {
            return TEXTURE;
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        EntityPlayerSP player = Minecraft.getMinecraft().player;
        if (event.phase == TickEvent.Phase.END) {
            Entity vehicle = player == null ? null : player.getRidingEntity();
            if (vehicle != last && vehicle instanceof AbstractNautilus nautilus) {
                Minecraft.getMinecraft().getSoundHandler().playSound(new NautilusRidingSound(player, nautilus));
            }
            last = vehicle;
        }
    }
}
