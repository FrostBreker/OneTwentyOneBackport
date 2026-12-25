package fr.frostbreker.onetwentyone.event;

import com.google.gson.JsonObject;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementManager;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.ICriterionInstance;
import net.minecraft.advancements.critereon.BredAnimalsTrigger;
import net.minecraft.advancements.critereon.DamageSourcePredicate;
import net.minecraft.advancements.critereon.KilledTrigger;
import net.minecraft.advancements.critereon.LocationPredicate;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.advancements.critereon.PositionTrigger;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The new versions made some advancements of the game longer. They are changed after the game has read them, and not
 * replaced by a file, so that several mods can add to the same advancement.
 */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class VanillaAdvancements {
    private static final ResourceLocation MONSTER_HUNTER = new ResourceLocation("adventure/kill_a_mob");
    /** The advancement that was changed last. A reload of the files makes a new one. */
    private static @Nullable Advancement changed;

    private VanillaAdvancements() {
    }

    @SubscribeEvent
    public static void onLoad(WorldEvent.Load event) {
        extend(event.getWorld());
    }

    @SubscribeEvent
    public static void onTick(TickEvent.WorldTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.world.provider.getDimension() == 0 && event.world.getTotalWorldTime() % 20L == 0L && extend(event.world)) {
            event.world.getMinecraftServer().getPlayerList().getPlayers().forEach(player -> player.getAdvancements().reload());
        }
    }

    private static boolean extend(World level) {
        if (level.isRemote || level.getMinecraftServer() == null || level.provider.getDimension() != 0) {
            return false;
        }
        AdvancementManager manager = level.getMinecraftServer().getAdvancementManager();
        Advancement now = manager == null ? null : manager.getAdvancement(MONSTER_HUNTER);
        if (now == null || now == changed) {
            return false;
        }
        changed = now;
        monsters(manager, "breeze", "bogged");
        addAnimal(manager, "armadillo");
        if (PaleGarden.isEnabled()) {
            monsters(manager, "creaking");
            add(manager, "adventure/adventuring_time", true, "onetwentyone:pale_garden", new PositionTrigger.Instance(CriteriaTriggers.LOCATION.getId(),
                    new LocationPredicate(MinMaxBounds.UNBOUNDED, MinMaxBounds.UNBOUNDED, MinMaxBounds.UNBOUNDED, ForgeRegistries.BIOMES.getValue(OneTwentyOneMod.id("pale_garden")),
                            null, null)));
        }
        if (MountsOfMayhem.isEnabled()) {
            monsters(manager, "parched", "camel_husk", "zombie_nautilus");
            addMonster(manager, new ResourceLocation("zombie_horse"));
            addAnimal(manager, "nautilus");
        }
        return true;
    }

    private static void monsters(AdvancementManager manager, String... names) {
        for (String name : names) {
            addMonster(manager, OneTwentyOneMod.id(name));
        }
    }

    private static net.minecraft.advancements.critereon.EntityPredicate ofType(ResourceLocation id) {
        JsonObject json = new JsonObject();
        json.addProperty("type", id.toString());
        return net.minecraft.advancements.critereon.EntityPredicate.deserialize(json);
    }

    private static void addMonster(AdvancementManager manager, ResourceLocation id) {
        for (String name : new String[]{"adventure/kill_a_mob", "adventure/kill_all_mobs"}) {
            add(manager, name, name.endsWith("mobs"), id.toString(),
                    new KilledTrigger.Instance(CriteriaTriggers.PLAYER_KILLED_ENTITY.getId(), ofType(id), DamageSourcePredicate.ANY));
        }
    }

    private static void addAnimal(AdvancementManager manager, String name) {
        ResourceLocation id = OneTwentyOneMod.id(name);
        add(manager, "husbandry/bred_all_animals", true, id.toString(), new BredAnimalsTrigger.Instance(net.minecraft.advancements.critereon.EntityPredicate.ANY, net.minecraft.advancements.critereon.EntityPredicate.ANY, ofType(id)));
    }

    /** The player needs either all of the conditions or any of them. */
    private static void add(AdvancementManager manager, String name, boolean all, String condition, ICriterionInstance instance) {
        Advancement advancement = manager.getAdvancement(new ResourceLocation(name));
        if (advancement == null || advancement.getCriteria().containsKey(condition)) {
            return;
        }
        Map<String, Criterion> criteria = new LinkedHashMap<>(advancement.getCriteria());
        criteria.put(condition, new Criterion(instance));
        String[][] needed = advancement.getRequirements();
        String[][] more;
        if (all || needed.length == 0) {
            more = Arrays.copyOf(needed, needed.length + 1);
            more[needed.length] = new String[]{condition};
        } else {
            more = needed.clone();
            more[0] = Arrays.copyOf(needed[0], needed[0].length + 1);
            more[0][needed[0].length] = condition;
        }
        ReflectionHelper.setPrivateValue(Advancement.class, advancement, criteria, "criteria", "field_192080_e");
        ReflectionHelper.setPrivateValue(Advancement.class, advancement, more, "requirements", "field_192081_f");
    }
}
