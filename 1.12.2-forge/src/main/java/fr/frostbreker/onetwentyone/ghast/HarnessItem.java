package fr.frostbreker.onetwentyone.ghast;

import fr.frostbreker.onetwentyone.common.compat.ItemProps;
import fr.frostbreker.onetwentyone.common.item.ModItem;
import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

import java.util.List;

/** Goes on a happy ghast, by hand or from a dispenser. */
public class HarnessItem extends ModItem {
    static final IBehaviorDispenseItem DISPENSE = new BehaviorDefaultDispenseItem() {
        @Override
        protected ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
            BlockPos front = source.getBlockPos().offset(source.getBlockState().getValue(BlockDispenser.FACING));
            List<HappyGhast> ghasts = source.getWorld().getEntitiesWithinAABB(HappyGhast.class, new AxisAlignedBB(front), HarnessItem::canWear);
            if (ghasts.isEmpty()) {
                return super.dispenseStack(source, stack);
            }
            putOn(ghasts.get(0), stack.splitStack(1));
            return stack;
        }
    };
    private final EnumDyeColor color;

    public HarnessItem(EnumDyeColor color, ItemProps properties) {
        super(properties);
        this.color = color;
    }

    public EnumDyeColor getColor() {
        return this.color;
    }

    @Override
    public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target, EnumHand hand) {
        if (!(target instanceof HappyGhast ghast) || !canWear(ghast)) {
            return false;
        }
        if (!player.world.isRemote) {
            putOn(ghast, Later.copyWithCount(stack, 1));
            if (!player.capabilities.isCreativeMode) {
                stack.shrink(1);
            }
        }
        return true;
    }

    private static boolean canWear(HappyGhast ghast) {
        return ghast.isEntityAlive() && !ghast.isChild() && !ghast.hasHarness();
    }

    private static void putOn(HappyGhast ghast, ItemStack harness) {
        ghast.setHarness(harness);
        ghast.playSound(ModSounds.HAPPY_GHAST_EQUIP.get(), 1.0F, 1.0F);
        GameEvent.post(ghast, GameEvent.EQUIP);
    }
}
