package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.EntityType;
import fr.frostbreker.onetwentyone.common.compat.ItemProps;
import fr.frostbreker.onetwentyone.common.item.ModItem;
import fr.frostbreker.onetwentyone.compat.GameEvent;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.material.Material;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.function.Supplier;

/** Puts a pale oak boat on the water, by hand or from a dispenser. */
public class PaleOakBoatItem extends ModItem {
    private final Supplier<? extends EntityType<? extends EntityBoat>> type;

    public PaleOakBoatItem(Supplier<? extends EntityType<? extends EntityBoat>> type, ItemProps properties) {
        super(properties);
        this.type = type;
    }

    private EntityBoat createBoat(World level, ItemStack stack, double x, double y, double z, float yaw) {
        EntityBoat boat = this.type.get().create(level);
        boat.setPosition(x, y, z);
        boat.prevPosX = x;
        boat.prevPosY = y;
        boat.prevPosZ = z;
        boat.rotationYaw = yaw;
        if (stack.hasDisplayName()) {
            boat.setCustomNameTag(stack.getDisplayName());
        }
        return boat;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World level, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        RayTraceResult hit = this.rayTrace(level, player, true);
        if (hit == null || hit.typeOfHit != RayTraceResult.Type.BLOCK) {
            return new ActionResult<>(EnumActionResult.PASS, stack);
        }
        Vec3d eye = player.getPositionEyes(1.0F);
        Vec3d reach = player.getLook(1.0F).scale(5.0D);
        for (Entity entity : level.getEntitiesWithinAABBExcludingEntity(player, player.getEntityBoundingBox().expand(reach.x, reach.y, reach.z).grow(1.0D))) {
            if (entity.canBeCollidedWith() && entity.getEntityBoundingBox().grow(entity.getCollisionBorderSize()).contains(eye)) {
                return new ActionResult<>(EnumActionResult.PASS, stack);
            }
        }
        Vec3d at = hit.hitVec;
        EntityBoat boat = this.createBoat(level, stack, at.x, at.y, at.z, player.rotationYaw);
        if (!level.getCollisionBoxes(boat, boat.getEntityBoundingBox().grow(-0.1D)).isEmpty()) {
            return new ActionResult<>(EnumActionResult.FAIL, stack);
        }
        if (!level.isRemote) {
            level.spawnEntity(boat);
            GameEvent.post(level, player, GameEvent.ENTITY_PLACE, new BlockPos(at));
            if (!player.capabilities.isCreativeMode) {
                stack.shrink(1);
            }
        }
        player.addStat(StatList.getObjectUseStats(this));
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    public void registerDispenser() {
        BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(this, new BehaviorDefaultDispenseItem() {
            @Override
            protected ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
                EnumFacing direction = source.getBlockState().getValue(BlockDispenser.FACING);
                World level = source.getWorld();
                BlockPos front = source.getBlockPos().offset(direction);
                double up;
                if (C.isWaterAt(level, front)) {
                    up = 1.0D;
                } else if (level.getBlockState(front).getMaterial() == Material.AIR && C.isWaterAt(level, front.down())) {
                    up = 0.0D;
                } else {
                    return super.dispenseStack(source, stack);
                }
                double distance = 1.25D;
                level.spawnEntity(PaleOakBoatItem.this.createBoat(level, stack, source.getX() + direction.getXOffset() * distance,
                        source.getY() + direction.getYOffset() * 1.125F + up, source.getZ() + direction.getZOffset() * distance, direction.getHorizontalAngle()));
                stack.shrink(1);
                return stack;
            }
        });
    }
}
