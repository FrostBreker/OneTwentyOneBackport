package fr.frostbreker.onetwentyone.worldgen;

import com.github.bsideup.jabel.Desugar;
import fr.frostbreker.onetwentyone.common.worldgen.FlatTemplate;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.structure.StructureBoundingBox;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

/**
 * Puts the rooms of the Trial Chambers together. It follows the jigsaw rules of 1.21: pools with an alias, connections with a placement priority
 * and a depth of 20 rooms.
 */
final class ChamberAssembler {
    /** The space where rooms can go: a limit minus the rooms that are already there. */
    private static final class Space {
        private final StructureBoundingBox limit;
        private final List<StructureBoundingBox> taken = new ArrayList<>();

        private Space(StructureBoundingBox limit) {
            this.limit = limit;
        }

        private boolean fits(StructureBoundingBox box) {
            return box.minX >= this.limit.minX && box.minY >= this.limit.minY && box.minZ >= this.limit.minZ && box.maxX <= this.limit.maxX && box.maxY <= this.limit.maxY
                    && box.maxZ <= this.limit.maxZ && this.taken.stream().noneMatch(box::intersectsWith);
        }
    }

    @Desugar
    private record Open(TrialRoom room, Space space, int depth) {
    }

    private final TrialPools pools;
    private final Random random;
    private final Map<String, String> aliases;
    private final int maxDepth;
    private final List<TrialRoom> rooms = new ArrayList<>();
    /** The rooms to continue from: the highest priority first, then in the order they were placed. */
    private final TreeMap<Integer, Deque<Open>> waiting = new TreeMap<>();

    ChamberAssembler(TrialPools pools, Random random, int maxDepth) {
        this.pools = pools;
        this.random = random;
        this.aliases = pools.drawAliases(random);
        this.maxDepth = maxDepth;
    }

    List<TrialRoom> assemble(TrialRoom start, StructureBoundingBox limits) {
        this.rooms.add(start);
        Space space = new Space(limits);
        space.taken.add(start.box());
        this.grow(new Open(start, space, 0));
        while (!this.waiting.isEmpty()) {
            Map.Entry<Integer, Deque<Open>> first = this.waiting.lastEntry();
            Open next = first.getValue().poll();
            if (first.getValue().isEmpty()) {
                this.waiting.remove(first.getKey());
            }
            this.grow(next);
        }
        return this.rooms;
    }

    private void grow(Open open) {
        TrialRoom room = open.room;
        Space inside = new Space(room.box());
        for (FlatTemplate.Jigsaw jigsaw : room.jigsaws(this.random)) {
            String pool = this.aliases.getOrDefault(jigsaw.pool(), jigsaw.pool());
            if (this.pools.contains(pool)) {
                BlockPos door = room.origin().add(jigsaw.pos()).offset(jigsaw.front());
                this.attach(open, jigsaw, door, room.box().isVecInside(door) ? inside : open.space, this.pools.candidates(pool, open.depth == this.maxDepth, this.random));
            }
        }
    }

    private void attach(Open open, FlatTemplate.Jigsaw jigsaw, BlockPos door, Space space, List<TrialPools.Element> candidates) {
        for (TrialPools.Element candidate : candidates) {
            if (candidate.template() == null) {
                return;
            }
            List<Rotation> rotations = Arrays.asList(Rotation.values().clone());
            Collections.shuffle(rotations, this.random);
            for (Rotation rotation : rotations) {
                for (FlatTemplate.Jigsaw other : TrialRoom.of(candidate, BlockPos.ORIGIN, rotation).jigsaws(this.random)) {
                    if (!jigsaw.canAttach(other)) {
                        continue;
                    }
                    TrialRoom next = TrialRoom.of(candidate, door.subtract(other.pos()), rotation);
                    if (!space.fits(next.box())) {
                        continue;
                    }
                    space.taken.add(next.box());
                    this.rooms.add(next);
                    if (open.depth + 1 <= this.maxDepth) {
                        this.waiting.computeIfAbsent(jigsaw.placementPriority(), key -> new ArrayDeque<>()).add(new Open(next, space, open.depth + 1));
                    }
                    return;
                }
            }
        }
    }
}
