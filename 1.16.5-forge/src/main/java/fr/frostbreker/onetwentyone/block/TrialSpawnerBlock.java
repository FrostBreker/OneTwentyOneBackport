package fr.frostbreker.onetwentyone.block;

import fr.frostbreker.onetwentyone.block.entity.TrialSpawnerBlockEntity;
import fr.frostbreker.onetwentyone.trial.TrialSpawnerState;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.ContainerBlock;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

/** The trial spawner: a fight that grows with the number of players, then a reward for each of them and a long rest. */
public class TrialSpawnerBlock extends ContainerBlock {
    public static final EnumProperty<TrialSpawnerState> STATE = EnumProperty.create("trial_spawner_state", TrialSpawnerState.class);
    public static final BooleanProperty OMINOUS = BooleanProperty.create("ominous");

    public TrialSpawnerBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(STATE, TrialSpawnerState.INACTIVE).setValue(OMINOUS, false));
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(STATE, OMINOUS);
    }

    @Override
    public BlockRenderType getRenderShape(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    public TileEntity newBlockEntity(IBlockReader level) {
        return new TrialSpawnerBlockEntity();
    }

    /** A spawn egg chooses the mob, as on a monster spawner. */
    @Override
    public ActionResultType use(BlockState state, World level, BlockPos pos, PlayerEntity player, Hand hand, BlockRayTraceResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(stack.getItem() instanceof SpawnEggItem egg) || !(level.getBlockEntity(pos) instanceof TrialSpawnerBlockEntity spawner)) {
            return ActionResultType.PASS;
        }
        if (!level.isClientSide) {
            spawner.setMob(egg.getType(stack.getTag()));
            if (!player.abilities.instabuild) {
                stack.shrink(1);
            }
        }
        return ActionResultType.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable IBlockReader level, List<ITextComponent> lines, ITooltipFlag flag) {
        super.appendHoverText(stack, level, lines, flag);
        lines.add(StringTextComponent.EMPTY);
        lines.add(new TranslationTextComponent("block.minecraft.spawner.desc1").withStyle(TextFormatting.GRAY));
        lines.add(new StringTextComponent(" ").append(new TranslationTextComponent("block.minecraft.spawner.desc2").withStyle(TextFormatting.BLUE)));
    }
}
