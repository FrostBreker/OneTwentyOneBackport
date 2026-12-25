package fr.frostbreker.onetwentyone.mannequin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import fr.frostbreker.onetwentyone.mannequin.Mannequin;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.ArrowLayer;
import net.minecraft.client.renderer.entity.layers.BeeStingerLayer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.ElytraLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/** Shows a mannequin like a player, with thin or wide arms. */
public class MannequinRenderer extends EntityRenderer<Mannequin> {
    private final Body wide;
    private final Body slim;

    public MannequinRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.wide = new Body(context, false);
        this.slim = new Body(context, true);
        this.shadowRadius = 0.5F;
    }

    private Body body(Mannequin mannequin) {
        return MannequinSkin.of(mannequin).slim ? this.slim : this.wide;
    }

    @Override
    public void render(Mannequin mannequin, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        MannequinSkin.of(mannequin).follow(mannequin);
        this.body(mannequin).render(mannequin, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public Vec3 getRenderOffset(Mannequin mannequin, float partialTick) {
        return mannequin.isCrouching() ? new Vec3(0.0D, -0.125D, 0.0D) : super.getRenderOffset(mannequin, partialTick);
    }

    @Override
    public ResourceLocation getTextureLocation(Mannequin mannequin) {
        return MannequinSkin.of(mannequin).texture;
    }

    private static final class Body extends LivingEntityRenderer<Mannequin, PlayerModel<Mannequin>> {
        private Body(EntityRendererProvider.Context context, boolean slim) {
            super(context, new PlayerModel<>(context.bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slim), 0.5F);
            this.addLayer(new HumanoidArmorLayer<>(this, new HumanoidModel<>(context.bakeLayer(slim ? ModelLayers.PLAYER_SLIM_INNER_ARMOR : ModelLayers.PLAYER_INNER_ARMOR)),
                    new HumanoidModel<>(context.bakeLayer(slim ? ModelLayers.PLAYER_SLIM_OUTER_ARMOR : ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));
            this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
            this.addLayer(new ArrowLayer<>(context, this));
            this.addLayer(new Cape(this));
            this.addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getItemInHandRenderer()));
            this.addLayer(new Wings(this, context));
            this.addLayer(new BeeStingerLayer<>(this));
        }

        @Override
        public void render(Mannequin mannequin, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
            PlayerModel<Mannequin> body = this.getModel();
            body.setAllVisible(true);
            body.hat.visible = mannequin.isPartShown(PlayerModelPart.HAT);
            body.jacket.visible = mannequin.isPartShown(PlayerModelPart.JACKET);
            body.leftPants.visible = mannequin.isPartShown(PlayerModelPart.LEFT_PANTS_LEG);
            body.rightPants.visible = mannequin.isPartShown(PlayerModelPart.RIGHT_PANTS_LEG);
            body.leftSleeve.visible = mannequin.isPartShown(PlayerModelPart.LEFT_SLEEVE);
            body.rightSleeve.visible = mannequin.isPartShown(PlayerModelPart.RIGHT_SLEEVE);
            body.crouching = mannequin.isCrouching();
            HumanoidModel.ArmPose main = armPose(mannequin, InteractionHand.MAIN_HAND);
            HumanoidModel.ArmPose off = armPose(mannequin, InteractionHand.OFF_HAND);
            if (main.isTwoHanded()) {
                off = mannequin.getOffhandItem().isEmpty() ? HumanoidModel.ArmPose.EMPTY : HumanoidModel.ArmPose.ITEM;
            }
            boolean right = mannequin.getMainArm() == HumanoidArm.RIGHT;
            body.rightArmPose = right ? main : off;
            body.leftArmPose = right ? off : main;
            super.render(mannequin, yaw, partialTick, pose, buffers, light);
        }

        private static HumanoidModel.ArmPose armPose(Mannequin mannequin, InteractionHand hand) {
            ItemStack stack = mannequin.getItemInHand(hand);
            if (stack.isEmpty()) {
                return HumanoidModel.ArmPose.EMPTY;
            }
            if (!mannequin.swinging && stack.is(Items.CROSSBOW) && CrossbowItem.isCharged(stack)) {
                return HumanoidModel.ArmPose.CROSSBOW_HOLD;
            }
            HumanoidModel.ArmPose own = IClientItemExtensions.of(stack).getArmPose(mannequin, hand, stack);
            return own != null ? own : HumanoidModel.ArmPose.ITEM;
        }

        @Override
        protected void scale(Mannequin mannequin, PoseStack pose, float partialTick) {
            pose.scale(0.9375F, 0.9375F, 0.9375F);
        }

        @Override
        protected void setupRotations(Mannequin mannequin, PoseStack pose, float age, float yaw, float partialTick) {
            super.setupRotations(mannequin, pose, age, yaw, partialTick);
            float swim = mannequin.getSwimAmount(partialTick);
            if (mannequin.isFallFlying()) {
                float time = mannequin.getFallFlyingTicks() + partialTick;
                pose.mulPose(Axis.XP.rotationDegrees(Mth.clamp(time * time / 100.0F, 0.0F, 1.0F) * (-90.0F - mannequin.getXRot())));
            } else if (swim > 0.0F) {
                pose.mulPose(Axis.XP.rotationDegrees(Mth.lerp(swim, 0.0F, mannequin.isInWater() ? -90.0F - mannequin.getXRot() : -90.0F)));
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
        protected void renderNameTag(Mannequin mannequin, Component name, PoseStack pose, MultiBufferSource buffers, int light) {
            pose.pushPose();
            Component description = mannequin.getDescription();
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

    private static final class Cape extends RenderLayer<Mannequin, PlayerModel<Mannequin>> {
        private Cape(Body body) {
            super(body);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, Mannequin mannequin, float limbSwing, float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch) {
            MannequinSkin skin = MannequinSkin.of(mannequin);
            if (skin.cape == null || mannequin.isInvisible() || !mannequin.isPartShown(PlayerModelPart.CAPE) || mannequin.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)) {
                return;
            }
            double x = skin.cloak(0, partialTick) - Mth.lerp(partialTick, mannequin.xo, mannequin.getX());
            double y = skin.cloak(1, partialTick) - Mth.lerp(partialTick, mannequin.yo, mannequin.getY());
            double z = skin.cloak(2, partialTick) - Mth.lerp(partialTick, mannequin.zo, mannequin.getZ());
            float turn = Mth.rotLerp(partialTick, mannequin.yBodyRotO, mannequin.yBodyRot) * Mth.DEG_TO_RAD;
            double sin = Mth.sin(turn);
            double cos = -Mth.cos(turn);
            float flap = Mth.clamp((float) y * 10.0F, -6.0F, 32.0F) + (mannequin.isCrouching() ? 25.0F : 0.0F);
            float lean = Mth.clamp((float) (x * sin + z * cos) * 100.0F, 0.0F, 150.0F);
            float side = Mth.clamp((float) (x * cos - z * sin) * 100.0F, -20.0F, 20.0F);
            pose.pushPose();
            pose.translate(0.0F, 0.0F, 0.125F);
            pose.mulPose(Axis.XP.rotationDegrees(6.0F + lean / 2.0F + flap));
            pose.mulPose(Axis.ZP.rotationDegrees(side / 2.0F));
            pose.mulPose(Axis.YP.rotationDegrees(180.0F - side / 2.0F));
            this.getParentModel().renderCloak(pose, buffers.getBuffer(RenderType.entitySolid(skin.cape)), light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
    }

    private static final class Wings extends ElytraLayer<Mannequin, PlayerModel<Mannequin>> {
        private Wings(Body body, EntityRendererProvider.Context context) {
            super(body, context.getModelSet());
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
