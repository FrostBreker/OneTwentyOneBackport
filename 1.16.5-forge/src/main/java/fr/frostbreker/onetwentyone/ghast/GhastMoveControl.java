package fr.frostbreker.onetwentyone.ghast;

import net.minecraft.block.BlockState;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.controller.MovementController;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;

/** Flies in straight lines, and only where the way is free of blocks, water and anything that hurts. */
class GhastMoveControl extends MovementController {
    private final HappyGhast ghast;
    private int pause;

    GhastMoveControl(HappyGhast ghast) {
        super(ghast);
        this.ghast = ghast;
    }

    void halt() {
        this.operation = Action.WAIT;
    }

    @Override
    public void tick() {
        if (this.ghast.isHeldStill()) {
            this.halt();
            this.ghast.getNavigation().stop();
            this.ghast.setDeltaMovement(Vector3d.ZERO);
        }
        if (this.operation == Action.MOVE_TO && this.pause-- <= 0) {
            this.pause += this.ghast.getRandom().nextInt(5) + 2;
            Vector3d way = new Vector3d(this.wantedX - this.ghast.getX(), this.wantedY - this.ghast.getY(), this.wantedZ - this.ghast.getZ());
            if (this.canReach(way)) {
                this.ghast.setDeltaMovement(this.ghast.getDeltaMovement().add(way.normalize().scale(this.ghast.getAttributeValue(Attributes.FLYING_SPEED) * 5.0D / 3.0D)));
            } else {
                this.halt();
            }
        }
    }

    private boolean canReach(Vector3d way) {
        AxisAlignedBB box = this.ghast.getBoundingBox();
        for (BlockPos pos : BlockPos.betweenClosed(new BlockPos(box.move(way).inflate(1.0D).minX, box.move(way).inflate(1.0D).minY, box.move(way).inflate(1.0D).minZ),
                new BlockPos(box.move(way).inflate(1.0D).maxX, box.move(way).inflate(1.0D).maxY, box.move(way).inflate(1.0D).maxZ))) {
            if (!this.isFree(pos, false)) {
                return false;
            }
        }
        boolean wet = this.ghast.isInWater() || this.ghast.isInLava();
        int steps = (int) Math.ceil(way.length());
        Vector3d step = way.scale(1.0D / Math.max(1, steps));
        for (int i = 1; i <= steps; i++) {
            AxisAlignedBB next = box.move(step.scale(i));
            for (BlockPos pos : BlockPos.betweenClosed(new BlockPos(next.minX, next.minY, next.minZ), new BlockPos(next.maxX, next.maxY, next.maxZ))) {
                if (!box.intersects(new AxisAlignedBB(pos)) && !this.isFree(pos, wet)) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean isFree(BlockPos pos, boolean wet) {
        BlockState state = this.ghast.level.getBlockState(pos);
        return state.isAir() || !state.is(ChaseTheSkies.GHAST_AVOIDS) && (wet || state.getFluidState().isEmpty()) && state.getCollisionShape(this.ghast.level, pos).isEmpty();
    }
}
