package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.item.ItemMace;
import fr.frostbreker.onetwentyone.item.ItemOminousBottle;
import fr.frostbreker.onetwentyone.item.ItemRecord121;
import fr.frostbreker.onetwentyone.item.ItemSimple121;
import fr.frostbreker.onetwentyone.item.ItemWindCharge;
import fr.frostbreker.onetwentyone.item.ItemWolfArmor;
import net.minecraft.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class ModItems {
    public static final List<Item> ALL_ITEMS = new ArrayList<>();

    public static final Item BREEZE_ROD = add(new ItemSimple121("breeze_rod"));
    public static final Item WIND_CHARGE = add(new ItemWindCharge());
    public static final Item MACE = add(new ItemMace());
    public static final Item TRIAL_KEY = add(new ItemSimple121("trial_key"));
    public static final Item OMINOUS_TRIAL_KEY = add(new ItemSimple121("ominous_trial_key"));
    public static final Item OMINOUS_BOTTLE = add(new ItemOminousBottle());
    public static final Item ARMADILLO_SCUTE = add(new ItemSimple121("armadillo_scute"));
    public static final Item WOLF_ARMOR = add(new ItemWolfArmor());
    public static final Item BOLT_TRIM_TEMPLATE = add(new ItemSimple121("bolt_armor_trim_smithing_template"));
    public static final Item FLOW_TRIM_TEMPLATE = add(new ItemSimple121("flow_armor_trim_smithing_template"));
    public static final Item FLOW_POTTERY_SHERD = add(new ItemSimple121("flow_pottery_sherd"));
    public static final Item GUSTER_POTTERY_SHERD = add(new ItemSimple121("guster_pottery_sherd"));
    public static final Item SCRAPE_POTTERY_SHERD = add(new ItemSimple121("scrape_pottery_sherd"));
    public static final Item MUSIC_DISC_CREATOR = add(new ItemRecord121("music_disc_creator", ModSounds.MUSIC_DISC_CREATOR));
    public static final Item MUSIC_DISC_CREATOR_MUSIC_BOX = add(new ItemRecord121("music_disc_creator_music_box", ModSounds.MUSIC_DISC_CREATOR_MUSIC_BOX));
    public static final Item MUSIC_DISC_PRECIPICE = add(new ItemRecord121("music_disc_precipice", ModSounds.MUSIC_DISC_PRECIPICE));
    public static final Item FLOW_BANNER_PATTERN = add(new ItemSimple121("flow_banner_pattern").setMaxStackSize(1));
    public static final Item GUSTER_BANNER_PATTERN = add(new ItemSimple121("guster_banner_pattern").setMaxStackSize(1));

    private ModItems() {}

    private static Item add(Item i) { ALL_ITEMS.add(i); return i; }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(ALL_ITEMS.toArray(new Item[0]));
    }
}
