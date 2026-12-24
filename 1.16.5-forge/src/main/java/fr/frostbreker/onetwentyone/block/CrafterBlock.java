package fr.frostbreker.onetwentyone.block;

import fr.frostbreker.onetwentyone.advancement.Progress;
import fr.frostbreker.onetwentyone.block.entity.CrafterBlockEntity;
import fr.frostbreker.onetwentyone.trial.TrialEvents;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.ContainerBlock;
import net.minecraft.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.container.Container;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.ICraftingRecipe;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.tileentity.HopperTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.jigsaw.JigsawOrientation;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.Random;

/** The crafter: a redstone pulse makes it craft what is in its grid and throw or store the result in front of it. */
public class CrafterBlock extends ContainerBlock {
    public static final EnumProperty<JigsawOrientation> ORIENTATION = new CrafterOrientation();
    public static final BooleanProperty TRIGGERED = BlockStateProperties.TRIGGERED;
    public static final BooleanProperty CRAFTING = BooleanProperty.create("crafting");
    private static final int DELAY = 4;
    private static final int CRAFTING_TICKS = 6;

    public CrafterBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(ORIENTATION, JigsawOrientation.NORTH_UP).setValue(TRIGGERED, false).setValue(CRAFTING, false));
    }

    @Override
    public BlockRenderType getRenderShape(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    public BlockState getStateForPlacement(BlockItemUseContext context) {
        Direction front = context.getNearestLookingDirection().getOpposite();
        Direction top = switch (front) {
            case DOWN -> context.getHorizontalDirection().getOpposite();
            case UP -> context.getHorizontalDirection();
            default -> Direction.UP;
        };
        return this.defaultBlockState().setValue(ORIENTATION, JigsawOrientation.fromFrontAndTop(front, top))
                .setValue(TRIGGERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    public void setPlacedBy(World level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (stack.hasCustomHoverName() && level.getBlockEntity(pos) instanceof CrafterBlockEntity crafter) {
            crafter.setCustomName(stack.getHoverName());
        }
        if (state.getValue(TRIGGERED)) {
            Later.scheduleTick(level, pos, this, DELAY);
        }
    }

    @Override
    public ActionResultType use(BlockState state, World level, BlockPos pos, PlayerEntity player, Hand hand, BlockRayTraceResult hit) {
        if (level.isClientSide) {
            return ActionResultType.SUCCESS;
        }
        if (player instanceof ServerPlayerEntity serverPlayer && level.getBlockEntity(pos) instanceof CrafterBlockEntity crafter) {
            NetworkHooks.openGui(serverPlayer, crafter, pos);
        }
        return ActionResultType.CONSUME;
    }

    @Override
    public void neighborChanged(BlockState state, World level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        boolean powered = level.hasNeighborSignal(pos);
        if (powered == state.getValue(TRIGGERED)) {
            return;
        }
        if (powered) {
            Later.scheduleTick(level, pos, this, DELAY);
            level.setBlock(pos, state.setValue(TRIGGERED, true), 2);
        } else {
            level.setBlock(pos, state.setValue(TRIGGERED, false).setValue(CRAFTING, false), 2);
        }
        if (level.getBlockEntity(pos) instanceof CrafterBlockEntity crafter) {
            crafter.setTriggered(powered);
        }
    }

    @Override
    public void tick(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        if (!(level.getBlockEntity(pos) instanceof CrafterBlockEntity crafter)) {
            return;
        }
        CraftingInventory grid = grid(crafter);
        Optional<ICraftingRecipe> recipe = findRecipe(level, grid);
        ItemStack result = recipe.map(found -> found.assemble(grid)).orElse(ItemStack.EMPTY);
        if (result.isEmpty()) {
            TrialEvents.send(level, TrialEvents.CRAFTER_FAIL, pos, 0);
            return;
        }
        crafter.setCraftingTicksRemaining(CRAFTING_TICKS);
        level.setBlock(pos, state.setValue(CRAFTING, true), 2);
        if (result.getItem() instanceof FilledMapItem map) {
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
    public static CraftingInventory grid(IInventory slots) {
        CraftingInventory grid = new CraftingInventory(new Container(null, -1) {
            @Override
            public ItemStack quickMoveStack(PlayerEntity player, int index) {
                return ItemStack.EMPTY;
            }

            @Override
            public boolean stillValid(PlayerEntity player) {
                return false;
            }

            @Override
            public void slotsChanged(IInventory container) {
            }
        }, 3, 3);
        for (int slot = 0; slot < grid.getContainerSize(); slot++) {
            grid.setItem(slot, slots.getItem(slot).copy());
        }
        return grid;
    }

    public static Optional<ICraftingRecipe> findRecipe(World level, CraftingInventory grid) {
        return level.getRecipeManager().getRecipeFor(IRecipeType.CRAFTING, grid, level);
    }

    private void dispense(ServerWorld level, BlockPos pos, CrafterBlockEntity crafter, ItemStack result, BlockState state) {
        Direction front = state.getValue(ORIENTATION).front();
        BlockPos target = pos.relative(front);
        IInventory container = HopperTileEntity.getContainerAt(level, target);
        ItemStack left = result.copy();
        if (container instanceof CrafterBlockEntity || container != null && result.getCount() > container.getMaxStackSize()) {
            // One at a time, so that they spread over the grid.
            while (!left.isEmpty() && HopperTileEntity.addItem(crafter, container, Later.copyWithCount(left, 1), front.getOpposite()).isEmpty()) {
                left.shrink(1);
            }
        } else if (container != null) {
            int before;
            do {
                before = left.getCount();
                left = HopperTileEntity.addItem(crafter, container, left, front.getOpposite());
            } while (!left.isEmpty() && left.getCount() != before);
        } else {
            TileEntity neighbor = level.getBlockEntity(target);
            IItemHandler handler = neighbor == null ? null : neighbor.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, front.getOpposite()).orElse(null);
            if (handler != null) {
                left = ItemHandlerHelper.insertItemStacked(handler, left, false);
            }
        }
        if (left.isEmpty()) {
            return;
        }
        Vector3d center = Vector3d.atCenterOf(pos);
        DefaultDispenseItemBehavior.spawnItem(level, left, 6, front, Later.relative(center, front, 0.7D));
        if (Later.is(result, this.asItem())) {
            for (ServerPlayerEntity player : level.getEntitiesOfClass(ServerPlayerEntity.class, Later.box(center, 17.0D))) {
                Progress.grant(player, "adventure/crafters_crafting_crafters", "crafter_crafted_crafter");
            }
        }
        TrialEvents.send(level, TrialEvents.CRAFTER_CRAFT, pos, 0);
        TrialEvents.send(level, TrialEvents.WHITE_SMOKE, pos, front.get3DDataValue());
    }

    @Override
    public void onRemove(BlockState state, World level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof CrafterBlockEntity crafter) {
                InventoryHelper.dropContents(level, pos, crafter);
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
    public int getAnalogOutputSignal(BlockState state, World level, BlockPos pos) {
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
    public TileEntity newBlockEntity(IBlockReader level) {
        return new CrafterBlockEntity();
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(ORIENTATION, TRIGGERED, CRAFTING);
    }
}
