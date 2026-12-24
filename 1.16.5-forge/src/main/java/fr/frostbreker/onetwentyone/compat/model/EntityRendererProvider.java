package fr.frostbreker.onetwentyone.compat.model;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.entity.Entity;

/** Makes the renderer of a kind of entity. */
@FunctionalInterface
public interface EntityRendererProvider<T extends Entity> {
    EntityRenderer<T> create(Context context);

    /** What a renderer gets when it is made. */
    final class Context {
        private final EntityRendererManager manager;

        public Context(EntityRendererManager manager) {
            this.manager = manager;
        }

        public EntityRendererManager getEntityRenderDispatcher() {
            return this.manager;
        }

        public ItemRenderer getItemRenderer() {
            return Minecraft.getInstance().getItemRenderer();
        }

        public FontRenderer getFont() {
            return Minecraft.getInstance().font;
        }

        public EntityModelSet getModelSet() {
            return EntityModelSet.INSTANCE;
        }

        public ModelPart bakeLayer(ModelLayerLocation location) {
            return EntityModelSet.INSTANCE.bakeLayer(location);
        }
    }
}
