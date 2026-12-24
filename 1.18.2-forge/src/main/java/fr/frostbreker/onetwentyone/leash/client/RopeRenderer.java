package fr.frostbreker.onetwentyone.leash.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix4f;
import fr.frostbreker.onetwentyone.leash.LeashHolder;
import fr.frostbreker.onetwentyone.leash.LeashShapes;
import fr.frostbreker.onetwentyone.leash.Tied;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

/** Draws one slack rope, or four tight ones under a happy ghast. */
public final class RopeRenderer {
    private static final int STEPS = 24;
    private static final float WIDTH = 0.05F;

    private RopeRenderer() {
    }

    public static boolean isHolderVisible(Entity entity, Frustum frustum) {
        Entity holder = ((Tied) entity).onetwentyone$getHolder();
        return holder != null && (frustum.isVisible(holder.getBoundingBoxForCulling()) || frustum.isVisible(entity.getBoundingBoxForCulling().minmax(holder.getBoundingBoxForCulling())));
    }

    public static void render(Entity entity, Entity holder, float partialTick, PoseStack pose, MultiBufferSource buffers) {
        Vec3 position = entity.getPosition(partialTick);
        float turn = -bodyYaw(entity, partialTick) * Mth.DEG_TO_RAD;
        if (holder instanceof LeashHolder && LeashShapes.hasFourRopes(entity)) {
            Vec3[] starts = LeashShapes.four(entity);
            Vec3[] ends = LeashShapes.four(holder);
            float holderTurn = -bodyYaw(holder, partialTick) * Mth.DEG_TO_RAD;
            for (int i = 0; i < starts.length; i++) {
                rope(entity, holder, partialTick, pose, buffers, position, starts[i].yRot(turn), holder.getPosition(partialTick).add(ends[i].yRot(holderTurn)), false);
            }
        } else {
            rope(entity, holder, partialTick, pose, buffers, position, LeashShapes.one(entity, partialTick).yRot(turn), holder.getRopeHoldPosition(partialTick), true);
        }
    }

    private static float bodyYaw(Entity entity, float partialTick) {
        return entity instanceof LivingEntity living ? Mth.lerp(partialTick, living.yBodyRotO, living.yBodyRot) : entity.getViewYRot(partialTick);
    }

    private static void rope(Entity entity, Entity holder, float partialTick, PoseStack pose, MultiBufferSource buffers, Vec3 position, Vec3 start, Vec3 end, boolean slack) {
        Vec3 way = end.subtract(position.add(start));
        float x = (float) way.x;
        float y = (float) way.y;
        float z = (float) way.z;
        float side = (float) Mth.fastInvSqrt(x * x + z * z) * WIDTH / 2.0F;
        int[] startLight = light(entity, partialTick);
        int[] endLight = light(holder, partialTick);
        pose.pushPose();
        pose.translate(start.x, start.y, start.z);
        VertexConsumer buffer = buffers.getBuffer(RenderType.leash());
        Matrix4f matrix = pose.last().pose();
        for (int i = 0; i <= STEPS; i++) {
            pair(buffer, matrix, x, y, z, WIDTH, z * side, x * side, i, false, slack, startLight, endLight);
        }
        for (int i = STEPS; i >= 0; i--) {
            pair(buffer, matrix, x, y, z, 0.0F, z * side, x * side, i, true, slack, startLight, endLight);
        }
        pose.popPose();
    }

    private static int[] light(Entity entity, float partialTick) {
        BlockPos pos = new BlockPos(entity.getEyePosition(partialTick));
        return new int[]{entity.isOnFire() ? 15 : entity.level.getBrightness(LightLayer.BLOCK, pos), entity.level.getBrightness(LightLayer.SKY, pos)};
    }

    private static void pair(VertexConsumer buffer, Matrix4f matrix, float x, float y, float z, float lift, float sideX, float sideZ, int step, boolean back, boolean slack,
                             int[] startLight, int[] endLight) {
        float part = (float) step / STEPS;
        int light = LightTexture.pack((int) Mth.lerp(part, startLight[0], endLight[0]), (int) Mth.lerp(part, startLight[1], endLight[1]));
        float shade = step % 2 == (back ? 1 : 0) ? 0.7F : 1.0F;
        float height = !slack ? y * part : y > 0.0F ? y * part * part : y - y * (1.0F - part) * (1.0F - part);
        buffer.vertex(matrix, x * part - sideX, height + lift, z * part + sideZ).color(0.5F * shade, 0.4F * shade, 0.3F * shade, 1.0F).uv2(light).endVertex();
        buffer.vertex(matrix, x * part + sideX, height + WIDTH - lift, z * part - sideZ).color(0.5F * shade, 0.4F * shade, 0.3F * shade, 1.0F).uv2(light).endVertex();
    }
}
