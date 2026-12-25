package fr.frostbreker.onetwentyone.mannequin.client;

import fr.frostbreker.onetwentyone.client.SimpleLayer;
import fr.frostbreker.onetwentyone.mannequin.Mannequin;
import fr.frostbreker.onetwentyone.mannequin.MannequinPose;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelElytra;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerArmorBase;
import net.minecraft.client.renderer.entity.layers.LayerArrow;
import net.minecraft.client.renderer.entity.layers.LayerBipedArmor;
import net.minecraft.client.renderer.entity.layers.LayerCustomHead;
import net.minecraft.client.renderer.entity.layers.LayerHeldItem;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.ITextComponent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Shows a mannequin like a player, with thin or wide arms. */
@SideOnly(Side.CLIENT)
public class MannequinRenderer extends Render<Mannequin> {
    private static final ResourceLocation WINGS = new ResourceLocation("textures/entity/elytra.png");

    private final Body wide;
    private final Body slim;

    public MannequinRenderer(RenderManager manager) {
        super(manager);
        this.wide = new Body(manager, false);
        this.slim = new Body(manager, true);
        this.shadowSize = 0.5F;
    }

    @Override
    public void doRender(Mannequin mannequin, double x, double y, double z, float yaw, float partialTick) {
        MannequinSkin skin = MannequinSkin.of(mannequin);
        skin.follow(mannequin);
        Body body = skin.slim ? this.slim : this.wide;
        body.setRenderOutlines(this.renderOutlines);
        body.doRender(mannequin, x, mannequin.getPose() == MannequinPose.CROUCHING ? y - 0.125D : y, z, yaw, partialTick);
    }

    @Override
    protected ResourceLocation getEntityTexture(Mannequin mannequin) {
        return MannequinSkin.of(mannequin).texture;
    }

    private static final class Body extends RenderLivingBase<Mannequin> {
        private final ModelElytra wings = new ModelElytra();

        private Body(RenderManager manager, boolean slim) {
            super(manager, new MannequinModels.Body(slim), 0.5F);
            this.addLayer(new LayerBipedArmor(this) {
                @Override
                protected void initArmor() {
                    this.modelLeggings = new MannequinModels.Armor(0.5F);
                    this.modelArmor = new MannequinModels.Armor(1.0F);
                }
            });
            this.addLayer(new LayerHeldItem(this));
            this.addLayer(new LayerArrow(this));
            this.addLayer(new SimpleLayer<Mannequin>((mannequin, limbSwing, limbSwingAmount, partialTick, age, headYaw, headPitch, scale) -> this.drawCape(mannequin, partialTick)));
            this.addLayer(new LayerCustomHead(this.model().bipedHead));
            this.addLayer(new SimpleLayer<Mannequin>(this::drawWings));
        }

        private MannequinModels.Body model() {
            return (MannequinModels.Body) this.mainModel;
        }

        @Override
        public void doRender(Mannequin mannequin, double x, double y, double z, float yaw, float partialTick) {
            MannequinModels.Body body = this.model();
            body.setVisible(true);
            body.bipedHeadwear.showModel = mannequin.isPartShown(EnumPlayerModelParts.HAT);
            body.bipedBodyWear.showModel = mannequin.isPartShown(EnumPlayerModelParts.JACKET);
            body.bipedLeftLegwear.showModel = mannequin.isPartShown(EnumPlayerModelParts.LEFT_PANTS_LEG);
            body.bipedRightLegwear.showModel = mannequin.isPartShown(EnumPlayerModelParts.RIGHT_PANTS_LEG);
            body.bipedLeftArmwear.showModel = mannequin.isPartShown(EnumPlayerModelParts.LEFT_SLEEVE);
            body.bipedRightArmwear.showModel = mannequin.isPartShown(EnumPlayerModelParts.RIGHT_SLEEVE);
            body.isSneak = mannequin.isSneaking();
            ModelBiped.ArmPose main = armPose(mannequin.getHeldItemMainhand());
            ModelBiped.ArmPose off = armPose(mannequin.getHeldItemOffhand());
            boolean right = mannequin.getPrimaryHand() == EnumHandSide.RIGHT;
            body.rightArmPose = right ? main : off;
            body.leftArmPose = right ? off : main;
            GlStateManager.enableBlendProfile(GlStateManager.Profile.PLAYER_SKIN);
            super.doRender(mannequin, x, y, z, yaw, partialTick);
            GlStateManager.disableBlendProfile(GlStateManager.Profile.PLAYER_SKIN);
        }

        private static ModelBiped.ArmPose armPose(ItemStack stack) {
            return stack.isEmpty() ? ModelBiped.ArmPose.EMPTY : ModelBiped.ArmPose.ITEM;
        }

        @Override
        public void transformHeldFull3DItemLayer() {
            GlStateManager.translate(0.0F, 0.1875F, 0.0F);
        }

        @Override
        protected void preRenderCallback(Mannequin mannequin, float partialTick) {
            GlStateManager.scale(0.9375F, 0.9375F, 0.9375F);
        }

        @Override
        protected void applyRotations(Mannequin mannequin, float age, float yaw, float partialTick) {
            if (mannequin.getPose() == MannequinPose.SLEEPING && mannequin.isEntityAlive()) {
                GlStateManager.rotate(yaw, 0.0F, 1.0F, 0.0F);
                GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
                GlStateManager.rotate(270.0F, 0.0F, 1.0F, 0.0F);
                return;
            }
            super.applyRotations(mannequin, age, yaw, partialTick);
            if (mannequin.getPose().isLying()) {
                GlStateManager.rotate(mannequin.isInWater() ? -90.0F - mannequin.rotationPitch : -90.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.translate(0.0F, -1.0F, 0.3F);
            }
        }

        @Override
        protected boolean canRenderName(Mannequin mannequin) {
            return super.canRenderName(mannequin) && (mannequin.getAlwaysRenderNameTag() || mannequin.hasCustomName() && mannequin == this.renderManager.pointedEntity);
        }

        /** The name, and the description below it for the ones who stand near. */
        @Override
        public void renderName(Mannequin mannequin, double x, double y, double z) {
            if (!this.canRenderName(mannequin)) {
                return;
            }
            double distance = mannequin.getDistanceSq(this.renderManager.renderViewEntity);
            if (distance > 4096.0D) {
                return;
            }
            GlStateManager.alphaFunc(516, 0.1F);
            ITextComponent description = mannequin.getDescription();
            if (description != null && distance < 100.0D) {
                this.drawText(mannequin, description, x, y, z);
                y += this.getFontRendererFromRenderManager().FONT_HEIGHT * 1.15F * 0.025F;
            }
            this.drawText(mannequin, mannequin.getDisplayName(), x, y, z);
        }

        private void drawText(Mannequin mannequin, ITextComponent text, double x, double y, double z) {
            EntityRenderer.drawNameplate(this.getFontRendererFromRenderManager(), text.getFormattedText(), (float) x, (float) y + mannequin.height + 0.5F, (float) z, 0,
                    this.renderManager.playerViewY, this.renderManager.playerViewX, this.renderManager.options.thirdPersonView == 2, false);
        }

        private void drawCape(Mannequin mannequin, float partialTick) {
            MannequinSkin skin = MannequinSkin.of(mannequin);
            if (skin.cape == null || mannequin.isInvisible() || !mannequin.isPartShown(EnumPlayerModelParts.CAPE) || mannequin.getItemStackFromSlot(EntityEquipmentSlot.CHEST).getItem() == Items.ELYTRA) {
                return;
            }
            double x = skin.cloak(0, partialTick) - (mannequin.prevPosX + (mannequin.posX - mannequin.prevPosX) * partialTick);
            double y = skin.cloak(1, partialTick) - (mannequin.prevPosY + (mannequin.posY - mannequin.prevPosY) * partialTick);
            double z = skin.cloak(2, partialTick) - (mannequin.prevPosZ + (mannequin.posZ - mannequin.prevPosZ) * partialTick);
            float turn = (mannequin.prevRenderYawOffset + MathHelper.wrapDegrees(mannequin.renderYawOffset - mannequin.prevRenderYawOffset) * partialTick) * (float) Math.PI / 180.0F;
            double sin = MathHelper.sin(turn);
            double cos = -MathHelper.cos(turn);
            float flap = MathHelper.clamp((float) y * 10.0F, -6.0F, 32.0F) + (mannequin.isSneaking() ? 25.0F : 0.0F);
            float lean = MathHelper.clamp((float) (x * sin + z * cos) * 100.0F, 0.0F, 150.0F);
            float side = MathHelper.clamp((float) (x * cos - z * sin) * 100.0F, -20.0F, 20.0F);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            this.bindTexture(skin.cape);
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0F, 0.0F, 0.125F);
            GlStateManager.rotate(6.0F + lean / 2.0F + flap, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(side / 2.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.rotate(180.0F - side / 2.0F, 0.0F, 1.0F, 0.0F);
            this.model().renderCape(0.0625F);
            GlStateManager.popMatrix();
        }

        private void drawWings(Mannequin mannequin, float limbSwing, float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch, float scale) {
            ItemStack stack = mannequin.getItemStackFromSlot(EntityEquipmentSlot.CHEST);
            if (stack.getItem() != Items.ELYTRA) {
                return;
            }
            MannequinSkin skin = MannequinSkin.of(mannequin);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
            this.bindTexture(skin.elytra != null ? skin.elytra : skin.cape != null && mannequin.isPartShown(EnumPlayerModelParts.CAPE) ? skin.cape : WINGS);
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0F, 0.0F, 0.125F);
            this.wings.setRotationAngles(limbSwing, limbSwingAmount, age, headYaw, headPitch, scale, mannequin);
            this.wings.render(mannequin, limbSwing, limbSwingAmount, age, headYaw, headPitch, scale);
            if (stack.isItemEnchanted()) {
                LayerArmorBase.renderEnchantedGlint(this, mannequin, this.wings, limbSwing, limbSwingAmount, partialTick, age, headYaw, headPitch, scale);
            }
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
        }

        @Override
        protected ResourceLocation getEntityTexture(Mannequin mannequin) {
            return MannequinSkin.of(mannequin).texture;
        }
    }
}
