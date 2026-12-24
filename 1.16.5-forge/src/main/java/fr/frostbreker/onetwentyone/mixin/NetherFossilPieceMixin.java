package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.ghast.ChaseTheSkies;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.MutableBoundingBox;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.feature.structure.IStructurePieceType;
import net.minecraft.world.gen.feature.structure.StructureManager;
import net.minecraft.world.gen.feature.structure.TemplateStructurePiece;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

/** A dried ghast lies under half of the fossils of the soul sand valley. */
@Mixin(targets = "net.minecraft.world.gen.feature.structure.NetherFossilStructures$Piece")
public abstract class NetherFossilPieceMixin extends TemplateStructurePiece {
    private NetherFossilPieceMixin(IStructurePieceType type, CompoundNBT tag) {
        super(type, tag);
    }

    @Inject(method = "postProcess", at = @At("TAIL"))
    private void onetwentyone$placeDriedGhast(ISeedReader level, StructureManager structures, ChunkGenerator generator, Random random, MutableBoundingBox box,
                                              ChunkPos chunk, BlockPos pivot, CallbackInfoReturnable<Boolean> info) {
        MutableBoundingBox fossil = this.template.getBoundingBox(this.placeSettings, this.templatePosition);
        Random local = new Random(MathHelper.getSeed(fossil.getCenter()) ^ new Random(level.getSeed()).nextLong());
        if (local.nextFloat() < 0.5F && BackportCapabilities.isFeatureEnabled(ChaseTheSkies.FEATURE)) {
            BlockPos pos = new BlockPos(fossil.x0 + local.nextInt(fossil.getXSpan()), fossil.y0, fossil.z0 + local.nextInt(fossil.getZSpan()));
            if (level.getBlockState(pos).isAir() && box.isInside(pos)) {
                level.setBlock(pos, ChaseTheSkies.DRIED_GHAST.get().defaultBlockState().rotate(Rotation.getRandom(local)), 2);
            }
        }
    }
}
