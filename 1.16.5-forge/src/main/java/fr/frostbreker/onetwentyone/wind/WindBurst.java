package fr.frostbreker.onetwentyone.wind;

import fr.frostbreker.onetwentyone.block.CopperDoorBlock;
import fr.frostbreker.onetwentyone.block.CopperTrapdoorBlock;
import fr.frostbreker.onetwentyone.compat.Cliffs;
import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.entity.BreezeWindCharge;
import fr.frostbreker.onetwentyone.init.ModTags;
import fr.frostbreker.onetwentyone.mixin.ButtonBlockAccessor;
import fr.frostbreker.onetwentyone.mixin.TrapDoorBlockAccessor;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.AbstractButtonBlock;
import net.minecraft.block.BellBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.LeverBlock;
import net.minecraft.block.TrapDoorBlock;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.ProtectionEnchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.state.properties.DoubleBlockHalf;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.Explosion;
import net.minecraft.world.GameRules;
import net.minecraft.world.server.ServerWorld;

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
    public static void explode(ServerWorld level, @Nullable Entity source, Vector3d center, float radius, float knockback, SoundEvent sound) {
        GameEvent.post(level, source, GameEvent.EXPLODE, new BlockPos(center));
        List<BlockPos> blocks = reach(level, center, radius);
        float range = radius * 2.0F;
        AxisAlignedBB area = new AxisAlignedBB(MathHelper.floor(center.x - range - 1.0D), MathHelper.floor(center.y - range - 1.0D), MathHelper.floor(center.z - range - 1.0D),
                MathHelper.floor(center.x + range + 1.0D), MathHelper.floor(center.y + range + 1.0D), MathHelper.floor(center.z + range + 1.0D));
        List<ServerPlayerEntity> pushed = new ArrayList<>();
        List<Vector3d> pushes = new ArrayList<>();
        for (Entity entity : level.getEntities(source, area)) {
            double distance = Math.sqrt(entity.distanceToSqr(center)) / range;
            if (entity.ignoreExplosion() || distance > 1.0D) {
                continue;
            }
            Vector3d way = new Vector3d(entity.getX() - center.x, entity.getEyeY() - center.y, entity.getZ() - center.z).normalize();
            double strength = (1.0D - distance) * Explosion.getSeenPercent(center, entity) * knockback;
            if (entity instanceof PlayerEntity player && player.abilities.flying) {
                strength = 0.0D;
            }
            if (entity instanceof LivingEntity living) {
                strength = ProtectionEnchantment.getExplosionKnockbackAfterDampener(living, strength);
            }
            Vector3d push = way.scale(strength);
            entity.setDeltaMovement(entity.getDeltaMovement().add(push));
            if (entity instanceof ServerPlayerEntity player) {
                WindImpulse.onExplosion(player, source);
                if (!player.isSpectator() && !(player.isCreative() && player.abilities.flying)) {
                    pushed.add(player);
                    pushes.add(push);
                }
            }
        }
        Collections.shuffle(blocks);
        if (!(source instanceof BreezeWindCharge) || level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            for (BlockPos pos : blocks) {
                trigger(level, pos, level.getBlockState(pos));
            }
        }
        for (ServerPlayerEntity player : level.players()) {
            if (player.distanceToSqr(center) < 4096.0D) {
                int index = pushed.indexOf(player);
                ModNetwork.sendTo(player, new WindBurstPacket(center, radius, index < 0 ? Vector3d.ZERO : pushes.get(index), sound));
            }
        }
    }

    /** The places that the wind reaches. Only bedrock and barriers stop it. */
    private static List<BlockPos> reach(ServerWorld level, Vector3d center, float radius) {
        Set<BlockPos> reached = new LinkedHashSet<>();
        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < 16; j++) {
                for (int k = 0; k < 16; k++) {
                    if (i != 0 && i != 15 && j != 0 && j != 15 && k != 0 && k != 15) {
                        continue;
                    }
                    Vector3d step = new Vector3d(i / 15.0F * 2.0F - 1.0F, j / 15.0F * 2.0F - 1.0F, k / 15.0F * 2.0F - 1.0F).normalize().scale(0.3D);
                    Vector3d at = center;
                    for (float power = radius * (0.7F + level.random.nextFloat() * 0.6F); power > 0.0F; power -= 0.22500001F) {
                        BlockPos pos = new BlockPos(at);
                        if (!level.isInWorldBounds(pos) || level.getBlockState(pos).is(ModTags.BLOCKS_WIND_CHARGE_EXPLOSIONS)) {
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

    private static boolean opensByHand(Block block, BlockState state) {
        return state.getMaterial() != Material.METAL || block instanceof CopperDoorBlock || block instanceof CopperTrapdoorBlock;
    }

    /** The candles are from Caves and Cliffs Backport. */
    private static boolean isLitCandle(Block block, BlockState state) {
        return state.hasProperty(BlockStateProperties.LIT) && state.getValue(BlockStateProperties.LIT) && block.getRegistryName().getPath().contains("candle");
    }

    private static void trigger(ServerWorld level, BlockPos pos, BlockState state) {
        Block block = state.getBlock();
        if (block instanceof DoorBlock door) {
            if (state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER && !state.getValue(DoorBlock.POWERED) && opensByHand(door, state)) {
                door.setOpen(level, state, pos, !door.isOpen(state));
            }
        } else if (block instanceof TrapDoorBlock) {
            TrapDoorBlockAccessor trapdoor = (TrapDoorBlockAccessor) block;
            if (!state.getValue(TrapDoorBlock.POWERED) && opensByHand(block, state)) {
                BlockState turned = state.cycle(TrapDoorBlock.OPEN);
                level.setBlock(pos, turned, 2);
                if (turned.getValue(TrapDoorBlock.WATERLOGGED)) {
                    Later.scheduleTick(level, pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
                }
                trapdoor.onetwentyone$playSound(null, level, pos, turned.getValue(TrapDoorBlock.OPEN));
            }
        } else if (block instanceof FenceGateBlock) {
            if (!state.getValue(FenceGateBlock.POWERED)) {
                boolean open = !state.getValue(FenceGateBlock.OPEN);
                level.setBlockAndUpdate(pos, state.setValue(FenceGateBlock.OPEN, open));
                level.levelEvent(null, open ? 1008 : 1014, pos, 0);
                GameEvent.post(level, null, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
            }
        } else if (block instanceof AbstractButtonBlock button) {
            if (!state.getValue(AbstractButtonBlock.POWERED)) {
                button.press(state, level, pos);
                ((ButtonBlockAccessor) button).onetwentyone$playSound(null, level, pos, true);
                GameEvent.post(level, null, GameEvent.BLOCK_SWITCH, pos);
            }
        } else if (block instanceof LeverBlock lever) {
            boolean on = lever.pull(state, level, pos).getValue(LeverBlock.POWERED);
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundCategory.BLOCKS, 0.3F, on ? 0.6F : 0.5F);
            GameEvent.post(level, null, on ? GameEvent.BLOCK_SWITCH : GameEvent.BLOCK_UNSWITCH, pos);
        } else if (block instanceof BellBlock bell) {
            bell.attemptToRing(level, pos, null);
        } else if (isLitCandle(block, state)) {
            level.setBlock(pos, state.setValue(BlockStateProperties.LIT, false), 11);
            level.playSound(null, pos, Cliffs.sound("block.candle.extinguish", SoundEvents.FIRE_EXTINGUISH), SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
    }
}
