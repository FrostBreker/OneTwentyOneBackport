package fr.frostbreker.onetwentyone.mixin;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.ParrotEntity;
import net.minecraft.util.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(ParrotEntity.class)
public interface ParrotAccessor {
    @Accessor("MOB_SOUND_MAP")
    static Map<EntityType<?>, SoundEvent> getMobSounds() {
        throw new AssertionError();
    }
}
