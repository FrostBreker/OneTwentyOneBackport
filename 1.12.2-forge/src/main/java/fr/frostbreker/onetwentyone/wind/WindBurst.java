package fr.frostbreker.onetwentyone.wind;

import fr.frostbreker.onetwentyone.block.CopperDoorBlock;
import fr.frostbreker.onetwentyone.block.CopperTrapdoorBlock;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.compat.Cliffs;
import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.entity.BreezeWindCharge;
import fr.frostbreker.onetwentyone.init.ModTags;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import net.minecraft.block.Block;
import net.minecraft.block.BlockButton;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockLever;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentProtection;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.WorldServer;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** The explosion of 1.21 that breaks nothing: it pushes the entities and works the levers, buttons, doors, bells and candles. */
public final class WindBurst {
    private WindBurst() {
    }

    /**
     * @param source    the wind charge or the entity that bursts; it is not pushed
     * @param knockback how strongly the wind pushes, 1 for the wind of the Breeze
     */
    public static void explode(WorldServer level, @Nullable Entity source, Vec3d center, float radius, float knockback, SoundEvent sound) {
        GameEvent.post(level, source, GameEvent.EXPLODE, new BlockPos(center));
        List<BlockPos> blocks = reach(level, center, radius);
        float range = radius * 2.0F;
        AxisAlignedBB area = new AxisAlignedBB(MathHelper.floor(center.x - range - 1.0D), MathHelper.floor(center.y - range - 1.0D), MathHelper.floor(center.z - range - 1.0D),
                MathHelper.floor(center.x + range + 1.0D), MathHelper.floor(center.y + range + 1.0D), MathHelper.floor(center.z + range + 1.0D));
        List<EntityPlayerMP> pushed = new ArrayList<>();
        List<Vec3d> pushes = new ArrayList<>();
        for (Entity entity : level.getEntitiesWithinAABBExcludingEntity(source, area)) {
            double distance = Math.sqrt(C.distanceToSqr(entity, center)) / range;
            if (entity.isImmuneToExplosions() || distance > 1.0D) {
                continue;
            }
            Vec3d way = new Vec3d(entity.posX - center.x, C.getEyeY(entity) - center.y, entity.posZ - center.z).normalize();
            double strength = (1.0D - distance) * level.getBlockDensity(center, entity.getEntityBoundingBox()) * knockback;
            if (entity instanceof EntityPlayer player && player.capabilities.isFlying) {
                strength = 0.0D;
            }
            if (entity instanceof EntityLivingBase living) {
                strength = EnchantmentProtection.getBlastDamageReduction(living, strength);
            }
            Vec3d push = way.scale(strength);
            C.setDeltaMovement(entity, C.getDeltaMovement(entity).add(push));
            if (entity instanceof EntityPlayerMP player) {
                WindImpulse.onExplosion(player, source);
                if (!player.isSpectator() && !(player.isCreative() && player.capabilities.isFlying)) {
                    pushed.add(player);
                    pushes.add(push);
                }
            }
        }
        Collections.shuffle(blocks);
        if (!(source instanceof BreezeWindCharge) || level.getGameRules().getBoolean("mobGriefing")) {
            for (BlockPos pos : blocks) {
                trigger(level, pos, level.getBlockState(pos));
            }
        }
        for (EntityPlayerMP player : C.players(level)) {
            if (C.distanceToSqr(player, center) < 4096.0D) {
                int index = pushed.indexOf(player);
                ModNetwork.sendTo(player, new WindBurstPacket(center, radius, index < 0 ? Vec3d.ZERO : pushes.get(index), sound));
            }
        }
    }

    /** The places that the wind reaches. Only bedrock and barriers stop it. */
    private static List<BlockPos> reach(WorldServer level, Vec3d center, float radius) {
        Set<BlockPos> reached = new LinkedHashSet<>();
        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < 16; j++) {
                for (int k = 0; k < 16; k++) {
                    if (i != 0 && i != 15 && j != 0 && j != 15 && k != 0 && k != 15) {
                        continue;
                    }
                    Vec3d step = new Vec3d(i / 15.0F * 2.0F - 1.0F, j / 15.0F * 2.0F - 1.0F, k / 15.0F * 2.0F - 1.0F).normalize().scale(0.3D);
                    Vec3d at = center;
                    for (float power = radius * (0.7F + level.rand.nextFloat() * 0.6F); power > 0.0F; power -= 0.22500001F) {
                        BlockPos pos = new BlockPos(at);
                        if (level.isOutsideBuildHeight(pos) || C.is(level.getBlockState(pos), ModTags.BLOCKS_WIND_CHARGE_EXPLOSIONS)) {
                            break;
                        }
                        reached.add(pos);
                        at = at.add(step);
                    }
                }
            }
        }
        return new ArrayList<>(reached);
    }

    private static boolean opensByHand(Block block, IBlockState state) {
        return state.getMaterial() != Material.IRON || block instanceof CopperDoorBlock || block instanceof CopperTrapdoorBlock;
    }

    /** The candles are from Caves and Cliffs Backport. */
    private static boolean isLitCandle(Block block, IBlockState state) {
        return state.getPropertyKeys().contains(PropertyBool.create("lit")) && state.getValue(PropertyBool.create("lit")) && block.getRegistryName().getPath().contains("candle");
    }

    /** Works a block as a click does. */
    private static void press(WorldServer level, BlockPos pos, IBlockState state) {
        state.getBlock().onBlockActivated(level, pos, state, null, EnumHand.MAIN_HAND, EnumFacing.UP, 0.5F, 0.5F, 0.5F);
    }

    private static void trigger(WorldServer level, BlockPos pos, IBlockState state) {
        Block block = state.getBlock();
        if (block instanceof BlockDoor door) {
            if (state.getValue(BlockDoor.HALF) == BlockDoor.EnumDoorHalf.LOWER && !state.getActualState(level, pos).getValue(BlockDoor.POWERED) && opensByHand(door, state)) {
                door.toggleDoor(level, pos, !state.getValue(BlockDoor.OPEN));
            }
        } else if (block instanceof BlockTrapDoor) {
            if (!level.isBlockPowered(pos) && opensByHand(block, state)) {
                press(level, pos, state);
            }
        } else if (block instanceof BlockFenceGate) {
            if (!state.getValue(BlockFenceGate.POWERED)) {
                boolean open = !state.getValue(BlockFenceGate.OPEN);
                level.setBlockState(pos, state.withProperty(BlockFenceGate.OPEN, open));
                level.playEvent(null, open ? 1008 : 1014, pos, 0);
                GameEvent.post(level, null, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
            }
        } else if (block instanceof BlockButton) {
            if (!state.getValue(BlockButton.POWERED)) {
                press(level, pos, state);
                GameEvent.post(level, null, GameEvent.BLOCK_SWITCH, pos);
            }
        } else if (block instanceof BlockLever) {
            press(level, pos, state);
            GameEvent.post(level, null, state.getValue(BlockLever.POWERED) ? GameEvent.BLOCK_UNSWITCH : GameEvent.BLOCK_SWITCH, pos);
        } else if (isLitCandle(block, state)) {
            level.setBlockState(pos, state.withProperty(PropertyBool.create("lit"), false), 11);
            level.playSound(null, pos, Cliffs.sound("block.candle.extinguish", SoundEvents.BLOCK_FIRE_EXTINGUISH), SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
    }
}
