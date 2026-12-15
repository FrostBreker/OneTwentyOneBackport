package fr.frostbreker.onetwentyone.block;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.block.tile.TileEntityVault;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.Random;

public class BlockVault extends Block {
    public static final PropertyDirection FACING = PropertyDirection.create("facing", EnumFacing.Plane.HORIZONTAL);
    public static final PropertyBool OMINOUS = PropertyBool.create("ominous");
    public static final PropertyEnum<VaultState> STATE = PropertyEnum.create("vault_state", VaultState.class);

    public BlockVault() {
        super(Material.IRON);
        this.setRegistryName(OneTwentyOneMod.id("vault"));
        this.setTranslationKey(OneTwentyOneMod.MOD_ID + ".vault");
        this.setCreativeTab(OneTwentyOneMod.TAB);
        this.setHardness(50.0F);
        this.setResistance(50.0F);
        this.setSoundType(SoundType.METAL);
        this.setDefaultState(this.blockState.getBaseState()
                .withProperty(FACING, EnumFacing.NORTH)
                .withProperty(OMINOUS, false)
                .withProperty(STATE, VaultState.INACTIVE));
    }

    @Override
    public IBlockState getActualState(IBlockState state, IBlockAccess world, BlockPos pos) {
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof TileEntityVault) {
            return state.withProperty(STATE, ((TileEntityVault) te).getVaultState());
        }
        return state;
    }

    @Override
    public int getLightValue(IBlockState state, IBlockAccess world, BlockPos pos) {
        return getActualState(state, world, pos).getValue(STATE).lightLevel();
    }

    @Override
    public boolean hasTileEntity(IBlockState state) { return true; }

    @Nullable
    @Override
    public TileEntity createTileEntity(World world, IBlockState state) { return new TileEntityVault(); }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer) {
        return this.getDefaultState().withProperty(FACING, placer.getHorizontalFacing().getOpposite());
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        ItemStack stack = player.getHeldItem(hand);
        if (stack.isEmpty()) return false;
        TileEntity te = world.getTileEntity(pos);
        if (!(te instanceof TileEntityVault)) return false;
        TileEntityVault vault = (TileEntityVault) te;
        if (vault.getVaultState() != VaultState.ACTIVE) return false;
        if (!world.isRemote) {
            vault.tryInsertKey(world, state, player, stack);
        }
        return true;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random random) {
        VaultState vs = getActualState(state, world, pos).getValue(STATE);
        if (vs == VaultState.INACTIVE) return;
        if (random.nextInt(5) == 0) {
            for (int i = 0; i < 2; i++) {
                double x = pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.6D;
                double y = pos.getY() + 0.3D + random.nextDouble() * 0.4D;
                double z = pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.6D;
                world.spawnParticle(EnumParticleTypes.FLAME, x, y, z, 0.0D, 0.0D, 0.0D);
                world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, x, y, z, 0.0D, 0.0D, 0.0D);
            }
        }
        if (vs == VaultState.ACTIVE && random.nextInt(100) == 0) {
            world.playSound(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, ModSounds.VAULT_AMBIENT,
                    SoundCategory.BLOCKS, 1.0F, random.nextFloat() * 0.25F + 0.75F, false);
        }
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) { return false; }

    @SideOnly(Side.CLIENT)
    @Override
    public BlockRenderLayer getRenderLayer() { return BlockRenderLayer.CUTOUT; }

    @Override
    protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, FACING, OMINOUS, STATE); }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState()
                .withProperty(FACING, EnumFacing.byHorizontalIndex(meta & 3))
                .withProperty(OMINOUS, (meta & 4) != 0);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(FACING).getHorizontalIndex() | (state.getValue(OMINOUS) ? 4 : 0);
    }
}
