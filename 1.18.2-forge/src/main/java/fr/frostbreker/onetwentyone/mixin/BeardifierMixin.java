package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.worldgen.TrialChamberStructure;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Beardifier;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

/** The terrain adaptation "encapsulate" of 1.21: rock closes the caves around the rooms of the Trial Chambers. */
@Mixin(Beardifier.class)
public abstract class BeardifierMixin {
    @Unique
    private BoundingBox[] onetwentyone$rooms;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void onetwentyone$collectRooms(StructureFeatureManager structures, ChunkAccess chunk, CallbackInfo info) {
        List<BoundingBox> rooms = new ArrayList<>();
        structures.startsForFeature(SectionPos.bottomOf(chunk), structure -> structure.feature instanceof TrialChamberStructure).forEach(start -> {
            for (StructurePiece piece : start.getPieces()) {
                if (piece.isCloseToChunk(chunk.getPos(), 12)) {
                    rooms.add(piece.getBoundingBox());
                }
            }
        });
        if (!rooms.isEmpty()) {
            this.onetwentyone$rooms = rooms.toArray(new BoundingBox[0]);
        }
    }

    @Inject(method = "compute", at = @At("RETURN"), cancellable = true)
    private void onetwentyone$encapsulate(DensityFunction.FunctionContext context, CallbackInfoReturnable<Double> info) {
        if (onetwentyone$rooms == null) {
            return;
        }
        double density = 0.0D;
        for (BoundingBox box : onetwentyone$rooms) {
            int x = Math.max(0, Math.max(box.minX() - context.blockX(), context.blockX() - box.maxX()));
            int y = Math.max(0, Math.max(box.minY() - context.blockY(), context.blockY() - box.maxY()));
            int z = Math.max(0, Math.max(box.minZ() - context.blockZ(), context.blockZ() - box.maxZ()));
            density += Mth.clampedMap(Mth.length(x / 2.0D, y / 2.0D, z / 2.0D), 0.0D, 6.0D, 1.0D, 0.0D) * 0.8D;
        }
        info.setReturnValue(info.getReturnValueD() + density);
    }
}
