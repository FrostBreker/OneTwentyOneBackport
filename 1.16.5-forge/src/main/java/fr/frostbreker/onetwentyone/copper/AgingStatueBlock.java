package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.compat.WeatheringCopper.WeatherState;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import java.util.Random;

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
    public void randomTick(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        this.onRandomTick(state, level, pos, random);
    }

    @Override
    public ActionResultType use(BlockState state, World level, BlockPos pos, PlayerEntity player, Hand hand, BlockRayTraceResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        if (Later.is(stack, Items.HONEYCOMB)) {
            return ActionResultType.PASS;
        }
        if (!Later.isAxe(stack)) {
            return super.use(state, level, pos, player, hand, hit);
        }
        if (this.getAge() != WeatherState.UNAFFECTED || !(level.getBlockEntity(pos) instanceof CopperStatueBlockEntity statue)) {
            return ActionResultType.PASS;
        }
        if (level instanceof ServerWorld server) {
            CopperGolem golem = CopperAge.COPPER_GOLEM.get().create(server);
            if (golem == null) {
                return ActionResultType.PASS;
            }
            golem.setCustomName(statue.getCustomName());
            golem.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, state.getValue(FACING).toYRot(), 0.0F);
            golem.yHeadRot = golem.yRot;
            golem.yBodyRot = golem.yRot;
            golem.playSpawnSound();
            stack.hurtAndBreak(1, player, user -> user.broadcastBreakEvent(hand));
            server.addFreshEntity(golem);
            server.removeBlock(pos, false);
        }
        return ActionResultType.sidedSuccess(level.isClientSide);
    }
}
