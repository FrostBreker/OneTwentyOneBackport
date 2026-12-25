package fr.frostbreker.onetwentyone.mounts;

import fr.frostbreker.onetwentyone.compat.Nether;
import fr.frostbreker.onetwentyone.mounts.spear.SpearItem;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraft.entity.monster.AbstractSkeleton;
import net.minecraft.entity.item.EntityItem;
import net.minecraftforge.event.entity.EntityMobGriefingEvent;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.item.ModHorseArmor;
import fr.frostbreker.onetwentyone.mounts.spear.MovingEntity;
import fr.frostbreker.onetwentyone.mounts.spear.SpearGoal;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.monster.EntityHusk;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.AbstractHorse;
import net.minecraft.entity.passive.HorseArmorType;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/** What the drop changes in the monsters and the mounts of the game. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class MountEvents {
    /** Tells that a mob came on its own, or that it has already looked for a spear. */
    private static final String NATURAL = "onetwentyone_natural";
    private static final String SEARCHED = "onetwentyone_looked_for_spear";
    private static final UUID TOUGHNESS = UUID.fromString("0c9f2f0e-4c8b-4c8f-9a56-6d6c4a3f5e21");
    private static final Map<EntityPlayer, Integer> AIR = new WeakHashMap<>();

    private MountEvents() {
    }

    /** The world calls this for the mobs that it lets in on its own, before they enter it. */
    @SubscribeEvent
    public static void onSpecialSpawn(LivingSpawnEvent.SpecialSpawn event) {
        if (event.getSpawner() == null && MountsOfMayhem.isEnabled() && (event.getEntity() instanceof EntityHusk || event.getEntity() instanceof ZombieHorse)) {
            event.getEntity().getEntityData().setBoolean(NATURAL, true);
        }
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinWorldEvent event) {
        Entity entity = event.getEntity();
        if (event.getWorld().isRemote || !(entity instanceof EntityZombie zombie)) {
            if (!event.getWorld().isRemote && entity instanceof ZombieHorse horse && takeFlag(horse)) {
                later(horse, () -> JockeyGroup.mountZombie(horse));
            }
            if (!event.getWorld().isRemote && entity instanceof EntityMob mob && Nether.isPiglin(mob)) {
                mob.tasks.addTask(1, new SpearGoal(mob));
                takeSpearOnce(mob);
            }
            return;
        }
        zombie.tasks.addTask(1, new SpearGoal(zombie));
        takeSpearOnce(zombie);
        if (zombie instanceof EntityHusk husk && takeFlag(husk) && !husk.isChild() && !husk.isRiding()) {
            later(husk, () -> JockeyGroup.mountHusk(husk));
        }
    }

    private static void takeSpearOnce(EntityMob mob) {
        NBTTagCompound data = mob.getEntityData();
        if (!data.getBoolean(SEARCHED)) {
            data.setBoolean(SEARCHED, true);
            if (MountsOfMayhem.isEnabled()) {
                takeSpear(mob);
            }
        }
    }

    private static boolean takeFlag(Entity entity) {
        boolean natural = entity.getEntityData().getBoolean(NATURAL);
        entity.getEntityData().removeTag(NATURAL);
        return natural;
    }

    /** The world is still busy with the mob that enters it. */
    private static void later(Entity entity, Runnable action) {
        WAITING.add(() -> {
            if (entity.isEntityAlive() && entity.isAddedToWorld()) {
                action.run();
            }
        });
    }

    private static final List<Runnable> WAITING = new ArrayList<>();

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !WAITING.isEmpty()) {
            List<Runnable> now = new ArrayList<>(WAITING);
            WAITING.clear();
            now.forEach(Runnable::run);
        }
    }

    /** A skeleton leaves a spear on the ground. The game asks this before a mob picks up what lies around it. */
    @SubscribeEvent
    public static void onMobPicksUp(EntityMobGriefingEvent event) {
        Entity mob = event.getEntity();
        if (mob instanceof AbstractSkeleton && !mob.world.getEntitiesWithinAABB(EntityItem.class, mob.getEntityBoundingBox().grow(1.0D, 0.0D, 1.0D),
                item -> item != null && item.getItem().getItem() instanceof SpearItem).isEmpty()) {
            event.setResult(Event.Result.DENY);
        }
    }

    private static void takeSpear(EntityMob mob) {
        ItemStack weapon = mob.getHeldItemMainhand();
        if (Later.is(weapon, Items.IRON_SWORD) && mob.getRNG().nextBoolean()) {
            mob.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, new ItemStack(MountsOfMayhem.IRON_SPEAR.get()));
        } else if (Later.is(weapon, Items.GOLDEN_SWORD) && mob.getRNG().nextInt(20) == 0) {
            mob.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, new ItemStack(MountsOfMayhem.GOLDEN_SPEAR.get()));
        }
    }

    @SubscribeEvent
    public static void onTick(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase living = event.getEntityLiving();
        MovingEntity.measure(living);
        if (living instanceof EntityPlayer player) {
            AIR.put(player, player.getAir());
            return;
        }
        // Horses, mules, donkeys and camels no longer sink under their rider.
        if (living.isBeingRidden() && C.is(living, MountsOfMayhem.FLOATS_WHILE_RIDDEN) && living.canPassengerSteer() && C.getFluidHeight(living, Material.WATER) > 0.4D && MountsOfMayhem.isEnabled()) {
            living.motionY += 0.04D;
        }
        if ((living instanceof EntityHorse || living instanceof ZombieHorse) && !living.world.isRemote && living.ticksExisted % 10 == 0) {
            AbstractHorse horse = (AbstractHorse) living;
            HorseArmorType netherite = ((ModHorseArmor) MountsOfMayhem.NETHERITE_HORSE_ARMOR.get()).getHorseArmorType(ItemStack.EMPTY);
            boolean worn = netherite == (living instanceof ZombieHorse zombie ? HorseArmorType.getByItemStack(zombie.getArmor()) : ((EntityHorse) living).getHorseArmorType());
            strengthen(horse, SharedMonsterAttributes.ARMOR_TOUGHNESS, 3.0D, worn);
            strengthen(horse, SharedMonsterAttributes.KNOCKBACK_RESISTANCE, 0.1D, worn);
        }
    }

    /** The horse itself reads the protection of its armor; the toughness and the steadiness come from here. */
    private static void strengthen(AbstractHorse horse, IAttribute attribute, double amount, boolean worn) {
        IAttributeInstance instance = horse.getEntityAttribute(attribute);
        if (worn != (instance.getModifier(TOUGHNESS) != null)) {
            if (worn) {
                instance.applyModifier(new AttributeModifier(TOUGHNESS, "Netherite horse armor", amount, 0).setSaved(false));
            } else {
                instance.removeModifier(TOUGHNESS);
            }
        }
    }

    /** The breath of the nautilus keeps the air as it is under water. It does not give any back. */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        EntityPlayer player = event.player;
        Integer air = AIR.get(player);
        if (event.phase == TickEvent.Phase.END && air != null && player.getAir() < air && player.isPotionActive(MountsOfMayhem.BREATH_OF_THE_NAUTILUS.get())) {
            player.setAir(air);
        }
    }
}
