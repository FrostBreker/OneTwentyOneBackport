package fr.frostbreker.onetwentyone.mounts.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.mounts.spear.SpearCombat;
import fr.frostbreker.onetwentyone.mounts.spear.SpearItem;
import fr.frostbreker.onetwentyone.mounts.spear.SpearStabPacket;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.WeakHashMap;

/** What the client knows of the spears: the clicks of its player and the shocks it was told of. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, value = Dist.CLIENT)
public final class SpearClient {
    public static final HumanoidModel.ArmPose POSE = HumanoidModel.ArmPose.create("ONETWENTYONE_SPEAR", false, SpearAnimation::poseArm);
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
        return hit == null ? 0.0F : entity.level().getGameTime() - hit + Minecraft.getInstance().getFrameTime();
    }

    public static float chargeTime(LivingEntity entity) {
        return entity.getTicksUsingItem() + Minecraft.getInstance().getFrameTime();
    }

    public static boolean isCharging(LivingEntity entity, HumanoidArm side) {
        return entity.isUsingItem() && entity.getUseItemRemainingTicks() > 0
                && (entity.getUsedItemHand() == InteractionHand.MAIN_HAND) == (entity.getMainArm() == side);
    }

    /** The item in the arm that swings. */
    public static boolean isStabbing(LivingEntity entity) {
        return entity.getMainHandItem().getItem() instanceof SpearItem;
    }

    public static ItemStack itemOn(LivingEntity entity, HumanoidArm side) {
        return entity.getMainArm() == side ? entity.getMainHandItem() : entity.getOffhandItem();
    }

    /** A left click with a spear. */
    public static boolean stab(LocalPlayer player) {
        if (player.isSpectator() || player.isHandsBusy() || SpearCombat.isTired(player, 0) || !(player.getMainHandItem().getItem() instanceof SpearItem spear)) {
            return false;
        }
        ModNetwork.CHANNEL.sendToServer(new SpearStabPacket());
        player.level().playSound(player, player.getX(), player.getY(), player.getZ(), spear.getAttackSound(), player.getSoundSource(), 1.0F, 1.0F);
        player.swing(InteractionHand.MAIN_HAND);
        player.resetAttackStrengthTicker();
        return true;
    }

    /** Only a change of item lowers a spear, not a blow. */
    public static float swapScale(Player player) {
        return Mth.clamp((heldTicks + 1.0F) * SWAP_SPEED / player.getCurrentItemAttackStrengthDelay(), 0.0F, 1.0F);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (event.phase == TickEvent.Phase.START && player != null) {
            Item now = player.getMainHandItem().getItem();
            heldTicks = now == held ? heldTicks + 1 : 0;
            held = now;
        }
    }
}
