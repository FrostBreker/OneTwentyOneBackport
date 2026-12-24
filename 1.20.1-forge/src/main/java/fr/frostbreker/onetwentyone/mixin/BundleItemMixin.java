package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.bundle.BundleActions;
import fr.frostbreker.onetwentyone.bundle.BundleView;
import fr.frostbreker.onetwentyone.bundle.Bundles;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Optional;

/** Bundles are no experiment any more, and they are handled like in 1.21.2. */
@Mixin(BundleItem.class)
public abstract class BundleItemMixin extends Item {
    private BundleItemMixin(Properties properties) {
        super(properties);
    }

    @Override
    public FeatureFlagSet requiredFeatures() {
        return Bundles.isEnabled() ? FeatureFlags.VANILLA_SET : super.requiredFeatures();
    }

    @Inject(method = "overrideStackedOnOther", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$clickSlot(ItemStack bundle, Slot slot, ClickAction action, Player player, CallbackInfoReturnable<Boolean> callback) {
        if (Bundles.isEnabled()) {
            callback.setReturnValue(BundleActions.clickSlot(bundle, slot, action, player));
        }
    }

    @Inject(method = "overrideOtherStackedOnMe", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$clickBundle(ItemStack bundle, ItemStack carried, Slot slot, ClickAction action, Player player, SlotAccess cursor,
                                          CallbackInfoReturnable<Boolean> callback) {
        if (Bundles.isEnabled()) {
            callback.setReturnValue(BundleActions.clickBundle(bundle, carried, slot, action, player, cursor));
        }
    }

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$holdToEmpty(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> callback) {
        if (Bundles.isEnabled()) {
            player.startUsingItem(hand);
            callback.setReturnValue(InteractionResultHolder.success(player.getItemInHand(hand)));
        }
    }

    @Override
    public int getUseDuration(ItemStack bundle) {
        return Bundles.isEnabled() ? BundleActions.useTime() : super.getUseDuration(bundle);
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack bundle, int remaining) {
        if (Bundles.isEnabled() && user instanceof Player player) {
            BundleActions.useTick(level, player, bundle, remaining);
        }
    }

    @Inject(method = "getBarColor", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$redWhenFull(ItemStack bundle, CallbackInfoReturnable<Integer> callback) {
        if (Bundles.isEnabled()) {
            callback.setReturnValue(BundleActions.weight(bundle) >= BundleActions.CAPACITY ? Mth.color(1.0F, 0.33F, 0.33F) : Mth.color(0.44F, 0.53F, 1.0F));
        }
    }

    @Inject(method = "getTooltipImage", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$showGrid(ItemStack bundle, CallbackInfoReturnable<Optional<TooltipComponent>> callback) {
        if (Bundles.isEnabled()) {
            callback.setReturnValue(Optional.of(new BundleView(BundleActions.contents(bundle), BundleActions.weight(bundle), BundleActions.chosen(bundle))));
        }
    }

    @Inject(method = "appendHoverText", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$hideNumbers(ItemStack bundle, Level level, List<Component> lines, TooltipFlag flag, CallbackInfo callback) {
        if (Bundles.isEnabled()) {
            callback.cancel();
        }
    }
}
