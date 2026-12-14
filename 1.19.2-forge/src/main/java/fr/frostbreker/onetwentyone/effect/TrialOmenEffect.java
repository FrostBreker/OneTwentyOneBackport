package fr.frostbreker.onetwentyone.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * Minecraft 1.21 Trial Omen effect: transforms nearby Trial Spawners into Ominous Trial Spawners.
 */
public class TrialOmenEffect extends MobEffect {
    public TrialOmenEffect() {
        super(MobEffectCategory.NEUTRAL, 0x16A6A6);
    }
}
