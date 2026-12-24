package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.spring.SpringToLife;
import fr.frostbreker.onetwentyone.trade.WanderingTrades;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.merchant.villager.AbstractVillagerEntity;
import net.minecraft.entity.merchant.villager.VillagerTrades;
import net.minecraft.entity.merchant.villager.WanderingTraderEntity;
import net.minecraft.item.MerchantOffers;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WanderingTraderEntity.class)
public abstract class WanderingTraderMixin extends AbstractVillagerEntity {
    private WanderingTraderMixin(EntityType<? extends AbstractVillagerEntity> type, World level) {
        super(type, level);
    }

    @Inject(method = "updateTrades", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$newTrades(CallbackInfo info) {
        VillagerTrades.ITrade[] common = VillagerTrades.WANDERING_TRADER_TRADES.get(1);
        VillagerTrades.ITrade[] special = VillagerTrades.WANDERING_TRADER_TRADES.get(2);
        if (SpringToLife.isEnabled() && common != null && special != null) {
            MerchantOffers offers = this.getOffers();
            this.addOffersFromItemListings(offers, WanderingTrades.PURCHASES, WanderingTrades.BOUGHT);
            this.addOffersFromItemListings(offers, special, WanderingTrades.SPECIAL);
            this.addOffersFromItemListings(offers, common, WanderingTrades.COMMON);
            info.cancel();
        }
    }
}
