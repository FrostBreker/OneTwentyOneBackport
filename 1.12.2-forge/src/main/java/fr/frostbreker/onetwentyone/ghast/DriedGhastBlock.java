package fr.frostbreker.onetwentyone.ghast;

import fr.frostbreker.onetwentyone.advancement.Progress;
import fr.frostbreker.onetwentyone.common.block.LaterBlock;
import fr.frostbreker.onetwentyone.common.compat.BlockItemUseContext;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.ParticleTypes;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.common.compat.VoxelShape;
import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * Drinks in water, and becomes a little happy ghast after twenty minutes. Dries again out of water. No block of this version holds water itself:
 * it is enough that water touches a side of it or its top.
 */
public class DriedGhastBlock extends LaterBlock {
    public static final PropertyDirection FACING = BlockHorizontal.FACING;
    public static final PropertyInteger HYDRATION = PropertyInteger.create("hydration", 0, 3);
    static final int STAGE_TICKS = 5000;
    private static final VoxelShape SHAPE = VoxelShape.box(3.0D, 0.0D, 3.0D, 13.0D, 10.0D, 13.0D);

    public DriedGhastBlock(Props properties) {
        super(properties);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(HYDRATION, 0));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, HYDRATION);
    }

    private static boolean isWet(World level, BlockPos pos) {
        for (EnumFacing side : EnumFacing.VALUES) {
            if (side != EnumFacing.DOWN && C.isWaterAt(level, pos.offset(side))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isRandomlyTicking(IBlockState state) {
        return true;
    }

    @Override
    public VoxelShape getShape(IBlockState state, IBlockAccess level, BlockPos pos) {
        return SHAPE;
    }

    @Override
    public void randomTick(IBlockState state, WorldServer level, BlockPos pos, Random random) {
        if ((isWet(level, pos) || state.getValue(HYDRATION) > 0) && !level.isUpdateScheduled(pos, this)) {
            level.scheduleUpdate(pos, this, STAGE_TICKS);
        }
    }

    @Override
    public void tick(IBlockState state, WorldServer level, BlockPos pos, Random random) {
        int hydration = state.getValue(HYDRATION);
        if (!isWet(level, pos)) {
            if (hydration > 0) {
                change(level, pos, state, hydration - 1);
            }
        } else if (hydration < 3) {
            level.playSound(null, pos, ModSounds.DRIED_GHAST_TRANSITION.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
            change(level, pos, state, hydration + 1);
        } else {
            wake(level, pos, state);
        }
    }

    private static void change(WorldServer level, BlockPos pos, IBlockState state, int hydration) {
        level.setBlockState(pos, state.withProperty(HYDRATION, hydration), 2);
        GameEvent.post(level, GameEvent.BLOCK_CHANGE, pos);
    }

    private static void wake(WorldServer level, BlockPos pos, IBlockState state) {
        level.setBlockToAir(pos);
        HappyGhast ghast = ChaseTheSkies.HAPPY_GHAST.get().create(level);
        if (ghast != null) {
            float yaw = state.getValue(FACING).getHorizontalAngle();
            Vec3d bottom = C.atBottomCenterOf(pos);
            ghast.setGrowingAge(-24000);
            ghast.setRotationYawHead(yaw);
            ghast.setLocationAndAngles(bottom.x, bottom.y, bottom.z, yaw, 0.0F);
            level.spawnEntity(ghast);
            level.playSound(null, ghast.posX, ghast.posY, ghast.posZ, ModSounds.GHASTLING_SPAWN.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
    }

    @Override
    public void randomDisplayTick(IBlockState state, World level, BlockPos pos, Random random) {
        double x = pos.getX() + 0.5D;
        double y = pos.getY() + 0.5D;
        double z = pos.getZ() + 0.5D;
        boolean wet = isWet(level, pos);
        if (random.nextInt(40) == 0 && (wet || C.is(level.getBlockState(pos.down()), ChaseTheSkies.DRIED_GHAST_SOUNDS))) {
            SoundEvent sound = wet ? ModSounds.DRIED_GHAST_AMBIENT_WATER.get() : ModSounds.DRIED_GHAST_AMBIENT.get();
            level.playSound(x, y, z, sound, SoundCategory.BLOCKS, 1.0F, 1.0F, false);
        }
        if (random.nextInt(6) == 0) {
            if (wet) {
                C.addParticle(level, ParticleTypes.HAPPY_VILLAGER, x + (random.nextFloat() * 2.0F - 1.0F) / 3.0F, y + 0.4D, z + (random.nextFloat() * 2.0F - 1.0F) / 3.0F,
                        0.0D, random.nextFloat(), 0.0D);
            } else {
                C.addParticle(level, ModParticles.WHITE_SMOKE.get(), x, y, z, 0.0D, 0.02D, 0.0D);
            }
        }
    }

    @Override
    public IBlockState getStateForPlacement(BlockItemUseContext context) {
        return this.getDefaultState()
                .withProperty(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public void onBlockPlacedBy(World level, BlockPos pos, IBlockState state, @Nullable EntityLivingBase placer, ItemStack stack) {
        super.onBlockPlacedBy(level, pos, state, placer, stack);
        boolean wet = isWet(level, pos);
        level.playSound(null, pos, wet ? ModSounds.DRIED_GHAST_PLACE_IN_WATER.get() : ModSounds.DRIED_GHAST_PLACE.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
        if (wet && placer instanceof EntityPlayer player) {
            Progress.grant(player, "husbandry/place_dried_ghast_in_water");
        }
    }

}
