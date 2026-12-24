package fr.frostbreker.onetwentyone.wind;

import fr.frostbreker.onetwentyone.block.CopperDoorBlock;
import fr.frostbreker.onetwentyone.block.CopperTrapdoorBlock;
import fr.frostbreker.onetwentyone.entity.BreezeWindCharge;
import fr.frostbreker.onetwentyone.init.ModTags;
import fr.frostbreker.onetwentyone.mixin.ButtonBlockAccessor;
import fr.frostbreker.onetwentyone.mixin.TrapDoorBlockAccessor;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.ProtectionEnchantment;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.AbstractCandleBlock;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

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
    public static void explode(ServerLevel level, @Nullable Entity source, Vec3 center, float radius, float knockback, SoundEvent sound) {
        level.gameEvent(source, GameEvent.EXPLODE, new BlockPos(center));
        List<BlockPos> blocks = reach(level, center, radius);
        float range = radius * 2.0F;
        AABB area = new AABB(Mth.floor(center.x - range - 1.0D), Mth.floor(center.y - range - 1.0D), Mth.floor(center.z - range - 1.0D),
                Mth.floor(center.x + range + 1.0D), Mth.floor(center.y + range + 1.0D), Mth.floor(center.z + range + 1.0D));
        List<ServerPlayer> pushed = new ArrayList<>();
        List<Vec3> pushes = new ArrayList<>();
        for (Entity entity : level.getEntities(source, area)) {
            double distance = Math.sqrt(entity.distanceToSqr(center)) / range;
            if (entity.ignoreExplosion() || distance > 1.0D) {
                continue;
            }
            Vec3 way = new Vec3(entity.getX() - center.x, entity.getEyeY() - center.y, entity.getZ() - center.z).normalize();
            double strength = (1.0D - distance) * Explosion.getSeenPercent(center, entity) * knockback;
            if (entity instanceof Player player && player.getAbilities().flying) {
                strength = 0.0D;
            }
            if (entity instanceof LivingEntity living) {
                strength = ProtectionEnchantment.getExplosionKnockbackAfterDampener(living, strength);
            }
            Vec3 push = way.scale(strength);
            entity.setDeltaMovement(entity.getDeltaMovement().add(push));
            if (entity instanceof ServerPlayer player) {
                WindImpulse.onExplosion(player, source);
                if (!player.isSpectator() && !(player.isCreative() && player.getAbilities().flying)) {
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
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(center) < 4096.0D) {
                int index = pushed.indexOf(player);
                ModNetwork.sendTo(player, new WindBurstPacket(center, radius, index < 0 ? Vec3.ZERO : pushes.get(index), sound));
            }
        }
    }

    /** The places that the wind reaches. Only bedrock and barriers stop it. */
    private static List<BlockPos> reach(ServerLevel level, Vec3 center, float radius) {
        Set<BlockPos> reached = new LinkedHashSet<>();
        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < 16; j++) {
                for (int k = 0; k < 16; k++) {
                    if (i != 0 && i != 15 && j != 0 && j != 15 && k != 0 && k != 15) {
                        continue;
                    }
                    Vec3 step = new Vec3(i / 15.0F * 2.0F - 1.0F, j / 15.0F * 2.0F - 1.0F, k / 15.0F * 2.0F - 1.0F).normalize().scale(0.3D);
                    Vec3 at = center;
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

    private static void trigger(ServerLevel level, BlockPos pos, BlockState state) {
        Block block = state.getBlock();
        if (block instanceof DoorBlock door) {
            if (state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER && !state.getValue(DoorBlock.POWERED) && opensByHand(door, state)) {
                door.setOpen(null, level, state, pos, !door.isOpen(state));
            }
        } else if (block instanceof TrapDoorBlock) {
            TrapDoorBlockAccessor trapdoor = (TrapDoorBlockAccessor) block;
            if (!state.getValue(TrapDoorBlock.POWERED) && opensByHand(block, state)) {
                BlockState turned = state.cycle(TrapDoorBlock.OPEN);
                level.setBlock(pos, turned, 2);
                if (turned.getValue(TrapDoorBlock.WATERLOGGED)) {
                    level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
                }
                trapdoor.onetwentyone$playSound(null, level, pos, turned.getValue(TrapDoorBlock.OPEN));
            }
        } else if (block instanceof FenceGateBlock) {
            if (!state.getValue(FenceGateBlock.POWERED)) {
                boolean open = !state.getValue(FenceGateBlock.OPEN);
                level.setBlockAndUpdate(pos, state.setValue(FenceGateBlock.OPEN, open));
                level.levelEvent(null, open ? LevelEvent.SOUND_OPEN_FENCE_GATE : LevelEvent.SOUND_CLOSE_FENCE_GATE, pos, 0);
                level.gameEvent(null, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
            }
        } else if (block instanceof ButtonBlock button) {
            if (!state.getValue(ButtonBlock.POWERED)) {
                button.press(state, level, pos);
                ((ButtonBlockAccessor) button).onetwentyone$playSound(null, level, pos, true);
                level.gameEvent(null, GameEvent.BLOCK_SWITCH, pos);
            }
        } else if (block instanceof LeverBlock lever) {
            boolean on = lever.pull(state, level, pos).getValue(LeverBlock.POWERED);
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.3F, on ? 0.6F : 0.5F);
            level.gameEvent(null, on ? GameEvent.BLOCK_SWITCH : GameEvent.BLOCK_UNSWITCH, pos);
        } else if (block instanceof BellBlock bell) {
            bell.attemptToRing(level, pos, null);
        } else if (block instanceof AbstractCandleBlock && AbstractCandleBlock.isLit(state)) {
            AbstractCandleBlock.extinguish(null, state, level, pos);
        }
    }
}
