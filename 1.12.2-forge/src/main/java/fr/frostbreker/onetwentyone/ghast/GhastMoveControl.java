package fr.frostbreker.onetwentyone.ghast;

import fr.frostbreker.onetwentyone.common.compat.C;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** Flies in straight lines, and only where the way is free of blocks, water and anything that hurts. */
class GhastMoveControl extends EntityMoveHelper {
    private final HappyGhast ghast;
    private int pause;

    GhastMoveControl(HappyGhast ghast) {
        super(ghast);
        this.ghast = ghast;
    }

    void halt() {
        this.action = Action.WAIT;
    }

    @Override
    public void onUpdateMoveHelper() {
        if (this.ghast.isHeldStill()) {
            this.halt();
            this.ghast.getNavigator().clearPath();
            C.setDeltaMovement(this.ghast, Vec3d.ZERO);
        }
        if (this.action == Action.MOVE_TO && this.pause-- <= 0) {
            this.pause += this.ghast.getRNG().nextInt(5) + 2;
            Vec3d way = new Vec3d(this.posX - this.ghast.posX, this.posY - this.ghast.posY, this.posZ - this.ghast.posZ);
            if (this.canReach(way)) {
                C.setDeltaMovement(this.ghast, C.getDeltaMovement(this.ghast).add(way.normalize().scale(this.ghast.getEntityAttribute(SharedMonsterAttributes.FLYING_SPEED).getAttributeValue() * 5.0D / 3.0D)));
            } else {
                this.halt();
            }
        }
    }

    private boolean canReach(Vec3d way) {
        AxisAlignedBB box = this.ghast.getEntityBoundingBox();
        for (BlockPos pos : BlockPos.getAllInBoxMutable(new BlockPos(box.offset(way).grow(1.0D).minX, box.offset(way).grow(1.0D).minY, box.offset(way).grow(1.0D).minZ),
                new BlockPos(box.offset(way).grow(1.0D).maxX, box.offset(way).grow(1.0D).maxY, box.offset(way).grow(1.0D).maxZ))) {
            if (!this.isFree(pos, false)) {
                return false;
            }
        }
        boolean wet = this.ghast.isInWater() || this.ghast.isInLava();
        int steps = (int) Math.ceil(way.length());
        Vec3d step = way.scale(1.0D / Math.max(1, steps));
        for (int i = 1; i <= steps; i++) {
            AxisAlignedBB next = box.offset(step.scale(i));
            for (BlockPos pos : BlockPos.getAllInBoxMutable(new BlockPos(next.minX, next.minY, next.minZ), new BlockPos(next.maxX, next.maxY, next.maxZ))) {
                if (!box.intersects(new AxisAlignedBB(pos)) && !this.isFree(pos, wet)) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean isFree(BlockPos pos, boolean wet) {
        IBlockState state = this.ghast.world.getBlockState(pos);
        return state.getMaterial() == Material.AIR || !C.is(state, ChaseTheSkies.GHAST_AVOIDS) && (wet || !state.getMaterial().isLiquid()) && C.isPassable(this.ghast.world, pos);
    }
}
