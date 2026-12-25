package fr.frostbreker.onetwentyone.bundle;

import fr.frostbreker.onetwentyone.common.compat.ItemProps;
import fr.frostbreker.onetwentyone.common.item.ModItem;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;

/** Carries up to 64 items of different kinds. Held in use, it empties bit by bit. */
public class BundleItem extends ModItem {
    private static final int BLUE = 0x7087FF;
    private static final int RED = 0xFF5454;
    private static final int BAR_WIDTH = 13;

    public BundleItem(ItemProps properties) {
        super(properties);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World level, EntityPlayer player, EnumHand hand) {
        player.setActiveHand(hand);
        return new ActionResult<>(EnumActionResult.SUCCESS, player.getHeldItem(hand));
    }

    @Override
    public int getMaxItemUseDuration(ItemStack bundle) {
        return BundleActions.useTime();
    }

    @Override
    public void onUsingTick(ItemStack bundle, EntityLivingBase user, int remaining) {
        if (user instanceof EntityPlayer player) {
            BundleActions.useTick(player.world, player, bundle, remaining);
        }
    }

    @Override
    public boolean showDurabilityBar(ItemStack bundle) {
        return BundleActions.weight(bundle) > 0;
    }

    @Override
    public double getDurabilityForDisplay(ItemStack bundle) {
        return 1.0D - Math.min(1 + (BAR_WIDTH - 1) * BundleActions.weight(bundle) / BundleActions.CAPACITY, BAR_WIDTH) / (double) BAR_WIDTH;
    }

    @Override
    public int getRGBDurabilityForDisplay(ItemStack bundle) {
        return BundleActions.weight(bundle) >= BundleActions.CAPACITY ? RED : BLUE;
    }
}
