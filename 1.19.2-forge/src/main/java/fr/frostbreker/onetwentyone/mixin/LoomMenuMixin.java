package fr.frostbreker.onetwentyone.mixin;

import com.google.common.collect.ImmutableList;
import fr.frostbreker.onetwentyone.bundle.Bundles;
import net.minecraft.core.Holder;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BannerPatterns;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/** Bricks and the curly border need their own item. A tag of this version cannot take back what the game put in it. */
@Mixin(LoomMenu.class)
public abstract class LoomMenuMixin {
    @Inject(method = "getSelectablePatterns(Lnet/minecraft/world/item/ItemStack;)Ljava/util/List;", at = @At("RETURN"), cancellable = true)
    private void onetwentyone$needItem(ItemStack pattern, CallbackInfoReturnable<List<Holder<BannerPattern>>> info) {
        if (pattern.isEmpty() && Bundles.isEnabled()) {
            info.setReturnValue(info.getReturnValue().stream().filter(holder -> !holder.is(BannerPatterns.BRICKS) && !holder.is(BannerPatterns.CURLY_BORDER))
                    .collect(ImmutableList.toImmutableList()));
        }
    }
}
