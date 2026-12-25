package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.block.CopperWeatheringHelper;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.compat.WeatheringCopper.WeatherState;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.EnumHelper;

import javax.annotation.Nullable;

/** A copper chest. Two of any age join into one large chest, which takes the least oxidized age and loses its wax if only one half has it. */
public class CopperChestBlock extends BlockChest {
    /** Keeps the game from joining it with a chest of wood. */
    static final Type COPPER = EnumHelper.addEnum(Type.class, "ONETWENTYONE_COPPER", new Class<?>[0]);
    private final WeatherState age;

    public CopperChestBlock(WeatherState age, Props properties) {
        super(COPPER);
        this.age = age;
        properties.apply(this);
        this.setSoundType(properties.sound);
    }

    public WeatherState getOxidation() {
        return this.age;
    }

    public boolean isWaxed() {
        return true;
    }

    /** The sound of this chest in place of the one of a wooden chest. */
    public SoundEvent getSound(boolean open) {
        return switch (this.age) {
            case WEATHERED -> (open ? ModSounds.COPPER_CHEST_WEATHERED_OPEN : ModSounds.COPPER_CHEST_WEATHERED_CLOSE).get();
            case OXIDIZED -> (open ? ModSounds.COPPER_CHEST_OXIDIZED_OPEN : ModSounds.COPPER_CHEST_OXIDIZED_CLOSE).get();
            default -> (open ? ModSounds.COPPER_CHEST_OPEN : ModSounds.COPPER_CHEST_CLOSE).get();
        };
    }

    @Override
    public Material getMaterial(IBlockState state) {
        return Material.IRON;
    }

    @Override
    public MapColor getMapColor(IBlockState state, IBlockAccess level, BlockPos pos) {
        return CopperFamily.colorOf(this.age);
    }

    @Override
    public TileEntity createNewTileEntity(World level, int meta) {
        return new CopperChestBlockEntity();
    }

    // ---- joining ----

    private static @Nullable EnumFacing sideOfPartner(World level, BlockPos pos) {
        for (EnumFacing side : EnumFacing.Plane.HORIZONTAL) {
            if (level.getBlockState(pos.offset(side)).getBlock() instanceof CopperChestBlock) {
                return side;
            }
        }
        return null;
    }

    private static boolean isLarge(World level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() instanceof CopperChestBlock && sideOfPartner(level, pos) != null;
    }

    @Override
    public boolean canPlaceBlockAt(World level, BlockPos pos) {
        int neighbors = 0;
        for (EnumFacing side : EnumFacing.Plane.HORIZONTAL) {
            BlockPos near = pos.offset(side);
            if (level.getBlockState(near).getBlock() instanceof CopperChestBlock) {
                neighbors++;
                if (isLarge(level, near)) {
                    return false;
                }
            }
        }
        return neighbors <= 1;
    }

    @Override
    public void onBlockAdded(World level, BlockPos pos, IBlockState state) {
        // The facing is set by onBlockPlacedBy and by join.
    }

    @Override
    public void onBlockPlacedBy(World level, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack) {
        level.setBlockState(pos, state.withProperty(FACING, placer.getHorizontalFacing().getOpposite()), 3);
        if (stack.hasDisplayName() && level.getTileEntity(pos) instanceof TileEntityChest chest) {
            chest.setCustomName(stack.getDisplayName());
        }
        this.join(level, pos);
    }

    private static Block unwaxed(CopperChestBlock block) {
        return CopperWeatheringHelper.getUnwaxed(block).orElse(block);
    }

    /** Makes one large chest with the chest beside this one, if there is any. */
    void join(World level, BlockPos pos) {
        EnumFacing side = sideOfPartner(level, pos);
        if (side == null || level.isRemote) {
            return;
        }
        BlockPos near = pos.offset(side);
        IBlockState mine = level.getBlockState(pos);
        CopperChestBlock other = (CopperChestBlock) level.getBlockState(near).getBlock();
        CopperChestBlock youngest = this.age.ordinal() <= other.age.ordinal() ? this : other;
        Block both = this.isWaxed() == other.isWaxed() ? youngest : unwaxed(youngest);
        EnumFacing facing = mine.getValue(FACING);
        if (facing.getAxis() == side.getAxis()) {
            facing = level.getBlockState(near).getValue(FACING);
            if (facing.getAxis() == side.getAxis()) {
                facing = facing.rotateY();
            }
        }
        IBlockState state = both.getDefaultState().withProperty(FACING, facing);
        level.setBlockState(pos, state, 3);
        level.setBlockState(near, state, 3);
    }

    /** Changes the age or the wax of a chest and of its other half. */
    public static void replace(World level, BlockPos pos, Block next) {
        EnumFacing side = sideOfPartner(level, pos);
        level.setBlockState(pos, Later.withPropertiesOf(next, level.getBlockState(pos)), 11);
        if (side != null) {
            level.setBlockState(pos.offset(side), Later.withPropertiesOf(next, level.getBlockState(pos.offset(side))), 11);
        }
    }

    /** The content stays when the chest only changes of age or of wax. */
    @Override
    public void breakBlock(World level, BlockPos pos, IBlockState state) {
        if (!(level.getBlockState(pos).getBlock() instanceof CopperChestBlock)) {
            super.breakBlock(level, pos, state);
        }
    }
}
