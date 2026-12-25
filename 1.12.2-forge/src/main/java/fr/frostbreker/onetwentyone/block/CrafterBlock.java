package fr.frostbreker.onetwentyone.block;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.advancement.Progress;
import fr.frostbreker.onetwentyone.block.entity.CrafterBlockEntity;
import fr.frostbreker.onetwentyone.common.block.LaterContainerBlock;
import fr.frostbreker.onetwentyone.common.compat.BlockItemUseContext;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.menu.GuiHandler;
import fr.frostbreker.onetwentyone.trial.TrialEvents;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.Block;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.PositionImpl;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

import javax.annotation.Nullable;
import java.util.Random;

/** The crafter: a redstone pulse makes it craft what is in its grid and throw or store the result in front of it. */
public class CrafterBlock extends LaterContainerBlock {
    public static final PropertyEnum<CrafterOrientation> ORIENTATION = PropertyEnum.create("orientation", CrafterOrientation.class);
    public static final PropertyBool TRIGGERED = PropertyBool.create("triggered");
    public static final PropertyBool CRAFTING = PropertyBool.create("crafting");
    private static final int DELAY = 4;
    private static final int CRAFTING_TICKS = 6;

    public CrafterBlock(Props properties) {
        super(properties);
        this.setDefaultState(this.getDefaultState().withProperty(ORIENTATION, CrafterOrientation.NORTH_UP).withProperty(TRIGGERED, false).withProperty(CRAFTING, false));
    }

    @Override
    public IBlockState getStateForPlacement(BlockItemUseContext context) {
        EnumFacing front = context.getNearestLookingDirection().getOpposite();
        EnumFacing top = switch (front) {
            case DOWN -> context.getHorizontalDirection().getOpposite();
            case UP -> context.getHorizontalDirection();
            default -> EnumFacing.UP;
        };
        return this.getDefaultState().withProperty(ORIENTATION, CrafterOrientation.of(front, top))
                .withProperty(TRIGGERED, context.getLevel().isBlockPowered(context.getClickedPos()));
    }

    @Override
    public void onBlockPlacedBy(World level, BlockPos pos, IBlockState state, @Nullable EntityLivingBase placer, ItemStack stack) {
        if (level.getTileEntity(pos) instanceof CrafterBlockEntity crafter) {
            crafter.setTop(state.getValue(ORIENTATION).top());
            if (stack.hasDisplayName()) {
                crafter.setCustomName(stack.getDisplayName());
            }
        }
        if (state.getValue(TRIGGERED)) {
            level.scheduleUpdate(pos, this, DELAY);
        }
    }

    @Override
    public EnumActionResult use(IBlockState state, World level, BlockPos pos, EntityPlayer player, EnumHand hand, RayTraceResult hit) {
        if (level.isRemote) {
            return EnumActionResult.SUCCESS;
        }
        if (level.getTileEntity(pos) instanceof CrafterBlockEntity) {
            player.openGui(OneTwentyOneMod.instance, GuiHandler.CRAFTER, level, pos.getX(), pos.getY(), pos.getZ());
        }
        return EnumActionResult.SUCCESS;
    }

    @Override
    public void neighborChanged(IBlockState state, World level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        boolean powered = level.isBlockPowered(pos);
        if (powered == state.getValue(TRIGGERED)) {
            return;
        }
        if (powered) {
            level.scheduleUpdate(pos, this, DELAY);
            level.setBlockState(pos, state.withProperty(TRIGGERED, true), 2);
        } else {
            level.setBlockState(pos, state.withProperty(TRIGGERED, false), 2);
        }
        if (level.getTileEntity(pos) instanceof CrafterBlockEntity crafter) {
            crafter.setTriggered(powered);
            if (!powered) {
                crafter.setCraftingTicksRemaining(0);
            }
        }
    }

    @Override
    public void tick(IBlockState state, WorldServer level, BlockPos pos, Random random) {
        if (!(level.getTileEntity(pos) instanceof CrafterBlockEntity crafter)) {
            return;
        }
        InventoryCrafting grid = grid(crafter);
        IRecipe recipe = CraftingManager.findMatchingRecipe(grid, level);
        ItemStack result = recipe == null ? ItemStack.EMPTY : recipe.getCraftingResult(grid);
        if (result.isEmpty()) {
            TrialEvents.send(level, TrialEvents.CRAFTER_FAIL, pos, 0);
            return;
        }
        crafter.setCraftingTicksRemaining(CRAFTING_TICKS);
        if (result.getItem() instanceof ItemMap map) {
            // A map only grows here, and nobody holds the result: other items would expect a player.
            map.onCreated(result, level, null);
        }
        this.dispense(level, pos, crafter, result, state);
        for (ItemStack left : recipe.getRemainingItems(grid)) {
            if (!left.isEmpty()) {
                this.dispense(level, pos, crafter, left, state);
            }
        }
        for (int slot = 0; slot < crafter.getSizeInventory(); slot++) {
            ItemStack used = crafter.getStackInSlot(slot);
            if (!used.isEmpty()) {
                used.shrink(1);
            }
        }
        crafter.markDirty();
    }

    /** Recipes only read a crafting grid, so they get a copy of the nine slots. */
    public static InventoryCrafting grid(IInventory slots) {
        InventoryCrafting grid = new InventoryCrafting(new Container() {
            @Override
            public boolean canInteractWith(EntityPlayer player) {
                return false;
            }

            @Override
            public void onCraftMatrixChanged(IInventory container) {
            }
        }, 3, 3);
        for (int slot = 0; slot < grid.getSizeInventory(); slot++) {
            grid.setInventorySlotContents(slot, slots.getStackInSlot(slot).copy());
        }
        return grid;
    }

    private void dispense(WorldServer level, BlockPos pos, CrafterBlockEntity crafter, ItemStack result, IBlockState state) {
        EnumFacing front = state.getValue(ORIENTATION).front();
        BlockPos target = pos.offset(front);
        IInventory container = TileEntityHopper.getInventoryAtPosition(level, target.getX() + 0.5D, target.getY() + 0.5D, target.getZ() + 0.5D);
        ItemStack left = result.copy();
        if (container instanceof CrafterBlockEntity || container != null && result.getCount() > container.getInventoryStackLimit()) {
            // One at a time, so that they spread over the grid.
            while (!left.isEmpty() && TileEntityHopper.putStackInInventoryAllSlots(crafter, container, Later.copyWithCount(left, 1), front.getOpposite()).isEmpty()) {
                left.shrink(1);
            }
        } else if (container != null) {
            int before;
            do {
                before = left.getCount();
                left = TileEntityHopper.putStackInInventoryAllSlots(crafter, container, left, front.getOpposite());
            } while (!left.isEmpty() && left.getCount() != before);
        } else {
            TileEntity neighbor = level.getTileEntity(target);
            IItemHandler handler = neighbor == null ? null : neighbor.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, front.getOpposite());
            if (handler != null) {
                left = ItemHandlerHelper.insertItemStacked(handler, left, false);
            }
        }
        if (left.isEmpty()) {
            return;
        }
        Vec3d center = C.atCenterOf(pos);
        Vec3d mouth = Later.offset(center, front, 0.7D);
        BehaviorDefaultDispenseItem.doDispense(level, left, 6, front, new PositionImpl(mouth.x, mouth.y, mouth.z));
        if (Later.is(result, Item.getItemFromBlock(this))) {
            for (EntityPlayerMP player : level.getEntitiesWithinAABB(EntityPlayerMP.class, Later.box(center, 17.0D))) {
                Progress.grant(player, "adventure/crafters_crafting_crafters", "crafter_crafted_crafter");
            }
        }
        TrialEvents.send(level, TrialEvents.CRAFTER_CRAFT, pos, 0);
        TrialEvents.send(level, TrialEvents.WHITE_SMOKE, pos, front.getIndex());
    }

    @Override
    public void onRemove(IBlockState state, World level, BlockPos pos, IBlockState newState, boolean movedByPiston) {
        if (state.getBlock() != newState.getBlock()) {
            if (level.getTileEntity(pos) instanceof CrafterBlockEntity crafter) {
                InventoryHelper.dropInventoryItems(level, pos, crafter);
                level.updateComparatorOutputLevel(pos, this);
            }
            super.onRemove(state, level, pos, newState, movedByPiston);
        }
    }

    @Override
    public boolean hasComparatorInputOverride(IBlockState state) {
        return true;
    }

    @Override
    public int getComparatorInputOverride(IBlockState state, World level, BlockPos pos) {
        return level.getTileEntity(pos) instanceof CrafterBlockEntity crafter ? crafter.getRedstoneSignal() : 0;
    }

    /** The metadata holds the front and the power. The top and the craft come from the block entity. */
    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(ORIENTATION).front().getIndex() | (state.getValue(TRIGGERED) ? 8 : 0);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        EnumFacing front = EnumFacing.byIndex((meta & 7) % 6);
        return this.getDefaultState().withProperty(ORIENTATION, CrafterOrientation.of(front, front == EnumFacing.UP ? EnumFacing.SOUTH : EnumFacing.NORTH))
                .withProperty(TRIGGERED, (meta & 8) != 0);
    }

    @Override
    public IBlockState getActualState(IBlockState state, IBlockAccess level, BlockPos pos) {
        if (!(level.getTileEntity(pos) instanceof CrafterBlockEntity crafter)) {
            return state;
        }
        return state.withProperty(ORIENTATION, CrafterOrientation.of(state.getValue(ORIENTATION).front(), crafter.getTop())).withProperty(CRAFTING, crafter.isCrafting());
    }

    @Override
    public void onPlace(IBlockState state, World level, BlockPos pos, IBlockState old, boolean moved) {
        if (level.getTileEntity(pos) instanceof CrafterBlockEntity crafter) {
            crafter.setTop(state.getValue(ORIENTATION).top());
        }
    }

    @Override
    public IBlockState withRotation(IBlockState state, Rotation rotation) {
        CrafterOrientation now = state.getValue(ORIENTATION);
        return state.withProperty(ORIENTATION, CrafterOrientation.of(turn(rotation, now.front()), turn(rotation, now.top())));
    }

    @Override
    public IBlockState withMirror(IBlockState state, Mirror mirror) {
        CrafterOrientation now = state.getValue(ORIENTATION);
        return state.withProperty(ORIENTATION, CrafterOrientation.of(mirror.mirror(now.front()), mirror.mirror(now.top())));
    }

    private static EnumFacing turn(Rotation rotation, EnumFacing side) {
        return side.getAxis() == EnumFacing.Axis.Y ? side : rotation.rotate(side);
    }

    @Override
    public TileEntity createNewTileEntity(World level, int meta) {
        return new CrafterBlockEntity();
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, ORIENTATION, TRIGGERED, CRAFTING);
    }
}
