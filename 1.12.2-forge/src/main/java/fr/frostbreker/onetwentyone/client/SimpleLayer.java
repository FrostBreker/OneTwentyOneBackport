package fr.frostbreker.onetwentyone.client;

import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** A layer over the model of a living thing. */
@SideOnly(Side.CLIENT)
public final class SimpleLayer<T extends EntityLivingBase> implements LayerRenderer<T> {
    /** Draws the layer with the values that the game gives to a model. */
    @FunctionalInterface
    public interface Drawing<T> {
        void draw(T entity, float limbSwing, float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch, float scale);
    }

    private final Drawing<T> drawing;
    private final boolean red;

    public SimpleLayer(Drawing<T> drawing) {
        this(drawing, false);
    }

    /** @param red whether the layer turns red with the one that is hurt */
    public SimpleLayer(Drawing<T> drawing, boolean red) {
        this.drawing = drawing;
        this.red = red;
    }

    @Override
    public void doRenderLayer(T entity, float limbSwing, float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch, float scale) {
        this.drawing.draw(entity, limbSwing, limbSwingAmount, partialTick, age, headYaw, headPitch, scale);
    }

    @Override
    public boolean shouldCombineTextures() {
        return this.red;
    }
}
