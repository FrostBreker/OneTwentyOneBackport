package fr.frostbreker.onetwentyone.block;

import fr.frostbreker.onetwentyone.advancement.Progress;
import fr.frostbreker.onetwentyone.block.entity.CrafterBlockEntity;
import fr.frostbreker.onetwentyone.init.ModBlockEntities;
import fr.frostbreker.onetwentyone.trial.TrialEvents;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.network.NetworkHooks;

import javax.annotation.Nullable;
import java.util.Optional;

/** The crafter: a redstone pulse makes it craft what is in its grid and throw or store the result in front of it. */
public class CrafterBlock extends BaseEntityBlock {
    public static final EnumProperty<FrontAndTop> ORIENTATION = new CrafterOrientation();
    public static final BooleanProperty TRIGGERED = BlockStateProperties.TRIGGERED;
    public static final BooleanProperty CRAFTING = BooleanProperty.create("crafting");
    private static final int DELAY = 4;
    private static final int CRAFTING_TICKS = 6;

    public CrafterBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(ORIENTATION, FrontAndTop.NORTH_UP).setValue(TRIGGERED, false).setValue(CRAFTING, false));
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction front = context.getNearestLookingDirection().getOpposite();
        Direction top = switch (front) {
            case DOWN -> context.getHorizontalDirection().getOpposite();
            case UP -> context.getHorizontalDirection();
            default -> Direction.UP;
        };
        return this.defaultBlockState().setValue(ORIENTATION, FrontAndTop.fromFrontAndTop(front, top))
                .setValue(TRIGGERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (stack.hasCustomHoverName() && level.getBlockEntity(pos) instanceof CrafterBlockEntity crafter) {
            crafter.setCustomName(stack.getHoverName());
        }
        if (state.getValue(TRIGGERED)) {
            level.scheduleTick(pos, this, DELAY);
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (player instanceof ServerPlayer serverPlayer && level.getBlockEntity(pos) instanceof CrafterBlockEntity crafter) {
            NetworkHooks.openScreen(serverPlayer, crafter, pos);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        boolean powered = level.hasNeighborSignal(pos);
        if (powered == state.getValue(TRIGGERED)) {
            return;
        }
        if (powered) {
            level.scheduleTick(pos, this, DELAY);
            level.setBlock(pos, state.setValue(TRIGGERED, true), 2);
        } else {
            level.setBlock(pos, state.setValue(TRIGGERED, false).setValue(CRAFTING, false), 2);
        }
        if (level.getBlockEntity(pos) instanceof CrafterBlockEntity crafter) {
            crafter.setTriggered(powered);
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!(level.getBlockEntity(pos) instanceof CrafterBlockEntity crafter)) {
            return;
        }
        CraftingContainer grid = grid(crafter);
        Optional<CraftingRecipe> recipe = findRecipe(level, grid);
        ItemStack result = recipe.map(found -> found.assemble(grid)).orElse(ItemStack.EMPTY);
        if (result.isEmpty()) {
            TrialEvents.send(level, TrialEvents.CRAFTER_FAIL, pos, 0);
            return;
        }
        crafter.setCraftingTicksRemaining(CRAFTING_TICKS);
        level.setBlock(pos, state.setValue(CRAFTING, true), 2);
        if (result.getItem() instanceof MapItem map) {
            // A map only grows here, and nobody holds the result: other items would expect a player.
            map.onCraftedBy(result, level, null);
        }
        this.dispense(level, pos, crafter, result, state);
        for (ItemStack left : recipe.get().getRemainingItems(grid)) {
            if (!left.isEmpty()) {
                this.dispense(level, pos, crafter, left, state);
            }
        }
        for (int slot = 0; slot < crafter.getContainerSize(); slot++) {
            ItemStack used = crafter.getItem(slot);
            if (!used.isEmpty()) {
                used.shrink(1);
            }
        }
        crafter.setChanged();
    }

    /** Recipes only read a crafting grid, so they get a copy of the nine slots. */
    public static CraftingContainer grid(Container slots) {
        CraftingContainer grid = new CraftingContainer(new AbstractContainerMenu(null, -1) {
            @Override
            public ItemStack quickMoveStack(Player player, int index) {
                return ItemStack.EMPTY;
            }

            @Override
            public boolean stillValid(Player player) {
                return false;
            }

            @Override
            public void slotsChanged(Container container) {
            }
        }, 3, 3);
        for (int slot = 0; slot < grid.getContainerSize(); slot++) {
            grid.setItem(slot, slots.getItem(slot).copy());
        }
        return grid;
    }

    public static Optional<CraftingRecipe> findRecipe(Level level, CraftingContainer grid) {
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level);
    }

    private void dispense(ServerLevel level, BlockPos pos, CrafterBlockEntity crafter, ItemStack result, BlockState state) {
        Direction front = state.getValue(ORIENTATION).front();
        BlockPos target = pos.relative(front);
        Container container = HopperBlockEntity.getContainerAt(level, target);
        ItemStack left = result.copy();
        if (container instanceof CrafterBlockEntity || container != null && result.getCount() > container.getMaxStackSize()) {
            // One at a time, so that they spread over the grid.
            while (!left.isEmpty() && HopperBlockEntity.addItem(crafter, container, Later.copyWithCount(left, 1), front.getOpposite()).isEmpty()) {
                left.shrink(1);
            }
        } else if (container != null) {
            int before;
            do {
                before = left.getCount();
                left = HopperBlockEntity.addItem(crafter, container, left, front.getOpposite());
            } while (!left.isEmpty() && left.getCount() != before);
        } else {
            BlockEntity neighbor = level.getBlockEntity(target);
            IItemHandler handler = neighbor == null ? null : neighbor.getCapability(ForgeCapabilities.ITEM_HANDLER, front.getOpposite()).orElse(null);
            if (handler != null) {
                left = ItemHandlerHelper.insertItemStacked(handler, left, false);
            }
        }
        if (left.isEmpty()) {
            return;
        }
        Vec3 center = Vec3.atCenterOf(pos);
        DefaultDispenseItemBehavior.spawnItem(level, left, 6, front, center.relative(front, 0.7D));
        if (result.is(this.asItem())) {
            for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, AABB.ofSize(center, 17.0D, 17.0D, 17.0D))) {
                Progress.grant(player, "adventure/crafters_crafting_crafters", "crafter_crafted_crafter");
            }
        }
        TrialEvents.send(level, TrialEvents.CRAFTER_CRAFT, pos, 0);
        TrialEvents.send(level, TrialEvents.WHITE_SMOKE, pos, front.get3DDataValue());
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof CrafterBlockEntity crafter) {
                Containers.dropContents(level, pos, crafter);
                level.updateNeighbourForOutputSignal(pos, this);
            }
            super.onRemove(state, level, pos, newState, movedByPiston);
        }
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof CrafterBlockEntity crafter ? crafter.getRedstoneSignal() : 0;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(ORIENTATION, rotation.rotation().rotate(state.getValue(ORIENTATION)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(ORIENTATION, mirror.rotation().rotate(state.getValue(ORIENTATION)));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        CrafterBlockEntity crafter = new CrafterBlockEntity(pos, state);
        crafter.setTriggered(state.hasProperty(TRIGGERED) && state.getValue(TRIGGERED));
        return crafter;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.CRAFTER.get(), CrafterBlockEntity::serverTick);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ORIENTATION, TRIGGERED, CRAFTING);
    }
}
