package fr.frostbreker.onetwentyone.event;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.init.ModEnchantments;
import fr.frostbreker.onetwentyone.item.MaceItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Mace damage as in vanilla 1.21.
 * <ul>
 *   <li>The smash bonus is added to the melee hit itself (one hurt call, no i-frame loss) and,
 *       like vanilla, is multiplied by the critical-hit modifier.</li>
 *   <li>Breach lowers armor effectiveness by 0.15 per level (CombatRules) instead of dealing extra damage.</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MaceCombatEvents {
    /** Crit multiplier of the player's current melee attack, set just before the target is hurt. */
    private static final Map<Player, Float> CRIT_MULTIPLIER = new WeakHashMap<>();

    private MaceCombatEvents() {}

    @SubscribeEvent
    public static void onCriticalHit(CriticalHitEvent event) {
        Player player = event.getEntity();
        if (!(player.getMainHandItem().getItem() instanceof MaceItem)) return;
        boolean crit = event.getResult() == Event.Result.ALLOW
                || (event.getResult() == Event.Result.DEFAULT && event.isVanillaCritical());
        CRIT_MULTIPLIER.put(player, crit ? event.getDamageModifier() : 1.0F);
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        DamageSource source = event.getSource();
        if (!(source.getDirectEntity() instanceof LivingEntity) || source.getDirectEntity() != source.getEntity()) return;
        LivingEntity attacker = (LivingEntity) source.getDirectEntity();
        ItemStack stack = attacker.getMainHandItem();
        if (!(stack.getItem() instanceof MaceItem)) return;
        LivingEntity target = event.getEntity();

        float amount = event.getAmount();
        if (attacker.fallDistance > 1.5F && !attacker.isFallFlying()) {
            Float crit = attacker instanceof Player ? CRIT_MULTIPLIER.remove(attacker) : null;
            amount += MaceItem.getSmashBonus(stack, attacker.fallDistance) * (crit != null ? crit : 1.0F);
        }

        int breach = EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.BREACH.get(), stack);
        if (breach > 0 && !source.is(DamageTypeTags.BYPASSES_ARMOR)) {
            amount = applyBreach(amount, target.getArmorValue(),
                    (float) target.getAttributeValue(Attributes.ARMOR_TOUGHNESS), breach);
        }
        event.setAmount(amount);
    }

    /**
     * Returns the pre-armor damage that, after the normal armor reduction, equals the vanilla
     * 1.21 result where armor effectiveness is lowered by 0.15 per Breach level.
     */
    static float applyBreach(float damage, float armor, float toughness, int level) {
        if (armor <= 0.0F) return damage;
        float wanted = damage * (1.0F - Math.max(0.0F, armorFraction(damage, armor, toughness) - 0.15F * level));
        float low = damage;
        float high = damage * 5.0F; // armor never removes more than 80 %
        for (int i = 0; i < 40; i++) {
            float mid = (low + high) * 0.5F;
            if (mid * (1.0F - armorFraction(mid, armor, toughness)) < wanted) low = mid; else high = mid;
        }
        return high;
    }

    /** Same formula as CombatRules.getDamageAfterAbsorb. */
    private static float armorFraction(float damage, float armor, float toughness) {
        float f = 2.0F + toughness / 4.0F;
        float g = Math.max(armor * 0.2F, Math.min(armor - damage / f, 20.0F));
        return g / 25.0F;
    }
}
