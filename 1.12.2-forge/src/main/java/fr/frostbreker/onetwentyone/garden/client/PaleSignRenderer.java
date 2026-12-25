package fr.frostbreker.onetwentyone.garden.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.Draw;
import fr.frostbreker.onetwentyone.compat.Cliffs;
import fr.frostbreker.onetwentyone.compat.model.CubeListBuilder;
import fr.frostbreker.onetwentyone.compat.model.LayerDefinition;
import fr.frostbreker.onetwentyone.compat.model.MeshDefinition;
import fr.frostbreker.onetwentyone.compat.model.ModelPart;
import fr.frostbreker.onetwentyone.compat.model.PartDefinition;
import fr.frostbreker.onetwentyone.compat.model.PartPose;
import fr.frostbreker.onetwentyone.garden.sign.HangingSignBlockEntity;
import fr.frostbreker.onetwentyone.garden.sign.WallHangingSignBlock;
import net.minecraft.block.BlockStandingSign;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiUtilRenderComponents;
import net.minecraft.client.model.ModelSign;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

import java.util.List;

/** Draws the signs of pale oak. OneTwenty Backport does it itself when it is there, with both sides of the signs. */
@SideOnly(Side.CLIENT)
public class PaleSignRenderer extends TileEntitySpecialRenderer<TileEntitySign> {
    private static final ResourceLocation TEXTURE = OneTwentyOneMod.id("textures/entity/signs/pale_oak.png");
    private static final ResourceLocation HANGING_TEXTURE = OneTwentyOneMod.id("textures/entity/signs/hanging/pale_oak.png");
    private static final int GLOWING_OUTLINE = 0xF0EBCC;
    private final ModelSign model = new ModelSign();
    private final ModelPart hangingModel = createHangingLayer().bakeRoot();

    private static LayerDefinition createHangingLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("board", CubeListBuilder.create().texOffs(0, 12).addBox(-7.0F, 0.0F, -1.0F, 14.0F, 10.0F, 2.0F), PartPose.ZERO);
        root.addOrReplaceChild("plank", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -6.0F, -2.0F, 16.0F, 2.0F, 4.0F), PartPose.ZERO);
        PartDefinition chains = root.addOrReplaceChild("normalChains", CubeListBuilder.create(), PartPose.ZERO);
        for (int side = -1; side <= 1; side += 2) {
            for (int turn = -1; turn <= 1; turn += 2) {
                chains.addOrReplaceChild("chain" + side + turn, CubeListBuilder.create().texOffs(turn < 0 ? 0 : 6, 6).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 0.0F),
                        PartPose.offsetAndRotation(side * 5.0F, -6.0F, 0.0F, 0.0F, turn * (float) Math.PI / 4.0F, 0.0F));
            }
        }
        root.addOrReplaceChild("vChains", CubeListBuilder.create().texOffs(14, 6).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 6.0F, 0.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 32);
    }

    /** Where the front of the sign looks, in degrees. */
    static float rotation(TileEntitySign sign) {
        IBlockState state = sign.getBlockType().getStateFromMeta(sign.getBlockMetadata());
        for (Comparable<?> value : state.getProperties().values()) {
            if (value instanceof EnumFacing facing) {
                return facing.getHorizontalAngle();
            }
            if (value instanceof Integer rotation) {
                return rotation * 22.5F;
            }
        }
        return 0.0F;
    }

    @Override
    public void render(TileEntitySign sign, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        boolean hanging = sign instanceof HangingSignBlockEntity;
        boolean standing = sign.getBlockType() instanceof BlockStandingSign;
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5D, y + (hanging ? 0.625D : 0.5D), z + 0.5D);
        GlStateManager.rotate(-rotation(sign), 0.0F, 1.0F, 0.0F);
        if (!hanging && !standing) {
            GlStateManager.translate(0.0F, -0.3125F, -0.4375F);
        }
        if (destroyStage >= 0) {
            this.bindTexture(DESTROY_STAGES[destroyStage]);
            GlStateManager.matrixMode(GL11.GL_TEXTURE);
            GlStateManager.pushMatrix();
            GlStateManager.scale(4.0F, 2.0F, 1.0F);
            GlStateManager.translate(0.0625F, 0.0625F, 0.0625F);
            GlStateManager.matrixMode(GL11.GL_MODELVIEW);
        } else {
            this.bindTexture(hanging ? HANGING_TEXTURE : TEXTURE);
        }
        GlStateManager.enableRescaleNormal();
        this.renderModel(sign, hanging, standing);
        if (destroyStage >= 0) {
            GlStateManager.matrixMode(GL11.GL_TEXTURE);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(GL11.GL_MODELVIEW);
        } else {
            if (hanging) {
                GlStateManager.translate(0.0F, -0.32F, 0.073F);
                GlStateManager.scale(0.0140625F, -0.0140625F, 0.0140625F);
            } else {
                GlStateManager.translate(0.0F, 0.33333334F, 0.046666667F);
                GlStateManager.scale(0.010416667F, -0.010416667F, 0.010416667F);
            }
            this.renderText(sign, hanging ? 60 : 90, hanging ? 9 : 10);
        }
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
    }

    private void renderModel(TileEntitySign sign, boolean hanging, boolean standing) {
        GlStateManager.pushMatrix();
        if (hanging) {
            boolean wall = sign.getBlockType() instanceof WallHangingSignBlock;
            boolean attached = !wall && ((HangingSignBlockEntity) sign).isAttached();
            this.hangingModel.getChild("plank").showModel = wall;
            this.hangingModel.getChild("vChains").showModel = attached;
            this.hangingModel.getChild("normalChains").showModel = !attached;
            GlStateManager.scale(1.0F, -1.0F, -1.0F);
            GlStateManager.disableCull();
            this.hangingModel.render(0.0625F);
            GlStateManager.enableCull();
        } else {
            this.model.signStick.showModel = standing;
            GlStateManager.scale(0.6666667F, -0.6666667F, -0.6666667F);
            this.model.renderSign();
        }
        GlStateManager.popMatrix();
    }

    private void renderText(TileEntitySign sign, int width, int lineHeight) {
        FontRenderer font = this.getFontRenderer();
        GlStateManager.glNormal3f(0.0F, 0.0F, -0.010416667F);
        GlStateManager.depthMask(false);
        boolean glows = Cliffs.isGlowing(sign);
        Runnable text = () -> {
            for (int line = 0; line < sign.signText.length; line++) {
                if (sign.signText[line] != null) {
                    this.renderLine(font, sign, line, width, line * lineHeight - sign.signText.length * lineHeight / 2, glows);
                }
            }
        };
        if (glows) {
            GlStateManager.disableLighting();
            Draw.bright(text);
            GlStateManager.enableLighting();
        } else {
            text.run();
        }
        GlStateManager.depthMask(true);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderLine(FontRenderer font, TileEntitySign sign, int line, int width, int top, boolean glows) {
        List<ITextComponent> parts = GuiUtilRenderComponents.splitText(sign.signText[line], width, font, false, true);
        String text = parts.isEmpty() ? "" : parts.get(0).getFormattedText();
        if (line == sign.lineBeingEdited) {
            text = "> " + text + " <";
        }
        int left = -font.getStringWidth(text) / 2;
        for (int place = 0; glows && place < 9; place++) {
            if (place != 4) {
                font.drawString(TextFormatting.getTextWithoutFormattingCodes(text), left + place % 3 - 1, top + place / 3 - 1, GLOWING_OUTLINE);
            }
        }
        font.drawString(text, left, top, 0);
    }
}
