package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.onetwentyone.advancement.Progress;
import fr.frostbreker.onetwentyone.common.block.LaterContainerBlock;
import fr.frostbreker.onetwentyone.common.compat.BlockItemUseContext;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.init.ModTags;
import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Rotation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import javax.annotation.Nullable;
import java.util.Random;

/** The heart of a pale oak: between two logs of its axis, it wakes a creaking every night. */
public class CreakingHeartBlock extends LaterContainerBlock {
    public static final PropertyEnum<EnumFacing.Axis> AXIS = BlockRotatedPillar.AXIS;
    public static final PropertyEnum<CreakingHeartState> STATE = PropertyEnum.create("creaking_heart_state", CreakingHeartState.class);

    public CreakingHeartBlock(Props properties) {
        super(properties);
        this.setDefaultState(this.getDefaultState().withProperty(AXIS, EnumFacing.Axis.Y).withProperty(STATE, CreakingHeartState.UPROOTED));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, AXIS, STATE);
    }

    @Override
    public TileEntity createNewTileEntity(World level, int meta) {
        return new CreakingHeartBlockEntity();
    }

    // --- logs ---------------------------------------------------------------------------------------------------

    public static boolean isRooted(IBlockState state, IBlockAccess level, BlockPos pos) {
        EnumFacing.Axis axis = state.getValue(AXIS);
        for (EnumFacing.AxisDirection side : EnumFacing.AxisDirection.values()) {
            IBlockState log = level.getBlockState(pos.offset(EnumFacing.getFacingFromAxis(side, axis)));
            if (!C.is(log, ModTags.PALE_OAK_LOGS) || log.getValue(AXIS) != axis) {
                return false;
            }
        }
        return true;
    }

    private static IBlockState wakeIfRooted(IBlockState state, World level, BlockPos pos) {
        if (state.getValue(STATE) != CreakingHeartState.UPROOTED || !isRooted(state, level, pos)) {
            return state;
        }
        return state.withProperty(STATE, NightTime.isNight(level) ? CreakingHeartState.AWAKE : CreakingHeartState.DORMANT);
    }

    @Override
    public IBlockState getStateForPlacement(BlockItemUseContext context) {
        return wakeIfRooted(this.getDefaultState().withProperty(AXIS, context.getClickedFace().getAxis()), context.getLevel(), context.getClickedPos());
    }

    @Override
    public void onBlockPlacedBy(World level, BlockPos pos, IBlockState state, @Nullable EntityLivingBase placer, ItemStack stack) {
        super.onBlockPlacedBy(level, pos, state, placer, stack);
        if (state.getValue(STATE) != CreakingHeartState.UPROOTED && placer instanceof EntityPlayer player) {
            Progress.grant(player, "adventure/heart_transplanter");
        }
    }

    @Override
    public IBlockState updateShape(IBlockState state, EnumFacing direction, IBlockState neighbor, World level, BlockPos pos, BlockPos neighborPos) {
        level.scheduleUpdate(pos, this, 1);
        return super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }

    @Override
    public void tick(IBlockState state, WorldServer level, BlockPos pos, Random random) {
        IBlockState next = wakeIfRooted(state, level, pos);
        if (next != state) {
            level.setBlockState(pos, next, 3);
        }
    }

    @Override
    public void randomDisplayTick(IBlockState state, World level, BlockPos pos, Random random) {
        if (NightTime.isNight(level) && state.getValue(STATE) != CreakingHeartState.UPROOTED && random.nextInt(16) == 0 && isHidden(level, pos)) {
            level.playSound(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, ModSounds.CREAKING_HEART_IDLE.get(), SoundCategory.BLOCKS, 1.0F, 1.0F, false);
        }
    }

    private static boolean isHidden(World level, BlockPos pos) {
        for (EnumFacing direction : EnumFacing.values()) {
            if (!C.is(level.getBlockState(pos.offset(direction)), ModTags.PALE_OAK_LOGS)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public IBlockState withRotation(IBlockState state, Rotation rotation) {
        EnumFacing.Axis axis = state.getValue(AXIS);
        boolean quarter = rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90;
        return !quarter || axis == EnumFacing.Axis.Y ? state : state.withProperty(AXIS, axis == EnumFacing.Axis.X ? EnumFacing.Axis.Z : EnumFacing.Axis.X);
    }

    // --- end of the heart ---------------------------------------------------------------------------------------

    @Override
    public void onRemove(IBlockState state, World level, BlockPos pos, IBlockState next, boolean moving) {
        if (state.getBlock() != next.getBlock()) {
            if (level.getTileEntity(pos) instanceof CreakingHeartBlockEntity heart) {
                heart.removeProtector(null);
            }
            level.updateComparatorOutputLevel(pos, this);
        }
        super.onRemove(state, level, pos, next, moving);
    }

    @Override
    public void onBlockExploded(World level, BlockPos pos, Explosion explosion) {
        if (level.getTileEntity(pos) instanceof CreakingHeartBlockEntity heart) {
            heart.removeProtector(DamageSource.causeExplosionDamage(explosion));
            if (explosion.getExplosivePlacedBy() instanceof EntityPlayer player) {
                this.giveExperience(player, heart, level, pos);
            }
        }
        super.onBlockExploded(level, pos, explosion);
    }

    @Override
    public void onBlockHarvested(World level, BlockPos pos, IBlockState state, EntityPlayer player) {
        if (level.getTileEntity(pos) instanceof CreakingHeartBlockEntity heart) {
            heart.removeProtector(DamageSource.causePlayerDamage(player));
            this.giveExperience(player, heart, level, pos);
        }
        super.onBlockHarvested(level, pos, state, player);
    }

    private void giveExperience(EntityPlayer player, CreakingHeartBlockEntity heart, World level, BlockPos pos) {
        if (!player.capabilities.isCreativeMode && !player.isSpectator() && heart.isNatural() && level instanceof WorldServer server) {
            this.dropXpOnBlockBreak(server, pos, MathHelper.getInt(level.rand, 20, 24));
        }
    }

    // --- redstone -----------------------------------------------------------------------------------------------

    @Override
    public boolean hasComparatorInputOverride(IBlockState state) {
        return true;
    }

    @Override
    public int getComparatorInputOverride(IBlockState state, World level, BlockPos pos) {
        return state.getValue(STATE) != CreakingHeartState.UPROOTED && level.getTileEntity(pos) instanceof CreakingHeartBlockEntity heart ? heart.getSignal() : 0;
    }
}
