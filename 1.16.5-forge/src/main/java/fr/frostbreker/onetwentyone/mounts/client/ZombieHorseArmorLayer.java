package fr.frostbreker.onetwentyone.mounts.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwentyone.compat.model.EntityModelSet;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.IEntityRenderer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.entity.model.HorseModel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.entity.passive.horse.AbstractHorseEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.DyeableHorseArmorItem;
import net.minecraft.item.HorseArmorItem;
import net.minecraft.item.ItemStack;

/** The horse armor on a horse that is not a {@link net.minecraft.entity.passive.horse.HorseEntity}. */
public class ZombieHorseArmorLayer extends LayerRenderer<AbstractHorseEntity, HorseModel<AbstractHorseEntity>> {
    private final HorseModel<AbstractHorseEntity> model;

    public ZombieHorseArmorLayer(IEntityRenderer<AbstractHorseEntity, HorseModel<AbstractHorseEntity>> parent, EntityModelSet models) {
        super(parent);
        this.model = new HorseModel<>(0.1F);
    }

    @Override
    public void render(MatrixStack stack, IRenderTypeBuffer buffers, int light, AbstractHorseEntity horse, float walk, float speed, float partialTick, float age, float yaw, float pitch) {
        ItemStack armor = horse.getItemBySlot(EquipmentSlotType.CHEST);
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
