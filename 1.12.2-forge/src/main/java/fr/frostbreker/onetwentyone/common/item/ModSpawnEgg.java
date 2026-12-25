package fr.frostbreker.onetwentyone.common.item;

import fr.frostbreker.onetwentyone.common.compat.C;
import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** A spawn egg with its own texture, for one mob of the mod. */
public class ModSpawnEgg extends Item {
    private final ResourceLocation mob;

    public ModSpawnEgg(ResourceLocation mob) {
        this.mob = mob;
        BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(this, new BehaviorDefaultDispenseItem() {
            @Override
            protected ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
                BlockPos front = source.getBlockPos().offset(source.getBlockState().getValue(BlockDispenser.FACING));
                ModSpawnEgg.this.spawn(source.getWorld(), front.getX() + 0.5D, front.getY() + 0.2D, front.getZ() + 0.5D, stack);
                stack.shrink(1);
                return stack;
            }
        });
    }

    public ResourceLocation mob() {
        return this.mob;
    }

    private @Nullable Entity spawn(World level, double x, double y, double z, ItemStack stack) {
        // Not ItemMonsterPlacer.spawnCreature: it refuses the mobs without a vanilla egg.
        if (!(EntityList.createEntityByIDFromName(this.mob, level) instanceof EntityLiving entity)) {
            return null;
        }
        entity.setLocationAndAngles(x, y, z, MathHelper.wrapDegrees(level.rand.nextFloat() * 360.0F), 0.0F);
        entity.rotationYawHead = entity.rotationYaw;
        entity.renderYawOffset = entity.rotationYaw;
        entity.onInitialSpawn(level.getDifficultyForLocation(new BlockPos(entity)), null);
        if (stack.hasDisplayName()) {
            entity.setCustomNameTag(stack.getDisplayName());
        }
        level.spawnEntity(entity);
        entity.playLivingSound();
        return entity;
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World level, BlockPos pos, EnumHand hand, EnumFacing facing, float x, float y, float z) {
        ItemStack stack = player.getHeldItem(hand);
        if (level.isRemote) {
            return EnumActionResult.SUCCESS;
        }
        if (!player.canPlayerEdit(pos.offset(facing), facing, stack)) {
            return EnumActionResult.FAIL;
        }
        if (level.getTileEntity(pos) instanceof TileEntityMobSpawner spawner) {
            spawner.getSpawnerBaseLogic().setEntityId(this.mob);
            spawner.markDirty();
            level.notifyBlockUpdate(pos, level.getBlockState(pos), level.getBlockState(pos), 3);
        } else {
            BlockPos target = pos.offset(facing);
            double height = facing == EnumFacing.UP && level.getBlockState(pos).getCollisionBoundingBox(level, pos) != null
                    ? level.getBlockState(pos).getCollisionBoundingBox(level, pos).maxY - 1.0D : 0.0D;
            if (this.spawn(level, target.getX() + 0.5D, target.getY() + height, target.getZ() + 0.5D, stack) == null) {
                return EnumActionResult.SUCCESS;
            }
        }
        C.consume(stack, player);
        return EnumActionResult.SUCCESS;
    }

    /** On water. */
    @Override
    public ActionResult<ItemStack> onItemRightClick(World level, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        RayTraceResult hit = this.rayTrace(level, player, true);
        if (hit == null || hit.typeOfHit != RayTraceResult.Type.BLOCK || !level.getBlockState(hit.getBlockPos()).getMaterial().isLiquid()) {
            return new ActionResult<>(EnumActionResult.PASS, stack);
        }
        BlockPos pos = hit.getBlockPos();
        if (!level.isRemote && level.isBlockModifiable(player, pos) && player.canPlayerEdit(pos, hit.sideHit, stack)
                && this.spawn(level, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, stack) != null) {
            C.consume(stack, player);
        }
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }
}
