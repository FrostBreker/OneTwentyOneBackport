package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mixin.BaseContainerBlockEntityAccessor;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.Container;
import net.minecraft.world.LockCode;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * Takes up to 16 items from a copper chest and brings them to a chest that is empty or already holds the same item. The golem keeps in mind the chests it has tried
 * or could not reach, and rests when none is left.
 */
class PorterGoal extends Goal {
    private static final int INTERACTION_TIME = 60;
    private static final int MEMORY_TIME = 6000;
    private static final int MOST_VISITED = 10;
    private static final int MOST_UNREACHABLE = 50;
    private static final int STACK = 16;
    private static final int REST = 140;
    private final CopperGolem golem;
    private final Map<BlockPos, Long> visited = new HashMap<>();
    private final Map<BlockPos, Long> unreachable = new HashMap<>();
    private ChestBlockEntity target;
    private State state = State.TRAVELLING;
    private boolean useful;
    private int ticks;

    PorterGoal(CopperGolem golem) {
        this.golem = golem;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return !this.golem.isResting() && !this.golem.isLeashed();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void stop() {
        this.leaveChest();
        this.travel();
        this.golem.getNavigation().stop();
    }

    @Override
    public void tick() {
        ServerLevel level = (ServerLevel) this.golem.level;
        if (!this.isTargetValid(level)) {
            this.leaveChest();
            this.dropTarget();
            this.target = this.findTarget(level);
            if (this.target == null) {
                this.giveUp();
            } else {
                this.travel();
                this.remember(this.visited, this.target.getBlockPos(), MOST_VISITED);
            }
            return;
        }
        if (this.state == State.QUEUING && !this.isTargetInUse(level)) {
            this.state = State.TRAVELLING;
        }
        if (this.state == State.TRAVELLING) {
            if (this.isNear(3.0D, this.golem.position()) && this.isTargetInUse(level)) {
                this.standStill();
                this.state = State.QUEUING;
            } else if (this.isNear(this.getReach(), this.golem.position())) {
                this.state = State.INTERACTING;
                this.useful = this.isUseful();
            } else {
                this.walk();
            }
        }
        if (this.state == State.INTERACTING) {
            this.interact();
        }
    }

    // ---- way ----

    private void walk() {
        BlockPos pos = this.target.getBlockPos();
        this.golem.getLookControl().setLookAt(Vec3.atCenterOf(pos));
        if (this.golem.getNavigation().isDone()) {
            this.golem.getNavigation().moveTo(this.pathTo(pos), 1.0D);
        }
    }

    /** The usual path to a block goes to the free place above it. This one stops beside the chest. */
    private Path pathTo(BlockPos pos) {
        return this.golem.getNavigation().createPath(Set.of(pos), 0);
    }

    private double getReach() {
        Path path = this.golem.getNavigation().getPath();
        return path != null && path.isDone() ? 1.0D : 0.5D;
    }

    private boolean isNear(double distance, Vec3 feet) {
        double half = this.golem.getBbWidth() / 2.0D;
        AABB body = new AABB(feet.x - half, feet.y, feet.z - half, feet.x + half, feet.y + this.golem.getBbHeight(), feet.z + half);
        BlockPos pos = this.target.getBlockPos();
        return this.target.getBlockState().getCollisionShape(this.golem.level, pos).bounds().inflate(distance, 0.5D, distance).move(pos).intersects(body);
    }

    private boolean isTargetValid(ServerLevel level) {
        if (this.target == null) {
            return false;
        }
        BlockPos pos = this.target.getBlockPos();
        if (level.getBlockEntity(pos) != this.target || !this.isWanted(this.target.getBlockState()) || ChestBlock.isChestBlockedAt(level, pos)) {
            return false;
        }
        if (this.state != State.TRAVELLING || this.canReachTarget(level)) {
            return true;
        }
        this.visited.remove(pos);
        this.remember(this.unreachable, pos, MOST_UNREACHABLE);
        return false;
    }

    private boolean canReachTarget(ServerLevel level) {
        Path path = this.golem.getNavigation().getPath();
        if (path == null) {
            path = this.pathTo(this.target.getBlockPos());
        }
        Vec3 end = path == null || path.getEndNode() == null ? this.golem.position() : Vec3.atBottomCenterOf(path.getEndNode().asBlockPos());
        boolean near = this.isNear(this.getReach(), end);
        return path == null && !near || near && this.canSeeTarget(level, end.add(0.0D, this.golem.getBbHeight() / 2.0D, 0.0D));
    }

    private boolean canSeeTarget(ServerLevel level, Vec3 from) {
        BlockPos pos = this.target.getBlockPos();
        for (Direction side : Direction.values()) {
            Vec3 face = Vec3.atCenterOf(pos).add(0.5D * side.getStepX(), 0.5D * side.getStepY(), 0.5D * side.getStepZ());
            BlockHitResult hit = level.clip(new ClipContext(from, face, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this.golem));
            if (hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(pos)) {
                return true;
            }
        }
        return false;
    }

    // ---- choice of the chest ----

    private boolean isTaking() {
        return this.golem.getMainHandItem().isEmpty();
    }

    private boolean isWanted(BlockState state) {
        return this.isTaking() ? state.is(CopperAge.COPPER_CHESTS) : state.is(Blocks.CHEST) || state.is(Blocks.TRAPPED_CHEST);
    }

    private ChestBlockEntity findTarget(ServerLevel level) {
        long now = level.getGameTime();
        this.visited.values().removeIf(end -> end < now);
        this.unreachable.values().removeIf(end -> end < now);
        int across = this.golem.isPassenger() ? 1 : 32;
        AABB area = new AABB(this.golem.blockPosition()).inflate(across, this.golem.isPassenger() ? 1 : 8, across);
        ChestBlockEntity nearest = null;
        double shortest = Double.MAX_VALUE;
        for (ChunkPos at : ChunkPos.rangeClosed(new ChunkPos(this.golem.blockPosition()), Math.floorDiv(across, 16) + 1).toList()) {
            LevelChunk chunk = level.getChunkSource().getChunkNow(at.x, at.z);
            if (chunk == null) {
                continue;
            }
            for (BlockEntity entity : chunk.getBlockEntities().values()) {
                if (entity instanceof ChestBlockEntity chest) {
                    BlockPos pos = chest.getBlockPos();
                    double distance = pos.distToCenterSqr(this.golem.position());
                    if (distance < shortest && area.contains(pos.getX(), pos.getY(), pos.getZ()) && this.isWanted(chest.getBlockState()) && !this.isKnown(chest)
                            && ((BaseContainerBlockEntityAccessor) chest).getLockKey() == LockCode.NO_LOCK && this.getContainer(chest) != null) {
                        nearest = chest;
                        shortest = distance;
                    }
                }
            }
        }
        return nearest;
    }

    private boolean isKnown(ChestBlockEntity chest) {
        BlockPos other = otherHalf(chest);
        return this.isKnown(chest.getBlockPos()) || other != null && this.isKnown(other);
    }

    private boolean isKnown(BlockPos pos) {
        return this.visited.containsKey(pos) || this.unreachable.containsKey(pos);
    }

    private static BlockPos otherHalf(ChestBlockEntity chest) {
        BlockState state = chest.getBlockState();
        return CopperGolem.isDouble(state) ? chest.getBlockPos().relative(ChestBlock.getConnectedDirection(state)) : null;
    }

    private Container getContainer(ChestBlockEntity chest) {
        BlockState state = chest.getBlockState();
        return state.getBlock() instanceof ChestBlock block ? ChestBlock.getContainer(block, state, this.golem.level, chest.getBlockPos(), false) : null;
    }

    private boolean isTargetInUse(ServerLevel level) {
        BlockPos other = otherHalf(this.target);
        return ChestBlockEntity.getOpenCount(level, this.target.getBlockPos()) > 0 || other != null && ChestBlockEntity.getOpenCount(level, other) > 0;
    }

    private void remember(Map<BlockPos, Long> memory, BlockPos pos, int most) {
        memory.put(pos.immutable(), 0L);
        // Later versions keep the whole list for the same time, counted from the last chest
        long end = this.golem.level.getGameTime() + MEMORY_TIME;
        memory.replaceAll((known, time) -> end);
        if (memory.size() > most) {
            this.giveUp();
        }
    }

    // ---- work ----

    private boolean isUseful() {
        Container chest = this.getContainer(this.target);
        if (chest == null) {
            return false;
        }
        if (this.isTaking()) {
            return !chest.isEmpty();
        }
        ItemStack held = this.golem.getMainHandItem();
        return chest.isEmpty() || IntStream.range(0, chest.getContainerSize()).anyMatch(slot -> Later.isSameItem(chest.getItem(slot), held));
    }

    private void interact() {
        if (!this.isNear(2.0D, this.golem.position())) {
            this.leaveChest();
            this.travel();
            return;
        }
        BlockPos pos = this.target.getBlockPos();
        this.golem.getLookControl().setLookAt(Vec3.atCenterOf(pos));
        this.standStill();
        this.ticks++;
        if (this.ticks == 1) {
            this.golem.useChest(pos, true);
            this.golem.setAction(this.isTaking() ? this.useful ? CopperGolem.Action.GETTING_ITEM : CopperGolem.Action.GETTING_NO_ITEM
                    : this.useful ? CopperGolem.Action.DROPPING_ITEM : CopperGolem.Action.DROPPING_NO_ITEM);
        } else if (this.ticks == 9) {
            this.golem.playSound(this.getSound(), 1.0F, 1.0F);
        } else if (this.ticks >= INTERACTION_TIME) {
            this.golem.useChest(pos, false);
            this.finish();
            this.travel();
        }
    }

    private SoundEvent getSound() {
        return (this.isTaking() ? this.useful ? ModSounds.COPPER_GOLEM_NO_ITEM_GET : ModSounds.COPPER_GOLEM_NO_ITEM_NO_GET
                : this.useful ? ModSounds.COPPER_GOLEM_ITEM_DROP : ModSounds.COPPER_GOLEM_ITEM_NO_DROP).get();
    }

    private void finish() {
        Container chest = this.getContainer(this.target);
        if (chest != null && this.isUseful()) {
            ItemStack left = this.isTaking() ? take(chest) : put(chest, this.golem.getMainHandItem());
            boolean done = this.isTaking() || left.isEmpty();
            this.golem.setItemSlot(EquipmentSlot.MAINHAND, left);
            chest.setChanged();
            if (done) {
                this.visited.clear();
                this.unreachable.clear();
            }
        }
        this.dropTarget();
    }

    private static ItemStack take(Container chest) {
        for (int slot = 0; slot < chest.getContainerSize(); slot++) {
            if (!chest.getItem(slot).isEmpty()) {
                return chest.removeItem(slot, Math.min(chest.getItem(slot).getCount(), STACK));
            }
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack put(Container chest, ItemStack held) {
        for (int slot = 0; slot < chest.getContainerSize(); slot++) {
            ItemStack stack = chest.getItem(slot);
            if (stack.isEmpty()) {
                chest.setItem(slot, held);
                return ItemStack.EMPTY;
            }
            if (ItemStack.isSameItemSameTags(stack, held) && stack.getCount() < stack.getMaxStackSize()) {
                int moved = Math.min(stack.getMaxStackSize() - stack.getCount(), held.getCount());
                stack.grow(moved);
                held.shrink(moved);
                chest.setItem(slot, stack);
                if (held.isEmpty()) {
                    return ItemStack.EMPTY;
                }
            }
        }
        return held;
    }

    // ---- states ----

    private void leaveChest() {
        if (this.state == State.INTERACTING && this.ticks > 0 && this.target != null) {
            this.golem.useChest(this.target.getBlockPos(), false);
        }
    }

    private void travel() {
        this.golem.forgetChest();
        this.golem.setAction(CopperGolem.Action.IDLE);
        this.state = State.TRAVELLING;
        this.ticks = 0;
    }

    private void dropTarget() {
        this.ticks = 0;
        this.target = null;
        this.golem.getNavigation().stop();
    }

    private void giveUp() {
        this.dropTarget();
        this.golem.rest(REST);
        this.visited.clear();
        this.unreachable.clear();
    }

    private void standStill() {
        this.golem.getNavigation().stop();
        this.golem.setXxa(0.0F);
        this.golem.setZza(0.0F);
        this.golem.setSpeed(0.0F);
        this.golem.setDeltaMovement(0.0D, this.golem.getDeltaMovement().y, 0.0D);
    }

    private enum State {
        TRAVELLING, QUEUING, INTERACTING
    }
}
