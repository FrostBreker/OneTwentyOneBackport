package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.AbstractSkeleton;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Random;

/** Copper armor on monsters, with the chances of 1.21.9. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class MonsterArmor {
    private static final String DONE = "onetwentyone.armor_chosen";
    /** Only the mobs that the game has just equipped have it. */
    private static final String SPAWN_BONUS = "Random spawn bonus";
    private static final float BETTER = 0.1087F;

    private MonsterArmor() {
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinWorldEvent event) {
        Entity entity = event.getEntity();
        if (event.getWorld().isRemote || entity.addedToChunk || entity instanceof EntityPigZombie || !(entity instanceof EntityZombie || entity instanceof AbstractSkeleton)) {
            return;
        }
        EntityLiving mob = (EntityLiving) entity;
        if (mob.getEntityData().hasKey(DONE) || !CopperAge.isEnabled()
                || mob.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).getModifiers().stream().noneMatch(modifier -> modifier.getName().equals(SPAWN_BONUS))) {
            return;
        }
        int quality = choose(mob.getRNG());
        for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
            ItemStack worn = mob.getItemStackFromSlot(slot);
            if (slot.getSlotType() == EntityEquipmentSlot.Type.ARMOR && worn.getItem() instanceof ItemArmor armor && isOfTheGame(armor.getArmorMaterial())) {
                ItemStack chosen = new ItemStack(quality == 1 ? CopperAge.armorFor(slot) : EntityLiving.getArmorByChance(slot, Math.max(quality - 1, 0)));
                chosen.setTagCompound(worn.getTagCompound());
                mob.setItemStackToSlot(slot, chosen);
                mob.getEntityData().setBoolean(DONE, true);
            }
        }
    }

    private static boolean isOfTheGame(ItemArmor.ArmorMaterial material) {
        return material.ordinal() <= ItemArmor.ArmorMaterial.DIAMOND.ordinal();
    }

    /** From 0 for leather and 1 for copper to 5 for diamond. */
    private static int choose(Random random) {
        int quality = random.nextInt(3);
        for (int i = 0; i < 3; i++) {
            quality += random.nextFloat() < BETTER ? 1 : 0;
        }
        return quality;
    }
}
