package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.EffectType;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Potions;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModEffects {
    public static final DeferredRegister<Effect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.POTIONS, OneTwentyOneMod.MOD_ID);
    public static final DeferredRegister<Potion> POTIONS =
            DeferredRegister.create(ForgeRegistries.POTION_TYPES, OneTwentyOneMod.MOD_ID);

    public static final RegistryObject<Effect> TRIAL_OMEN = EFFECTS.register("trial_omen", () -> new SimpleEffect(EffectType.NEUTRAL, 0x16A6A6));
    public static final RegistryObject<Effect> RAID_OMEN = EFFECTS.register("raid_omen", () -> new SimpleEffect(EffectType.NEUTRAL, 0xDE4058));
    public static final RegistryObject<Effect> WIND_CHARGED = EFFECTS.register("wind_charged", () -> new SimpleEffect(EffectType.HARMFUL, 0xBDC9FF));
    public static final RegistryObject<Effect> WEAVING = EFFECTS.register("weaving", () -> new SimpleEffect(EffectType.HARMFUL, 0x78695A));
    public static final RegistryObject<Effect> OOZING = EFFECTS.register("oozing", () -> new SimpleEffect(EffectType.HARMFUL, 0x99FFA3));
    public static final RegistryObject<Effect> INFESTED = EFFECTS.register("infested", () -> new SimpleEffect(EffectType.HARMFUL, 0x8C9B8C));

    public static final RegistryObject<Potion> WIND_CHARGED_POTION = POTIONS.register("wind_charged",
            () -> new Potion("wind_charged", new EffectInstance(WIND_CHARGED.get(), 3600)));
    public static final RegistryObject<Potion> WEAVING_POTION = POTIONS.register("weaving",
            () -> new Potion("weaving", new EffectInstance(WEAVING.get(), 3600)));
    public static final RegistryObject<Potion> OOZING_POTION = POTIONS.register("oozing",
            () -> new Potion("oozing", new EffectInstance(OOZING.get(), 3600)));
    public static final RegistryObject<Potion> INFESTED_POTION = POTIONS.register("infested",
            () -> new Potion("infested", new EffectInstance(INFESTED.get(), 3600)));

    private ModEffects() {}

    public static void register(IEventBus eventBus) {
        EFFECTS.register(eventBus);
        POTIONS.register(eventBus);
    }

    public static void registerBrewingRecipes() {
        addPotionBrew(ModItems.BREEZE_ROD.get(), WIND_CHARGED_POTION.get());
        addPotionBrew(Items.COBWEB, WEAVING_POTION.get());
        addPotionBrew(Items.SLIME_BLOCK, OOZING_POTION.get());
        addPotionBrew(Items.STONE, INFESTED_POTION.get());
    }

    private static void addPotionBrew(net.minecraft.item.Item reagent, Potion out) {
        ItemStack awkward = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.AWKWARD);
        ItemStack result = PotionUtils.setPotion(new ItemStack(Items.POTION), out);
        BrewingRecipeRegistry.addRecipe(Ingredient.of(awkward), Ingredient.of(reagent), result);
        ItemStack splashOut = PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), out);
        BrewingRecipeRegistry.addRecipe(Ingredient.of(result), Ingredient.of(Items.GUNPOWDER), splashOut);
        ItemStack lingerOut = PotionUtils.setPotion(new ItemStack(Items.LINGERING_POTION), out);
        BrewingRecipeRegistry.addRecipe(Ingredient.of(splashOut), Ingredient.of(Items.DRAGON_BREATH), lingerOut);
    }

    private static final class SimpleEffect extends Effect {
        SimpleEffect(EffectType category, int color) {
            super(category, color);
        }
    }
}
