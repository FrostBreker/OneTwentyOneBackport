package fr.frostbreker.onetwentyone.common.compat;

import com.github.bsideup.jabel.Desugar;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Arrays;

/** What is known when a block is placed. The hit is relative to the block. */
@Desugar
public record BlockItemUseContext(World level, BlockPos pos, @Nullable EntityPlayer player, EnumHand hand, ItemStack stack, EnumFacing face, Vec3d hit, boolean replaces) {
    public World getLevel() {
        return this.level;
    }

    /** The position of the new block. */
    public BlockPos getClickedPos() {
        return this.pos;
    }

    @Nullable
    public EntityPlayer getPlayer() {
        return this.player;
    }

    public ItemStack getItemInHand() {
        return this.stack;
    }

    public EnumFacing getClickedFace() {
        return this.face;
    }

    /** In the world. */
    public Vec3d getClickLocation() {
        return this.hit.add(this.pos.getX(), this.pos.getY(), this.pos.getZ());
    }

    /** Whether the clicked block itself gives way to the new one. */
    public boolean replacingClickedOnBlock() {
        return this.replaces;
    }

    public boolean isSecondaryUseActive() {
        return this.player != null && this.player.isSneaking();
    }

    public EnumFacing getHorizontalDirection() {
        return this.player == null ? EnumFacing.NORTH : this.player.getHorizontalFacing();
    }

    public float getRotation() {
        return this.player == null ? 0.0F : this.player.rotationYaw;
    }

    public EnumFacing getNearestLookingDirection() {
        return this.getNearestLookingDirections()[0];
    }

    /** All sides, from the one that the player looks at most. The clicked block comes first when something stands on it. */
    public EnumFacing[] getNearestLookingDirections() {
        float pitch = this.player == null ? 0.0F : this.player.rotationPitch * ((float) Math.PI / 180.0F);
        float yaw = -this.getRotation() * ((float) Math.PI / 180.0F);
        Vec3d look = new Vec3d(MathHelper.sin(yaw) * MathHelper.cos(pitch), -MathHelper.sin(pitch), MathHelper.cos(yaw) * MathHelper.cos(pitch));
        EnumFacing[] sides = EnumFacing.values();
        Arrays.sort(sides, (a, b) -> Double.compare(along(look, b), along(look, a)));
        if (!this.replaces) {
            EnumFacing first = this.face.getOpposite();
            Arrays.sort(sides, (a, b) -> Boolean.compare(b == first, a == first));
        }
        return sides;
    }

    private static double along(Vec3d look, EnumFacing side) {
        return look.x * side.getXOffset() + look.y * side.getYOffset() + look.z * side.getZOffset();
    }
}
