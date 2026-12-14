package fr.frostbreker.onetwentyone.event;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.block.CopperWeatheringHelper;
import fr.frostbreker.onetwentyone.init.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Optional;

@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class ModEvents {
    public static final String WOLF_ARMOR_TAG = "onetwentyone_wolf_armor";

    private ModEvents() {}

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        World world = event.getWorld();
        BlockPos pos = event.getPos();
        IBlockState state = world.getBlockState(pos);
        ItemStack stack = event.getItemStack();
        EntityPlayer player = event.getEntityPlayer();

        if (stack.getItem() instanceof ItemAxe) {
            Optional<Block> unwaxed = CopperWeatheringHelper.getUnwaxed(state.getBlock());
            if (unwaxed.isPresent()) {
                if (!world.isRemote) {
                    world.setBlockState(pos, CopperWeatheringHelper.copyMeta(state, unwaxed.get()), 11);
                    world.playSound(null, pos, SoundEvents.BLOCK_ANVIL_HIT, SoundCategory.BLOCKS, 0.7F, 1.4F);
                    stack.damageItem(1, player);
                }
                event.setCanceled(true);
                return;
            }
            Optional<Block> prev = CopperWeatheringHelper.getPreviousOxidation(state.getBlock());
            if (prev.isPresent()) {
                if (!world.isRemote) {
                    world.setBlockState(pos, CopperWeatheringHelper.copyMeta(state, prev.get()), 11);
                    world.playSound(null, pos, SoundEvents.BLOCK_ANVIL_HIT, SoundCategory.BLOCKS, 0.7F, 1.2F);
                    stack.damageItem(1, player);
                }
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof EntityWolf)) return;
        EntityWolf wolf = (EntityWolf) event.getTarget();
        EntityPlayer player = event.getEntityPlayer();
        if (!wolf.isTamed() || wolf.isChild() || !wolf.isOwner(player)) return;

        ItemStack held = event.getItemStack();
        NBTTagCompound data = wolf.getEntityData();
        boolean hasArmor = data.hasKey(WOLF_ARMOR_TAG);

        if (!hasArmor && held.getItem() == ModItems.WOLF_ARMOR) {
            if (!event.getWorld().isRemote) {
                ItemStack copy = held.copy();
                copy.setCount(1);
                data.setTag(WOLF_ARMOR_TAG, copy.writeToNBT(new NBTTagCompound()));
                if (!player.capabilities.isCreativeMode) held.shrink(1);
                wolf.playSound(SoundEvents.ITEM_ARMOR_EQUIP_GENERIC, 1.0F, 1.0F);
            }
            event.setCanceled(true);
        } else if (hasArmor && held.getItem() == ModItems.ARMADILLO_SCUTE) {
            ItemStack armor = new ItemStack(data.getCompoundTag(WOLF_ARMOR_TAG));
            if (armor.isItemDamaged()) {
                if (!event.getWorld().isRemote) {
                    armor.setItemDamage(Math.max(0, armor.getItemDamage() - 8));
                    data.setTag(WOLF_ARMOR_TAG, armor.writeToNBT(new NBTTagCompound()));
                    if (!player.capabilities.isCreativeMode) held.shrink(1);
                    wolf.playSound(SoundEvents.BLOCK_ANVIL_USE, 0.6F, 1.4F);
                }
                event.setCanceled(true);
            }
        } else if (hasArmor && held.getItem() == Items.SHEARS) {
            if (!event.getWorld().isRemote) {
                ItemStack armor = new ItemStack(data.getCompoundTag(WOLF_ARMOR_TAG));
                data.removeTag(WOLF_ARMOR_TAG);
                wolf.entityDropItem(armor, 0.2F);
                wolf.playSound(SoundEvents.ENTITY_SHEEP_SHEAR, 1.0F, 1.0F);
                held.damageItem(1, player);
            }
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof EntityWolf) || event.getEntity().world.isRemote) return;
        EntityWolf wolf = (EntityWolf) event.getEntity();
        NBTTagCompound data = wolf.getEntityData();
        if (!data.hasKey(WOLF_ARMOR_TAG) || event.getSource().isUnblockable()) return;

        ItemStack armor = new ItemStack(data.getCompoundTag(WOLF_ARMOR_TAG));
        int dmg = Math.max(1, (int) Math.ceil(event.getAmount()));
        int rem = armor.getMaxDamage() - armor.getItemDamage();
        if (dmg < rem) {
            armor.setItemDamage(armor.getItemDamage() + dmg);
            data.setTag(WOLF_ARMOR_TAG, armor.writeToNBT(new NBTTagCompound()));
            event.setCanceled(true);
            wolf.playSound(SoundEvents.ITEM_SHIELD_BLOCK, 0.8F, 1.2F);
        } else {
            data.removeTag(WOLF_ARMOR_TAG);
            wolf.playSound(SoundEvents.ENTITY_ITEM_BREAK, 1.0F, 1.0F);
            event.setAmount(Math.max(0.0F, event.getAmount() - rem));
        }
    }
}
