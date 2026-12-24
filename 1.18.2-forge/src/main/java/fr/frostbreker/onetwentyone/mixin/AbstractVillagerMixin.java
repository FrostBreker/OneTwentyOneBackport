package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.spring.SpringToLife;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

/** A trade that a villager cannot offer leaves its place to another one. */
@Mixin(AbstractVillager.class)
public abstract class AbstractVillagerMixin {
    @Inject(method = "addOffersFromItemListings", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$fillEveryPlace(MerchantOffers offers, VillagerTrades.ItemListing[] listings, int count, CallbackInfo info) {
        if (!SpringToLife.isEnabled()) {
            return;
        }
        AbstractVillager villager = (AbstractVillager) (Object) this;
        List<VillagerTrades.ItemListing> left = new ArrayList<>(List.of(listings));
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
