package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class ModSounds {
    private static final List<SoundEvent> ALL = new ArrayList<>();

    public static final SoundEvent MUSIC_DISC_CREATOR = make("music_disc.creator");
    public static final SoundEvent COPPER_GRATE_BREAK = make("block.copper_grate.break");
    public static final SoundEvent COPPER_GRATE_STEP = make("block.copper_grate.step");
    public static final SoundEvent COPPER_GRATE_PLACE = make("block.copper_grate.place");
    public static final SoundEvent COPPER_GRATE_HIT = make("block.copper_grate.hit");
    public static final SoundEvent COPPER_GRATE_FALL = make("block.copper_grate.fall");
    /** Vanilla 1.21 copper grate sound set. */
    public static final net.minecraft.block.SoundType COPPER_GRATE_SOUND = new net.minecraft.block.SoundType(1.0F, 1.0F,
            COPPER_GRATE_BREAK, COPPER_GRATE_STEP, COPPER_GRATE_PLACE, COPPER_GRATE_HIT, COPPER_GRATE_FALL);
    public static final SoundEvent MUSIC_DISC_CREATOR_MUSIC_BOX = make("music_disc.creator_music_box");
    public static final SoundEvent MUSIC_DISC_PRECIPICE = make("music_disc.precipice");
    public static final SoundEvent MACE_SMASH_GROUND = make("item.mace.smash_ground");
    public static final SoundEvent MACE_SMASH_GROUND_HEAVY = make("item.mace.smash_ground_heavy");
    public static final SoundEvent WIND_CHARGE_BURST = make("entity.wind_charge.wind_burst");
    public static final SoundEvent BREEZE_IDLE = make("entity.breeze.idle");
    public static final SoundEvent BREEZE_HURT = make("entity.breeze.hurt");
    public static final SoundEvent BREEZE_DEATH = make("entity.breeze.death");
    public static final SoundEvent BREEZE_SHOOT = make("entity.breeze.shoot");
    public static final SoundEvent BREEZE_JUMP = make("entity.breeze.jump");
    public static final SoundEvent BREEZE_DEFLECT = make("entity.breeze.deflect");
    public static final SoundEvent BOGGED_AMBIENT = make("entity.bogged.ambient");
    public static final SoundEvent BOGGED_HURT = make("entity.bogged.hurt");
    public static final SoundEvent BOGGED_DEATH = make("entity.bogged.death");
    public static final SoundEvent BOGGED_STEP = make("entity.bogged.step");
    public static final SoundEvent ARMADILLO_AMBIENT = make("entity.armadillo.ambient");
    public static final SoundEvent ARMADILLO_HURT = make("entity.armadillo.hurt");
    public static final SoundEvent ARMADILLO_DEATH = make("entity.armadillo.death");
    public static final SoundEvent ARMADILLO_ROLL = make("entity.armadillo.roll");
    public static final SoundEvent ARMADILLO_SCUTE_DROP = make("entity.armadillo.scute_drop");
    public static final SoundEvent CRAFTER_CRAFT = make("block.crafter.craft");
    public static final SoundEvent CRAFTER_FAIL = make("block.crafter.fail");
    public static final SoundEvent COPPER_BULB_TOGGLE = make("block.copper_bulb.toggle");
    public static final SoundEvent TRIAL_SPAWNER_SPAWN = make("block.trial_spawner.spawn_mob");
    public static final SoundEvent TRIAL_SPAWNER_EJECT = make("block.trial_spawner.eject_item");
    public static final SoundEvent TRIAL_SPAWNER_OMINOUS_ACTIVATE = make("block.trial_spawner.ominous_activate");
    public static final SoundEvent VAULT_OPEN = make("block.vault.open_shutter");
    public static final SoundEvent VAULT_CLOSE_SHUTTER = make("block.vault.close_shutter");
    public static final SoundEvent VAULT_EJECT = make("block.vault.eject_item");
    public static final SoundEvent VAULT_REJECT = make("block.vault.reject_rewarded_player");
    public static final SoundEvent VAULT_ACTIVATE = make("block.vault.activate");
    public static final SoundEvent VAULT_DEACTIVATE = make("block.vault.deactivate");
    public static final SoundEvent VAULT_AMBIENT = make("block.vault.ambient");
    public static final SoundEvent VAULT_INSERT_ITEM = make("block.vault.insert_item");
    public static final SoundEvent VAULT_INSERT_ITEM_FAIL = make("block.vault.insert_item_fail");

    private ModSounds() {}

    private static SoundEvent make(String name) {
        ResourceLocation id = OneTwentyOneMod.id(name);
        SoundEvent se = new SoundEvent(id).setRegistryName(id);
        ALL.add(se);
        return se;
    }

    @SubscribeEvent
    public static void registerSounds(RegistryEvent.Register<SoundEvent> event) {
        event.getRegistry().registerAll(ALL.toArray(new SoundEvent[0]));
    }
}
