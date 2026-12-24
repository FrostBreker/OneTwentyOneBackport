package fr.frostbreker.onetwentyone.compat.model;

import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.tileentity.TileEntity;

/** Makes the renderer of a kind of block entity. */
@FunctionalInterface
public interface BlockEntityRendererProvider<T extends TileEntity> {
    TileEntityRenderer<T> create(Context context);

    /** What a renderer gets when it is made. */
    final class Context {
        private final TileEntityRendererDispatcher dispatcher;

        public Context(TileEntityRendererDispatcher dispatcher) {
            this.dispatcher = dispatcher;
        }

        public TileEntityRendererDispatcher getBlockEntityRenderDispatcher() {
            return this.dispatcher;
        }

        public EntityModelSet getModelSet() {
            return EntityModelSet.INSTANCE;
        }

        public ModelPart bakeLayer(ModelLayerLocation location) {
            return EntityModelSet.INSTANCE.bakeLayer(location);
        }
    }
}
