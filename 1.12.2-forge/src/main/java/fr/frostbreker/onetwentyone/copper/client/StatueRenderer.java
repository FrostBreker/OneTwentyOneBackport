package fr.frostbreker.onetwentyone.copper.client;

import fr.frostbreker.onetwentyone.client.Draw;
import fr.frostbreker.onetwentyone.compat.WeatheringCopper.WeatherState;
import fr.frostbreker.onetwentyone.compat.model.ModelPart;
import fr.frostbreker.onetwentyone.copper.CopperStatueBlock;
import fr.frostbreker.onetwentyone.copper.CopperStatueBlockEntity;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.EnumMap;
import java.util.Map;

@SideOnly(Side.CLIENT)
public class StatueRenderer extends TileEntitySpecialRenderer<CopperStatueBlockEntity> {
    private final Map<CopperStatueBlock.Pose, ModelPart> shapes = new EnumMap<>(CopperStatueBlock.Pose.class);

    public StatueRenderer() {
        for (CopperStatueBlock.Pose pose : CopperStatueBlock.Pose.values()) {
            this.shapes.put(pose, GolemShapes.create(pose).bakeRoot());
        }
    }

    @Override
    public void render(CopperStatueBlockEntity statue, double x, double y, double z, float partialTick, int destroyStage, float alpha) {
        IBlockState state = statue.hasWorld() ? statue.getWorld().getBlockState(statue.getPos()) : null;
        if (state == null || !(state.getBlock() instanceof CopperStatueBlock block)) {
            return;
        }
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5D, y, z + 0.5D);
        this.draw(state.getValue(CopperStatueBlock.POSE), block.getOxidation(), state.getValue(CopperStatueBlock.FACING));
        GlStateManager.popMatrix();
    }

    void draw(CopperStatueBlock.Pose pose, WeatherState age, EnumFacing facing) {
        ModelPart root = this.shapes.get(pose);
        ModelPart golem = root.getChild(GolemShapes.ROOT);
        golem.rotationPointY = 0.0F;
        golem.rotateAngleY = facing.getOpposite().getHorizontalAngle() * Later.DEG_TO_RAD;
        golem.rotateAngleZ = (float) Math.PI;
        Draw.bind(CopperGolemRenderer.texture(age, ""));
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableRescaleNormal();
        GlStateManager.disableCull();
        root.render(0.0625F);
        GlStateManager.enableCull();
        GlStateManager.disableRescaleNormal();
    }
}
