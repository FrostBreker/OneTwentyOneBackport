package fr.frostbreker.onetwentyone.item;

import fr.frostbreker.onetwentyone.entity.ArmadilloEntity;
import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.init.Bootstrap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

/** A dispenser brushes the armadillo in front of it. */
public final class BrushDispenseBehavior extends Bootstrap.BehaviorDispenseOptional {
    @Override
    protected ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
        BlockPos front = source.getBlockPos().offset(source.getBlockState().getValue(BlockDispenser.FACING));
        for (ArmadilloEntity armadillo : source.getWorld().getEntitiesWithinAABB(ArmadilloEntity.class, new AxisAlignedBB(front))) {
            if (armadillo.brushOffScute()) {
                if (stack.attemptDamageItem(16, source.getWorld().rand, null)) {
                    stack.shrink(1);
                }
                this.successful = true;
                return stack;
            }
        }
        this.successful = false;
        return stack;
    }
}
