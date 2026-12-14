package fr.frostbreker.onetwentyone.item;

import fr.frostbreker.onetwentyone.entity.WindChargeProjectile;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.Stats;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.world.World;

public class WindChargeItem extends Item {
    public WindChargeItem(Properties properties) {
        super(properties);
    }

    @Override
    public ActionResult<ItemStack> use(World level, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.SNOWBALL_THROW, SoundCategory.PLAYERS, 0.7F, 0.6F / (random.nextFloat() * 0.4F + 0.8F));
        player.getCooldowns().addCooldown(this, 10);

        if (!level.isClientSide) {
            WindChargeProjectile projectile = new WindChargeProjectile(level, player);
            projectile.setItem(stack);
            projectile.shootFromRotation(player, player.xRot, player.yRot, 0.0F, 1.5F, 1.0F);
            level.addFreshEntity(projectile);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        if (!player.abilities.instabuild) stack.shrink(1);
        return ActionResult.sidedSuccess(stack, level.isClientSide());
    }
}
