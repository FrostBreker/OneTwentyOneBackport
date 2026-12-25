package fr.frostbreker.onetwentyone.copper.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.Draw;
import fr.frostbreker.onetwentyone.client.SimpleLayer;
import fr.frostbreker.onetwentyone.compat.WeatheringCopper.WeatherState;
import fr.frostbreker.onetwentyone.copper.CopperGolem;
import fr.frostbreker.onetwentyone.copper.CopperStatueBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Locale;

@SideOnly(Side.CLIENT)
public class CopperGolemRenderer extends RenderLiving<CopperGolem> {
    private final CopperGolemModel model;

    public CopperGolemRenderer(RenderManager manager) {
        super(manager, new CopperGolemModel(GolemShapes.create(CopperStatueBlock.Pose.STANDING).bakeRoot()), 0.5F);
        this.model = (CopperGolemModel) this.mainModel;
        this.addLayer(new SimpleLayer<CopperGolem>((golem, limbSwing, limbSwingAmount, partialTick, age, headYaw, headPitch, scale) -> {
            if (!golem.isInvisible()) {
                Draw.bind(texture(golem.getAge(), "_eyes"));
                Draw.bright(() -> Draw.translucent(() -> this.model.render(golem, limbSwing, limbSwingAmount, age, headYaw, headPitch, scale)));
            }
        }));
        this.addLayer(new SimpleLayer<CopperGolem>((golem, limbSwing, limbSwingAmount, partialTick, age, headYaw, headPitch, scale) -> {
            this.hold(golem, golem.getHeldItemMainhand(), golem.getPrimaryHand());
            this.hold(golem, golem.getHeldItemOffhand(), golem.getPrimaryHand().opposite());
        }));
        this.addLayer(new SimpleLayer<CopperGolem>((golem, limbSwing, limbSwingAmount, partialTick, age, headYaw, headPitch, scale) -> {
            if (golem.getAntennaItem().getItem() instanceof ItemBlock item) {
                GlStateManager.pushMatrix();
                this.model.translateToAntenna();
                GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
                GlStateManager.translate(-0.5D, -1.5D, 0.5D);
                Draw.bind(TextureMap.LOCATION_BLOCKS_TEXTURE);
                Minecraft.getMinecraft().getBlockRendererDispatcher().renderBlockBrightness(item.getBlock().getStateFromMeta(golem.getAntennaItem().getMetadata()), 1.0F);
                GlStateManager.popMatrix();
            }
        }));
    }

    private void hold(CopperGolem golem, ItemStack stack, EnumHandSide arm) {
        if (stack.isEmpty()) {
            return;
        }
        boolean left = arm == EnumHandSide.LEFT;
        GlStateManager.pushMatrix();
        this.model.translateToHand(arm);
        GlStateManager.rotate(-90.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.translate((left ? -1.0F : 1.0F) / 16.0F, 0.125F, -0.625F);
        Minecraft.getMinecraft().getItemRenderer().renderItemSide(golem, stack, left ? ItemCameraTransforms.TransformType.THIRD_PERSON_LEFT_HAND
                : ItemCameraTransforms.TransformType.THIRD_PERSON_RIGHT_HAND, left);
        GlStateManager.popMatrix();
    }

    static ResourceLocation texture(WeatherState age, String suffix) {
        String prefix = age == WeatherState.UNAFFECTED ? "" : age.name().toLowerCase(Locale.ROOT) + "_";
        return OneTwentyOneMod.id("textures/entity/copper_golem/" + prefix + "copper_golem" + suffix + ".png");
    }

    @Override
    protected ResourceLocation getEntityTexture(CopperGolem golem) {
        return texture(golem.getAge(), "");
    }
}
