package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.common.compat.DeferredRegister;
import fr.frostbreker.onetwentyone.common.compat.RegistryObject;
import net.minecraft.init.Blocks;
import net.minecraft.init.PotionTypes;
import net.minecraft.item.Item;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionHelper;
import net.minecraft.potion.PotionType;

public final class ModEffects {
    public static final DeferredRegister<Potion> EFFECTS = DeferredRegister.create(Potion.class);
    public static final DeferredRegister<PotionType> POTIONS = DeferredRegister.create(PotionType.class);
    /** Version 1.14 brought it with its raids. Here it only wakes the ominous trials. */
    public static final RegistryObject<Potion> BAD_OMEN = effect("bad_omen", true, 0x0B6138);
    public static final RegistryObject<Potion> TRIAL_OMEN = effect("trial_omen", false, 0x16A6A6);
    public static final RegistryObject<Potion> RAID_OMEN = effect("raid_omen", false, 0xDE4058);
    public static final RegistryObject<Potion> WIND_CHARGED = effect("wind_charged", true, 0xBDC9FF);
    public static final RegistryObject<Potion> WEAVING = effect("weaving", true, 0x78695A);
    public static final RegistryObject<Potion> OOZING = effect("oozing", true, 0x99FFA3);
    public static final RegistryObject<Potion> INFESTED = effect("infested", true, 0x8C9B8C);
    public static final RegistryObject<PotionType> WIND_CHARGED_POTION = potion("wind_charged", WIND_CHARGED);
    public static final RegistryObject<PotionType> WEAVING_POTION = potion("weaving", WEAVING);
    public static final RegistryObject<PotionType> OOZING_POTION = potion("oozing", OOZING);
    public static final RegistryObject<PotionType> INFESTED_POTION = potion("infested", INFESTED);

    private ModEffects() {
    }

    private static RegistryObject<Potion> effect(String name, boolean harmful, int color) {
        return EFFECTS.register(name, () -> new ModEffect(name, harmful, color));
    }

    private static RegistryObject<PotionType> potion(String name, RegistryObject<Potion> effect) {
        return POTIONS.register(name, () -> new PotionType("onetwentyone." + name, new PotionEffect(effect.get(), 3600)));
    }

    /** Splash, lingering and arrows follow from the mixes of the game. */
    public static void registerBrewingRecipes() {
        PotionHelper.addMix(PotionTypes.AWKWARD, ModItems.BREEZE_ROD.get(), WIND_CHARGED_POTION.get());
        PotionHelper.addMix(PotionTypes.AWKWARD, Item.getItemFromBlock(Blocks.WEB), WEAVING_POTION.get());
        PotionHelper.addMix(PotionTypes.AWKWARD, Item.getItemFromBlock(Blocks.SLIME_BLOCK), OOZING_POTION.get());
        PotionHelper.addMix(PotionTypes.AWKWARD, Item.getItemFromBlock(Blocks.STONE), INFESTED_POTION.get());
    }
}
