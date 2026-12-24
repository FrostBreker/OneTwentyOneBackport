package fr.frostbreker.onetwentyone.worldgen;

import fr.frostbreker.onetwentyone.init.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;

/** A room of the Trial Chambers. */
public class TrialChamberPiece extends PoolElementStructurePiece {
    public TrialChamberPiece(StructureManager templates, StructurePoolElement element, BlockPos position, int groundLevelDelta, Rotation rotation, BoundingBox box) {
        super(templates, element, position, groundLevelDelta, rotation, box);
    }

    public TrialChamberPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(context, tag);
    }

    @Override
    public StructurePieceType getType() {
        return ModStructures.TRIAL_CHAMBER_PIECE.get();
    }
}
