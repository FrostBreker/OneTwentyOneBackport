package fr.frostbreker.onetwentyone.copper.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.Draw;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.compat.WeatheringCopper.WeatherState;
import fr.frostbreker.onetwentyone.compat.model.CubeListBuilder;
import fr.frostbreker.onetwentyone.compat.model.LayerDefinition;
import fr.frostbreker.onetwentyone.compat.model.MeshDefinition;
import fr.frostbreker.onetwentyone.compat.model.ModelPart;
import fr.frostbreker.onetwentyone.compat.model.PartDefinition;
import fr.frostbreker.onetwentyone.compat.model.PartPose;
import fr.frostbreker.onetwentyone.copper.CopperChestBlock;
import fr.frostbreker.onetwentyone.copper.CopperChestBlockEntity;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockChest;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

import java.util.Locale;

/** The copper chests, in the shape and with the textures of the later versions. */
@SideOnly(Side.CLIENT)
public class CopperChestRenderer extends TileEntitySpecialRenderer<CopperChestBlockEntity> {
    private static final Side[] SIDES = Side.values();
    private static final ResourceLocation[][] TEXTURES = new ResourceLocation[WeatherState.values().length][SIDES.length];
    private final Shape[] shapes = {new Shape(1.0F, 14, 7.0F, 2), new Shape(0.0F, 15, 0.0F, 1), new Shape(1.0F, 15, 15.0F, 1)};

    static {
        for (WeatherState age : WeatherState.values()) {
            for (Side side : SIDES) {
                String name = "copper" + (age == WeatherState.UNAFFECTED ? "" : "_" + age.name().toLowerCase(Locale.ROOT)) + (side == Side.SINGLE ? "" : "_" + side.name().toLowerCase(Locale.ROOT));
                TEXTURES[age.ordinal()][side.ordinal()] = OneTwentyOneMod.id("textures/entity/chest/" + name + ".png");
            }
        }
    }

    /** What the chest is: alone, or the half on the left or on the right for a player in front of it. */
    private enum Side {
        SINGLE, LEFT, RIGHT
    }

    /** The bottom, the lid and the lock. */
    private static final class Shape {
        private final ModelPart root;
        private final ModelPart lid;
        private final ModelPart lock;

        private Shape(float from, int width, float lockFrom, int lockWidth) {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition parts = mesh.getRoot();
            parts.addOrReplaceChild("bottom", CubeListBuilder.create().texOffs(0, 19).addBox(from, 0.0F, 1.0F, width, 10.0F, 14.0F), PartPose.ZERO);
            parts.addOrReplaceChild("lid", CubeListBuilder.create().texOffs(0, 0).addBox(from, 0.0F, 0.0F, width, 5.0F, 14.0F), PartPose.offset(0.0F, 9.0F, 1.0F));
            parts.addOrReplaceChild("lock", CubeListBuilder.create().texOffs(0, 0).addBox(lockFrom, -2.0F, 14.0F, lockWidth, 4.0F, 1.0F), PartPose.offset(0.0F, 9.0F, 1.0F));
            this.root = LayerDefinition.create(mesh, 64, 64).bakeRoot();
            this.lid = this.root.getChild("lid");
            this.lock = this.root.getChild("lock");
        }

        private void render(float open) {
            float closed = 1.0F - open;
            this.lid.rotateAngleX = -(1.0F - closed * closed * closed) * Later.HALF_PI;
            this.lock.rotateAngleX = this.lid.rotateAngleX;
            this.root.render(0.0625F);
        }
    }

    private static Side sideOf(CopperChestBlockEntity chest, EnumFacing facing) {
        EnumFacing partner = chest.adjacentChestXNeg != null ? EnumFacing.WEST : chest.adjacentChestXPos != null ? EnumFacing.EAST : chest.adjacentChestZNeg != null ? EnumFacing.NORTH
                : chest.adjacentChestZPos != null ? EnumFacing.SOUTH : null;
        return partner == null || partner.getAxis() == facing.getAxis() ? Side.SINGLE : partner == facing.rotateY() ? Side.LEFT : Side.RIGHT;
    }

    @Override
    public void render(CopperChestBlockEntity chest, double x, double y, double z, float partialTick, int destroyStage, float alpha) {
        EnumFacing facing = EnumFacing.SOUTH;
        WeatherState age = WeatherState.UNAFFECTED;
        if (chest.hasWorld()) {
            IBlockState state = chest.getWorld().getBlockState(chest.getPos());
            if (!(state.getBlock() instanceof CopperChestBlock block)) {
                return;
            }
            facing = state.getValue(BlockChest.FACING);
            age = block.getOxidation();
            chest.checkForAdjacentChests();
        }
        float open = C.lerp(partialTick, chest.prevLidAngle, chest.lidAngle);
        TileEntityChest first = chest.adjacentChestXNeg != null ? chest.adjacentChestXNeg : chest.adjacentChestZNeg;
        if (first != null) {
            open = Math.max(open, C.lerp(partialTick, first.prevLidAngle, first.lidAngle));
        }
        Side side = sideOf(chest, facing);
        if (destroyStage >= 0) {
            this.bindTexture(DESTROY_STAGES[destroyStage]);
            GlStateManager.matrixMode(GL11.GL_TEXTURE);
            GlStateManager.pushMatrix();
            GlStateManager.scale(4.0F, 4.0F, 1.0F);
            GlStateManager.translate(0.0625F, 0.0625F, 0.0625F);
            GlStateManager.matrixMode(GL11.GL_MODELVIEW);
        }
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        this.draw(age, side, facing, open, destroyStage < 0, alpha);
        GlStateManager.popMatrix();
        if (destroyStage >= 0) {
            GlStateManager.matrixMode(GL11.GL_TEXTURE);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(GL11.GL_MODELVIEW);
        }
    }

    private void draw(WeatherState age, Side side, EnumFacing facing, float open, boolean textured, float alpha) {
        if (textured) {
            Draw.bind(TEXTURES[age.ordinal()][side.ordinal()]);
        }
        GlStateManager.enableDepth();
        GlStateManager.depthFunc(GL11.GL_LEQUAL);
        GlStateManager.depthMask(true);
        GlStateManager.enableRescaleNormal();
        GlStateManager.color(1.0F, 1.0F, 1.0F, alpha);
        GlStateManager.translate(0.5F, 0.5F, 0.5F);
        GlStateManager.rotate(-facing.getHorizontalAngle(), 0.0F, 1.0F, 0.0F);
        GlStateManager.translate(-0.5F, -0.5F, -0.5F);
        this.shapes[side.ordinal()].render(open);
        GlStateManager.disableRescaleNormal();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    void renderItem(WeatherState age) {
        this.draw(age, Side.SINGLE, EnumFacing.SOUTH, 0.0F, true, 1.0F);
    }
}
