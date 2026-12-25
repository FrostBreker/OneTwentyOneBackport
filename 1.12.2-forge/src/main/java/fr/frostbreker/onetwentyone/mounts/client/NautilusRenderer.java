package fr.frostbreker.onetwentyone.mounts.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.Draw;
import fr.frostbreker.onetwentyone.client.SimpleLayer;
import fr.frostbreker.onetwentyone.compat.model.ModelPart;
import fr.frostbreker.onetwentyone.mounts.nautilus.AbstractNautilus;
import fr.frostbreker.onetwentyone.mounts.nautilus.NautilusArmorItem;
import fr.frostbreker.onetwentyone.mounts.nautilus.ZombieNautilus;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Draws both nautiluses with their armor and their saddle. */
@SideOnly(Side.CLIENT)
public class NautilusRenderer extends RenderLiving<AbstractNautilus> {
    private static final ResourceLocation LIVING = texture("nautilus/nautilus");
    private static final ResourceLocation BABY = texture("nautilus/nautilus_baby");
    private static final ResourceLocation ZOMBIE = texture("nautilus/zombie_nautilus");
    private static final ResourceLocation CORAL = texture("nautilus/zombie_nautilus_coral");
    private static final ResourceLocation SADDLE = texture("equipment/nautilus_saddle/saddle");
    private final ModelBase adult;
    private final ModelBase baby;
    private final ModelBase warm;

    public NautilusRenderer(RenderManager manager) {
        super(manager, new NautilusModel<>(NautilusModel.createAdult().bakeRoot()), 0.7F);
        this.adult = this.mainModel;
        this.baby = new NautilusModel<>(NautilusModel.createBaby().bakeRoot());
        this.warm = new NautilusModel<>(NautilusModel.createCoral().bakeRoot());
        ModelPart armor = NautilusModel.createArmor().bakeRoot();
        ModelPart saddle = NautilusModel.createSaddle().bakeRoot();
        this.addLayer(new SimpleLayer<AbstractNautilus>((nautilus, limbSwing, limbSwingAmount, partialTick, age, headYaw, headPitch, scale) -> {
            if (nautilus.isInvisible() || nautilus.isChild()) {
                return;
            }
            if (nautilus.getArmor().getItem() instanceof NautilusArmorItem item) {
                this.bindTexture(item.getTexture());
                armor.render(scale);
                if (nautilus.getArmor().hasEffect()) {
                    Draw.glint(nautilus.ticksExisted + partialTick, () -> armor.render(scale));
                }
            }
            if (nautilus.isHorseSaddled()) {
                this.bindTexture(SADDLE);
                saddle.render(scale);
            }
        }, true));
    }

    private static ResourceLocation texture(String name) {
        return OneTwentyOneMod.id("textures/entity/" + name + ".png");
    }

    @Override
    public void doRender(AbstractNautilus nautilus, double x, double y, double z, float yaw, float partialTick) {
        this.mainModel = nautilus.isChild() ? this.baby : nautilus instanceof ZombieNautilus zombie && zombie.isWarm() ? this.warm : this.adult;
        super.doRender(nautilus, x, y, z, yaw, partialTick);
    }

    @Override
    protected ResourceLocation getEntityTexture(AbstractNautilus nautilus) {
        if (nautilus instanceof ZombieNautilus zombie) {
            return zombie.isWarm() ? CORAL : ZOMBIE;
        }
        return nautilus.isChild() ? BABY : LIVING;
    }
}
