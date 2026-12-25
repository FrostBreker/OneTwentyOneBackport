package fr.frostbreker.onetwentyone.item;

import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.ItemProps;
import fr.frostbreker.onetwentyone.common.item.ModItem;
import fr.frostbreker.onetwentyone.entity.WindCharge;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;

import java.util.Random;

public class WindChargeItem extends ModItem {
    /** A dispenser blows the charge one block before its mouth. */
    public static final IBehaviorDispenseItem DISPENSE = new BehaviorDefaultDispenseItem() {
        @Override
        protected ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
            EnumFacing way = source.getBlockState().getValue(BlockDispenser.FACING);
            Random random = source.getWorld().rand;
            WindCharge charge = new WindCharge(source.getWorld(), source.getX() + way.getXOffset(), source.getY() + way.getYOffset(), source.getZ() + way.getZOffset());
            C.setDeltaMovement(charge, Later.triangle(random, way.getXOffset(), 0.11485D), Later.triangle(random, way.getYOffset(), 0.11485D), Later.triangle(random, way.getZOffset(), 0.11485D));
            source.getWorld().spawnEntity(charge);
            stack.shrink(1);
            return stack;
        }

        @Override
        protected void playDispenseSound(IBlockSource source) {
            source.getWorld().playSound(null, source.getBlockPos(), ModSounds.WIND_CHARGE_THROW.get(), SoundCategory.BLOCKS, 0.5F,
                    0.4F / (source.getWorld().rand.nextFloat() * 0.4F + 0.8F));
        }
    };

    public WindChargeItem(ItemProps properties) {
        super(properties);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World level, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (!level.isRemote) {
            WindCharge charge = new WindCharge(level, player);
            charge.shoot(player, player.rotationPitch, player.rotationYaw, 1.5F, 1.0F);
            level.spawnEntity(charge);
        }
        level.playSound(null, player.posX, player.posY, player.posZ, ModSounds.WIND_CHARGE_THROW.get(), SoundCategory.NEUTRAL,
                0.5F, 0.4F / (level.rand.nextFloat() * 0.4F + 0.8F));
        player.getCooldownTracker().setCooldown(this, 10);
        player.addStat(StatList.getObjectUseStats(this));
        if (!player.capabilities.isCreativeMode) {
            stack.shrink(1);
        }
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }
}
