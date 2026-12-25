package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.common.compat.DeferredRegister;
import fr.frostbreker.onetwentyone.common.compat.RegistryObject;
import fr.frostbreker.onetwentyone.enchantment.MaceEnchantment;
import net.minecraft.enchantment.Enchantment;

public final class ModEnchantments {
    public static final DeferredRegister<Enchantment> ENCHANTMENTS =
            DeferredRegister.create(Enchantment.class);

    public static final RegistryObject<Enchantment> DENSITY = ENCHANTMENTS.register("density",
            () -> new MaceEnchantment(Enchantment.Rarity.UNCOMMON, 5, 5, 8, false));

    public static final RegistryObject<Enchantment> BREACH = ENCHANTMENTS.register("breach",
            () -> new MaceEnchantment(Enchantment.Rarity.RARE, 4, 15, 9, false));

    public static final RegistryObject<Enchantment> WIND_BURST = ENCHANTMENTS.register("wind_burst",
            () -> new MaceEnchantment(Enchantment.Rarity.RARE, 3, 15, 9, true));

    private ModEnchantments() {
    }
}
