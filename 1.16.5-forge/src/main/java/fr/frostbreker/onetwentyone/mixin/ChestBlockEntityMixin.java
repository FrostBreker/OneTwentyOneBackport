package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.copper.CopperChestBlock;
import fr.frostbreker.onetwentyone.copper.CopperGolem;
import net.minecraft.tileentity.ChestTileEntity;
import net.minecraft.tileentity.LockableTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Copper chests have their own sounds, which change with their age, and a golem holds a chest open too. */
@Mixin(ChestTileEntity.class)
public abstract class ChestBlockEntityMixin extends TileEntity {
    protected ChestBlockEntityMixin(TileEntityType<?> type) {
        super(type);
    }

    @ModifyVariable(method = "playSound", at = @At("HEAD"), argsOnly = true)
    private SoundEvent onetwentyone$copperSound(SoundEvent sound) {
        return this.getBlockState().getBlock() instanceof CopperChestBlock ? ((CopperChestBlock) this.getBlockState().getBlock()).getSound(sound) : sound;
    }

    @Inject(method = "getOpenCount(Lnet/minecraft/world/World;Lnet/minecraft/tileentity/LockableTileEntity;III)I", at = @At("RETURN"), cancellable = true)
    private static void onetwentyone$countGolems(World level, LockableTileEntity chest, int x, int y, int z, CallbackInfoReturnable<Integer> info) {
        BlockPos pos = new BlockPos(x, y, z);
        int golems = level.getEntitiesOfClass(CopperGolem.class, new AxisAlignedBB(pos).inflate(5.0D), golem -> golem.hasChestOpen(pos)).size();
        if (golems > 0) {
            info.setReturnValue(info.getReturnValue() + golems);
        }
    }
}
