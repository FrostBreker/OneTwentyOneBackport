package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.spring.SpringToLife;
import fr.frostbreker.onetwentyone.trade.WanderingTrades;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WanderingTrader.class)
public abstract class WanderingTraderMixin extends AbstractVillager {
    private WanderingTraderMixin(EntityType<? extends AbstractVillager> type, Level level) {
        super(type, level);
    }

    @Inject(method = "updateTrades", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$newTrades(CallbackInfo info) {
        VillagerTrades.ItemListing[] common = VillagerTrades.WANDERING_TRADER_TRADES.get(1);
        VillagerTrades.ItemListing[] special = VillagerTrades.WANDERING_TRADER_TRADES.get(2);
        if (SpringToLife.isEnabled() && common != null && special != null) {
            MerchantOffers offers = this.getOffers();
            this.addOffersFromItemListings(offers, WanderingTrades.PURCHASES, WanderingTrades.BOUGHT);
            this.addOffersFromItemListings(offers, special, WanderingTrades.SPECIAL);
            this.addOffersFromItemListings(offers, common, WanderingTrades.COMMON);
            info.cancel();
        }
    }
}
