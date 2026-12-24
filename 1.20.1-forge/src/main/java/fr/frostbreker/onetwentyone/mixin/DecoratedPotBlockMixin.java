package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.pot.PotStorage;
import fr.frostbreker.onetwentyone.rule.WorldRules;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.DecoratedPotBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;

/** The use of the pot since 1.20.3: it stores items, feeds a comparator and breaks under an arrow. */
@Mixin(DecoratedPotBlock.class)
public abstract class DecoratedPotBlockMixin extends BaseEntityBlock {
    private DecoratedPotBlockMixin(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof PotStorage pot)) {
            return InteractionResult.PASS;
        }
        ItemStack held = player.getItemInHand(hand);
        if (level.isClientSide) {
            return held.isEmpty() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }
        ItemStack stored = pot.onetwentyone$getStack();
        if (held.isEmpty() || !stored.isEmpty() && (!ItemStack.isSameItemSameTags(stored, held) || stored.getCount() >= stored.getMaxStackSize())) {
            level.playSound(null, pos, ModSounds.DECORATED_POT_INSERT_FAIL.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            pot.onetwentyone$wobble(PotStorage.REFUSED);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            return InteractionResult.SUCCESS;
        }
        pot.onetwentyone$wobble(PotStorage.TOOK);
        player.awardStat(Stats.ITEM_USED.get(held.getItem()));
        ItemStack inside = held.copyWithCount(stored.getCount() + 1);
        pot.onetwentyone$setStack(inside);
        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }
        float full = (float) inside.getCount() / inside.getMaxStackSize();
        level.playSound(null, pos, ModSounds.DECORATED_POT_INSERT.get(), SoundSource.BLOCKS, 1.0F, 0.7F + 0.5F * full);
        ((ServerLevel) level).sendParticles(ModParticles.DUST_PLUME.get(), pos.getX() + 0.5D, pos.getY() + 1.2D, pos.getZ() + 0.5D, 7, 0.0D, 0.0D, 0.0D, 0.0D);
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof Container pot) {
            Containers.dropContents(level, pos, pot);
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        BlockPos pos = hit.getBlockPos();
        if (!level.isClientSide && projectile.mayInteract(level, pos) && projectile.getType().is(EntityTypeTags.IMPACT_PROJECTILES)
                && WorldRules.allows(level, WorldRules.PROJECTILES_BREAK_BLOCKS)) {
            level.setBlock(pos, state.setValue(BlockStateProperties.CRACKED, true), 4);
            level.destroyBlock(pos, true, projectile);
        }
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        ItemStack stack = super.getCloneItemStack(level, pos, state);
        if (level.getBlockEntity(pos) instanceof DecoratedPotBlockEntity pot && !pot.getDecorations().equals(DecoratedPotBlockEntity.Decorations.EMPTY)) {
            BlockItem.setBlockEntityData(stack, BlockEntityType.DECORATED_POT, pot.getDecorations().save(new CompoundTag()));
        }
        return stack;
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(level.getBlockEntity(pos));
    }
}
