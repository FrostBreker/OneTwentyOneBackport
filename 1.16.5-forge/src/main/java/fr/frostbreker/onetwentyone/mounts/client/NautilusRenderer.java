package fr.frostbreker.onetwentyone.mounts.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.compat.model.EntityRendererProvider;
import fr.frostbreker.onetwentyone.compat.model.ModelPart;
import fr.frostbreker.onetwentyone.mounts.nautilus.AbstractNautilus;
import fr.frostbreker.onetwentyone.mounts.nautilus.NautilusArmorItem;
import fr.frostbreker.onetwentyone.mounts.nautilus.ZombieNautilus;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ResourceLocation;

/** Draws both nautiluses with their armor and their saddle. */
public class NautilusRenderer<T extends AbstractNautilus> extends MobRenderer<T, NautilusModel<T>> {
    private static final ResourceLocation LIVING = texture("nautilus/nautilus");
    private static final ResourceLocation BABY = texture("nautilus/nautilus_baby");
    private static final ResourceLocation ZOMBIE = texture("nautilus/zombie_nautilus");
    private static final ResourceLocation CORAL = texture("nautilus/zombie_nautilus_coral");
    private static final ResourceLocation SADDLE = texture("equipment/nautilus_saddle/saddle");

    private final NautilusModel<T> adult;
    private final NautilusModel<T> baby;
    private final NautilusModel<T> warm;

    public NautilusRenderer(EntityRendererProvider.Context context) {
        super(context.getEntityRenderDispatcher(), new NautilusModel<>(context.bakeLayer(NautilusModel.ADULT)), 0.7F);
        this.adult = this.model;
        this.baby = new NautilusModel<>(context.bakeLayer(NautilusModel.BABY));
        this.warm = new NautilusModel<>(context.bakeLayer(NautilusModel.CORAL));
        this.addLayer(new Worn(context.bakeLayer(NautilusModel.ARMOR), context.bakeLayer(NautilusModel.SADDLE)));
    }

    private static ResourceLocation texture(String name) {
        return OneTwentyOneMod.id("textures/entity/" + name + ".png");
    }

    @Override
    public void render(T nautilus, float yaw, float partialTick, MatrixStack stack, IRenderTypeBuffer buffers, int light) {
        this.model = nautilus.isBaby() ? this.baby : nautilus instanceof ZombieNautilus zombie && zombie.isWarm() ? this.warm : this.adult;
        super.render(nautilus, yaw, partialTick, stack, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(T nautilus) {
        if (nautilus instanceof ZombieNautilus zombie) {
            return zombie.isWarm() ? CORAL : ZOMBIE;
        }
        return nautilus.isBaby() ? BABY : LIVING;
    }

    private final class Worn extends LayerRenderer<T, NautilusModel<T>> {
        private final ModelPart armor;
        private final ModelPart saddle;

        private Worn(ModelPart armor, ModelPart saddle) {
            super(NautilusRenderer.this);
            this.armor = armor;
            this.saddle = saddle;
        }

        @Override
        public void render(MatrixStack stack, IRenderTypeBuffer buffers, int light, T nautilus, float walk, float speed, float partialTick, float age, float yaw, float pitch) {
            if (nautilus.isInvisible() || nautilus.isBaby()) {
                return;
            }
            if (nautilus.getArmor().getItem() instanceof NautilusArmorItem item) {
                this.armor.render(stack, buffers.getBuffer(RenderType.armorCutoutNoCull(item.getTexture())), light, OverlayTexture.NO_OVERLAY);
                if (nautilus.getArmor().hasFoil()) {
                    this.armor.render(stack, buffers.getBuffer(RenderType.armorEntityGlint()), light, OverlayTexture.NO_OVERLAY);
                }
            }
            if (nautilus.isSaddled()) {
                this.saddle.render(stack, buffers.getBuffer(RenderType.armorCutoutNoCull(SADDLE)), light, OverlayTexture.NO_OVERLAY);
            }
        }
    }
}
