package fr.frostbreker.onetwentyone.mounts.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.SimpleLayer;
import fr.frostbreker.onetwentyone.mounts.ZombieHorse;
import net.minecraft.client.model.ModelHorse;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderAbstractHorse;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.passive.AbstractHorse;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Draws a zombie horse, whose class the game does not know, with its new skin and its armor. */
@SideOnly(Side.CLIENT)
final class ZombieHorseRenderer extends RenderAbstractHorse {
    private static final ResourceLocation SKIN = OneTwentyOneMod.id("textures/entity/horse/horse_zombie.png");

    ZombieHorseRenderer(RenderManager manager) {
        super(manager);
        ModelHorse model = new ModelHorse();
        this.addLayer(new SimpleLayer<AbstractHorse>((horse, limbSwing, limbSwingAmount, partialTick, age, headYaw, headPitch, scale) -> {
            ItemStack armor = horse instanceof ZombieHorse zombie ? zombie.getArmor() : ItemStack.EMPTY;
            String texture = armor.isEmpty() ? null : armor.getItem().getHorseArmorTexture(horse, armor);
            if (texture != null) {
                this.bindTexture(new ResourceLocation(texture));
                GlStateManager.pushMatrix();
                GlStateManager.scale(1.02F, 1.02F, 1.02F);
                GlStateManager.translate(0.0F, -0.01F, 0.0F);
                model.setModelAttributes(this.getMainModel());
                model.setLivingAnimations(horse, limbSwing, limbSwingAmount, partialTick);
                model.render(horse, limbSwing, limbSwingAmount, age, headYaw, headPitch, scale);
                GlStateManager.popMatrix();
            }
        }, true));
    }

    @Override
    protected ResourceLocation getEntityTexture(AbstractHorse horse) {
        return SKIN;
    }
}
