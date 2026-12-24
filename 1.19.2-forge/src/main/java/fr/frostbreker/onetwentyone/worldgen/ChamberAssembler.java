package fr.frostbreker.onetwentyone.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.pools.EmptyPoolElement;
import net.minecraft.world.level.levelgen.structure.pools.JigsawJunction;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Puts the rooms of the Trial Chambers together. It follows the jigsaw rules of 1.21, which this version does not have
 * yet: pools with an alias, jigsaws with a placement priority and a depth of 20 rooms. All rooms are rigid.
 */
final class ChamberAssembler {
    /** The free space around a room, shared by all the rooms that grow into it. */
    private static final class Space {
        VoxelShape free;

        Space(VoxelShape free) {
            this.free = free;
        }
    }

    private record Room(PoolElementStructurePiece piece, Space space, int depth) {
    }

    private final Registry<StructureTemplatePool> pools;
    private final StructureTemplateManager templates;
    private final RandomSource random;
    private final Map<ResourceLocation, ResourceLocation> aliases;
    private final int maxDepth;
    private final List<PoolElementStructurePiece> pieces = new ArrayList<>();
    /** The rooms to continue from: the highest priority first, then in the order they were placed. */
    private final TreeMap<Integer, Deque<Room>> waiting = new TreeMap<>();

    ChamberAssembler(Registry<StructureTemplatePool> pools, StructureTemplateManager templates, RandomSource random,
                     Map<ResourceLocation, ResourceLocation> aliases, int maxDepth) {
        this.pools = pools;
        this.templates = templates;
        this.random = random;
        this.aliases = aliases;
        this.maxDepth = maxDepth;
    }

    List<PoolElementStructurePiece> assemble(PoolElementStructurePiece start, AABB limits) {
        pieces.add(start);
        grow(new Room(start, new Space(Shapes.join(Shapes.create(limits), Shapes.create(AABB.of(start.getBoundingBox())), BooleanOp.ONLY_FIRST)), 0));
        while (!waiting.isEmpty()) {
            Map.Entry<Integer, Deque<Room>> first = waiting.lastEntry();
            Room next = first.getValue().poll();
            if (first.getValue().isEmpty()) {
                waiting.remove(first.getKey());
            }
            grow(next);
        }
        return pieces;
    }

    private Holder<StructureTemplatePool> pool(StructureTemplate.StructureBlockInfo jigsaw) {
        ResourceLocation id = new ResourceLocation(jigsaw.nbt.getString("pool"));
        return pools.getHolder(ResourceKey.create(Registry.TEMPLATE_POOL_REGISTRY, aliases.getOrDefault(id, id))).orElse(null);
    }

    private void grow(Room room) {
        PoolElementStructurePiece piece = room.piece();
        BoundingBox box = piece.getBoundingBox();
        Space inside = new Space(null);
        for (StructureTemplate.StructureBlockInfo jigsaw : piece.getElement().getShuffledJigsawBlocks(templates, piece.getPosition(), piece.getRotation(), random)) {
            Holder<StructureTemplatePool> pool = pool(jigsaw);
            if (pool == null) {
                continue;
            }
            BlockPos door = jigsaw.pos.relative(JigsawBlock.getFrontFacing(jigsaw.state));
            Space space = room.space();
            if (box.isInside(door)) {
                if (inside.free == null) {
                    inside.free = Shapes.create(AABB.of(box));
                }
                space = inside;
            }
            List<StructurePoolElement> candidates = new ArrayList<>();
            if (room.depth() != maxDepth) {
                candidates.addAll(pool.value().getShuffledTemplates(random));
            }
            StructureTemplatePool fallback = pools.get(pool.value().getFallback());
            if (fallback != null) {
                candidates.addAll(fallback.getShuffledTemplates(random));
            }
            attach(room, jigsaw, door, space, candidates);
        }
    }

    private void attach(Room room, StructureTemplate.StructureBlockInfo jigsaw, BlockPos door, Space space, List<StructurePoolElement> candidates) {
        PoolElementStructurePiece piece = room.piece();
        int rise = JigsawBlock.getFrontFacing(jigsaw.state).getStepY();
        for (StructurePoolElement candidate : candidates) {
            if (candidate == EmptyPoolElement.INSTANCE) {
                return;
            }
            for (Rotation rotation : Rotation.getShuffled(random)) {
                for (StructureTemplate.StructureBlockInfo other : candidate.getShuffledJigsawBlocks(templates, BlockPos.ZERO, rotation, random)) {
                    if (!JigsawBlock.canAttach(jigsaw, other)) {
                        continue;
                    }
                    BlockPos position = door.subtract(other.pos);
                    BoundingBox box = candidate.getBoundingBox(templates, position, rotation);
                    if (Shapes.joinIsNotEmpty(space.free, Shapes.create(AABB.of(box).deflate(0.25D)), BooleanOp.ONLY_SECOND)) {
                        continue;
                    }
                    space.free = Shapes.joinUnoptimized(space.free, Shapes.create(AABB.of(box)), BooleanOp.ONLY_FIRST);
                    int height = jigsaw.pos.getY() - piece.getBoundingBox().minY();
                    int shift = height - other.pos.getY() + rise;
                    int ground = piece.getGroundLevelDelta() - shift;
                    PoolElementStructurePiece next = new PoolElementStructurePiece(templates, candidate, position, ground, rotation, box);
                    int level = jigsaw.pos.getY();
                    piece.addJunction(new JigsawJunction(door.getX(), level - height + piece.getGroundLevelDelta(), door.getZ(), shift,
                            StructureTemplatePool.Projection.RIGID));
                    next.addJunction(new JigsawJunction(jigsaw.pos.getX(), level - other.pos.getY() + ground, jigsaw.pos.getZ(), -shift,
                            StructureTemplatePool.Projection.RIGID));
                    pieces.add(next);
                    if (room.depth() + 1 <= maxDepth) {
                        waiting.computeIfAbsent(jigsaw.nbt.getInt("placement_priority"), key -> new ArrayDeque<>())
                                .add(new Room(next, space, room.depth() + 1));
                    }
                    return;
                }
            }
        }
    }
}
