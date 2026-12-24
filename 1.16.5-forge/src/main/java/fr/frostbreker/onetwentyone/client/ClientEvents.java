package fr.frostbreker.onetwentyone.client;

import fr.frostbreker.onetwentyone.compat.model.EntityRenderersEvent;
import fr.frostbreker.onetwentyone.compat.model.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLConstructModEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;

/** Posts the client events that this version of Forge does not have. */
public final class ClientEvents {
    private ClientEvents() {
    }

    public static void start(IEventBus bus) {
        bus.addListener((FMLConstructModEvent event) -> event.enqueueWork(() -> {
            bus.post(new RegisterClientReloadListenersEvent());
        }));
        bus.addListener((FMLClientSetupEvent event) -> {
            bus.post(new EntityRenderersEvent.RegisterLayerDefinitions());
            bus.post(new EntityRenderersEvent.RegisterRenderers());
        });
        bus.addListener((FMLLoadCompleteEvent event) -> event.enqueueWork(() -> {
            bus.post(new EntityRenderersEvent.AddLayers());
        }));
    }
}
