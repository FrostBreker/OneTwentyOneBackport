package fr.frostbreker.onetwentyone.block;

import fr.frostbreker.onetwentyone.advancement.Progress;
import fr.frostbreker.onetwentyone.block.entity.VaultBlockEntity;
import fr.frostbreker.onetwentyone.common.block.LaterContainerBlock;
import fr.frostbreker.onetwentyone.common.compat.BlockItemUseContext;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/** The vault: it gives its treasure once to each player who has the right key. */
public class VaultBlock extends LaterContainerBlock {
    public static final PropertyDirection FACING = BlockHorizontal.FACING;
    public static final PropertyBool OMINOUS = PropertyBool.create("ominous");
    public static final PropertyEnum<VaultState> STATE = PropertyEnum.create("vault_state", VaultState.class);

    public VaultBlock(Props properties) {
        super(properties);
        this.setDefaultState(this.getDefaultState().withProperty(FACING, EnumFacing.NORTH).withProperty(STATE, VaultState.INACTIVE).withProperty(OMINOUS, false));
    }

    public static int lightLevel(IBlockState state) {
        return state.getValue(STATE).lightLevel();
    }

    @Override
    public IBlockState getStateForPlacement(BlockItemUseContext context) {
        return this.getDefaultState().withProperty(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public EnumActionResult use(IBlockState state, World level, BlockPos pos, EntityPlayer player, EnumHand hand, RayTraceResult hit) {
        ItemStack stack = player.getHeldItem(hand);
        if (stack.isEmpty() || state.getValue(STATE) != VaultState.ACTIVE) {
            return EnumActionResult.PASS;
        }
        if (level instanceof WorldServer server) {
            if (!(level.getTileEntity(pos) instanceof VaultBlockEntity vault)) {
                return EnumActionResult.PASS;
            }
            boolean isOminous = state.getActualState(level, pos).getValue(OMINOUS);
            if (Later.is(stack, isOminous ? ModItems.OMINOUS_TRIAL_KEY.get() : ModItems.TRIAL_KEY.get())) {
                Progress.grant(player, isOminous ? "adventure/revaulting" : "adventure/under_lock_and_key");
            }
            vault.tryInsertKey(server, state.getActualState(level, pos), player, stack);
        }
        return EnumActionResult.SUCCESS;
    }

    @Override
    public TileEntity createNewTileEntity(World level, int meta) {
        return new VaultBlockEntity();
    }

    @Override
    public IBlockState withRotation(IBlockState state, Rotation rotation) {
        return state.withProperty(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public IBlockState withMirror(IBlockState state, Mirror mirror) {
        return state.withRotation(mirror.toRotation(state.getValue(FACING)));
    }

    /** The metadata is full: the block entity remembers whether the vault is ominous. */
    @Override
    protected boolean isSaved(IProperty<?> property) {
        return property != OMINOUS;
    }

    @Override
    public IBlockState getActualState(IBlockState state, IBlockAccess level, BlockPos pos) {
        return level.getTileEntity(pos) instanceof VaultBlockEntity vault ? state.withProperty(OMINOUS, vault.isOminous()) : state;
    }

    @Override
    public void onPlace(IBlockState state, World level, BlockPos pos, IBlockState old, boolean moved) {
        if (state.getValue(OMINOUS) && level.getTileEntity(pos) instanceof VaultBlockEntity vault) {
            vault.setOminous(true);
        }
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, STATE, OMINOUS);
    }
}
