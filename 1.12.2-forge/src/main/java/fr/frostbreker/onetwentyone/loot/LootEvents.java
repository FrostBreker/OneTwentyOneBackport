package fr.frostbreker.onetwentyone.loot;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.gen.Gen;
import fr.frostbreker.onetwentyone.ghast.ChaseTheSkies;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.EntityHusk;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.loot.LootTableList;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** What the new versions add to the loot of the game, and the tables of this mod, which {@link Loot} reads. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class LootEvents {
    private LootEvents() {
    }

    /** The game only loads the tables whose names it knows. */
    public static void register() {
        Gen.json("/data/onetwentyone/table_names.json").getAsJsonArray("names").forEach(name -> LootTableList.register(OneTwentyOneMod.id(name.getAsString())));
    }

    @SubscribeEvent
    public static void onLoad(LootTableLoadEvent event) {
        ResourceLocation name = event.getName();
        if (name.getNamespace().equals(OneTwentyOneMod.MOD_ID)) {
            event.setTable(new Loot.Table(name));
        } else if (name.getPath().startsWith("chests/")) {
            ChestLoot.change(event.getTable(), name.getPath().substring("chests/".length()));
        }
    }

    // ---- mobs ----

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        EntityLivingBase dead = event.getEntityLiving();
        if (dead.world.isRemote || !dead.world.getGameRules().getBoolean("doMobLoot")) {
            return;
        }
        if (dead instanceof EntityGhast) {
            add(event, "entities/ghast", ChaseTheSkies.FEATURE);
        } else if (dead.getClass() == EntityZombie.class) {
            add(event, "entities/zombie", ChaseTheSkies.FEATURE);
            add(event, "mounts/zombie", MountsOfMayhem.FEATURE);
        } else if (dead instanceof EntityHusk) {
            add(event, "mounts/husk", MountsOfMayhem.FEATURE);
        }
    }

    private static void add(LivingDropsEvent event, String table, String feature) {
        if (!BackportCapabilities.isFeatureEnabled(feature)) {
            return;
        }
        EntityLivingBase dead = event.getEntityLiving();
        Loot.Context context = new Loot.Context(dead.getRNG());
        context.entity = dead;
        context.source = event.getSource();
        context.killedByPlayer = event.isRecentlyHit();
        context.looting = event.getLootingLevel();
        for (ItemStack stack : Loot.roll(OneTwentyOneMod.id("inject/" + table), context)) {
            EntityItem item = new EntityItem(dead.world, dead.posX, dead.posY, dead.posZ, stack);
            item.setDefaultPickupDelay();
            event.getDrops().add(item);
        }
    }

    // ---- blocks ----

    /** The blocks that do not simply drop themselves have a table. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onHarvest(BlockEvent.HarvestDropsEvent event) {
        ResourceLocation block = event.getState().getBlock().getRegistryName();
        ResourceLocation table = OneTwentyOneMod.id("blocks/" + block.getPath());
        if (!block.getNamespace().equals(OneTwentyOneMod.MOD_ID) || !Loot.exists(table)) {
            return;
        }
        Loot.Context context = new Loot.Context(event.getWorld().rand);
        context.state = event.getState();
        if (event.getHarvester() != null) {
            context.tool = event.getHarvester().getHeldItemMainhand();
            context.luck = event.getHarvester().getLuck();
        }
        event.getDrops().clear();
        event.getDrops().addAll(Loot.roll(table, context));
    }
}
