package fr.frostbreker.onetwentyone.worldgen;

import com.github.bsideup.jabel.Desugar;
import net.minecraft.block.JigsawBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MutableBoundingBox;
import net.minecraft.util.math.shapes.IBooleanFunction;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.gen.feature.jigsaw.EmptyJigsawPiece;
import net.minecraft.world.gen.feature.jigsaw.JigsawJunction;
import net.minecraft.world.gen.feature.jigsaw.JigsawPattern;
import net.minecraft.world.gen.feature.jigsaw.JigsawPiece;
import net.minecraft.world.gen.feature.structure.AbstractVillagePiece;
import net.minecraft.world.gen.feature.template.Template;
import net.minecraft.world.gen.feature.template.TemplateManager;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Random;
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

    @Desugar
    private record Room(AbstractVillagePiece piece, Space space, int depth) {
    }

    private final Registry<JigsawPattern> pools;
    private final TemplateManager templates;
    private final Random random;
    private final Map<ResourceLocation, ResourceLocation> aliases;
    private final int maxDepth;
    private final List<AbstractVillagePiece> pieces = new ArrayList<>();
    /** The rooms to continue from: the highest priority first, then in the order they were placed. */
    private final TreeMap<Integer, Deque<Room>> waiting = new TreeMap<>();

    ChamberAssembler(Registry<JigsawPattern> pools, TemplateManager templates, Random random,
                     Map<ResourceLocation, ResourceLocation> aliases, int maxDepth) {
        this.pools = pools;
        this.templates = templates;
        this.random = random;
        this.aliases = aliases;
        this.maxDepth = maxDepth;
    }

    List<AbstractVillagePiece> assemble(AbstractVillagePiece start, AxisAlignedBB limits) {
        pieces.add(start);
        grow(new Room(start, new Space(VoxelShapes.join(VoxelShapes.create(limits), VoxelShapes.create(AxisAlignedBB.of(start.getBoundingBox())), IBooleanFunction.ONLY_FIRST)), 0));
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

    private JigsawPattern pool(Template.BlockInfo jigsaw) {
        ResourceLocation id = new ResourceLocation(jigsaw.nbt.getString("pool"));
        return pools.get(aliases.getOrDefault(id, id));
    }

    private void grow(Room room) {
        AbstractVillagePiece piece = room.piece();
        MutableBoundingBox box = piece.getBoundingBox();
        Space inside = new Space(null);
        for (Template.BlockInfo jigsaw : piece.getElement().getShuffledJigsawBlocks(templates, piece.getPosition(), piece.getRotation(), random)) {
            JigsawPattern pool = pool(jigsaw);
            if (pool == null) {
                continue;
            }
            BlockPos door = jigsaw.pos.relative(JigsawBlock.getFrontFacing(jigsaw.state));
            Space space = room.space();
            if (box.isInside(door)) {
                if (inside.free == null) {
                    inside.free = VoxelShapes.create(AxisAlignedBB.of(box));
                }
                space = inside;
            }
            List<JigsawPiece> candidates = new ArrayList<>();
            if (room.depth() != maxDepth) {
                candidates.addAll(pool.getShuffledTemplates(random));
            }
            JigsawPattern fallback = pools.get(pool.getFallback());
            if (fallback != null) {
                candidates.addAll(fallback.getShuffledTemplates(random));
            }
            attach(room, jigsaw, door, space, candidates);
        }
    }

    private void attach(Room room, Template.BlockInfo jigsaw, BlockPos door, Space space, List<JigsawPiece> candidates) {
        AbstractVillagePiece piece = room.piece();
        int rise = JigsawBlock.getFrontFacing(jigsaw.state).getStepY();
        for (JigsawPiece candidate : candidates) {
            if (candidate == EmptyJigsawPiece.INSTANCE) {
                return;
            }
            for (Rotation rotation : Rotation.getShuffled(random)) {
                for (Template.BlockInfo other : candidate.getShuffledJigsawBlocks(templates, BlockPos.ZERO, rotation, random)) {
                    if (!JigsawBlock.canAttach(jigsaw, other)) {
                        continue;
                    }
                    BlockPos position = door.subtract(other.pos);
                    MutableBoundingBox box = candidate.getBoundingBox(templates, position, rotation);
                    if (VoxelShapes.joinIsNotEmpty(space.free, VoxelShapes.create(AxisAlignedBB.of(box).deflate(0.25D)), IBooleanFunction.ONLY_SECOND)) {
                        continue;
                    }
                    space.free = VoxelShapes.joinUnoptimized(space.free, VoxelShapes.create(AxisAlignedBB.of(box)), IBooleanFunction.ONLY_FIRST);
                    int height = jigsaw.pos.getY() - piece.getBoundingBox().y0;
                    int shift = height - other.pos.getY() + rise;
                    int ground = piece.getGroundLevelDelta() - shift;
                    AbstractVillagePiece next = new AbstractVillagePiece(templates, candidate, position, ground, rotation, box);
                    int level = jigsaw.pos.getY();
                    piece.addJunction(new JigsawJunction(door.getX(), level - height + piece.getGroundLevelDelta(), door.getZ(), shift,
                            JigsawPattern.PlacementBehaviour.RIGID));
                    next.addJunction(new JigsawJunction(jigsaw.pos.getX(), level - other.pos.getY() + ground, jigsaw.pos.getZ(), -shift,
                            JigsawPattern.PlacementBehaviour.RIGID));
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
