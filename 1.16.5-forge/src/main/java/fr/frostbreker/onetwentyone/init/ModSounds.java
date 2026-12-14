package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, OneTwentyOneMod.MOD_ID);

    public static final RegistryObject<SoundEvent> MUSIC_DISC_CREATOR = reg("music_disc.creator");
    public static final RegistryObject<SoundEvent> MUSIC_DISC_CREATOR_MUSIC_BOX = reg("music_disc.creator_music_box");
    public static final RegistryObject<SoundEvent> MUSIC_DISC_PRECIPICE = reg("music_disc.precipice");
    public static final RegistryObject<SoundEvent> MACE_SMASH_GROUND = reg("item.mace.smash_ground");
    public static final RegistryObject<SoundEvent> MACE_SMASH_GROUND_HEAVY = reg("item.mace.smash_ground_heavy");
    public static final RegistryObject<SoundEvent> WIND_CHARGE_BURST = reg("entity.wind_charge.wind_burst");
    public static final RegistryObject<SoundEvent> BREEZE_IDLE = reg("entity.breeze.idle");
    public static final RegistryObject<SoundEvent> BREEZE_HURT = reg("entity.breeze.hurt");
    public static final RegistryObject<SoundEvent> BREEZE_DEATH = reg("entity.breeze.death");
    public static final RegistryObject<SoundEvent> BREEZE_SHOOT = reg("entity.breeze.shoot");
    public static final RegistryObject<SoundEvent> BREEZE_JUMP = reg("entity.breeze.jump");
    public static final RegistryObject<SoundEvent> BREEZE_DEFLECT = reg("entity.breeze.deflect");
    public static final RegistryObject<SoundEvent> BOGGED_AMBIENT = reg("entity.bogged.ambient");
    public static final RegistryObject<SoundEvent> BOGGED_HURT = reg("entity.bogged.hurt");
    public static final RegistryObject<SoundEvent> BOGGED_DEATH = reg("entity.bogged.death");
    public static final RegistryObject<SoundEvent> BOGGED_STEP = reg("entity.bogged.step");
    public static final RegistryObject<SoundEvent> ARMADILLO_AMBIENT = reg("entity.armadillo.ambient");
    public static final RegistryObject<SoundEvent> ARMADILLO_HURT = reg("entity.armadillo.hurt");
    public static final RegistryObject<SoundEvent> ARMADILLO_DEATH = reg("entity.armadillo.death");
    public static final RegistryObject<SoundEvent> ARMADILLO_ROLL = reg("entity.armadillo.roll");
    public static final RegistryObject<SoundEvent> ARMADILLO_SCUTE_DROP = reg("entity.armadillo.scute_drop");
    public static final RegistryObject<SoundEvent> ARMADILLO_BRUSH = reg("entity.armadillo.brush");
    public static final RegistryObject<SoundEvent> CRAFTER_CRAFT = reg("block.crafter.craft");
    public static final RegistryObject<SoundEvent> CRAFTER_FAIL = reg("block.crafter.fail");
    public static final RegistryObject<SoundEvent> COPPER_BULB_TOGGLE = reg("block.copper_bulb.toggle");
    public static final RegistryObject<SoundEvent> TRIAL_SPAWNER_SPAWN = reg("block.trial_spawner.spawn_mob");
    public static final RegistryObject<SoundEvent> TRIAL_SPAWNER_EJECT = reg("block.trial_spawner.eject_item");
    public static final RegistryObject<SoundEvent> TRIAL_SPAWNER_OMINOUS_ACTIVATE = reg("block.trial_spawner.ominous_activate");
    public static final RegistryObject<SoundEvent> VAULT_OPEN = reg("block.vault.open_shutter");
    public static final RegistryObject<SoundEvent> VAULT_EJECT = reg("block.vault.eject_item");
    public static final RegistryObject<SoundEvent> VAULT_REJECT = reg("block.vault.reject_rewarded_player");

    private ModSounds() {}

    private static RegistryObject<SoundEvent> reg(String name) {
        return SOUNDS.register(name, () -> new SoundEvent(new ResourceLocation(OneTwentyOneMod.MOD_ID, name)));
    }

    public static void register(IEventBus eventBus) {
        SOUNDS.register(eventBus);
    }
}
