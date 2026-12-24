package fr.frostbreker.onetwentyone.ghast;

import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;

import java.util.List;

/** Goes on a happy ghast, by hand or from a dispenser. */
public class HarnessItem extends Item {
    static final DispenseItemBehavior DISPENSE = new DefaultDispenseItemBehavior() {
        @Override
        protected ItemStack execute(BlockSource source, ItemStack stack) {
            BlockPos front = source.getPos().relative(source.getBlockState().getValue(DispenserBlock.FACING));
            List<HappyGhast> ghasts = source.getLevel().getEntitiesOfClass(HappyGhast.class, new AABB(front), HarnessItem::canWear);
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
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof HappyGhast ghast) || !canWear(ghast)) {
            return InteractionResult.PASS;
        }
        if (!player.level.isClientSide) {
            putOn(ghast, Later.copyWithCount(stack, 1));
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(player.level.isClientSide);
    }

    private static boolean canWear(HappyGhast ghast) {
        return ghast.isAlive() && !ghast.isBaby() && !ghast.hasHarness();
    }

    private static void putOn(HappyGhast ghast, ItemStack harness) {
        ghast.setHarness(harness);
        ghast.playSound(ModSounds.HAPPY_GHAST_EQUIP.get(), 1.0F, 1.0F);
        ghast.gameEvent(GameEvent.EQUIP);
    }
}
