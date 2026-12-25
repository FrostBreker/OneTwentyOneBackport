package fr.frostbreker.onetwentyone.spring;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.entity.Extras;
import fr.frostbreker.onetwentyone.network.ClimateSyncPacket;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockCactus;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemMonsterPlacer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** The farm animals and the cactus of 1.21.5. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class SpringEvents {
    private static final int FULL_CACTUS = 3;
    /** When and where somebody last used the egg of a sheep. */
    private static long eggTime = -1L;

    private SpringEvents() {
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (ClimateAnimal.isFarmAnimal(event.getTarget()) && event.getEntityPlayer() instanceof EntityPlayerMP player) {
            ModNetwork.sendTo(player, new ClimateSyncPacket(event.getTarget().getEntityId(), ClimateAnimal.get(event.getTarget())));
        }
    }

    /** The game asks this for the animals that it makes by itself. */
    @SubscribeEvent
    public static void onCheckSpawn(LivingSpawnEvent.CheckSpawn event) {
        if (event.getEntity() instanceof EntitySheep sheep) {
            Extras.of(sheep).isFresh = true;
        }
    }

    @SubscribeEvent
    public static void onUseEgg(PlayerInteractEvent.RightClickItem event) {
        rememberEgg(event);
    }

    @SubscribeEvent
    public static void onUseEgg(PlayerInteractEvent.RightClickBlock event) {
        rememberEgg(event);
    }

    private static void rememberEgg(PlayerInteractEvent event) {
        if (!event.getWorld().isRemote && event.getItemStack().getItem() instanceof ItemMonsterPlacer) {
            eggTime = event.getWorld().getTotalWorldTime();
        }
    }

    /** The farm animals look like the place where they appear. Those of an older world are temperate. */
    @SubscribeEvent
    public static void onJoin(EntityJoinWorldEvent event) {
        Entity entity = event.getEntity();
        World level = event.getWorld();
        if (level.isRemote) {
            return;
        }
        if (entity instanceof EntitySheep sheep) {
            if (!sheep.addedToChunk && level.getTotalWorldTime() == eggTime) {
                Extras.of(sheep).isFresh = true;
            }
            sheep.tasks.addTask(5, new EatPlantGoal(sheep));
        } else if (ClimateAnimal.isFarmAnimal(entity) && Extras.of(entity).climate == null) {
            boolean isNew = !entity.addedToChunk && SpringToLife.isEnabled() && !(entity instanceof EntityChicken chick && isFromEgg(chick));
            Extras.of(entity).climate = isNew ? Climate.of(Later.biomeAt(level, entity.getPosition())) : Climate.TEMPERATE;
        }
    }

    private static boolean isFromEgg(EntityChicken chick) {
        return chick.isChild() && !chick.world.getEntitiesWithinAABB(EntityEgg.class, chick.getEntityBoundingBox().grow(0.5D)).isEmpty();
    }

    /** A child looks like one of its parents. */
    @SubscribeEvent
    public static void onBaby(BabyEntitySpawnEvent event) {
        EntityAgeable child = event.getChild();
        if (child != null && ClimateAnimal.isFarmAnimal(child) && ClimateAnimal.isFarmAnimal(event.getParentA()) && ClimateAnimal.isFarmAnimal(event.getParentB())) {
            Extras.of(child).climate = ClimateAnimal.get(child.getRNG().nextBoolean() ? event.getParentA() : event.getParentB());
        }
    }

    @SubscribeEvent
    public static void onUpdate(LivingEvent.LivingUpdateEvent event) {
        if (event.getEntity().world.isRemote) {
            return;
        }
        if (event.getEntity() instanceof EntitySheep sheep && Extras.of(sheep).isFresh) {
            Extras.of(sheep).isFresh = false;
            if (SpringToLife.isEnabled()) {
                sheep.setFleeceColor(SheepColors.pick(Later.biomeAt(sheep.world, sheep.getPosition()), sheep.getRNG()));
            }
        } else if (event.getEntity() instanceof EntityChicken chicken && chicken.timeUntilNextEgg <= 1 && !chicken.isChild() && !chicken.isChickenJockey()
                && ClimateAnimal.isFarmAnimal(chicken) && ClimateAnimal.get(chicken) != Climate.TEMPERATE) {
            // The game would lay a white egg now.
            chicken.playSound(SoundEvents.ENTITY_CHICKEN_EGG, 1.0F, (chicken.getRNG().nextFloat() - chicken.getRNG().nextFloat()) * 0.2F + 1.0F);
            chicken.dropItem((Item) SpringToLife.egg(ClimateAnimal.get(chicken), Items.EGG), 1);
            chicken.timeUntilNextEgg = chicken.getRNG().nextInt(6000) + 6000;
        }
    }

    // ---- cactus ----
    private static int cactusHeight(World level, BlockPos top) {
        int height = 1;
        while (height < FULL_CACTUS && level.getBlockState(top.down(height)).getBlock() == Blocks.CACTUS) {
            height++;
        }
        return height;
    }

    static boolean flower(World level, BlockPos cactus) {
        BlockPos above = cactus.up();
        return level.isAirBlock(above) && Blocks.CACTUS.canBlockStay(level, above) && level.setBlockState(above, SpringToLife.CACTUS_FLOWER.get().getDefaultState());
    }

    /** A cactus tries once to flower halfway to its next block. */
    @SubscribeEvent
    public static void onCactus(BlockEvent.CropGrowEvent.Pre event) {
        IBlockState state = event.getState();
        World level = event.getWorld();
        BlockPos top = event.getPos().down();
        if (state.getBlock() == Blocks.CACTUS && SpringToLife.isEnabled() && level.getBlockState(top).getBlock() == Blocks.CACTUS
                && level.getBlockState(top).getValue(BlockCactus.AGE) == 8 && level.rand.nextDouble() <= 0.1D && flower(level, top)) {
            level.setBlockState(top, level.getBlockState(top).withProperty(BlockCactus.AGE, 9), 4);
            event.setResult(Event.Result.DENY);
        }
    }

    /** The old cactus stops to count when it is full, so a full one gets its chance through {@link CactusBuds}. */
    @SubscribeEvent
    public static void onCactusGrown(BlockEvent.CropGrowEvent.Post event) {
        World level = event.getWorld();
        BlockPos pos = event.getPos();
        BlockPos top = level.getBlockState(pos.up()).getBlock() == Blocks.CACTUS ? pos.up() : pos;
        if (level.getBlockState(top).getBlock() == Blocks.CACTUS && SpringToLife.isEnabled() && cactusHeight(level, top) == FULL_CACTUS && level.isAirBlock(top.up())
                && level.rand.nextDouble() <= 0.25D) {
            CactusBuds.of(level).add(level, top);
        }
    }

    @SubscribeEvent
    public static void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !event.world.isRemote && event.world.getTotalWorldTime() % 20L == 0L) {
            CactusBuds.of(event.world).tick(event.world);
        }
    }
}
