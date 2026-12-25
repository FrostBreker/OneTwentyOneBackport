package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.common.block.LaterContainerBlock;
import fr.frostbreker.onetwentyone.common.compat.BlockItemUseContext;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.common.compat.VoxelShape;
import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.compat.WeatheringCopper.WeatherState;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.material.EnumPushReaction;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.Mirror;
import net.minecraft.util.NonNullList;
import net.minecraft.util.Rotation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.Locale;

/** A copper golem that has turned into a statue. A click changes its pose, which a comparator reads. */
public class CopperStatueBlock extends LaterContainerBlock {
    public static final PropertyDirection FACING = BlockHorizontal.FACING;
    public static final PropertyEnum<Pose> POSE = PropertyEnum.create("copper_golem_pose", Pose.class);
    private static final VoxelShape SHAPE = VoxelShape.box(3.0D, 0.0D, 3.0D, 13.0D, 14.0D, 13.0D);

    private final WeatherState age;

    public CopperStatueBlock(WeatherState age, Props properties) {
        super(properties);
        this.age = age;
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(POSE, Pose.STANDING));
    }

    public WeatherState getOxidation() {
        return this.age;
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, POSE);
    }

    @Override
    public IBlockState getStateForPlacement(BlockItemUseContext context) {
        return this.getDefaultState().withProperty(FACING, context.getHorizontalDirection().getOpposite()).withProperty(POSE, poseOf(context.getItemInHand()));
    }

    @Override
    public void onBlockPlacedBy(World level, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack) {
        if (stack.hasDisplayName() && level.getTileEntity(pos) instanceof CopperStatueBlockEntity statue) {
            statue.setCustomName(stack.getDisplayName());
        }
    }

    @Override
    public EnumActionResult use(IBlockState state, World level, BlockPos pos, EntityPlayer player, EnumHand hand, RayTraceResult hit) {
        if (Later.isAxe(player.getHeldItem(hand))) {
            return EnumActionResult.PASS;
        }
        if (!level.isRemote) {
            level.playSound(null, pos, ModSounds.COPPER_GOLEM_BECOME_STATUE.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
            level.setBlockState(pos, state.cycleProperty(POSE), 3);
            GameEvent.post(level, player, GameEvent.BLOCK_CHANGE, pos);
        }
        return EnumActionResult.SUCCESS;
    }

    @Override
    public TileEntity createNewTileEntity(World level, int meta) {
        return new CopperStatueBlockEntity();
    }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.ENTITYBLOCK_ANIMATED;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean hasCustomBreakingProgress(IBlockState state) {
        return true;
    }

    /** A statue drops with its name and its pose: see getPickBlock. */
    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess level, BlockPos pos, IBlockState state, int fortune) {
        ItemStack stack = withPose(new ItemStack(this), state.getValue(POSE));
        if (level.getTileEntity(pos) instanceof CopperStatueBlockEntity statue && statue.getCustomName() != null) {
            stack.setStackDisplayName(statue.getCustomName());
        }
        drops.add(stack);
    }

    /** The block entity is needed for the drops: the block goes after them. */
    @Override
    public boolean removedByPlayer(IBlockState state, World level, BlockPos pos, EntityPlayer player, boolean willHarvest) {
        return willHarvest || super.removedByPlayer(state, level, pos, player, false);
    }

    @Override
    public void harvestBlock(World level, EntityPlayer player, BlockPos pos, IBlockState state, @Nullable TileEntity entity, ItemStack tool) {
        super.harvestBlock(level, player, pos, state, entity, tool);
        level.setBlockToAir(pos);
    }

    @Override
    public EnumPushReaction getPushReaction(IBlockState state) {
        return EnumPushReaction.DESTROY;
    }

    /** The name stays when the statue only changes of age or of wax. */
    @Override
    public void onRemove(IBlockState state, World level, BlockPos pos, IBlockState next, boolean moved) {
        if (!(next.getBlock() instanceof CopperStatueBlock)) {
            super.onRemove(state, level, pos, next, moved);
            level.updateComparatorOutputLevel(pos, this);
        }
    }

    @Override
    public boolean hasComparatorInputOverride(IBlockState state) {
        return true;
    }

    @Override
    public int getComparatorInputOverride(IBlockState state, World level, BlockPos pos) {
        return state.getValue(POSE).ordinal() + 1;
    }

    @Override
    public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World level, BlockPos pos, EntityPlayer player) {
        ItemStack stack = withPose(new ItemStack(this), state.getValue(POSE));
        if (level.getTileEntity(pos) instanceof CopperStatueBlockEntity statue && statue.getCustomName() != null) {
            stack.setStackDisplayName(statue.getCustomName());
        }
        return stack;
    }

    static ItemStack withPose(ItemStack stack, Pose pose) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString(POSE.getName(), pose.getName());
        stack.setTagInfo("BlockStateTag", tag);
        return stack;
    }

    public static Pose poseOf(ItemStack stack) {
        NBTTagCompound tag = stack.getSubCompound("BlockStateTag");
        return tag == null ? Pose.STANDING : POSE.parseValue(tag.getString(POSE.getName())).or(Pose.STANDING);
    }

    @Override
    public IBlockState withRotation(IBlockState state, Rotation rotation) {
        return state.withProperty(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public IBlockState withMirror(IBlockState state, Mirror mirror) {
        return state.withRotation(mirror.toRotation(state.getValue(FACING)));
    }

    @Override
    public VoxelShape getShape(IBlockState state, IBlockAccess level, BlockPos pos) {
        return SHAPE;
    }

    public enum Pose implements IStringSerializable {
        STANDING, SITTING, RUNNING, STAR;

        @Override
        public String getName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }
}
