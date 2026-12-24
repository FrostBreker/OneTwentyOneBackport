package fr.frostbreker.onetwentyone.item;

import fr.frostbreker.onetwentyone.entity.WindCharge;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.DispenserBlock;
import net.minecraft.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.dispenser.IDispenseItemBehavior;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.Stats;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;

import java.util.Random;

public class WindChargeItem extends Item {
    /** A dispenser blows the charge one block before its mouth. */
    public static final IDispenseItemBehavior DISPENSE = new DefaultDispenseItemBehavior() {
        @Override
        public ItemStack execute(IBlockSource source, ItemStack stack) {
            Direction way = source.getBlockState().getValue(DispenserBlock.FACING);
            Random random = source.getLevel().random;
            WindCharge charge = new WindCharge(source.getLevel(), source.x() + way.getStepX(), source.y() + way.getStepY(), source.z() + way.getStepZ());
            charge.setDeltaMovement(Later.triangle(random, way.getStepX(), 0.11485D), Later.triangle(random, way.getStepY(), 0.11485D), Later.triangle(random, way.getStepZ(), 0.11485D));
            source.getLevel().addFreshEntity(charge);
            stack.shrink(1);
            return stack;
        }

        @Override
        protected void playSound(IBlockSource source) {
            source.getLevel().playSound(null, source.getPos(), ModSounds.WIND_CHARGE_THROW.get(), SoundCategory.BLOCKS, 0.5F,
                    0.4F / (source.getLevel().random.nextFloat() * 0.4F + 0.8F));
        }
    };

    public WindChargeItem(Properties properties) {
        super(properties);
    }

    @Override
    public ActionResult<ItemStack> use(World level, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            WindCharge charge = new WindCharge(level, player);
            charge.shootFromRotation(player, player.xRot, player.yRot, 0.0F, 1.5F, 1.0F);
            level.addFreshEntity(charge);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.WIND_CHARGE_THROW.get(), SoundCategory.NEUTRAL,
                0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
        player.getCooldowns().addCooldown(this, 10);
        player.awardStat(Stats.ITEM_USED.get(this));
        if (!player.abilities.instabuild) {
            stack.shrink(1);
        }
        return ActionResult.sidedSuccess(stack, level.isClientSide);
    }
}
