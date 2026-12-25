package fr.frostbreker.onetwentyone.wolf;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.advancement.Progress;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.entity.Extras;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.PlaySoundAtEntityEvent;
import net.minecraftforge.event.entity.living.AnimalTameEvent;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import javax.annotation.Nullable;
import java.util.Random;

/** The wolf of 1.21: coats, voices, armor, 40 health points when tame, food that heals twice as much and no more halved damage. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class WolfEvents {
    private static final double TAME_HEALTH = 40.0D;
    /** Where the first releases of this mod wrote the armor. */
    private static final String OLD_ARMOR = "onetwentyone_wolf_armor";
    /** The wolf whose turn it is. A sound does not say who makes it. */
    private static @Nullable EntityWolf speaker;
    private static @Nullable DamageSource wound;

    private WolfEvents() {
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinWorldEvent event) {
        if (event.getWorld().isRemote || !(event.getEntity() instanceof EntityWolf wolf)) {
            return;
        }
        Extras extras = Extras.of(wolf);
        if (extras.coat == null) {
            extras.coat = wolf.addedToChunk ? WolfVariant.PALE : WolfVariant.forBiome(event.getWorld(), wolf.getPosition());
        }
        if (extras.voice == null) {
            extras.voice = wolf.addedToChunk ? WolfVoice.CLASSIC : WolfVoice.random(wolf.getRNG());
        }
        if (wolf.getEntityData().hasKey(OLD_ARMOR)) {
            extras.wolfArmor = new ItemStack(wolf.getEntityData().getCompoundTag(OLD_ARMOR));
            wolf.getEntityData().removeTag(OLD_ARMOR);
        }
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof EntityWolf wolf && event.getEntityPlayer() instanceof EntityPlayerMP player) {
            ModNetwork.sendTo(player, WolfExtras.packet(wolf));
        }
    }

    @SubscribeEvent
    public static void onTame(AnimalTameEvent event) {
        if (event.getAnimal() instanceof EntityWolf wolf) {
            Extras.of(wolf).isJustTamed = true;
            Progress.grant(event.getTamer(), "husbandry/whole_pack", WolfExtras.variant(wolf).id());
        }
    }

    @SubscribeEvent
    public static void onBaby(BabyEntitySpawnEvent event) {
        if (event.getChild() instanceof EntityWolf child && event.getParentA() instanceof EntityWolf first && event.getParentB() instanceof EntityWolf second) {
            Random random = first.getRNG();
            Extras.of(child).coat = WolfExtras.variant(random.nextBoolean() ? first : second);
            Extras.of(child).voice = WolfVoice.random(random);
            if (first.isTamed()) {
                child.setCollarColor((random.nextBoolean() ? first : second).getCollarColor());
            }
        }
    }

    @SubscribeEvent
    public static void onUpdate(LivingEvent.LivingUpdateEvent event) {
        if (!event.getEntity().world.isRemote) {
            speaker = event.getEntity() instanceof EntityWolf wolf ? wolf : null;
            wound = null;
            if (speaker != null) {
                strengthen(speaker);
            }
        }
    }

    /** The game gives a tame wolf 20 health points, and also each time it loads one. */
    private static void strengthen(EntityWolf wolf) {
        IAttributeInstance health = wolf.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH);
        if (wolf.isTamed() && health.getBaseValue() != TAME_HEALTH) {
            health.setBaseValue(TAME_HEALTH);
            if (Extras.of(wolf).isJustTamed) {
                wolf.setHealth(wolf.getMaxHealth());
            }
        }
        Extras.of(wolf).isJustTamed = false;
    }

    @SubscribeEvent
    public static void onAttack(LivingAttackEvent event) {
        if (event.getEntity() instanceof EntityWolf wolf && !wolf.world.isRemote) {
            speaker = wolf;
            wound = event.getSource();
        }
    }

    @SubscribeEvent
    public static void onSound(PlaySoundAtEntityEvent event) {
        EntityWolf wolf = speaker;
        if (wolf == null || event.getSound() == null || !event.getSound().getSoundName().getPath().startsWith("entity.wolf.")) {
            return;
        }
        SoundEvent sound = event.getSound();
        if (sound == SoundEvents.ENTITY_WOLF_HURT && wound != null && WolfExtras.absorbs(wolf, wound)) {
            event.setSound(ModSounds.WOLF_ARMOR_DAMAGE.get());
            return;
        }
        if (sound == SoundEvents.ENTITY_WOLF_PANT && wolf.isTamed() && wolf.getHealth() < TAME_HEALTH / 2.0D) {
            sound = SoundEvents.ENTITY_WOLF_WHINE;
        }
        WolfVoice voice = Extras.of(wolf).voice;
        event.setSound(voice == null ? sound : voice.say(sound));
    }

    /** The old wolf takes only half of what mobs do to it. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onHalvedHurt(LivingHurtEvent event) {
        Entity attacker = event.getSource().getTrueSource();
        if (event.getEntity() instanceof EntityWolf wolf && attacker != null && !(attacker instanceof EntityPlayer) && !(attacker instanceof EntityArrow)) {
            boolean isRest = wolf.hurtResistantTime > wolf.maxHurtResistantTime / 2.0F && wolf.hurtResistantTime != wolf.maxHurtResistantTime;
            event.setAmount(isRest ? event.getAmount() * 2.0F : Math.max(event.getAmount() * 2.0F - 1.0F, 0.0F));
        }
    }

    /** The armor takes the whole blow, even the one that breaks it. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof EntityWolf wolf) || wolf.world.isRemote || !WolfExtras.absorbs(wolf, event.getSource())) {
            return;
        }
        ItemStack armor = WolfExtras.armor(wolf).copy();
        int cracks = WolfExtras.cracks(armor);
        if (armor.attemptDamageItem(MathHelper.ceil(event.getAmount()), wolf.getRNG(), null)) {
            armor = ItemStack.EMPTY;
            wolf.playSound(ModSounds.WOLF_ARMOR_BREAK.get(), 0.8F, 0.8F + wolf.getRNG().nextFloat() * 0.4F);
            WolfExtras.sprinkle(wolf, ModItems.WOLF_ARMOR.get());
        } else if (cracks != WolfExtras.cracks(armor)) {
            wolf.playSound(ModSounds.WOLF_ARMOR_CRACK.get(), 1.0F, 1.0F);
            WolfExtras.sprinkle(wolf, ModItems.ARMADILLO_SCUTE.get());
        }
        WolfExtras.setArmor(wolf, armor);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof EntityWolf wolf && !WolfExtras.armor(wolf).isEmpty()) {
            event.getDrops().add(new EntityItem(wolf.world, wolf.posX, wolf.posY, wolf.posZ, WolfExtras.armor(wolf).copy()));
            WolfExtras.setArmor(wolf, ItemStack.EMPTY);
        }
    }

    @SubscribeEvent
    public static void onInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getTarget() instanceof EntityWolf wolf && wolf.isTamed() && wolf.isEntityAlive() && use(wolf, event.getEntityPlayer(), event.getHand())) {
            event.setCancellationResult(EnumActionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    private static boolean use(EntityWolf wolf, EntityPlayer player, EnumHand hand) {
        ItemStack held = player.getHeldItem(hand);
        boolean client = wolf.world.isRemote;
        if (held.getItem() instanceof ItemFood food && food.isWolfsFavoriteMeat() && wolf.getHealth() < wolf.getMaxHealth()) {
            if (!client) {
                C.consume(held, player);
                wolf.heal(food.getHealAmount(held) * 2.0F);
            }
            return true;
        }
        if (!wolf.isOwner(player)) {
            return false;
        }
        ItemStack armor = WolfExtras.armor(wolf);
        if (Later.is(held, ModItems.WOLF_ARMOR.get()) && armor.isEmpty() && !wolf.isChild()) {
            if (!client) {
                WolfExtras.setArmor(wolf, Later.copyWithCount(held, 1));
                wolf.playSound(ModSounds.ARMOR_EQUIP_WOLF.get(), 1.0F, 1.0F);
                C.consume(held, player);
            }
            return true;
        } else if (Later.is(held, Items.SHEARS) && WolfExtras.hasArmor(wolf) && (!EnchantmentHelper.hasBindingCurse(armor) || player.isCreative())) {
            if (!client) {
                C.hurtAndBreak(held, 1, player, hand);
                wolf.playSound(ModSounds.ARMOR_UNEQUIP_WOLF.get(), 1.0F, 1.0F);
                WolfExtras.setArmor(wolf, ItemStack.EMPTY);
                wolf.entityDropItem(armor, 0.0F);
                Progress.grant(player, "husbandry/remove_wolf_armor");
            }
            return true;
        } else if (Later.is(held, ModItems.ARMADILLO_SCUTE.get()) && wolf.isSitting() && WolfExtras.hasArmor(wolf) && armor.isItemDamaged()) {
            if (!client) {
                held.shrink(1);
                wolf.playSound(ModSounds.WOLF_ARMOR_REPAIR.get(), 1.0F, 1.0F);
                ItemStack repaired = armor.copy();
                repaired.setItemDamage(Math.max(0, armor.getItemDamage() - (int) (armor.getMaxDamage() * 0.125F)));
                WolfExtras.setArmor(wolf, repaired);
                if (!repaired.isItemDamaged()) {
                    Progress.grant(player, "husbandry/repair_wolf_armor");
                }
            }
            return true;
        }
        return false;
    }
}
