package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.spring.SpringToLife;
import fr.frostbreker.onetwentyone.util.J8;
import net.minecraft.entity.merchant.villager.AbstractVillagerEntity;
import net.minecraft.entity.merchant.villager.VillagerTrades;
import net.minecraft.item.MerchantOffer;
import net.minecraft.item.MerchantOffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

/** A trade that a villager cannot offer leaves its place to another one. */
@Mixin(AbstractVillagerEntity.class)
public abstract class AbstractVillagerMixin {
    @Inject(method = "addOffersFromItemListings", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$fillEveryPlace(MerchantOffers offers, VillagerTrades.ITrade[] listings, int count, CallbackInfo info) {
        if (!SpringToLife.isEnabled()) {
            return;
        }
        AbstractVillagerEntity villager = (AbstractVillagerEntity) (Object) this;
        List<VillagerTrades.ITrade> left = new ArrayList<>(J8.listOf(listings));
        int added = 0;
        while (added < count && !left.isEmpty()) {
            MerchantOffer offer = left.remove(villager.getRandom().nextInt(left.size())).getOffer(villager, villager.getRandom());
            if (offer != null) {
                offers.add(offer);
                added++;
            }
        }
        info.cancel();
    }
}
