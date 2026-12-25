package fr.frostbreker.onetwentyone.wolf.client;

import fr.frostbreker.onetwentyone.client.renderer.WolfArmorLayer;
import fr.frostbreker.onetwentyone.wolf.WolfExtras;
import fr.frostbreker.onetwentyone.wolf.WolfVariant;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderWolf;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** The wolf with its coat, its armor and the tail of a wolf that has 40 health points. */
@SideOnly(Side.CLIENT)
public class WolfCoatRenderer extends RenderWolf {
    public WolfCoatRenderer(RenderManager manager) {
        super(manager);
        this.addLayer(new WolfArmorLayer(this));
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityWolf wolf) {
        WolfVariant variant = WolfExtras.variant(wolf);
        return variant == WolfVariant.PALE ? super.getEntityTexture(wolf) : variant.texture(wolf.isTamed(), wolf.isAngry());
    }

    @Override
    protected float handleRotationFloat(EntityWolf wolf, float partialTick) {
        if (wolf.isAngry() || !wolf.isTamed()) {
            return super.handleRotationFloat(wolf, partialTick);
        }
        float lost = (wolf.getMaxHealth() - wolf.getHealth()) / wolf.getMaxHealth();
        return (0.55F - lost * 0.4F) * (float) Math.PI;
    }
}
