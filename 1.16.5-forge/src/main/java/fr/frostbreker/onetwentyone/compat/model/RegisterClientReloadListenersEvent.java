package fr.frostbreker.onetwentyone.compat.model;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.IFutureReloadListener;
import net.minecraft.resources.IReloadableResourceManager;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.event.lifecycle.IModBusEvent;

/** Collects what is read again with the resources. The mod posts it when it is made, before the first reading. */
public class RegisterClientReloadListenersEvent extends Event implements IModBusEvent {
    public void registerReloadListener(IFutureReloadListener listener) {
        ((IReloadableResourceManager) Minecraft.getInstance().getResourceManager()).registerReloadListener(listener);
    }
}
