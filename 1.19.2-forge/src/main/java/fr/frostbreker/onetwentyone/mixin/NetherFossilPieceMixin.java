package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.ghast.ChaseTheSkies;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A dried ghast lies under half of the fossils of the soul sand valley. */
@Mixin(targets = "net.minecraft.world.level.levelgen.structure.structures.NetherFossilPieces$NetherFossilPiece")
public abstract class NetherFossilPieceMixin extends TemplateStructurePiece {
    private NetherFossilPieceMixin(StructurePieceType type, CompoundTag tag) {
        super(type, tag, null, id -> null);
    }

    @Inject(method = "postProcess", at = @At("TAIL"))
    private void onetwentyone$placeDriedGhast(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random, BoundingBox box,
                                              ChunkPos chunk, BlockPos pivot, CallbackInfo info) {
        BoundingBox fossil = this.template.getBoundingBox(this.placeSettings, this.templatePosition);
        RandomSource local = RandomSource.create(level.getSeed()).forkPositional().at(fossil.getCenter());
        if (local.nextFloat() < 0.5F && BackportCapabilities.isFeatureEnabled(ChaseTheSkies.FEATURE)) {
            BlockPos pos = new BlockPos(fossil.minX() + local.nextInt(fossil.getXSpan()), fossil.minY(), fossil.minZ() + local.nextInt(fossil.getZSpan()));
            if (level.getBlockState(pos).isAir() && box.isInside(pos)) {
                level.setBlock(pos, ChaseTheSkies.DRIED_GHAST.get().defaultBlockState().rotate(Rotation.getRandom(local)), 2);
            }
        }
    }
}
