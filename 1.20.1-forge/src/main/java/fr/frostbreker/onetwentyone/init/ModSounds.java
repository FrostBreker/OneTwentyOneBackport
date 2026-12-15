package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, OneTwentyOneMod.MOD_ID);

    public static final RegistryObject<SoundEvent> MUSIC_DISC_CREATOR = registerSound("music_disc.creator");
    public static final RegistryObject<SoundEvent> MUSIC_DISC_CREATOR_MUSIC_BOX = registerSound("music_disc.creator_music_box");
    public static final RegistryObject<SoundEvent> MUSIC_DISC_PRECIPICE = registerSound("music_disc.precipice");

    public static final RegistryObject<SoundEvent> MACE_SMASH_GROUND = registerSound("item.mace.smash_ground");
    public static final RegistryObject<SoundEvent> MACE_SMASH_GROUND_HEAVY = registerSound("item.mace.smash_ground_heavy");
    public static final RegistryObject<SoundEvent> WIND_CHARGE_BURST = registerSound("entity.wind_charge.wind_burst");

    public static final RegistryObject<SoundEvent> BREEZE_IDLE = registerSound("entity.breeze.idle");
    public static final RegistryObject<SoundEvent> BREEZE_HURT = registerSound("entity.breeze.hurt");
    public static final RegistryObject<SoundEvent> BREEZE_DEATH = registerSound("entity.breeze.death");
    public static final RegistryObject<SoundEvent> BREEZE_SHOOT = registerSound("entity.breeze.shoot");
    public static final RegistryObject<SoundEvent> BREEZE_JUMP = registerSound("entity.breeze.jump");
    public static final RegistryObject<SoundEvent> BREEZE_DEFLECT = registerSound("entity.breeze.deflect");

    public static final RegistryObject<SoundEvent> BOGGED_AMBIENT = registerSound("entity.bogged.ambient");
    public static final RegistryObject<SoundEvent> BOGGED_HURT = registerSound("entity.bogged.hurt");
    public static final RegistryObject<SoundEvent> BOGGED_DEATH = registerSound("entity.bogged.death");
    public static final RegistryObject<SoundEvent> BOGGED_STEP = registerSound("entity.bogged.step");

    public static final RegistryObject<SoundEvent> ARMADILLO_AMBIENT = registerSound("entity.armadillo.ambient");
    public static final RegistryObject<SoundEvent> ARMADILLO_HURT = registerSound("entity.armadillo.hurt");
    public static final RegistryObject<SoundEvent> ARMADILLO_DEATH = registerSound("entity.armadillo.death");
    public static final RegistryObject<SoundEvent> ARMADILLO_ROLL = registerSound("entity.armadillo.roll");
    public static final RegistryObject<SoundEvent> ARMADILLO_SCUTE_DROP = registerSound("entity.armadillo.scute_drop");
    public static final RegistryObject<SoundEvent> ARMADILLO_BRUSH = registerSound("entity.armadillo.brush");

    public static final RegistryObject<SoundEvent> CRAFTER_CRAFT = registerSound("block.crafter.craft");
    public static final RegistryObject<SoundEvent> CRAFTER_FAIL = registerSound("block.crafter.fail");
    public static final RegistryObject<SoundEvent> COPPER_BULB_TOGGLE = registerSound("block.copper_bulb.toggle");
    public static final RegistryObject<SoundEvent> COPPER_GRATE_BREAK = registerSound("block.copper_grate.break");
    public static final RegistryObject<SoundEvent> COPPER_GRATE_STEP = registerSound("block.copper_grate.step");
    public static final RegistryObject<SoundEvent> COPPER_GRATE_PLACE = registerSound("block.copper_grate.place");
    public static final RegistryObject<SoundEvent> COPPER_GRATE_HIT = registerSound("block.copper_grate.hit");
    public static final RegistryObject<SoundEvent> COPPER_GRATE_FALL = registerSound("block.copper_grate.fall");

    public static final RegistryObject<SoundEvent> TRIAL_SPAWNER_SPAWN = registerSound("block.trial_spawner.spawn_mob");
    public static final RegistryObject<SoundEvent> TRIAL_SPAWNER_EJECT = registerSound("block.trial_spawner.eject_item");
    public static final RegistryObject<SoundEvent> TRIAL_SPAWNER_OMINOUS_ACTIVATE = registerSound("block.trial_spawner.ominous_activate");

    public static final RegistryObject<SoundEvent> VAULT_OPEN = registerSound("block.vault.open_shutter");
    public static final RegistryObject<SoundEvent> VAULT_EJECT = registerSound("block.vault.eject_item");
    public static final RegistryObject<SoundEvent> VAULT_REJECT = registerSound("block.vault.reject_rewarded_player");
    public static final RegistryObject<SoundEvent> VAULT_ACTIVATE = registerSound("block.vault.activate");
    public static final RegistryObject<SoundEvent> VAULT_AMBIENT = registerSound("block.vault.ambient");
    public static final RegistryObject<SoundEvent> VAULT_CLOSE_SHUTTER = registerSound("block.vault.close_shutter");
    public static final RegistryObject<SoundEvent> VAULT_DEACTIVATE = registerSound("block.vault.deactivate");
    public static final RegistryObject<SoundEvent> VAULT_INSERT_ITEM = registerSound("block.vault.insert_item");
    public static final RegistryObject<SoundEvent> VAULT_INSERT_ITEM_FAIL = registerSound("block.vault.insert_item_fail");
    public static final RegistryObject<SoundEvent> VAULT_BREAK = registerSound("block.vault.break");
    public static final RegistryObject<SoundEvent> VAULT_PLACE = registerSound("block.vault.place");
    public static final RegistryObject<SoundEvent> VAULT_STEP = registerSound("block.vault.step");

    private ModSounds() {
    }

    private static RegistryObject<SoundEvent> registerSound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(OneTwentyOneMod.MOD_ID, name)));
    }

    public static void register(IEventBus eventBus) {
        SOUNDS.register(eventBus);
    }
}
