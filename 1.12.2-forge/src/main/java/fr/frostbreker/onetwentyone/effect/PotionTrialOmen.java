package fr.frostbreker.onetwentyone.effect;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.potion.Potion;

public class PotionTrialOmen extends Potion {
    public PotionTrialOmen() {
        super(false, 0x16A6A6);
        this.setRegistryName(OneTwentyOneMod.id("trial_omen"));
        this.setPotionName("effect.onetwentyone.trial_omen");
    }
}
