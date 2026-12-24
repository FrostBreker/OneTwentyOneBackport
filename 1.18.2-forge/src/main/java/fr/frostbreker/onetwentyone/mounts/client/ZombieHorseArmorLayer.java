package fr.frostbreker.onetwentyone.mounts.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.item.DyeableHorseArmorItem;
import net.minecraft.world.item.HorseArmorItem;
import net.minecraft.world.item.ItemStack;

/** The horse armor on a horse that is not a {@link net.minecraft.world.entity.animal.horse.Horse}. */
public class ZombieHorseArmorLayer extends RenderLayer<AbstractHorse, HorseModel<AbstractHorse>> {
    private final HorseModel<AbstractHorse> model;

    public ZombieHorseArmorLayer(RenderLayerParent<AbstractHorse, HorseModel<AbstractHorse>> parent, EntityModelSet models) {
        super(parent);
        this.model = new HorseModel<>(models.bakeLayer(ModelLayers.HORSE_ARMOR));
    }

    @Override
    public void render(PoseStack stack, MultiBufferSource buffers, int light, AbstractHorse horse, float walk, float speed, float partialTick, float age, float yaw, float pitch) {
        ItemStack armor = horse.getItemBySlot(EquipmentSlot.CHEST);
        if (armor.getItem() instanceof HorseArmorItem item) {
            this.getParentModel().copyPropertiesTo(this.model);
            this.model.prepareMobModel(horse, walk, speed, partialTick);
            this.model.setupAnim(horse, walk, speed, age, yaw, pitch);
            int color = item instanceof DyeableHorseArmorItem dyed ? dyed.getColor(armor) : 0xFFFFFF;
            this.model.renderToBuffer(stack, buffers.getBuffer(RenderType.entityCutoutNoCull(item.getTexture())), light, OverlayTexture.NO_OVERLAY,
                    (color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F, 1.0F);
        }
    }
}
