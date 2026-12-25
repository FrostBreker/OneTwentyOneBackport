package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.RayTraceContext;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockChest;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

/**
 * Takes up to 16 items from a copper chest and brings them to a chest that is empty or already holds the same item. The golem keeps in mind the chests it has tried
 * or could not reach, and rests when none is left.
 */
class PorterGoal extends EntityAIBase {
    private static final int INTERACTION_TIME = 60;
    private static final int MEMORY_TIME = 6000;
    private static final int MOST_VISITED = 10;
    private static final int MOST_UNREACHABLE = 50;
    private static final int STACK = 16;
    private static final int REST = 140;
    private final CopperGolem golem;
    private final Map<BlockPos, Long> visited = new HashMap<>();
    private final Map<BlockPos, Long> unreachable = new HashMap<>();
    private TileEntityChest target;
    private State state = State.TRAVELLING;
    private boolean useful;
    private int ticks;

    PorterGoal(CopperGolem golem) {
        this.golem = golem;
        this.setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        return !this.golem.isResting() && !this.golem.getLeashed();
    }

    @Override
    public void resetTask() {
        this.leaveChest();
        this.travel();
        this.golem.getNavigator().clearPath();
    }

    @Override
    public void updateTask() {
        WorldServer level = (WorldServer) this.golem.world;
        if (!this.isTargetValid(level)) {
            this.leaveChest();
            this.dropTarget();
            this.target = this.findTarget(level);
            if (this.target == null) {
                this.giveUp();
            } else {
                this.travel();
                this.remember(this.visited, this.target.getPos(), MOST_VISITED);
            }
            return;
        }
        if (this.state == State.QUEUING && !this.isTargetInUse()) {
            this.state = State.TRAVELLING;
        }
        if (this.state == State.TRAVELLING) {
            if (this.isNear(3.0D, this.golem.getPositionVector()) && this.isTargetInUse()) {
                this.standStill();
                this.state = State.QUEUING;
            } else if (this.isNear(this.getReach(), this.golem.getPositionVector())) {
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
        BlockPos pos = this.target.getPos();
        this.golem.getLookHelper().setLookPosition(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 10.0F, 40.0F);
        if (this.golem.getNavigator().noPath()) {
            this.golem.getNavigator().setPath(this.pathTo(pos), 1.0D);
        }
    }

    /** The usual path to a block goes to the free place above it. This one stops beside the chest. */
    private @Nullable Path pathTo(BlockPos pos) {
        Path best = null;
        int shortest = Integer.MAX_VALUE;
        for (EnumFacing side : EnumFacing.Plane.HORIZONTAL) {
            BlockPos beside = pos.offset(side);
            if (this.golem.world.getBlockState(beside).getMaterial().blocksMovement()) {
                continue;
            }
            Path path = this.golem.getNavigator().getPathToPos(beside);
            PathPoint end = path == null ? null : path.getFinalPathPoint();
            if (end != null) {
                int length = path.getCurrentPathLength() + 100 * (Math.abs(end.x - beside.getX()) + Math.abs(end.y - beside.getY()) + Math.abs(end.z - beside.getZ()));
                if (length < shortest) {
                    shortest = length;
                    best = path;
                }
            }
        }
        return best;
    }

    private double getReach() {
        Path path = this.golem.getNavigator().getPath();
        return path != null && path.isFinished() ? 1.0D : 0.5D;
    }

    private boolean isNear(double distance, Vec3d feet) {
        double half = this.golem.width / 2.0D;
        AxisAlignedBB body = new AxisAlignedBB(feet.x - half, feet.y, feet.z - half, feet.x + half, feet.y + this.golem.height, feet.z + half);
        BlockPos pos = this.target.getPos();
        return new AxisAlignedBB(pos).contract(0.0D, 0.125D, 0.0D).grow(distance, 0.5D, distance).intersects(body);
    }

    private boolean isTargetValid(WorldServer level) {
        if (this.target == null) {
            return false;
        }
        BlockPos pos = this.target.getPos();
        if (level.getTileEntity(pos) != this.target || !this.isWanted(level.getBlockState(pos)) || this.getContainer(this.target) == null) {
            return false;
        }
        if (this.state != State.TRAVELLING || this.canReachTarget(level)) {
            return true;
        }
        this.visited.remove(pos);
        this.remember(this.unreachable, pos, MOST_UNREACHABLE);
        return false;
    }

    private boolean canReachTarget(WorldServer level) {
        Path path = this.golem.getNavigator().getPath();
        if (path == null) {
            path = this.pathTo(this.target.getPos());
        }
        Vec3d end = path == null || path.getFinalPathPoint() == null ? this.golem.getPositionVector() : C.atBottomCenterOf(new BlockPos(path.getFinalPathPoint().x, path.getFinalPathPoint().y, path.getFinalPathPoint().z));
        boolean near = this.isNear(this.getReach(), end);
        return path == null && !near || near && this.canSeeTarget(level, end.add(0.0D, this.golem.height / 2.0D, 0.0D));
    }

    private boolean canSeeTarget(WorldServer level, Vec3d from) {
        BlockPos pos = this.target.getPos();
        for (EnumFacing side : EnumFacing.values()) {
            Vec3d face = C.atCenterOf(pos).add(0.5D * side.getXOffset(), 0.5D * side.getYOffset(), 0.5D * side.getZOffset());
            RayTraceResult hit = RayTraceContext.clip(level, new RayTraceContext(from, face, RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, this.golem));
            if (hit.typeOfHit == RayTraceResult.Type.BLOCK && hit.getBlockPos().equals(pos)) {
                return true;
            }
        }
        return false;
    }

    // ---- choice of the chest ----

    private boolean isTaking() {
        return this.golem.getHeldItemMainhand().isEmpty();
    }

    private boolean isWanted(IBlockState state) {
        return this.isTaking() ? C.is(state, CopperAge.COPPER_CHESTS) : state.getBlock() == Blocks.CHEST || state.getBlock() == Blocks.TRAPPED_CHEST;
    }

    private static List<ChunkPos> chunksAround(ChunkPos middle, int radius) {
        List<ChunkPos> around = new ArrayList<>();
        for (int x = middle.x - radius; x <= middle.x + radius; x++) {
            for (int z = middle.z - radius; z <= middle.z + radius; z++) {
                around.add(new ChunkPos(x, z));
            }
        }
        return around;
    }

    private @Nullable TileEntityChest findTarget(WorldServer level) {
        long now = level.getTotalWorldTime();
        this.visited.values().removeIf(end -> end < now);
        this.unreachable.values().removeIf(end -> end < now);
        int across = this.golem.isRiding() ? 1 : 32;
        AxisAlignedBB area = new AxisAlignedBB(this.golem.getPosition()).grow(across, this.golem.isRiding() ? 1 : 8, across);
        TileEntityChest nearest = null;
        double shortest = Double.MAX_VALUE;
        for (ChunkPos at : chunksAround(new ChunkPos(this.golem.getPosition()), across / 16 + 1)) {
            Chunk chunk = level.getChunkProvider().getLoadedChunk(at.x, at.z);
            if (chunk == null) {
                continue;
            }
            for (TileEntity entity : chunk.getTileEntityMap().values()) {
                if (entity instanceof TileEntityChest chest) {
                    BlockPos pos = chest.getPos();
                    double distance = Later.distToCenterSqr(pos, this.golem.getPositionVector());
                    if (distance < shortest && area.contains(new Vec3d(pos)) && this.isWanted(level.getBlockState(pos)) && !this.isKnown(chest)
                            && !chest.isLocked() && this.getContainer(chest) != null) {
                        nearest = chest;
                        shortest = distance;
                    }
                }
            }
        }
        return nearest;
    }

    private boolean isKnown(TileEntityChest chest) {
        BlockPos other = otherHalf(chest);
        return this.isKnown(chest.getPos()) || other != null && this.isKnown(other);
    }

    private boolean isKnown(BlockPos pos) {
        return this.visited.containsKey(pos) || this.unreachable.containsKey(pos);
    }

    private static @Nullable BlockPos otherHalf(TileEntityChest chest) {
        TileEntityChest other = CopperChestBlockEntity.otherHalf(chest);
        return other == null ? null : other.getPos();
    }

    private @Nullable IInventory getContainer(TileEntityChest chest) {
        return this.golem.world.getBlockState(chest.getPos()).getBlock() instanceof BlockChest block ? block.getContainer(this.golem.world, chest.getPos(), false) : null;
    }

    private boolean isTargetInUse() {
        return CopperChestBlockEntity.isInUse(this.target);
    }

    private void remember(Map<BlockPos, Long> memory, BlockPos pos, int most) {
        memory.put(pos.toImmutable(), 0L);
        // Later versions keep the whole list for the same time, counted from the last chest
        long end = this.golem.world.getTotalWorldTime() + MEMORY_TIME;
        memory.replaceAll((known, time) -> end);
        if (memory.size() > most) {
            this.giveUp();
        }
    }

    // ---- work ----

    private boolean isUseful() {
        IInventory chest = this.getContainer(this.target);
        if (chest == null) {
            return false;
        }
        if (this.isTaking()) {
            return !chest.isEmpty();
        }
        ItemStack held = this.golem.getHeldItemMainhand();
        return chest.isEmpty() || IntStream.range(0, chest.getSizeInventory()).anyMatch(slot -> Later.isSameItem(chest.getStackInSlot(slot), held));
    }

    private void interact() {
        if (!this.isNear(2.0D, this.golem.getPositionVector())) {
            this.leaveChest();
            this.travel();
            return;
        }
        BlockPos pos = this.target.getPos();
        this.golem.getLookHelper().setLookPosition(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 10.0F, 40.0F);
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
        IInventory chest = this.getContainer(this.target);
        if (chest != null && this.isUseful()) {
            ItemStack left = this.isTaking() ? take(chest) : put(chest, this.golem.getHeldItemMainhand());
            boolean done = this.isTaking() || left.isEmpty();
            this.golem.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, left);
            chest.markDirty();
            if (done) {
                this.visited.clear();
                this.unreachable.clear();
            }
        }
        this.dropTarget();
    }

    private static ItemStack take(IInventory chest) {
        for (int slot = 0; slot < chest.getSizeInventory(); slot++) {
            if (!chest.getStackInSlot(slot).isEmpty()) {
                return chest.decrStackSize(slot, Math.min(chest.getStackInSlot(slot).getCount(), STACK));
            }
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack put(IInventory chest, ItemStack held) {
        for (int slot = 0; slot < chest.getSizeInventory(); slot++) {
            ItemStack stack = chest.getStackInSlot(slot);
            if (stack.isEmpty()) {
                chest.setInventorySlotContents(slot, held);
                return ItemStack.EMPTY;
            }
            if (Later.isSameItemSameTags(stack, held) && stack.getCount() < stack.getMaxStackSize()) {
                int moved = Math.min(stack.getMaxStackSize() - stack.getCount(), held.getCount());
                stack.grow(moved);
                held.shrink(moved);
                chest.setInventorySlotContents(slot, stack);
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
            this.golem.useChest(this.target.getPos(), false);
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
        this.golem.getNavigator().clearPath();
    }

    private void giveUp() {
        this.dropTarget();
        this.golem.rest(REST);
        this.visited.clear();
        this.unreachable.clear();
    }

    private void standStill() {
        this.golem.getNavigator().clearPath();
        this.golem.setMoveStrafing(0.0F);
        this.golem.setMoveForward(0.0F);
        this.golem.setAIMoveSpeed(0.0F);
        C.setDeltaMovement(this.golem, 0.0D, C.getDeltaMovement(this.golem).y, 0.0D);
    }

    private enum State {
        TRAVELLING, QUEUING, INTERACTING
    }
}
