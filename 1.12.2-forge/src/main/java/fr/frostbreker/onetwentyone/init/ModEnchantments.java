package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.enchantment.EnchantmentMace;
import net.minecraft.enchantment.Enchantment;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class ModEnchantments {
    public static final Enchantment DENSITY = new EnchantmentMace("density", Enchantment.Rarity.COMMON, 5, false);
    public static final Enchantment BREACH = new EnchantmentMace("breach", Enchantment.Rarity.RARE, 4, false);
    public static final Enchantment WIND_BURST = new EnchantmentMace("wind_burst", Enchantment.Rarity.VERY_RARE, 3, true);

    private ModEnchantments() {}

    @SubscribeEvent
    public static void registerEnchantments(RegistryEvent.Register<Enchantment> event) {
        event.getRegistry().registerAll(DENSITY, BREACH, WIND_BURST);
    }
}
