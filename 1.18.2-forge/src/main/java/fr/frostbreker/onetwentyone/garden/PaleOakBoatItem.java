package fr.frostbreker.onetwentyone.garden;

import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.function.Supplier;

/** Puts a pale oak boat on the water, by hand or from a dispenser. */
public class PaleOakBoatItem extends Item {
    private final Supplier<? extends EntityType<? extends Boat>> type;

    public PaleOakBoatItem(Supplier<? extends EntityType<? extends Boat>> type, Properties properties) {
        super(properties);
        this.type = type;
    }

    private Boat createBoat(Level level, ItemStack stack, double x, double y, double z, float yaw) {
        Boat boat = this.type.get().create(level);
        boat.setPos(x, y, z);
        boat.xo = x;
        boat.yo = y;
        boat.zo = z;
        boat.setYRot(yaw);
        if (stack.hasCustomHoverName()) {
            boat.setCustomName(stack.getHoverName());
        }
        return boat;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        HitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(stack);
        }
        Vec3 eye = player.getEyePosition();
        for (Entity entity : level.getEntities(player, player.getBoundingBox().expandTowards(player.getViewVector(1.0F).scale(5.0D)).inflate(1.0D),
                EntitySelector.NO_SPECTATORS.and(Entity::isPickable))) {
            if (entity.getBoundingBox().inflate(entity.getPickRadius()).contains(eye)) {
                return InteractionResultHolder.pass(stack);
            }
        }
        Vec3 at = hit.getLocation();
        Boat boat = this.createBoat(level, stack, at.x, at.y, at.z, player.getYRot());
        if (!level.noCollision(boat, boat.getBoundingBox())) {
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide) {
            level.addFreshEntity(boat);
            level.gameEvent(player, GameEvent.ENTITY_PLACE, new BlockPos(at));
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    public void registerDispenser() {
        DispenserBlock.registerBehavior(this, new DefaultDispenseItemBehavior() {
            @Override
            protected ItemStack execute(BlockSource source, ItemStack stack) {
                Direction direction = source.getBlockState().getValue(DispenserBlock.FACING);
                Level level = source.getLevel();
                BlockPos front = source.getPos().relative(direction);
                double up;
                if (level.getFluidState(front).is(FluidTags.WATER)) {
                    up = 1.0D;
                } else if (level.getBlockState(front).isAir() && level.getFluidState(front.below()).is(FluidTags.WATER)) {
                    up = 0.0D;
                } else {
                    return super.execute(source, stack);
                }
                double distance = 0.5625D + PaleOakBoatItem.this.type.get().getWidth() / 2.0D;
                level.addFreshEntity(PaleOakBoatItem.this.createBoat(level, stack, source.x() + direction.getStepX() * distance,
                        source.y() + direction.getStepY() * 1.125F + up, source.z() + direction.getStepZ() * distance, direction.toYRot()));
                stack.shrink(1);
                return stack;
            }
        });
    }
}
