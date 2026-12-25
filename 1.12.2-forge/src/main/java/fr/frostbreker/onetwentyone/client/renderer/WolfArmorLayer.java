package fr.frostbreker.onetwentyone.client.renderer;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.Draw;
import fr.frostbreker.onetwentyone.item.WolfArmorItem;
import fr.frostbreker.onetwentyone.wolf.WolfExtras;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelWolf;
import net.minecraft.client.model.TexturedQuad;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** The armor on a wolf, its dyed parts and its cracks. */
@SideOnly(Side.CLIENT)
public class WolfArmorLayer implements LayerRenderer<EntityWolf> {
    private static final ResourceLocation ARMOR = OneTwentyOneMod.id("textures/entity/wolf/wolf_armor.png");
    private static final ResourceLocation DYED = OneTwentyOneMod.id("textures/entity/wolf/wolf_armor_overlay.png");
    private static final ResourceLocation[] CRACKS = {
            null,
            OneTwentyOneMod.id("textures/entity/wolf/wolf_armor_crackiness_low.png"),
            OneTwentyOneMod.id("textures/entity/wolf/wolf_armor_crackiness_medium.png"),
            OneTwentyOneMod.id("textures/entity/wolf/wolf_armor_crackiness_high.png")
    };
    private static final float BIGGER = 0.2F;
    private final RenderLivingBase<EntityWolf> parent;
    private final ModelWolf model = new ModelWolf();

    /** The boxes of the wolf, each 0.2 pixels bigger on every side. */
    public WolfArmorLayer(RenderLivingBase<EntityWolf> parent) {
        this.parent = parent;
        for (ModelRenderer part : this.model.boxList) {
            for (int i = 0; i < part.cubeList.size(); i++) {
                ModelBox box = part.cubeList.get(i);
                TexturedQuad side = quads(box)[1];
                int u = Math.round(side.vertexPositions[1].texturePositionX * part.textureWidth);
                int v = Math.round(side.vertexPositions[1].texturePositionY * part.textureHeight - (box.posZ2 - box.posZ1));
                part.cubeList.set(i, new ModelBox(part, u, v, box.posX1, box.posY1, box.posZ1, (int) (box.posX2 - box.posX1), (int) (box.posY2 - box.posY1),
                        (int) (box.posZ2 - box.posZ1), BIGGER));
            }
        }
    }

    private static TexturedQuad[] quads(ModelBox box) {
        return ObfuscationReflectionHelper.getPrivateValue(ModelBox.class, box, "field_78254_i");
    }

    @Override
    public void doRenderLayer(EntityWolf wolf, float limbSwing, float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch, float scale) {
        ItemStack armor = WolfExtras.armor(wolf);
        if (!(armor.getItem() instanceof WolfArmorItem)) {
            return;
        }
        this.model.setModelAttributes(this.parent.getMainModel());
        this.model.setLivingAnimations(wolf, limbSwing, limbSwingAmount, partialTick);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.draw(ARMOR, wolf, limbSwing, limbSwingAmount, age, headYaw, headPitch, scale);
        if (WolfArmorItem.hasColor(armor)) {
            Draw.color(WolfArmorItem.getColor(armor));
            this.draw(DYED, wolf, limbSwing, limbSwingAmount, age, headYaw, headPitch, scale);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        }
        ResourceLocation cracks = CRACKS[WolfExtras.cracks(armor)];
        if (cracks != null) {
            Draw.translucent(() -> this.draw(cracks, wolf, limbSwing, limbSwingAmount, age, headYaw, headPitch, scale));
        }
    }

    private void draw(ResourceLocation texture, EntityWolf wolf, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale) {
        this.parent.bindTexture(texture);
        this.model.render(wolf, limbSwing, limbSwingAmount, age, headYaw, headPitch, scale);
    }

    @Override
    public boolean shouldCombineTextures() {
        return false;
    }
}
