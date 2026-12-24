package fr.frostbreker.onetwentyone.ghast;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Flies in straight lines, and only where the way is free of blocks, water and anything that hurts. */
class GhastMoveControl extends MoveControl {
    private final HappyGhast ghast;
    private int pause;

    GhastMoveControl(HappyGhast ghast) {
        super(ghast);
        this.ghast = ghast;
    }

    void halt() {
        this.operation = Operation.WAIT;
    }

    @Override
    public void tick() {
        if (this.ghast.isHeldStill()) {
            this.halt();
            this.ghast.getNavigation().stop();
            this.ghast.setDeltaMovement(Vec3.ZERO);
        }
        if (this.operation == Operation.MOVE_TO && this.pause-- <= 0) {
            this.pause += this.ghast.getRandom().nextInt(5) + 2;
            Vec3 way = new Vec3(this.wantedX - this.ghast.getX(), this.wantedY - this.ghast.getY(), this.wantedZ - this.ghast.getZ());
            if (this.canReach(way)) {
                this.ghast.setDeltaMovement(this.ghast.getDeltaMovement().add(way.normalize().scale(this.ghast.getAttributeValue(Attributes.FLYING_SPEED) * 5.0D / 3.0D)));
            } else {
                this.halt();
            }
        }
    }

    private boolean canReach(Vec3 way) {
        AABB box = this.ghast.getBoundingBox();
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(box.move(way).inflate(1.0D).minX, box.move(way).inflate(1.0D).minY, box.move(way).inflate(1.0D).minZ),
                BlockPos.containing(box.move(way).inflate(1.0D).maxX, box.move(way).inflate(1.0D).maxY, box.move(way).inflate(1.0D).maxZ))) {
            if (!this.isFree(pos, false)) {
                return false;
            }
        }
        boolean wet = this.ghast.isInWater() || this.ghast.isInLava();
        int steps = (int) Math.ceil(way.length());
        Vec3 step = way.scale(1.0D / Math.max(1, steps));
        for (int i = 1; i <= steps; i++) {
            AABB next = box.move(step.scale(i));
            for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(next.minX, next.minY, next.minZ), BlockPos.containing(next.maxX, next.maxY, next.maxZ))) {
                if (!box.intersects(new AABB(pos)) && !this.isFree(pos, wet)) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean isFree(BlockPos pos, boolean wet) {
        BlockState state = this.ghast.level().getBlockState(pos);
        return state.isAir() || !state.is(ChaseTheSkies.GHAST_AVOIDS) && (wet || state.getFluidState().isEmpty()) && state.getCollisionShape(this.ghast.level(), pos).isEmpty();
    }
}
