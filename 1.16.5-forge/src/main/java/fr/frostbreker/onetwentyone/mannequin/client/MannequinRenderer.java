package fr.frostbreker.onetwentyone.mannequin.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwentyone.compat.model.EntityRendererProvider;
import fr.frostbreker.onetwentyone.mannequin.Mannequin;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingRenderer;
import net.minecraft.client.renderer.entity.layers.ArrowLayer;
import net.minecraft.client.renderer.entity.layers.BeeStingerLayer;
import net.minecraft.client.renderer.entity.layers.BipedArmorLayer;
import net.minecraft.client.renderer.entity.layers.ElytraLayer;
import net.minecraft.client.renderer.entity.layers.HeadLayer;
import net.minecraft.client.renderer.entity.layers.HeldItemLayer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.entity.model.PlayerModel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.entity.player.PlayerModelPart;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.HandSide;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.text.ITextComponent;

/** Shows a mannequin like a player, with thin or wide arms. */
public class MannequinRenderer extends EntityRenderer<Mannequin> {
    private final Body wide;
    private final Body slim;

    public MannequinRenderer(EntityRendererProvider.Context context) {
        super(context.getEntityRenderDispatcher());
        this.wide = new Body(context, false);
        this.slim = new Body(context, true);
        this.shadowRadius = 0.5F;
    }

    private Body body(Mannequin mannequin) {
        return MannequinSkin.of(mannequin).slim ? this.slim : this.wide;
    }

    @Override
    public void render(Mannequin mannequin, float yaw, float partialTick, MatrixStack pose, IRenderTypeBuffer buffers, int light) {
        MannequinSkin.of(mannequin).follow(mannequin);
        this.body(mannequin).render(mannequin, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public Vector3d getRenderOffset(Mannequin mannequin, float partialTick) {
        return mannequin.isCrouching() ? new Vector3d(0.0D, -0.125D, 0.0D) : super.getRenderOffset(mannequin, partialTick);
    }

    @Override
    public ResourceLocation getTextureLocation(Mannequin mannequin) {
        return MannequinSkin.of(mannequin).texture;
    }

    private static final class Body extends LivingRenderer<Mannequin, PlayerModel<Mannequin>> {
        private Body(EntityRendererProvider.Context context, boolean slim) {
            super(context.getEntityRenderDispatcher(), new PlayerModel<>(0.0F, slim), 0.5F);
            this.addLayer(new BipedArmorLayer<>(this, new BipedModel<>(0.5F), new BipedModel<>(1.0F)));
            this.addLayer(new HeldItemLayer<>(this));
            this.addLayer(new ArrowLayer<>(this));
            this.addLayer(new Cape(this));
            this.addLayer(new HeadLayer<>(this));
            this.addLayer(new Wings(this));
            this.addLayer(new BeeStingerLayer<>(this));
        }

        @Override
        public void render(Mannequin mannequin, float yaw, float partialTick, MatrixStack pose, IRenderTypeBuffer buffers, int light) {
            PlayerModel<Mannequin> body = this.getModel();
            body.setAllVisible(true);
            body.hat.visible = mannequin.isPartShown(PlayerModelPart.HAT);
            body.jacket.visible = mannequin.isPartShown(PlayerModelPart.JACKET);
            body.leftPants.visible = mannequin.isPartShown(PlayerModelPart.LEFT_PANTS_LEG);
            body.rightPants.visible = mannequin.isPartShown(PlayerModelPart.RIGHT_PANTS_LEG);
            body.leftSleeve.visible = mannequin.isPartShown(PlayerModelPart.LEFT_SLEEVE);
            body.rightSleeve.visible = mannequin.isPartShown(PlayerModelPart.RIGHT_SLEEVE);
            body.crouching = mannequin.isCrouching();
            BipedModel.ArmPose main = armPose(mannequin, Hand.MAIN_HAND);
            BipedModel.ArmPose off = armPose(mannequin, Hand.OFF_HAND);
            if (main.isTwoHanded()) {
                off = mannequin.getOffhandItem().isEmpty() ? BipedModel.ArmPose.EMPTY : BipedModel.ArmPose.ITEM;
            }
            boolean right = mannequin.getMainArm() == HandSide.RIGHT;
            body.rightArmPose = right ? main : off;
            body.leftArmPose = right ? off : main;
            super.render(mannequin, yaw, partialTick, pose, buffers, light);
        }

        private static BipedModel.ArmPose armPose(Mannequin mannequin, Hand hand) {
            ItemStack stack = mannequin.getItemInHand(hand);
            if (stack.isEmpty()) {
                return BipedModel.ArmPose.EMPTY;
            }
            if (!mannequin.swinging && stack.getItem() == Items.CROSSBOW && CrossbowItem.isCharged(stack)) {
                return BipedModel.ArmPose.CROSSBOW_HOLD;
            }
            return BipedModel.ArmPose.ITEM;
        }

        @Override
        protected void scale(Mannequin mannequin, MatrixStack pose, float partialTick) {
            pose.scale(0.9375F, 0.9375F, 0.9375F);
        }

        @Override
        protected void setupRotations(Mannequin mannequin, MatrixStack pose, float age, float yaw, float partialTick) {
            super.setupRotations(mannequin, pose, age, yaw, partialTick);
            float swim = mannequin.getSwimAmount(partialTick);
            if (mannequin.isFallFlying()) {
                float time = mannequin.getFallFlyingTicks() + partialTick;
                pose.mulPose(Vector3f.XP.rotationDegrees(MathHelper.clamp(time * time / 100.0F, 0.0F, 1.0F) * (-90.0F - mannequin.xRot)));
            } else if (swim > 0.0F) {
                pose.mulPose(Vector3f.XP.rotationDegrees(MathHelper.lerp(swim, 0.0F, mannequin.isInWater() ? -90.0F - mannequin.xRot : -90.0F)));
                if (mannequin.isVisuallySwimming()) {
                    pose.translate(0.0F, -1.0F, 0.3F);
                }
            }
        }

        @Override
        protected boolean shouldShowName(Mannequin mannequin) {
            return super.shouldShowName(mannequin) && (mannequin.shouldShowName() || mannequin.hasCustomName() && mannequin == this.entityRenderDispatcher.crosshairPickEntity);
        }

        @Override
        protected void renderNameTag(Mannequin mannequin, ITextComponent name, MatrixStack pose, IRenderTypeBuffer buffers, int light) {
            pose.pushPose();
            ITextComponent description = mannequin.getDescription();
            if (description != null && this.entityRenderDispatcher.distanceToSqr(mannequin) < 100.0D) {
                super.renderNameTag(mannequin, description, pose, buffers, light);
                pose.translate(0.0F, 9.0F * 1.15F * 0.025F, 0.0F);
            }
            super.renderNameTag(mannequin, name, pose, buffers, light);
            pose.popPose();
        }

        @Override
        public ResourceLocation getTextureLocation(Mannequin mannequin) {
            return MannequinSkin.of(mannequin).texture;
        }
    }

    private static final class Cape extends LayerRenderer<Mannequin, PlayerModel<Mannequin>> {
        private Cape(Body body) {
            super(body);
        }

        @Override
        public void render(MatrixStack pose, IRenderTypeBuffer buffers, int light, Mannequin mannequin, float limbSwing, float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch) {
            MannequinSkin skin = MannequinSkin.of(mannequin);
            if (skin.cape == null || mannequin.isInvisible() || !mannequin.isPartShown(PlayerModelPart.CAPE) || mannequin.getItemBySlot(EquipmentSlotType.CHEST).getItem() == Items.ELYTRA) {
                return;
            }
            double x = skin.cloak(0, partialTick) - MathHelper.lerp(partialTick, mannequin.xo, mannequin.getX());
            double y = skin.cloak(1, partialTick) - MathHelper.lerp(partialTick, mannequin.yo, mannequin.getY());
            double z = skin.cloak(2, partialTick) - MathHelper.lerp(partialTick, mannequin.zo, mannequin.getZ());
            float turn = MathHelper.rotLerp(partialTick, mannequin.yBodyRotO, mannequin.yBodyRot) * ((float) Math.PI / 180.0F);
            double sin = MathHelper.sin(turn);
            double cos = -MathHelper.cos(turn);
            float flap = MathHelper.clamp((float) y * 10.0F, -6.0F, 32.0F) + (mannequin.isCrouching() ? 25.0F : 0.0F);
            float lean = MathHelper.clamp((float) (x * sin + z * cos) * 100.0F, 0.0F, 150.0F);
            float side = MathHelper.clamp((float) (x * cos - z * sin) * 100.0F, -20.0F, 20.0F);
            pose.pushPose();
            pose.translate(0.0F, 0.0F, 0.125F);
            pose.mulPose(Vector3f.XP.rotationDegrees(6.0F + lean / 2.0F + flap));
            pose.mulPose(Vector3f.ZP.rotationDegrees(side / 2.0F));
            pose.mulPose(Vector3f.YP.rotationDegrees(180.0F - side / 2.0F));
            this.getParentModel().renderCloak(pose, buffers.getBuffer(RenderType.entitySolid(skin.cape)), light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
    }

    private static final class Wings extends ElytraLayer<Mannequin, PlayerModel<Mannequin>> {
        private Wings(Body body) {
            super(body);
        }

        @Override
        public ResourceLocation getElytraTexture(ItemStack stack, Mannequin mannequin) {
            MannequinSkin skin = MannequinSkin.of(mannequin);
            if (skin.elytra != null) {
                return skin.elytra;
            }
            return skin.cape != null && mannequin.isPartShown(PlayerModelPart.CAPE) ? skin.cape : super.getElytraTexture(stack, mannequin);
        }
    }
}
