package fr.frostbreker.onetwentyone.wolf;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Locale;

/** The seven voices of the wolf since 1.21.5. The classic one is the voice of the older versions. */
public enum WolfVoice {
    CLASSIC,
    PUGLIN,
    SAD,
    ANGRY,
    GRUMPY,
    BIG,
    CUTE;

    private static final String PREFIX = "entity.wolf.";

    public String id() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    public static WolfVoice byName(String name) {
        String id = name.substring(name.indexOf(':') + 1);
        for (WolfVoice voice : values()) {
            if (voice.id().equals(id)) {
                return voice;
            }
        }
        return CLASSIC;
    }

    public static WolfVoice random(RandomSource random) {
        return values()[random.nextInt(values().length)];
    }

    /** The sound of this voice in place of the classic one. Any other sound stays as it is. */
    public SoundEvent say(SoundEvent classic) {
        if (this == CLASSIC || classic == null || !classic.getLocation().getNamespace().equals("minecraft") || !classic.getLocation().getPath().startsWith(PREFIX)) {
            return classic;
        }
        ResourceLocation id = OneTwentyOneMod.id("entity.wolf_" + this.id() + "." + classic.getLocation().getPath().substring(PREFIX.length()));
        SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(id);
        return sound == null ? classic : sound;
    }
}
