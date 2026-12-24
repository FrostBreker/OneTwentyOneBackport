package fr.frostbreker.onetwentyone.compat.model;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.event.lifecycle.IModBusEvent;

import java.util.function.Supplier;

/** The events of later versions that collect the models and the renderers. The mod posts them itself. */
public class EntityRenderersEvent extends Event implements IModBusEvent {
    /** The layers of the models. */
    public static class RegisterLayerDefinitions extends EntityRenderersEvent {
        public void registerLayerDefinition(ModelLayerLocation location, Supplier<LayerDefinition> layer) {
            EntityModelSet.INSTANCE.add(location, layer);
        }
    }

    /** The renderers. */
    public static class RegisterRenderers extends EntityRenderersEvent {
        public <T extends Entity> void registerEntityRenderer(EntityType<? extends T> type, EntityRendererProvider<T> renderer) {
            RenderingRegistry.registerEntityRenderingHandler((EntityType<T>) type, manager -> renderer.create(new EntityRendererProvider.Context(manager)));
        }

        public <T extends TileEntity> void registerBlockEntityRenderer(TileEntityType<? extends T> type, BlockEntityRendererProvider<T> renderer) {
            ClientRegistry.bindTileEntityRenderer((TileEntityType<T>) type, dispatcher -> renderer.create(new BlockEntityRendererProvider.Context(dispatcher)));
        }
    }

    /** The renderers of the game exist and can take more layers. */
    public static class AddLayers extends EntityRenderersEvent {
        public EntityRenderer<?> getRenderer(EntityType<?> type) {
            return Minecraft.getInstance().getEntityRenderDispatcher().renderers.get(type);
        }

        public EntityModelSet getEntityModels() {
            return EntityModelSet.INSTANCE;
        }
    }
}
