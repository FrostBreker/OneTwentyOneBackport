package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.onetwentyone.compat.GameEvent;
import net.minecraft.block.DispenserBlock;
import net.minecraft.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.item.BoatEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Direction;
import net.minecraft.util.EntityPredicates;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

import java.util.function.Supplier;

/** Puts a pale oak boat on the water, by hand or from a dispenser. */
public class PaleOakBoatItem extends Item {
    private final Supplier<? extends EntityType<? extends BoatEntity>> type;

    public PaleOakBoatItem(Supplier<? extends EntityType<? extends BoatEntity>> type, Properties properties) {
        super(properties);
        this.type = type;
    }

    private BoatEntity createBoat(World level, ItemStack stack, double x, double y, double z, float yaw) {
        BoatEntity boat = this.type.get().create(level);
        boat.setPos(x, y, z);
        boat.xo = x;
        boat.yo = y;
        boat.zo = z;
        boat.yRot = yaw;
        if (stack.hasCustomHoverName()) {
            boat.setCustomName(stack.getHoverName());
        }
        return boat;
    }

    @Override
    public ActionResult<ItemStack> use(World level, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        RayTraceResult hit = getPlayerPOVHitResult(level, player, RayTraceContext.FluidMode.ANY);
        if (hit.getType() != RayTraceResult.Type.BLOCK) {
            return ActionResult.pass(stack);
        }
        Vector3d eye = player.getEyePosition(1.0F);
        for (Entity entity : level.getEntities(player, player.getBoundingBox().expandTowards(player.getViewVector(1.0F).scale(5.0D)).inflate(1.0D),
                EntityPredicates.NO_SPECTATORS.and(Entity::isPickable))) {
            if (entity.getBoundingBox().inflate(entity.getPickRadius()).contains(eye)) {
                return ActionResult.pass(stack);
            }
        }
        Vector3d at = hit.getLocation();
        BoatEntity boat = this.createBoat(level, stack, at.x, at.y, at.z, player.yRot);
        if (!level.noCollision(boat, boat.getBoundingBox())) {
            return ActionResult.fail(stack);
        }
        if (!level.isClientSide) {
            level.addFreshEntity(boat);
            GameEvent.post(level, player, GameEvent.ENTITY_PLACE, new BlockPos(at));
            if (!player.abilities.instabuild) {
                stack.shrink(1);
            }
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        return ActionResult.sidedSuccess(stack, level.isClientSide);
    }

    public void registerDispenser() {
        DispenserBlock.registerBehavior(this, new DefaultDispenseItemBehavior() {
            @Override
            protected ItemStack execute(IBlockSource source, ItemStack stack) {
                Direction direction = source.getBlockState().getValue(DispenserBlock.FACING);
                World level = source.getLevel();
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
