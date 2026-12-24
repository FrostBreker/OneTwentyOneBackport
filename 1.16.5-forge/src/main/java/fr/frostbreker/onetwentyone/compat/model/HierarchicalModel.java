package fr.frostbreker.onetwentyone.compat.model;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import java.util.function.Function;

/** A model whose parts all hang from one root. */
public abstract class HierarchicalModel<E extends Entity> extends EntityModel<E> {
    protected HierarchicalModel() {
        this(RenderType::entityCutoutNoCull);
    }

    protected HierarchicalModel(Function<ResourceLocation, RenderType> type) {
        super(type);
    }

    @Override
    public void renderToBuffer(MatrixStack stack, IVertexBuilder buffer, int light, int overlay, float red, float green, float blue, float alpha) {
        this.root().render(stack, buffer, light, overlay, red, green, blue, alpha);
    }

    public abstract ModelPart root();
}
