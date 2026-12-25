package fr.frostbreker.onetwentyone.block;

import fr.frostbreker.onetwentyone.block.entity.TrialSpawnerBlockEntity;
import fr.frostbreker.onetwentyone.common.block.LaterContainerBlock;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.trial.TrialSpawnerState;
import fr.frostbreker.onetwentyone.util.SpawnEggs;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

/** The trial spawner: a fight that grows with the number of players, then a reward for each of them and a long rest. */
public class TrialSpawnerBlock extends LaterContainerBlock {
    public static final PropertyEnum<TrialSpawnerState> STATE = PropertyEnum.create("trial_spawner_state", TrialSpawnerState.class);
    public static final PropertyBool OMINOUS = PropertyBool.create("ominous");

    public TrialSpawnerBlock(Props properties) {
        super(properties);
        this.setDefaultState(this.getDefaultState().withProperty(STATE, TrialSpawnerState.INACTIVE).withProperty(OMINOUS, false));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, STATE, OMINOUS);
    }

    @Override
    public TileEntity createNewTileEntity(World level, int meta) {
        return new TrialSpawnerBlockEntity();
    }

    /** A spawn egg chooses the mob, as on a monster spawner. */
    @Override
    public EnumActionResult use(IBlockState state, World level, BlockPos pos, EntityPlayer player, EnumHand hand, RayTraceResult hit) {
        ItemStack stack = player.getHeldItem(hand);
        ResourceLocation mob = SpawnEggs.mobOf(stack);
        if (mob == null || !(level.getTileEntity(pos) instanceof TrialSpawnerBlockEntity spawner)) {
            return EnumActionResult.PASS;
        }
        if (!level.isRemote) {
            spawner.setMob(mob);
            if (!player.capabilities.isCreativeMode) {
                stack.shrink(1);
            }
        }
        return EnumActionResult.SUCCESS;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World level, List<String> lines, ITooltipFlag flag) {
        super.addInformation(stack, level, lines, flag);
        lines.add("");
        lines.add(C.line(TextFormatting.GRAY, "tile.onetwentyone.spawner.desc1"));
        lines.add(" " + C.line(TextFormatting.BLUE, "tile.onetwentyone.spawner.desc2"));
    }
}
