package fr.frostbreker.onetwentyone.bundle;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** Carries up to 64 items of different kinds. Held in use, it empties bit by bit. */
public class BundleItem extends Item {
    private static final int BLUE = 0x7087FF;
    private static final int RED = 0xFF5454;
    private static final int BAR_WIDTH = 13;

    public BundleItem(Properties properties) {
        super(properties);
    }

    @Override
    public ActionResult<ItemStack> use(World level, PlayerEntity player, Hand hand) {
        player.startUsingItem(hand);
        return ActionResult.success(player.getItemInHand(hand));
    }

    @Override
    public int getUseDuration(ItemStack bundle) {
        return BundleActions.useTime();
    }

    @Override
    public void onUseTick(World level, LivingEntity user, ItemStack bundle, int remaining) {
        if (user instanceof PlayerEntity player) {
            BundleActions.useTick(level, player, bundle, remaining);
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
