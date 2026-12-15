package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.effect.PotionTrialOmen;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.PotionTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionHelper;
import net.minecraft.potion.PotionType;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class ModEffects {
    public static final Potion TRIAL_OMEN = new PotionTrialOmen();
    public static final Potion WIND_CHARGED = new SimplePotion("wind_charged", true, 0xBDC9FF);
    public static final Potion WEAVING = new SimplePotion("weaving", true, 0x78695A);
    public static final Potion OOZING = new SimplePotion("oozing", true, 0x99FFA3);
    public static final Potion INFESTED = new SimplePotion("infested", true, 0x8C9B8C);

    public static final PotionType WIND_CHARGED_POTION = new PotionType("wind_charged", new PotionEffect(WIND_CHARGED, 3600))
            .setRegistryName(OneTwentyOneMod.id("wind_charged"));
    public static final PotionType WEAVING_POTION = new PotionType("weaving", new PotionEffect(WEAVING, 3600))
            .setRegistryName(OneTwentyOneMod.id("weaving"));
    public static final PotionType OOZING_POTION = new PotionType("oozing", new PotionEffect(OOZING, 3600))
            .setRegistryName(OneTwentyOneMod.id("oozing"));
    public static final PotionType INFESTED_POTION = new PotionType("infested", new PotionEffect(INFESTED, 3600))
            .setRegistryName(OneTwentyOneMod.id("infested"));

    private ModEffects() {}

    @SubscribeEvent
    public static void registerPotions(RegistryEvent.Register<Potion> event) {
        event.getRegistry().registerAll(TRIAL_OMEN, WIND_CHARGED, WEAVING, OOZING, INFESTED);
    }

    @SubscribeEvent
    public static void registerPotionTypes(RegistryEvent.Register<PotionType> event) {
        event.getRegistry().registerAll(WIND_CHARGED_POTION, WEAVING_POTION, OOZING_POTION, INFESTED_POTION);
    }

    public static void registerBrewingRecipes() {
        PotionHelper.addMix(PotionTypes.AWKWARD, ModItems.BREEZE_ROD, WIND_CHARGED_POTION);
        PotionHelper.addMix(PotionTypes.AWKWARD, Item.getItemFromBlock(Blocks.WEB), WEAVING_POTION);
        PotionHelper.addMix(PotionTypes.AWKWARD, Item.getItemFromBlock(Blocks.SLIME_BLOCK), OOZING_POTION);
        PotionHelper.addMix(PotionTypes.AWKWARD, Item.getItemFromBlock(Blocks.STONE), INFESTED_POTION);
    }

    private static final class SimplePotion extends Potion {
        SimplePotion(String name, boolean bad, int color) {
            super(bad, color);
            this.setRegistryName(OneTwentyOneMod.id(name));
            this.setPotionName("effect." + OneTwentyOneMod.MOD_ID + "." + name);
        }
    }
}
