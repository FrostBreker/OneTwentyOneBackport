package fr.frostbreker.onetwentyone.item;

import fr.frostbreker.onetwentyone.entity.ArmadilloEntity;
import net.minecraft.block.DispenserBlock;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.dispenser.OptionalDispenseBehavior;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EntityPredicates;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

/** A dispenser brushes the armadillo in front of it. */
public final class BrushDispenseBehavior extends OptionalDispenseBehavior {
    @Override
    protected ItemStack execute(IBlockSource source, ItemStack stack) {
        BlockPos front = source.getPos().relative(source.getBlockState().getValue(DispenserBlock.FACING));
        for (ArmadilloEntity armadillo : source.getLevel().getEntitiesOfClass(ArmadilloEntity.class, new AxisAlignedBB(front), EntityPredicates.NO_SPECTATORS)) {
            if (armadillo.brushOffScute()) {
                if (stack.hurt(16, source.getLevel().getRandom(), null)) {
                    stack.shrink(1);
                }
                this.setSuccess(true);
                return stack;
            }
        }
        this.setSuccess(false);
        return stack;
    }
}
