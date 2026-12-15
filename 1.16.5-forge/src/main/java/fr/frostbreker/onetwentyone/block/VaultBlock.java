package fr.frostbreker.onetwentyone.block;

import fr.frostbreker.onetwentyone.block.entity.VaultBlockEntity;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.DirectionProperty;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * Minecraft 1.21 Vault: per-player reward block unlocked once per player with a Trial Key (or Ominous Trial Key).
 */
public class VaultBlock extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty OMINOUS = BooleanProperty.create("ominous");
    public static final EnumProperty<VaultState> STATE = EnumProperty.create("vault_state", VaultState.class);

    public VaultBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState()
                .setValue(FACING, Direction.NORTH)
                .setValue(STATE, VaultState.INACTIVE)
                .setValue(OMINOUS, false));
    }

    public static int lightLevel(BlockState state) {
        return state.getValue(STATE).lightLevel();
    }

    @Override
    public boolean hasTileEntity(BlockState state) {
        return true;
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(BlockState state, IBlockReader world) {
        return new VaultBlockEntity();
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockItemUseContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public ActionResultType use(BlockState state, World level, BlockPos pos, PlayerEntity player, Hand hand, BlockRayTraceResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEmpty() || state.getValue(STATE) != VaultState.ACTIVE) {
            return ActionResultType.PASS;
        }
        if (level instanceof ServerWorld) {
            TileEntity te = level.getBlockEntity(pos);
            if (te instanceof VaultBlockEntity) {
                ((VaultBlockEntity) te).tryInsertKey((ServerWorld) level, state, player, stack);
            }
        }
        return ActionResultType.sidedSuccess(level.isClientSide);
    }

    @Override
    public void animateTick(BlockState state, World level, BlockPos pos, Random random) {
        if (state.getValue(STATE) == VaultState.INACTIVE) {
            return;
        }
        boolean ominous = state.getValue(OMINOUS);
        if (random.nextInt(5) == 0) {
            for (int i = 0; i < 2; i++) {
                double x = pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.6D;
                double y = pos.getY() + 0.3D + random.nextDouble() * 0.4D;
                double z = pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.6D;
                level.addParticle(ominous ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME, x, y, z, 0.0D, 0.0D, 0.0D);
                level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0D, 0.0D, 0.0D);
            }
        }
        if (state.getValue(STATE) == VaultState.ACTIVE && random.nextInt(100) == 0) {
            level.playLocalSound(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, ModSounds.VAULT_AMBIENT.get(),
                    SoundCategory.BLOCKS, 1.0F, random.nextFloat() * 0.25F + 0.75F, false);
        }
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(FACING, STATE, OMINOUS);
    }
}
