package fr.frostbreker.onetwentyone.copper;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.ToolActions;

/** An unwaxed statue: once an axe has cleaned it, one more scrape wakes the golem. */
public class AgingStatueBlock extends CopperStatueBlock implements AgingCopper {
    public AgingStatueBlock(WeatherState age, Properties properties) {
        super(age, properties);
    }

    @Override
    public WeatherState getAge() {
        return this.getOxidation();
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return this.canAge();
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        this.onRandomTick(state, level, pos, random);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.HONEYCOMB)) {
            return InteractionResult.PASS;
        }
        if (!stack.canPerformAction(ToolActions.AXE_SCRAPE)) {
            return super.use(state, level, pos, player, hand, hit);
        }
        if (this.getAge() != WeatherState.UNAFFECTED || !(level.getBlockEntity(pos) instanceof CopperStatueBlockEntity statue)) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server) {
            CopperGolem golem = CopperAge.COPPER_GOLEM.get().create(server);
            if (golem == null) {
                return InteractionResult.PASS;
            }
            golem.setCustomName(statue.getCustomName());
            golem.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, state.getValue(FACING).toYRot(), 0.0F);
            golem.yHeadRot = golem.getYRot();
            golem.yBodyRot = golem.getYRot();
            golem.playSpawnSound();
            stack.hurtAndBreak(1, player, user -> user.broadcastBreakEvent(hand));
            server.addFreshEntity(golem);
            server.removeBlock(pos, false);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
