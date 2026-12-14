package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.effect.TrialOmenEffect;
import net.minecraft.potion.Effect;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModEffects {
    public static final DeferredRegister<Effect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.POTIONS, OneTwentyOneMod.MOD_ID);

    public static final RegistryObject<Effect> TRIAL_OMEN = EFFECTS.register("trial_omen", TrialOmenEffect::new);

    private ModEffects() {}

    public static void register(IEventBus eventBus) {
        EFFECTS.register(eventBus);
    }
}
