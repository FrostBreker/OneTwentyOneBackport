package fr.frostbreker.onetwentyone.event;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.init.ModEnchantments;
import fr.frostbreker.onetwentyone.item.ItemMace;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Mace damage as in vanilla 1.21: the smash bonus is added to the melee hit itself
 * (crit-scaled, no second hurt call), and Breach lowers armor effectiveness by 0.15 per level.
 */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class MaceCombatEvents {
    private static final Map<EntityPlayer, Float> CRIT_MULTIPLIER = new WeakHashMap<>();

    private MaceCombatEvents() {}

    @SubscribeEvent
    public static void onCriticalHit(CriticalHitEvent event) {
        EntityPlayer player = event.getEntityPlayer();
        if (!(player.getHeldItemMainhand().getItem() instanceof ItemMace)) return;
        boolean crit = event.getResult() == Event.Result.ALLOW
                || (event.getResult() == Event.Result.DEFAULT && event.isVanillaCritical());
        CRIT_MULTIPLIER.put(player, crit ? event.getDamageModifier() : 1.0F);
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        DamageSource source = event.getSource();
        if (!(source.getImmediateSource() instanceof EntityLivingBase) || source.getImmediateSource() != source.getTrueSource()) return;
        EntityLivingBase attacker = (EntityLivingBase) source.getImmediateSource();
        ItemStack stack = attacker.getHeldItemMainhand();
        if (!(stack.getItem() instanceof ItemMace)) return;
        EntityLivingBase target = event.getEntityLiving();

        float amount = event.getAmount();
        if (attacker.fallDistance > 1.5F && !attacker.isElytraFlying()) {
            Float crit = attacker instanceof EntityPlayer ? CRIT_MULTIPLIER.remove(attacker) : null;
            amount += ItemMace.getSmashBonus(stack, attacker.fallDistance) * (crit != null ? crit : 1.0F);
        }

        int breach = EnchantmentHelper.getEnchantmentLevel(ModEnchantments.BREACH, stack);
        if (breach > 0 && !source.isUnblockable()) {
            amount = applyBreach(amount, target.getTotalArmorValue(),
                    (float) target.getEntityAttribute(SharedMonsterAttributes.ARMOR_TOUGHNESS).getAttributeValue(), breach);
        }
        event.setAmount(amount);
    }

    /** Pre-armor damage that, after normal armor, equals vanilla 1.21 damage with Breach. */
    static float applyBreach(float damage, float armor, float toughness, int level) {
        if (armor <= 0.0F) return damage;
        float wanted = damage * (1.0F - Math.max(0.0F, armorFraction(damage, armor, toughness) - 0.15F * level));
        float low = damage;
        float high = damage * 5.0F;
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
