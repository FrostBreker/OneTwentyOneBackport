package fr.frostbreker.onetwentyone.item;

import fr.frostbreker.onetwentyone.entity.ArmadilloEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.AABB;

/** A dispenser brushes the armadillo in front of it. */
public final class BrushDispenseBehavior extends OptionalDispenseItemBehavior {
    @Override
    protected ItemStack execute(BlockSource source, ItemStack stack) {
        BlockPos front = source.getPos().relative(source.getBlockState().getValue(DispenserBlock.FACING));
        for (ArmadilloEntity armadillo : source.getLevel().getEntitiesOfClass(ArmadilloEntity.class, new AABB(front), EntitySelector.NO_SPECTATORS)) {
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
