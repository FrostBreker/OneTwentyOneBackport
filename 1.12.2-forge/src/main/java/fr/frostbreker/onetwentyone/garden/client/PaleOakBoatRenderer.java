package fr.frostbreker.onetwentyone.garden.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.Draw;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.client.model.ModelBoat;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderBoat;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Pale oak boat, with the chest of the chest boat drawn on top of the model of the game. */
@SideOnly(Side.CLIENT)
public class PaleOakBoatRenderer extends RenderBoat {
    private static final ResourceLocation BOAT = OneTwentyOneMod.id("textures/entity/boat/pale_oak.png");
    private static final ResourceLocation CHEST_BOAT = OneTwentyOneMod.id("textures/entity/chest_boat/pale_oak.png");

    public PaleOakBoatRenderer(RenderManager manager, boolean hasChest) {
        super(manager);
        if (hasChest) {
            this.modelBoat = new ChestBoatModel();
        }
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityBoat boat) {
        return BOAT;
    }

    private static class ChestBoatModel extends ModelBoat {
        private final ModelRenderer[] chest = {
                this.part(76, 12, 8, 12, -2.0F, -5.0F, -6.0F),
                this.part(59, 12, 4, 12, -2.0F, -9.0F, -6.0F),
                this.part(59, 2, 4, 1, -1.0F, -6.0F, -1.0F)
        };

        private ModelRenderer part(int v, int width, int height, int depth, float x, float y, float z) {
            ModelRenderer part = new ModelRenderer(this, 0, v).setTextureSize(128, 128);
            part.addBox(0.0F, 0.0F, 0.0F, width, height, depth);
            part.setRotationPoint(x, y, z);
            part.rotateAngleY = -Later.HALF_PI;
            return part;
        }

        @Override
        public void render(Entity entity, float limbSwing, float limbSwingAmount, float age, float yaw, float pitch, float scale) {
            super.render(entity, limbSwing, limbSwingAmount, age, yaw, pitch, scale);
            // The chest is in the lower half of the texture of the chest boat. ModelBoat.render leaves its quarter turn on.
            Draw.bind(CHEST_BOAT);
            for (ModelRenderer part : this.chest) {
                part.render(scale);
            }
        }
    }
}
