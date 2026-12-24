package fr.frostbreker.onetwentyone.item;

import fr.frostbreker.onetwentyone.entity.WindCharge;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.core.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;

import java.util.Random;

public class WindChargeItem extends Item {
    /** A dispenser blows the charge one block before its mouth. */
    public static final DispenseItemBehavior DISPENSE = new DefaultDispenseItemBehavior() {
        @Override
        public ItemStack execute(BlockSource source, ItemStack stack) {
            Direction way = source.getBlockState().getValue(DispenserBlock.FACING);
            Random random = source.getLevel().random;
            WindCharge charge = new WindCharge(source.getLevel(), source.x() + way.getStepX(), source.y() + way.getStepY(), source.z() + way.getStepZ());
            charge.setDeltaMovement(Later.triangle(random, way.getStepX(), 0.11485D), Later.triangle(random, way.getStepY(), 0.11485D), Later.triangle(random, way.getStepZ(), 0.11485D));
            source.getLevel().addFreshEntity(charge);
            stack.shrink(1);
            return stack;
        }

        @Override
        protected void playSound(BlockSource source) {
            source.getLevel().playSound(null, source.getPos(), ModSounds.WIND_CHARGE_THROW.get(), SoundSource.BLOCKS, 0.5F,
                    0.4F / (source.getLevel().random.nextFloat() * 0.4F + 0.8F));
        }
    };

    public WindChargeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            WindCharge charge = new WindCharge(level, player);
            charge.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, 1.0F);
            level.addFreshEntity(charge);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.WIND_CHARGE_THROW.get(), SoundSource.NEUTRAL,
                0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
        player.getCooldowns().addCooldown(this, 10);
        player.awardStat(Stats.ITEM_USED.get(this));
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
