package fr.frostbreker.onetwentyone.item;

import fr.frostbreker.onetwentyone.common.compat.ItemProps;
import fr.frostbreker.onetwentyone.common.item.ModItem;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockCauldron;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;

/** The armor of a tamed wolf. It takes a dye like leather, and scutes mend it. */
public class WolfArmorItem extends ModItem {
    public WolfArmorItem(ItemProps properties) {
        super(properties);
    }

    @Override
    public boolean getIsRepairable(ItemStack toRepair, ItemStack repair) {
        return Later.is(repair, ModItems.ARMADILLO_SCUTE.get()) || super.getIsRepairable(toRepair, repair);
    }

    public static boolean hasColor(ItemStack stack) {
        return stack.getSubCompound("display") != null && stack.getSubCompound("display").hasKey("color", Constants.NBT.TAG_INT);
    }

    /** The color of the undercoat, or -1 for an armor without a dye. */
    public static int getColor(ItemStack stack) {
        return hasColor(stack) ? stack.getSubCompound("display").getInteger("color") : -1;
    }

    public static void setColor(ItemStack stack, int color) {
        stack.getOrCreateSubCompound("display").setInteger("color", color);
    }

    public static void clearColor(ItemStack stack) {
        if (hasColor(stack)) {
            stack.getSubCompound("display").removeTag("color");
        }
    }

    /** A cauldron washes the dye away. */
    @Override
    public EnumActionResult onItemUseFirst(EntityPlayer player, World level, BlockPos pos, EnumFacing side, float hitX, float hitY, float hitZ, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        IBlockState state = level.getBlockState(pos);
        if (state.getBlock() != Blocks.CAULDRON || state.getValue(BlockCauldron.LEVEL) == 0 || !hasColor(stack)) {
            return EnumActionResult.PASS;
        }
        if (!level.isRemote) {
            clearColor(stack);
            Blocks.CAULDRON.setWaterLevel(level, pos, state, state.getValue(BlockCauldron.LEVEL) - 1);
            player.addStat(StatList.ARMOR_CLEANED);
        }
        return EnumActionResult.SUCCESS;
    }
}
