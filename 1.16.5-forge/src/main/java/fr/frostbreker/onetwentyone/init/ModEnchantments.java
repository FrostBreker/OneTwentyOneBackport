package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.enchantment.MaceEnchantment;
import net.minecraft.enchantment.Enchantment;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModEnchantments {
    public static final DeferredRegister<Enchantment> ENCHANTMENTS =
            DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, OneTwentyOneMod.MOD_ID);

    public static final RegistryObject<Enchantment> DENSITY = ENCHANTMENTS.register("density",
            () -> new MaceEnchantment(Enchantment.Rarity.UNCOMMON, 5, 5, 8, false));

    public static final RegistryObject<Enchantment> BREACH = ENCHANTMENTS.register("breach",
            () -> new MaceEnchantment(Enchantment.Rarity.RARE, 4, 15, 9, false));

    public static final RegistryObject<Enchantment> WIND_BURST = ENCHANTMENTS.register("wind_burst",
            () -> new MaceEnchantment(Enchantment.Rarity.RARE, 3, 15, 9, true));

    private ModEnchantments() {
    }

    public static void register(IEventBus eventBus) {
        ENCHANTMENTS.register(eventBus);
    }
}
