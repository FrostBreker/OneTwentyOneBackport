package fr.frostbreker.onetwentyone.mounts.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.mounts.spear.SpearCombat;
import fr.frostbreker.onetwentyone.mounts.spear.SpearItem;
import fr.frostbreker.onetwentyone.mounts.spear.SpearStabPacket;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.HandSide;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.WeakHashMap;

/** What the client knows of the spears: the clicks of its player and the shocks it was told of. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, value = Dist.CLIENT)
public final class SpearClient {
    /** A spear comes in the hand a little faster than its blows follow each other. */
    private static final float SWAP_SPEED = 1.95F;
    private static final Map<LivingEntity, Long> HITS = new WeakHashMap<>();
    private static Item held = Items.AIR;
    private static int heldTicks;

    private SpearClient() {
    }

    public static void onHit(int bearer) {
        Minecraft game = Minecraft.getInstance();
        if (game.level != null && game.level.getEntity(bearer) instanceof LivingEntity entity) {
            HITS.put(entity, game.level.getGameTime());
            if (entity.getUseItem().getItem() instanceof SpearItem spear) {
                game.level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), spear.getHitSound(), entity.getSoundSource(), 1.0F, 1.0F, false);
            }
        }
    }

    public static float ticksSinceHit(LivingEntity entity) {
        Long hit = HITS.get(entity);
        return hit == null ? 0.0F : entity.level.getGameTime() - hit + Minecraft.getInstance().getFrameTime();
    }

    public static float chargeTime(LivingEntity entity) {
        return entity.getTicksUsingItem() + Minecraft.getInstance().getFrameTime();
    }

    public static boolean isCharging(LivingEntity entity, HandSide side) {
        return entity.isUsingItem() && entity.getUseItemRemainingTicks() > 0
                && (entity.getUsedItemHand() == Hand.MAIN_HAND) == (entity.getMainArm() == side);
    }

    /** The item in the arm that swings. */
    public static boolean isStabbing(LivingEntity entity) {
        return entity.getMainHandItem().getItem() instanceof SpearItem;
    }

    public static ItemStack itemOn(LivingEntity entity, HandSide side) {
        return entity.getMainArm() == side ? entity.getMainHandItem() : entity.getOffhandItem();
    }

    /** A left click with a spear. */
    public static boolean stab(ClientPlayerEntity player) {
        if (player.isSpectator() || player.isHandsBusy() || SpearCombat.isTired(player, 0) || !(player.getMainHandItem().getItem() instanceof SpearItem spear)) {
            return false;
        }
        ModNetwork.CHANNEL.sendToServer(new SpearStabPacket());
        player.level.playSound(player, player.getX(), player.getY(), player.getZ(), spear.getAttackSound(), player.getSoundSource(), 1.0F, 1.0F);
        player.swing(Hand.MAIN_HAND);
        player.resetAttackStrengthTicker();
        return true;
    }

    /** Only a change of item lowers a spear, not a blow. */
    public static float swapScale(PlayerEntity player) {
        return MathHelper.clamp((heldTicks + 1.0F) * SWAP_SPEED / player.getCurrentItemAttackStrengthDelay(), 0.0F, 1.0F);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        ClientPlayerEntity player = Minecraft.getInstance().player;
        if (event.phase == TickEvent.Phase.START && player != null) {
            Item now = player.getMainHandItem().getItem();
            heldTicks = now == held ? heldTicks + 1 : 0;
            held = now;
        }
    }
}
