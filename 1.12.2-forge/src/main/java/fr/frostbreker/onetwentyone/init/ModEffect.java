package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** An effect without power of its own: the events of the mod give it one. Its icon is a picture of the mod. */
public class ModEffect extends Potion {
    private static final int ICON = 18;
    private final ResourceLocation icon;

    public ModEffect(String name, boolean harmful, int color) {
        super(harmful, color);
        this.setPotionName("effect.onetwentyone." + name);
        this.icon = OneTwentyOneMod.id("textures/mob_effect/" + name + ".png");
    }

    @Override
    public boolean hasStatusIcon() {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderInventoryEffect(int x, int y, PotionEffect effect, Minecraft minecraft) {
        this.draw(minecraft, x + 6, y + 7, 1.0F);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderHUDEffect(int x, int y, PotionEffect effect, Minecraft minecraft, float alpha) {
        this.draw(minecraft, x + 3, y + 3, alpha);
    }

    @SideOnly(Side.CLIENT)
    private void draw(Minecraft minecraft, int x, int y, float alpha) {
        minecraft.getTextureManager().bindTexture(this.icon);
        GlStateManager.enableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, alpha);
        Gui.drawModalRectWithCustomSizedTexture(x, y, 0.0F, 0.0F, ICON, ICON, ICON, ICON);
    }
}
