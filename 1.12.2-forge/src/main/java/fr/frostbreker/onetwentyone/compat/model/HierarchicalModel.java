package fr.frostbreker.onetwentyone.compat.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** A model whose parts all hang from one root. */
@SideOnly(Side.CLIENT)
public abstract class HierarchicalModel<E extends Entity> extends ModelBase {
    public abstract ModelPart root();

    /** Gives the parts their pose of this moment. */
    public abstract void setupAnim(E entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch);

    /** The size of a young one. */
    protected void shrink() {
    }

    @SuppressWarnings("unchecked")
    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale, Entity entity) {
        this.setupAnim((E) entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);
        if (this.isChild) {
            GlStateManager.pushMatrix();
            this.shrink();
            this.root().render(scale);
            GlStateManager.popMatrix();
        } else {
            this.root().render(scale);
        }
    }
}
