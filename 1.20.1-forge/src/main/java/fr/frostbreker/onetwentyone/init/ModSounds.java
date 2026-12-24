package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.SoundType;
import net.minecraftforge.common.util.ForgeSoundType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.HashMap;
import java.util.Map;

/** Every sound that 1.20.2 to 1.21.11 added, under the name it has there. */
public final class ModSounds {
    private static final Map<String, SoundEvent> EVENTS = new HashMap<>();
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, OneTwentyOneMod.MOD_ID);

    public static final RegistryObject<SoundEvent> CACTUS_FLOWER_BREAK = register("block.cactus_flower.break");
    public static final RegistryObject<SoundEvent> CACTUS_FLOWER_PLACE = register("block.cactus_flower.place");

    public static final RegistryObject<SoundEvent> COBWEB_BREAK = register("block.cobweb.break");
    public static final RegistryObject<SoundEvent> COBWEB_FALL = register("block.cobweb.fall");
    public static final RegistryObject<SoundEvent> COBWEB_HIT = register("block.cobweb.hit");
    public static final RegistryObject<SoundEvent> COBWEB_PLACE = register("block.cobweb.place");
    public static final RegistryObject<SoundEvent> COBWEB_STEP = register("block.cobweb.step");

    public static final RegistryObject<SoundEvent> COPPER_BULB_BREAK = register("block.copper_bulb.break");
    public static final RegistryObject<SoundEvent> COPPER_BULB_FALL = register("block.copper_bulb.fall");
    public static final RegistryObject<SoundEvent> COPPER_BULB_HIT = register("block.copper_bulb.hit");
    public static final RegistryObject<SoundEvent> COPPER_BULB_PLACE = register("block.copper_bulb.place");
    public static final RegistryObject<SoundEvent> COPPER_BULB_STEP = register("block.copper_bulb.step");
    public static final RegistryObject<SoundEvent> COPPER_BULB_TURN_OFF = register("block.copper_bulb.turn_off");
    public static final RegistryObject<SoundEvent> COPPER_BULB_TURN_ON = register("block.copper_bulb.turn_on");

    public static final RegistryObject<SoundEvent> COPPER_CHEST_CLOSE = register("block.copper_chest.close");
    public static final RegistryObject<SoundEvent> COPPER_CHEST_OPEN = register("block.copper_chest.open");

    public static final RegistryObject<SoundEvent> COPPER_CHEST_OXIDIZED_CLOSE = register("block.copper_chest_oxidized.close");
    public static final RegistryObject<SoundEvent> COPPER_CHEST_OXIDIZED_OPEN = register("block.copper_chest_oxidized.open");

    public static final RegistryObject<SoundEvent> COPPER_CHEST_WEATHERED_CLOSE = register("block.copper_chest_weathered.close");
    public static final RegistryObject<SoundEvent> COPPER_CHEST_WEATHERED_OPEN = register("block.copper_chest_weathered.open");

    public static final RegistryObject<SoundEvent> COPPER_DOOR_CLOSE = register("block.copper_door.close");
    public static final RegistryObject<SoundEvent> COPPER_DOOR_OPEN = register("block.copper_door.open");

    public static final RegistryObject<SoundEvent> COPPER_GOLEM_STATUE_BREAK = register("block.copper_golem_statue.break");
    public static final RegistryObject<SoundEvent> COPPER_GOLEM_STATUE_FALL = register("block.copper_golem_statue.fall");
    public static final RegistryObject<SoundEvent> COPPER_GOLEM_STATUE_HIT = register("block.copper_golem_statue.hit");
    public static final RegistryObject<SoundEvent> COPPER_GOLEM_STATUE_PLACE = register("block.copper_golem_statue.place");
    public static final RegistryObject<SoundEvent> COPPER_GOLEM_STATUE_STEP = register("block.copper_golem_statue.step");

    public static final RegistryObject<SoundEvent> COPPER_GRATE_BREAK = register("block.copper_grate.break");
    public static final RegistryObject<SoundEvent> COPPER_GRATE_FALL = register("block.copper_grate.fall");
    public static final RegistryObject<SoundEvent> COPPER_GRATE_HIT = register("block.copper_grate.hit");
    public static final RegistryObject<SoundEvent> COPPER_GRATE_PLACE = register("block.copper_grate.place");
    public static final RegistryObject<SoundEvent> COPPER_GRATE_STEP = register("block.copper_grate.step");

    public static final RegistryObject<SoundEvent> COPPER_TRAPDOOR_CLOSE = register("block.copper_trapdoor.close");
    public static final RegistryObject<SoundEvent> COPPER_TRAPDOOR_OPEN = register("block.copper_trapdoor.open");

    public static final RegistryObject<SoundEvent> CRAFTER_CRAFT = register("block.crafter.craft");
    public static final RegistryObject<SoundEvent> CRAFTER_FAIL = register("block.crafter.fail");

    public static final RegistryObject<SoundEvent> CREAKING_HEART_BREAK = register("block.creaking_heart.break");
    public static final RegistryObject<SoundEvent> CREAKING_HEART_FALL = register("block.creaking_heart.fall");
    public static final RegistryObject<SoundEvent> CREAKING_HEART_HIT = register("block.creaking_heart.hit");
    public static final RegistryObject<SoundEvent> CREAKING_HEART_HURT = register("block.creaking_heart.hurt");
    public static final RegistryObject<SoundEvent> CREAKING_HEART_IDLE = register("block.creaking_heart.idle");
    public static final RegistryObject<SoundEvent> CREAKING_HEART_PLACE = register("block.creaking_heart.place");
    public static final RegistryObject<SoundEvent> CREAKING_HEART_SPAWN = register("block.creaking_heart.spawn");
    public static final RegistryObject<SoundEvent> CREAKING_HEART_STEP = register("block.creaking_heart.step");

    public static final RegistryObject<SoundEvent> DEADBUSH_IDLE = register("block.deadbush.idle");

    public static final RegistryObject<SoundEvent> DECORATED_POT_INSERT = register("block.decorated_pot.insert");
    public static final RegistryObject<SoundEvent> DECORATED_POT_INSERT_FAIL = register("block.decorated_pot.insert_fail");

    public static final RegistryObject<SoundEvent> DRIED_GHAST_AMBIENT = register("block.dried_ghast.ambient");
    public static final RegistryObject<SoundEvent> DRIED_GHAST_AMBIENT_WATER = register("block.dried_ghast.ambient_water");
    public static final RegistryObject<SoundEvent> DRIED_GHAST_BREAK = register("block.dried_ghast.break");
    public static final RegistryObject<SoundEvent> DRIED_GHAST_FALL = register("block.dried_ghast.fall");
    public static final RegistryObject<SoundEvent> DRIED_GHAST_PLACE = register("block.dried_ghast.place");
    public static final RegistryObject<SoundEvent> DRIED_GHAST_PLACE_IN_WATER = register("block.dried_ghast.place_in_water");
    public static final RegistryObject<SoundEvent> DRIED_GHAST_STEP = register("block.dried_ghast.step");
    public static final RegistryObject<SoundEvent> DRIED_GHAST_TRANSITION = register("block.dried_ghast.transition");

    public static final RegistryObject<SoundEvent> DRY_GRASS_AMBIENT = register("block.dry_grass.ambient");

    public static final RegistryObject<SoundEvent> EYEBLOSSOM_CLOSE = register("block.eyeblossom.close");
    public static final RegistryObject<SoundEvent> EYEBLOSSOM_CLOSE_LONG = register("block.eyeblossom.close_long");
    public static final RegistryObject<SoundEvent> EYEBLOSSOM_IDLE = register("block.eyeblossom.idle");
    public static final RegistryObject<SoundEvent> EYEBLOSSOM_OPEN = register("block.eyeblossom.open");
    public static final RegistryObject<SoundEvent> EYEBLOSSOM_OPEN_LONG = register("block.eyeblossom.open_long");

    public static final RegistryObject<SoundEvent> FIREFLY_BUSH_IDLE = register("block.firefly_bush.idle");

    public static final RegistryObject<SoundEvent> HANGING_SIGN_WAXED_INTERACT_FAIL = register("block.hanging_sign.waxed_interact_fail");

    public static final RegistryObject<SoundEvent> HEAVY_CORE_BREAK = register("block.heavy_core.break");
    public static final RegistryObject<SoundEvent> HEAVY_CORE_FALL = register("block.heavy_core.fall");
    public static final RegistryObject<SoundEvent> HEAVY_CORE_HIT = register("block.heavy_core.hit");
    public static final RegistryObject<SoundEvent> HEAVY_CORE_PLACE = register("block.heavy_core.place");
    public static final RegistryObject<SoundEvent> HEAVY_CORE_STEP = register("block.heavy_core.step");

    public static final RegistryObject<SoundEvent> IRON_BREAK = register("block.iron.break");
    public static final RegistryObject<SoundEvent> IRON_FALL = register("block.iron.fall");
    public static final RegistryObject<SoundEvent> IRON_HIT = register("block.iron.hit");
    public static final RegistryObject<SoundEvent> IRON_PLACE = register("block.iron.place");
    public static final RegistryObject<SoundEvent> IRON_STEP = register("block.iron.step");

    public static final RegistryObject<SoundEvent> LEAF_LITTER_BREAK = register("block.leaf_litter.break");
    public static final RegistryObject<SoundEvent> LEAF_LITTER_FALL = register("block.leaf_litter.fall");
    public static final RegistryObject<SoundEvent> LEAF_LITTER_HIT = register("block.leaf_litter.hit");
    public static final RegistryObject<SoundEvent> LEAF_LITTER_PLACE = register("block.leaf_litter.place");
    public static final RegistryObject<SoundEvent> LEAF_LITTER_STEP = register("block.leaf_litter.step");

    public static final RegistryObject<SoundEvent> PALE_HANGING_MOSS_IDLE = register("block.pale_hanging_moss.idle");

    public static final RegistryObject<SoundEvent> POLISHED_TUFF_BREAK = register("block.polished_tuff.break");
    public static final RegistryObject<SoundEvent> POLISHED_TUFF_FALL = register("block.polished_tuff.fall");
    public static final RegistryObject<SoundEvent> POLISHED_TUFF_HIT = register("block.polished_tuff.hit");
    public static final RegistryObject<SoundEvent> POLISHED_TUFF_PLACE = register("block.polished_tuff.place");
    public static final RegistryObject<SoundEvent> POLISHED_TUFF_STEP = register("block.polished_tuff.step");

    public static final RegistryObject<SoundEvent> RESIN_BREAK = register("block.resin.break");
    public static final RegistryObject<SoundEvent> RESIN_FALL = register("block.resin.fall");
    public static final RegistryObject<SoundEvent> RESIN_PLACE = register("block.resin.place");
    public static final RegistryObject<SoundEvent> RESIN_STEP = register("block.resin.step");

    public static final RegistryObject<SoundEvent> RESIN_BRICKS_BREAK = register("block.resin_bricks.break");
    public static final RegistryObject<SoundEvent> RESIN_BRICKS_FALL = register("block.resin_bricks.fall");
    public static final RegistryObject<SoundEvent> RESIN_BRICKS_HIT = register("block.resin_bricks.hit");
    public static final RegistryObject<SoundEvent> RESIN_BRICKS_PLACE = register("block.resin_bricks.place");
    public static final RegistryObject<SoundEvent> RESIN_BRICKS_STEP = register("block.resin_bricks.step");

    public static final RegistryObject<SoundEvent> SAND_IDLE = register("block.sand.idle");

    public static final RegistryObject<SoundEvent> SHELF_ACTIVATE = register("block.shelf.activate");
    public static final RegistryObject<SoundEvent> SHELF_BREAK = register("block.shelf.break");
    public static final RegistryObject<SoundEvent> SHELF_DEACTIVATE = register("block.shelf.deactivate");
    public static final RegistryObject<SoundEvent> SHELF_FALL = register("block.shelf.fall");
    public static final RegistryObject<SoundEvent> SHELF_HIT = register("block.shelf.hit");
    public static final RegistryObject<SoundEvent> SHELF_MULTI_SWAP = register("block.shelf.multi_swap");
    public static final RegistryObject<SoundEvent> SHELF_PLACE = register("block.shelf.place");
    public static final RegistryObject<SoundEvent> SHELF_PLACE_ITEM = register("block.shelf.place_item");
    public static final RegistryObject<SoundEvent> SHELF_SINGLE_SWAP = register("block.shelf.single_swap");
    public static final RegistryObject<SoundEvent> SHELF_STEP = register("block.shelf.step");
    public static final RegistryObject<SoundEvent> SHELF_TAKE_ITEM = register("block.shelf.take_item");

    public static final RegistryObject<SoundEvent> SPAWNER_BREAK = register("block.spawner.break");
    public static final RegistryObject<SoundEvent> SPAWNER_FALL = register("block.spawner.fall");
    public static final RegistryObject<SoundEvent> SPAWNER_HIT = register("block.spawner.hit");
    public static final RegistryObject<SoundEvent> SPAWNER_PLACE = register("block.spawner.place");
    public static final RegistryObject<SoundEvent> SPAWNER_STEP = register("block.spawner.step");

    public static final RegistryObject<SoundEvent> SPONGE_ABSORB = register("block.sponge.absorb");
    public static final RegistryObject<SoundEvent> SPONGE_BREAK = register("block.sponge.break");
    public static final RegistryObject<SoundEvent> SPONGE_FALL = register("block.sponge.fall");
    public static final RegistryObject<SoundEvent> SPONGE_HIT = register("block.sponge.hit");
    public static final RegistryObject<SoundEvent> SPONGE_PLACE = register("block.sponge.place");
    public static final RegistryObject<SoundEvent> SPONGE_STEP = register("block.sponge.step");

    public static final RegistryObject<SoundEvent> TRIAL_SPAWNER_ABOUT_TO_SPAWN_ITEM = register("block.trial_spawner.about_to_spawn_item");
    public static final RegistryObject<SoundEvent> TRIAL_SPAWNER_AMBIENT = register("block.trial_spawner.ambient");
    public static final RegistryObject<SoundEvent> TRIAL_SPAWNER_AMBIENT_OMINOUS = register("block.trial_spawner.ambient_ominous");
    public static final RegistryObject<SoundEvent> TRIAL_SPAWNER_BREAK = register("block.trial_spawner.break");
    public static final RegistryObject<SoundEvent> TRIAL_SPAWNER_CLOSE_SHUTTER = register("block.trial_spawner.close_shutter");
    public static final RegistryObject<SoundEvent> TRIAL_SPAWNER_DETECT_PLAYER = register("block.trial_spawner.detect_player");
    public static final RegistryObject<SoundEvent> TRIAL_SPAWNER_EJECT_ITEM = register("block.trial_spawner.eject_item");
    public static final RegistryObject<SoundEvent> TRIAL_SPAWNER_FALL = register("block.trial_spawner.fall");
    public static final RegistryObject<SoundEvent> TRIAL_SPAWNER_HIT = register("block.trial_spawner.hit");
    public static final RegistryObject<SoundEvent> TRIAL_SPAWNER_OMINOUS_ACTIVATE = register("block.trial_spawner.ominous_activate");
    public static final RegistryObject<SoundEvent> TRIAL_SPAWNER_OPEN_SHUTTER = register("block.trial_spawner.open_shutter");
    public static final RegistryObject<SoundEvent> TRIAL_SPAWNER_PLACE = register("block.trial_spawner.place");
    public static final RegistryObject<SoundEvent> TRIAL_SPAWNER_SPAWN_ITEM = register("block.trial_spawner.spawn_item");
    public static final RegistryObject<SoundEvent> TRIAL_SPAWNER_SPAWN_ITEM_BEGIN = register("block.trial_spawner.spawn_item_begin");
    public static final RegistryObject<SoundEvent> TRIAL_SPAWNER_SPAWN_MOB = register("block.trial_spawner.spawn_mob");
    public static final RegistryObject<SoundEvent> TRIAL_SPAWNER_STEP = register("block.trial_spawner.step");

    public static final RegistryObject<SoundEvent> TUFF_BRICKS_BREAK = register("block.tuff_bricks.break");
    public static final RegistryObject<SoundEvent> TUFF_BRICKS_FALL = register("block.tuff_bricks.fall");
    public static final RegistryObject<SoundEvent> TUFF_BRICKS_HIT = register("block.tuff_bricks.hit");
    public static final RegistryObject<SoundEvent> TUFF_BRICKS_PLACE = register("block.tuff_bricks.place");
    public static final RegistryObject<SoundEvent> TUFF_BRICKS_STEP = register("block.tuff_bricks.step");

    public static final RegistryObject<SoundEvent> VAULT_ACTIVATE = register("block.vault.activate");
    public static final RegistryObject<SoundEvent> VAULT_AMBIENT = register("block.vault.ambient");
    public static final RegistryObject<SoundEvent> VAULT_BREAK = register("block.vault.break");
    public static final RegistryObject<SoundEvent> VAULT_CLOSE_SHUTTER = register("block.vault.close_shutter");
    public static final RegistryObject<SoundEvent> VAULT_DEACTIVATE = register("block.vault.deactivate");
    public static final RegistryObject<SoundEvent> VAULT_EJECT_ITEM = register("block.vault.eject_item");
    public static final RegistryObject<SoundEvent> VAULT_FALL = register("block.vault.fall");
    public static final RegistryObject<SoundEvent> VAULT_HIT = register("block.vault.hit");
    public static final RegistryObject<SoundEvent> VAULT_INSERT_ITEM = register("block.vault.insert_item");
    public static final RegistryObject<SoundEvent> VAULT_INSERT_ITEM_FAIL = register("block.vault.insert_item_fail");
    public static final RegistryObject<SoundEvent> VAULT_OPEN_SHUTTER = register("block.vault.open_shutter");
    public static final RegistryObject<SoundEvent> VAULT_PLACE = register("block.vault.place");
    public static final RegistryObject<SoundEvent> VAULT_REJECT_REWARDED_PLAYER = register("block.vault.reject_rewarded_player");
    public static final RegistryObject<SoundEvent> VAULT_STEP = register("block.vault.step");

    public static final RegistryObject<SoundEvent> WET_SPONGE_BREAK = register("block.wet_sponge.break");
    public static final RegistryObject<SoundEvent> WET_SPONGE_DRIES = register("block.wet_sponge.dries");
    public static final RegistryObject<SoundEvent> WET_SPONGE_FALL = register("block.wet_sponge.fall");
    public static final RegistryObject<SoundEvent> WET_SPONGE_HIT = register("block.wet_sponge.hit");
    public static final RegistryObject<SoundEvent> WET_SPONGE_PLACE = register("block.wet_sponge.place");
    public static final RegistryObject<SoundEvent> WET_SPONGE_STEP = register("block.wet_sponge.step");

    public static final RegistryObject<SoundEvent> ARMADILLO_AMBIENT = register("entity.armadillo.ambient");
    public static final RegistryObject<SoundEvent> ARMADILLO_BRUSH = register("entity.armadillo.brush");
    public static final RegistryObject<SoundEvent> ARMADILLO_DEATH = register("entity.armadillo.death");
    public static final RegistryObject<SoundEvent> ARMADILLO_EAT = register("entity.armadillo.eat");
    public static final RegistryObject<SoundEvent> ARMADILLO_HURT = register("entity.armadillo.hurt");
    public static final RegistryObject<SoundEvent> ARMADILLO_HURT_REDUCED = register("entity.armadillo.hurt_reduced");
    public static final RegistryObject<SoundEvent> ARMADILLO_LAND = register("entity.armadillo.land");
    public static final RegistryObject<SoundEvent> ARMADILLO_PEEK = register("entity.armadillo.peek");
    public static final RegistryObject<SoundEvent> ARMADILLO_ROLL = register("entity.armadillo.roll");
    public static final RegistryObject<SoundEvent> ARMADILLO_SCUTE_DROP = register("entity.armadillo.scute_drop");
    public static final RegistryObject<SoundEvent> ARMADILLO_STEP = register("entity.armadillo.step");
    public static final RegistryObject<SoundEvent> ARMADILLO_UNROLL_FINISH = register("entity.armadillo.unroll_finish");
    public static final RegistryObject<SoundEvent> ARMADILLO_UNROLL_START = register("entity.armadillo.unroll_start");

    public static final RegistryObject<SoundEvent> BABY_NAUTILUS_AMBIENT = register("entity.baby_nautilus.ambient");
    public static final RegistryObject<SoundEvent> BABY_NAUTILUS_AMBIENT_LAND = register("entity.baby_nautilus.ambient_land");
    public static final RegistryObject<SoundEvent> BABY_NAUTILUS_DEATH = register("entity.baby_nautilus.death");
    public static final RegistryObject<SoundEvent> BABY_NAUTILUS_DEATH_LAND = register("entity.baby_nautilus.death_land");
    public static final RegistryObject<SoundEvent> BABY_NAUTILUS_EAT = register("entity.baby_nautilus.eat");
    public static final RegistryObject<SoundEvent> BABY_NAUTILUS_HURT = register("entity.baby_nautilus.hurt");
    public static final RegistryObject<SoundEvent> BABY_NAUTILUS_HURT_LAND = register("entity.baby_nautilus.hurt_land");
    public static final RegistryObject<SoundEvent> BABY_NAUTILUS_SWIM = register("entity.baby_nautilus.swim");

    public static final RegistryObject<SoundEvent> BOGGED_AMBIENT = register("entity.bogged.ambient");
    public static final RegistryObject<SoundEvent> BOGGED_DEATH = register("entity.bogged.death");
    public static final RegistryObject<SoundEvent> BOGGED_HURT = register("entity.bogged.hurt");
    public static final RegistryObject<SoundEvent> BOGGED_SHEAR = register("entity.bogged.shear");
    public static final RegistryObject<SoundEvent> BOGGED_STEP = register("entity.bogged.step");

    public static final RegistryObject<SoundEvent> BREEZE_CHARGE = register("entity.breeze.charge");
    public static final RegistryObject<SoundEvent> BREEZE_DEATH = register("entity.breeze.death");
    public static final RegistryObject<SoundEvent> BREEZE_DEFLECT = register("entity.breeze.deflect");
    public static final RegistryObject<SoundEvent> BREEZE_HURT = register("entity.breeze.hurt");
    public static final RegistryObject<SoundEvent> BREEZE_IDLE_AIR = register("entity.breeze.idle_air");
    public static final RegistryObject<SoundEvent> BREEZE_IDLE_GROUND = register("entity.breeze.idle_ground");
    public static final RegistryObject<SoundEvent> BREEZE_INHALE = register("entity.breeze.inhale");
    public static final RegistryObject<SoundEvent> BREEZE_JUMP = register("entity.breeze.jump");
    public static final RegistryObject<SoundEvent> BREEZE_LAND = register("entity.breeze.land");
    public static final RegistryObject<SoundEvent> BREEZE_SHOOT = register("entity.breeze.shoot");
    public static final RegistryObject<SoundEvent> BREEZE_SLIDE = register("entity.breeze.slide");
    public static final RegistryObject<SoundEvent> BREEZE_WHIRL = register("entity.breeze.whirl");
    public static final RegistryObject<SoundEvent> BREEZE_WIND_BURST = register("entity.breeze.wind_burst");

    public static final RegistryObject<SoundEvent> CAMEL_HUSK_AMBIENT = register("entity.camel_husk.ambient");
    public static final RegistryObject<SoundEvent> CAMEL_HUSK_DASH = register("entity.camel_husk.dash");
    public static final RegistryObject<SoundEvent> CAMEL_HUSK_DASH_READY = register("entity.camel_husk.dash_ready");
    public static final RegistryObject<SoundEvent> CAMEL_HUSK_DEATH = register("entity.camel_husk.death");
    public static final RegistryObject<SoundEvent> CAMEL_HUSK_EAT = register("entity.camel_husk.eat");
    public static final RegistryObject<SoundEvent> CAMEL_HUSK_HURT = register("entity.camel_husk.hurt");
    public static final RegistryObject<SoundEvent> CAMEL_HUSK_SADDLE = register("entity.camel_husk.saddle");
    public static final RegistryObject<SoundEvent> CAMEL_HUSK_SIT = register("entity.camel_husk.sit");
    public static final RegistryObject<SoundEvent> CAMEL_HUSK_STAND = register("entity.camel_husk.stand");
    public static final RegistryObject<SoundEvent> CAMEL_HUSK_STEP = register("entity.camel_husk.step");
    public static final RegistryObject<SoundEvent> CAMEL_HUSK_STEP_SAND = register("entity.camel_husk.step_sand");

    public static final RegistryObject<SoundEvent> COPPER_GOLEM_DEATH = register("entity.copper_golem.death");
    public static final RegistryObject<SoundEvent> COPPER_GOLEM_HURT = register("entity.copper_golem.hurt");
    public static final RegistryObject<SoundEvent> COPPER_GOLEM_ITEM_DROP = register("entity.copper_golem.item_drop");
    public static final RegistryObject<SoundEvent> COPPER_GOLEM_ITEM_NO_DROP = register("entity.copper_golem.item_no_drop");
    public static final RegistryObject<SoundEvent> COPPER_GOLEM_NO_ITEM_GET = register("entity.copper_golem.no_item_get");
    public static final RegistryObject<SoundEvent> COPPER_GOLEM_NO_ITEM_NO_GET = register("entity.copper_golem.no_item_no_get");
    public static final RegistryObject<SoundEvent> COPPER_GOLEM_SHEAR = register("entity.copper_golem.shear");
    public static final RegistryObject<SoundEvent> COPPER_GOLEM_SPAWN = register("entity.copper_golem.spawn");
    public static final RegistryObject<SoundEvent> COPPER_GOLEM_SPIN = register("entity.copper_golem.spin");
    public static final RegistryObject<SoundEvent> COPPER_GOLEM_STEP = register("entity.copper_golem.step");

    public static final RegistryObject<SoundEvent> COPPER_GOLEM_BECOME_STATUE = register("entity.copper_golem_become_statue");

    public static final RegistryObject<SoundEvent> COPPER_GOLEM_OXIDIZED_DEATH = register("entity.copper_golem_oxidized.death");
    public static final RegistryObject<SoundEvent> COPPER_GOLEM_OXIDIZED_HURT = register("entity.copper_golem_oxidized.hurt");
    public static final RegistryObject<SoundEvent> COPPER_GOLEM_OXIDIZED_SPIN = register("entity.copper_golem_oxidized.spin");
    public static final RegistryObject<SoundEvent> COPPER_GOLEM_OXIDIZED_STEP = register("entity.copper_golem_oxidized.step");

    public static final RegistryObject<SoundEvent> COPPER_GOLEM_WEATHERED_DEATH = register("entity.copper_golem_weathered.death");
    public static final RegistryObject<SoundEvent> COPPER_GOLEM_WEATHERED_HURT = register("entity.copper_golem_weathered.hurt");
    public static final RegistryObject<SoundEvent> COPPER_GOLEM_WEATHERED_SPIN = register("entity.copper_golem_weathered.spin");
    public static final RegistryObject<SoundEvent> COPPER_GOLEM_WEATHERED_STEP = register("entity.copper_golem_weathered.step");

    public static final RegistryObject<SoundEvent> CREAKING_ACTIVATE = register("entity.creaking.activate");
    public static final RegistryObject<SoundEvent> CREAKING_AMBIENT = register("entity.creaking.ambient");
    public static final RegistryObject<SoundEvent> CREAKING_ATTACK = register("entity.creaking.attack");
    public static final RegistryObject<SoundEvent> CREAKING_DEACTIVATE = register("entity.creaking.deactivate");
    public static final RegistryObject<SoundEvent> CREAKING_DEATH = register("entity.creaking.death");
    public static final RegistryObject<SoundEvent> CREAKING_FREEZE = register("entity.creaking.freeze");
    public static final RegistryObject<SoundEvent> CREAKING_SPAWN = register("entity.creaking.spawn");
    public static final RegistryObject<SoundEvent> CREAKING_STEP = register("entity.creaking.step");
    public static final RegistryObject<SoundEvent> CREAKING_SWAY = register("entity.creaking.sway");
    public static final RegistryObject<SoundEvent> CREAKING_TWITCH = register("entity.creaking.twitch");
    public static final RegistryObject<SoundEvent> CREAKING_UNFREEZE = register("entity.creaking.unfreeze");

    public static final RegistryObject<SoundEvent> DONKEY_JUMP = register("entity.donkey.jump");

    public static final RegistryObject<SoundEvent> GHASTLING_AMBIENT = register("entity.ghastling.ambient");
    public static final RegistryObject<SoundEvent> GHASTLING_DEATH = register("entity.ghastling.death");
    public static final RegistryObject<SoundEvent> GHASTLING_HURT = register("entity.ghastling.hurt");
    public static final RegistryObject<SoundEvent> GHASTLING_SPAWN = register("entity.ghastling.spawn");

    public static final RegistryObject<SoundEvent> HAPPY_GHAST_AMBIENT = register("entity.happy_ghast.ambient");
    public static final RegistryObject<SoundEvent> HAPPY_GHAST_DEATH = register("entity.happy_ghast.death");
    public static final RegistryObject<SoundEvent> HAPPY_GHAST_EQUIP = register("entity.happy_ghast.equip");
    public static final RegistryObject<SoundEvent> HAPPY_GHAST_HARNESS_GOGGLES_DOWN = register("entity.happy_ghast.harness_goggles_down");
    public static final RegistryObject<SoundEvent> HAPPY_GHAST_HARNESS_GOGGLES_UP = register("entity.happy_ghast.harness_goggles_up");
    public static final RegistryObject<SoundEvent> HAPPY_GHAST_HURT = register("entity.happy_ghast.hurt");
    public static final RegistryObject<SoundEvent> HAPPY_GHAST_RIDING = register("entity.happy_ghast.riding");
    public static final RegistryObject<SoundEvent> HAPPY_GHAST_UNEQUIP = register("entity.happy_ghast.unequip");

    public static final RegistryObject<SoundEvent> MULE_JUMP = register("entity.mule.jump");

    public static final RegistryObject<SoundEvent> NAUTILUS_AMBIENT = register("entity.nautilus.ambient");
    public static final RegistryObject<SoundEvent> NAUTILUS_AMBIENT_LAND = register("entity.nautilus.ambient_land");
    public static final RegistryObject<SoundEvent> NAUTILUS_DASH = register("entity.nautilus.dash");
    public static final RegistryObject<SoundEvent> NAUTILUS_DASH_LAND = register("entity.nautilus.dash_land");
    public static final RegistryObject<SoundEvent> NAUTILUS_DASH_READY = register("entity.nautilus.dash_ready");
    public static final RegistryObject<SoundEvent> NAUTILUS_DASH_READY_LAND = register("entity.nautilus.dash_ready_land");
    public static final RegistryObject<SoundEvent> NAUTILUS_DEATH = register("entity.nautilus.death");
    public static final RegistryObject<SoundEvent> NAUTILUS_DEATH_LAND = register("entity.nautilus.death_land");
    public static final RegistryObject<SoundEvent> NAUTILUS_EAT = register("entity.nautilus.eat");
    public static final RegistryObject<SoundEvent> NAUTILUS_HURT = register("entity.nautilus.hurt");
    public static final RegistryObject<SoundEvent> NAUTILUS_HURT_LAND = register("entity.nautilus.hurt_land");
    public static final RegistryObject<SoundEvent> NAUTILUS_RIDING = register("entity.nautilus.riding");
    public static final RegistryObject<SoundEvent> NAUTILUS_SWIM = register("entity.nautilus.swim");

    public static final RegistryObject<SoundEvent> PARCHED_AMBIENT = register("entity.parched.ambient");
    public static final RegistryObject<SoundEvent> PARCHED_DEATH = register("entity.parched.death");
    public static final RegistryObject<SoundEvent> PARCHED_HURT = register("entity.parched.hurt");
    public static final RegistryObject<SoundEvent> PARCHED_STEP = register("entity.parched.step");

    public static final RegistryObject<SoundEvent> PARROT_IMITATE_BOGGED = register("entity.parrot.imitate.bogged");
    public static final RegistryObject<SoundEvent> PARROT_IMITATE_BREEZE = register("entity.parrot.imitate.breeze");
    public static final RegistryObject<SoundEvent> PARROT_IMITATE_CAMEL_HUSK = register("entity.parrot.imitate.camel_husk");
    public static final RegistryObject<SoundEvent> PARROT_IMITATE_CREAKING = register("entity.parrot.imitate.creaking");
    public static final RegistryObject<SoundEvent> PARROT_IMITATE_PARCHED = register("entity.parrot.imitate.parched");
    public static final RegistryObject<SoundEvent> PARROT_IMITATE_ZOMBIE_HORSE = register("entity.parrot.imitate.zombie_horse");
    public static final RegistryObject<SoundEvent> PARROT_IMITATE_ZOMBIE_NAUTILUS = register("entity.parrot.imitate.zombie_nautilus");

    public static final RegistryObject<SoundEvent> PLAYER_TELEPORT = register("entity.player.teleport");

    public static final RegistryObject<SoundEvent> WIND_CHARGE_THROW = register("entity.wind_charge.throw");
    public static final RegistryObject<SoundEvent> WIND_CHARGE_WIND_BURST = register("entity.wind_charge.wind_burst");

    public static final RegistryObject<SoundEvent> WOLF_ANGRY_AMBIENT = register("entity.wolf_angry.ambient");
    public static final RegistryObject<SoundEvent> WOLF_ANGRY_DEATH = register("entity.wolf_angry.death");
    public static final RegistryObject<SoundEvent> WOLF_ANGRY_GROWL = register("entity.wolf_angry.growl");
    public static final RegistryObject<SoundEvent> WOLF_ANGRY_HURT = register("entity.wolf_angry.hurt");
    public static final RegistryObject<SoundEvent> WOLF_ANGRY_PANT = register("entity.wolf_angry.pant");
    public static final RegistryObject<SoundEvent> WOLF_ANGRY_WHINE = register("entity.wolf_angry.whine");

    public static final RegistryObject<SoundEvent> WOLF_BIG_AMBIENT = register("entity.wolf_big.ambient");
    public static final RegistryObject<SoundEvent> WOLF_BIG_DEATH = register("entity.wolf_big.death");
    public static final RegistryObject<SoundEvent> WOLF_BIG_GROWL = register("entity.wolf_big.growl");
    public static final RegistryObject<SoundEvent> WOLF_BIG_HURT = register("entity.wolf_big.hurt");
    public static final RegistryObject<SoundEvent> WOLF_BIG_PANT = register("entity.wolf_big.pant");
    public static final RegistryObject<SoundEvent> WOLF_BIG_WHINE = register("entity.wolf_big.whine");

    public static final RegistryObject<SoundEvent> WOLF_CUTE_AMBIENT = register("entity.wolf_cute.ambient");
    public static final RegistryObject<SoundEvent> WOLF_CUTE_DEATH = register("entity.wolf_cute.death");
    public static final RegistryObject<SoundEvent> WOLF_CUTE_GROWL = register("entity.wolf_cute.growl");
    public static final RegistryObject<SoundEvent> WOLF_CUTE_HURT = register("entity.wolf_cute.hurt");
    public static final RegistryObject<SoundEvent> WOLF_CUTE_PANT = register("entity.wolf_cute.pant");
    public static final RegistryObject<SoundEvent> WOLF_CUTE_WHINE = register("entity.wolf_cute.whine");

    public static final RegistryObject<SoundEvent> WOLF_GRUMPY_AMBIENT = register("entity.wolf_grumpy.ambient");
    public static final RegistryObject<SoundEvent> WOLF_GRUMPY_DEATH = register("entity.wolf_grumpy.death");
    public static final RegistryObject<SoundEvent> WOLF_GRUMPY_GROWL = register("entity.wolf_grumpy.growl");
    public static final RegistryObject<SoundEvent> WOLF_GRUMPY_HURT = register("entity.wolf_grumpy.hurt");
    public static final RegistryObject<SoundEvent> WOLF_GRUMPY_PANT = register("entity.wolf_grumpy.pant");
    public static final RegistryObject<SoundEvent> WOLF_GRUMPY_WHINE = register("entity.wolf_grumpy.whine");

    public static final RegistryObject<SoundEvent> WOLF_PUGLIN_AMBIENT = register("entity.wolf_puglin.ambient");
    public static final RegistryObject<SoundEvent> WOLF_PUGLIN_DEATH = register("entity.wolf_puglin.death");
    public static final RegistryObject<SoundEvent> WOLF_PUGLIN_GROWL = register("entity.wolf_puglin.growl");
    public static final RegistryObject<SoundEvent> WOLF_PUGLIN_HURT = register("entity.wolf_puglin.hurt");
    public static final RegistryObject<SoundEvent> WOLF_PUGLIN_PANT = register("entity.wolf_puglin.pant");
    public static final RegistryObject<SoundEvent> WOLF_PUGLIN_WHINE = register("entity.wolf_puglin.whine");

    public static final RegistryObject<SoundEvent> WOLF_SAD_AMBIENT = register("entity.wolf_sad.ambient");
    public static final RegistryObject<SoundEvent> WOLF_SAD_DEATH = register("entity.wolf_sad.death");
    public static final RegistryObject<SoundEvent> WOLF_SAD_GROWL = register("entity.wolf_sad.growl");
    public static final RegistryObject<SoundEvent> WOLF_SAD_HURT = register("entity.wolf_sad.hurt");
    public static final RegistryObject<SoundEvent> WOLF_SAD_PANT = register("entity.wolf_sad.pant");
    public static final RegistryObject<SoundEvent> WOLF_SAD_WHINE = register("entity.wolf_sad.whine");

    public static final RegistryObject<SoundEvent> ZOMBIE_HORSE_ANGRY = register("entity.zombie_horse.angry");
    public static final RegistryObject<SoundEvent> ZOMBIE_HORSE_EAT = register("entity.zombie_horse.eat");

    public static final RegistryObject<SoundEvent> ZOMBIE_NAUTILUS_AMBIENT = register("entity.zombie_nautilus.ambient");
    public static final RegistryObject<SoundEvent> ZOMBIE_NAUTILUS_AMBIENT_LAND = register("entity.zombie_nautilus.ambient_land");
    public static final RegistryObject<SoundEvent> ZOMBIE_NAUTILUS_DASH = register("entity.zombie_nautilus.dash");
    public static final RegistryObject<SoundEvent> ZOMBIE_NAUTILUS_DASH_LAND = register("entity.zombie_nautilus.dash_land");
    public static final RegistryObject<SoundEvent> ZOMBIE_NAUTILUS_DASH_READY = register("entity.zombie_nautilus.dash_ready");
    public static final RegistryObject<SoundEvent> ZOMBIE_NAUTILUS_DASH_READY_LAND = register("entity.zombie_nautilus.dash_ready_land");
    public static final RegistryObject<SoundEvent> ZOMBIE_NAUTILUS_DEATH = register("entity.zombie_nautilus.death");
    public static final RegistryObject<SoundEvent> ZOMBIE_NAUTILUS_DEATH_LAND = register("entity.zombie_nautilus.death_land");
    public static final RegistryObject<SoundEvent> ZOMBIE_NAUTILUS_EAT = register("entity.zombie_nautilus.eat");
    public static final RegistryObject<SoundEvent> ZOMBIE_NAUTILUS_HURT = register("entity.zombie_nautilus.hurt");
    public static final RegistryObject<SoundEvent> ZOMBIE_NAUTILUS_HURT_LAND = register("entity.zombie_nautilus.hurt_land");
    public static final RegistryObject<SoundEvent> ZOMBIE_NAUTILUS_SWIM = register("entity.zombie_nautilus.swim");

    public static final RegistryObject<SoundEvent> MOB_EFFECT_BAD_OMEN = register("event.mob_effect.bad_omen");
    public static final RegistryObject<SoundEvent> MOB_EFFECT_RAID_OMEN = register("event.mob_effect.raid_omen");
    public static final RegistryObject<SoundEvent> MOB_EFFECT_TRIAL_OMEN = register("event.mob_effect.trial_omen");

    public static final RegistryObject<SoundEvent> ARMOR_EQUIP_COPPER = register("item.armor.equip_copper");
    public static final RegistryObject<SoundEvent> ARMOR_EQUIP_NAUTILUS = register("item.armor.equip_nautilus");
    public static final RegistryObject<SoundEvent> ARMOR_EQUIP_WOLF = register("item.armor.equip_wolf");
    public static final RegistryObject<SoundEvent> ARMOR_UNEQUIP_NAUTILUS = register("item.armor.unequip_nautilus");
    public static final RegistryObject<SoundEvent> ARMOR_UNEQUIP_WOLF = register("item.armor.unequip_wolf");

    public static final RegistryObject<SoundEvent> BUNDLE_INSERT_FAIL = register("item.bundle.insert_fail");

    public static final RegistryObject<SoundEvent> HORSE_ARMOR_UNEQUIP = register("item.horse_armor.unequip");

    public static final RegistryObject<SoundEvent> LEAD_BREAK = register("item.lead.break");
    public static final RegistryObject<SoundEvent> LEAD_TIED = register("item.lead.tied");
    public static final RegistryObject<SoundEvent> LEAD_UNTIED = register("item.lead.untied");

    public static final RegistryObject<SoundEvent> LLAMA_CARPET_UNEQUIP = register("item.llama_carpet.unequip");

    public static final RegistryObject<SoundEvent> MACE_SMASH_AIR = register("item.mace.smash_air");
    public static final RegistryObject<SoundEvent> MACE_SMASH_GROUND = register("item.mace.smash_ground");
    public static final RegistryObject<SoundEvent> MACE_SMASH_GROUND_HEAVY = register("item.mace.smash_ground_heavy");

    public static final RegistryObject<SoundEvent> NAUTILUS_SADDLE_EQUIP = register("item.nautilus_saddle_equip");

    public static final RegistryObject<SoundEvent> NAUTILUS_SADDLE_UNDERWATER_EQUIP = register("item.nautilus_saddle_underwater_equip");

    public static final RegistryObject<SoundEvent> OMINOUS_BOTTLE_DISPOSE = register("item.ominous_bottle.dispose");

    public static final RegistryObject<SoundEvent> SADDLE_UNEQUIP = register("item.saddle.unequip");

    public static final RegistryObject<SoundEvent> SHEARS_SNIP = register("item.shears.snip");

    public static final RegistryObject<SoundEvent> SPEAR_ATTACK = register("item.spear.attack");
    public static final RegistryObject<SoundEvent> SPEAR_HIT = register("item.spear.hit");
    public static final RegistryObject<SoundEvent> SPEAR_LUNGE_1 = register("item.spear.lunge_1");
    public static final RegistryObject<SoundEvent> SPEAR_LUNGE_2 = register("item.spear.lunge_2");
    public static final RegistryObject<SoundEvent> SPEAR_LUNGE_3 = register("item.spear.lunge_3");
    public static final RegistryObject<SoundEvent> SPEAR_USE = register("item.spear.use");

    public static final RegistryObject<SoundEvent> SPEAR_WOOD_ATTACK = register("item.spear_wood.attack");
    public static final RegistryObject<SoundEvent> SPEAR_WOOD_HIT = register("item.spear_wood.hit");
    public static final RegistryObject<SoundEvent> SPEAR_WOOD_USE = register("item.spear_wood.use");

    public static final RegistryObject<SoundEvent> WOLF_ARMOR_BREAK = register("item.wolf_armor.break");
    public static final RegistryObject<SoundEvent> WOLF_ARMOR_CRACK = register("item.wolf_armor.crack");
    public static final RegistryObject<SoundEvent> WOLF_ARMOR_DAMAGE = register("item.wolf_armor.damage");
    public static final RegistryObject<SoundEvent> WOLF_ARMOR_REPAIR = register("item.wolf_armor.repair");

    public static final RegistryObject<SoundEvent> MUSIC_DISC_CREATOR = register("music_disc.creator");

    public static final RegistryObject<SoundEvent> MUSIC_DISC_CREATOR_MUSIC_BOX = register("music_disc.creator_music_box");

    public static final RegistryObject<SoundEvent> MUSIC_DISC_LAVA_CHICKEN = register("music_disc.lava_chicken");

    public static final RegistryObject<SoundEvent> MUSIC_DISC_PRECIPICE = register("music_disc.precipice");

    public static final RegistryObject<SoundEvent> MUSIC_DISC_TEARS = register("music_disc.tears");

    public static final RegistryObject<SoundEvent> UI_HUD_BUBBLE_POP = register("ui.hud.bubble_pop");

    public static final RegistryObject<SoundEvent> WEATHER_END_FLASH = register("weather.end_flash");

    public static final SoundType COBWEB_TYPE = type(COBWEB_BREAK, COBWEB_STEP, COBWEB_PLACE, COBWEB_HIT, COBWEB_FALL);
    public static final SoundType COPPER_BULB_TYPE = type(COPPER_BULB_BREAK, COPPER_BULB_STEP, COPPER_BULB_PLACE, COPPER_BULB_HIT, COPPER_BULB_FALL);
    public static final SoundType COPPER_GOLEM_STATUE_TYPE = type(COPPER_GOLEM_STATUE_BREAK, COPPER_GOLEM_STATUE_STEP, COPPER_GOLEM_STATUE_PLACE, COPPER_GOLEM_STATUE_HIT, COPPER_GOLEM_STATUE_FALL);
    public static final SoundType COPPER_GRATE_TYPE = type(COPPER_GRATE_BREAK, COPPER_GRATE_STEP, COPPER_GRATE_PLACE, COPPER_GRATE_HIT, COPPER_GRATE_FALL);
    public static final SoundType CREAKING_HEART_TYPE = type(CREAKING_HEART_BREAK, CREAKING_HEART_STEP, CREAKING_HEART_PLACE, CREAKING_HEART_HIT, CREAKING_HEART_FALL);
    public static final SoundType DRIED_GHAST_TYPE = type(DRIED_GHAST_BREAK, DRIED_GHAST_STEP, DRIED_GHAST_PLACE, DRIED_GHAST_STEP, DRIED_GHAST_FALL);
    public static final SoundType HEAVY_CORE_TYPE = type(HEAVY_CORE_BREAK, HEAVY_CORE_STEP, HEAVY_CORE_PLACE, HEAVY_CORE_HIT, HEAVY_CORE_FALL);
    public static final SoundType IRON_TYPE = type(IRON_BREAK, IRON_STEP, IRON_PLACE, IRON_HIT, IRON_FALL);
    public static final SoundType LEAF_LITTER_TYPE = type(LEAF_LITTER_BREAK, LEAF_LITTER_STEP, LEAF_LITTER_PLACE, LEAF_LITTER_HIT, LEAF_LITTER_FALL);
    public static final SoundType POLISHED_TUFF_TYPE = type(POLISHED_TUFF_BREAK, POLISHED_TUFF_STEP, POLISHED_TUFF_PLACE, POLISHED_TUFF_HIT, POLISHED_TUFF_FALL);
    public static final SoundType RESIN_TYPE = type(RESIN_BREAK, RESIN_STEP, RESIN_PLACE, RESIN_STEP, RESIN_FALL);
    public static final SoundType RESIN_BRICKS_TYPE = type(RESIN_BRICKS_BREAK, RESIN_BRICKS_STEP, RESIN_BRICKS_PLACE, RESIN_BRICKS_HIT, RESIN_BRICKS_FALL);
    public static final SoundType SHELF_TYPE = type(SHELF_BREAK, SHELF_STEP, SHELF_PLACE, SHELF_HIT, SHELF_FALL);
    public static final SoundType SPAWNER_TYPE = type(SPAWNER_BREAK, SPAWNER_STEP, SPAWNER_PLACE, SPAWNER_HIT, SPAWNER_FALL);
    public static final SoundType SPONGE_TYPE = type(SPONGE_BREAK, SPONGE_STEP, SPONGE_PLACE, SPONGE_HIT, SPONGE_FALL);
    public static final SoundType TRIAL_SPAWNER_TYPE = type(TRIAL_SPAWNER_BREAK, TRIAL_SPAWNER_STEP, TRIAL_SPAWNER_PLACE, TRIAL_SPAWNER_HIT, TRIAL_SPAWNER_FALL);
    public static final SoundType TUFF_BRICKS_TYPE = type(TUFF_BRICKS_BREAK, TUFF_BRICKS_STEP, TUFF_BRICKS_PLACE, TUFF_BRICKS_HIT, TUFF_BRICKS_FALL);
    public static final SoundType VAULT_TYPE = type(VAULT_BREAK, VAULT_STEP, VAULT_PLACE, VAULT_HIT, VAULT_FALL);
    public static final SoundType WET_SPONGE_TYPE = type(WET_SPONGE_BREAK, WET_SPONGE_STEP, WET_SPONGE_PLACE, WET_SPONGE_HIT, WET_SPONGE_FALL);

    private ModSounds() {
    }

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> event(name));
    }

    /** The sound itself, also before the registry has it. */
    public static SoundEvent event(String name) {
        return EVENTS.computeIfAbsent(name, key -> SoundEvent.createVariableRangeEvent(OneTwentyOneMod.id(key)));
    }

    /** The name that the sound engine of the game skips without a warning. */
    private static final SoundEvent SILENCE = SoundEvent.createVariableRangeEvent(new ResourceLocation("intentionally_empty"));
    /** Only breaking and placing it makes a sound. */
    public static final SoundType CACTUS_FLOWER_TYPE = new ForgeSoundType(1.0F, 1.0F, CACTUS_FLOWER_BREAK, () -> SILENCE, CACTUS_FLOWER_PLACE, () -> SILENCE, () -> SILENCE);

    private static SoundType type(RegistryObject<SoundEvent> breaking, RegistryObject<SoundEvent> step, RegistryObject<SoundEvent> place,
                                  RegistryObject<SoundEvent> hit, RegistryObject<SoundEvent> fall) {
        return new ForgeSoundType(1.0F, 1.0F, breaking, step, place, hit, fall);
    }

    public static void register(IEventBus eventBus) {
        SOUNDS.register(eventBus);
    }
}
