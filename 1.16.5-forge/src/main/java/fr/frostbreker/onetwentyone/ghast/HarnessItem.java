package fr.frostbreker.onetwentyone.ghast;

import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.DispenserBlock;
import net.minecraft.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.dispenser.IDispenseItemBehavior;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

import java.util.List;

/** Goes on a happy ghast, by hand or from a dispenser. */
public class HarnessItem extends Item {
    static final IDispenseItemBehavior DISPENSE = new DefaultDispenseItemBehavior() {
        @Override
        protected ItemStack execute(IBlockSource source, ItemStack stack) {
            BlockPos front = source.getPos().relative(source.getBlockState().getValue(DispenserBlock.FACING));
            List<HappyGhast> ghasts = source.getLevel().getEntitiesOfClass(HappyGhast.class, new AxisAlignedBB(front), HarnessItem::canWear);
            if (ghasts.isEmpty()) {
                return super.execute(source, stack);
            }
            putOn(ghasts.get(0), stack.split(1));
            return stack;
        }
    };
    private final DyeColor color;

    public HarnessItem(DyeColor color, Properties properties) {
        super(properties);
        this.color = color;
    }

    public DyeColor getColor() {
        return this.color;
    }

    @Override
    public ActionResultType interactLivingEntity(ItemStack stack, PlayerEntity player, LivingEntity target, Hand hand) {
        if (!(target instanceof HappyGhast ghast) || !canWear(ghast)) {
            return ActionResultType.PASS;
        }
        if (!player.level.isClientSide) {
            putOn(ghast, Later.copyWithCount(stack, 1));
            if (!player.abilities.instabuild) {
                stack.shrink(1);
            }
        }
        return ActionResultType.sidedSuccess(player.level.isClientSide);
    }

    private static boolean canWear(HappyGhast ghast) {
        return ghast.isAlive() && !ghast.isBaby() && !ghast.hasHarness();
    }

    private static void putOn(HappyGhast ghast, ItemStack harness) {
        ghast.setHarness(harness);
        ghast.playSound(ModSounds.HAPPY_GHAST_EQUIP.get(), 1.0F, 1.0F);
        GameEvent.post(ghast, GameEvent.EQUIP);
    }
}
