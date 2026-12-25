package fr.frostbreker.onetwentyone.mounts.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.mounts.spear.SpearCombat;
import fr.frostbreker.onetwentyone.mounts.spear.SpearItem;
import fr.frostbreker.onetwentyone.mounts.spear.SpearStabPacket;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.client.renderer.entity.layers.LayerArmorBase;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.InputUpdateEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderSpecificHandEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import net.minecraftforge.fml.relauncher.Side;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** What the client knows of the spears: the clicks of its player and the shocks it was told of. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, value = Side.CLIENT)
public final class SpearClient {
    /** A spear comes in the hand a little faster than its blows follow each other. */
    private static final float SWAP_SPEED = 1.95F;
    private static final Map<EntityLivingBase, Long> HITS = new WeakHashMap<>();
    /** When each bearer began its last stab. */
    private static final Map<EntityLivingBase, Long> STABS = new WeakHashMap<>();
    private static @Nullable EntityLivingBase drawn;
    private static Item held = Items.AIR;
    private static int heldTicks;

    private SpearClient() {
    }

    public static void onHit(int bearer) {
        Minecraft game = Minecraft.getMinecraft();
        if (game.world != null && game.world.getEntityByID(bearer) instanceof EntityLivingBase entity) {
            HITS.put(entity, game.world.getTotalWorldTime());
            if (entity.getActiveItemStack().getItem() instanceof SpearItem spear) {
                game.world.playSound(entity.posX, entity.posY, entity.posZ, spear.getHitSound(), entity.getSoundCategory(), 1.0F, 1.0F, false);
            }
        }
    }

    public static float ticksSinceHit(EntityLivingBase entity) {
        Long hit = HITS.get(entity);
        return hit == null ? 0.0F : entity.world.getTotalWorldTime() - hit + Minecraft.getMinecraft().getRenderPartialTicks();
    }

    public static float chargeTime(EntityLivingBase entity) {
        return entity.getItemInUseMaxCount() + Minecraft.getMinecraft().getRenderPartialTicks();
    }

    public static boolean isCharging(EntityLivingBase entity, EnumHandSide side) {
        return entity.isHandActive() && entity.getItemInUseCount() > 0
                && (entity.getActiveHand() == EnumHand.MAIN_HAND) == (entity.getPrimaryHand() == side);
    }

    /** The item in the arm that swings. */
    public static boolean isStabbing(EntityLivingBase entity) {
        return entity.getHeldItemMainhand().getItem() instanceof SpearItem;
    }

    public static ItemStack itemOn(EntityLivingBase entity, EnumHandSide side) {
        return entity.getPrimaryHand() == side ? entity.getHeldItemMainhand() : entity.getHeldItemOffhand();
    }

    /** A left click with a spear. */
    public static boolean stab(EntityPlayerSP player) {
        if (player.isSpectator() || player.isRowingBoat() || SpearCombat.isTired(player, 0) || !(player.getHeldItemMainhand().getItem() instanceof SpearItem spear)) {
            return false;
        }
        ModNetwork.sendToServer(new SpearStabPacket());
        player.world.playSound(player, player.posX, player.posY, player.posZ, spear.getAttackSound(), player.getSoundCategory(), 1.0F, 1.0F);
        player.swingArm(EnumHand.MAIN_HAND);
        player.resetCooldown();
        return true;
    }

    public static void onSwing(EntityLivingBase entity) {
        STABS.put(entity, entity.world.getTotalWorldTime());
    }

    /** How far the last stab went, from 0 to 1, and 0 again after its end. */
    public static float attack(EntityLivingBase entity) {
        Long start = STABS.get(entity);
        if (start == null || !(entity.getHeldItemMainhand().getItem() instanceof SpearItem spear)) {
            return 0.0F;
        }
        float part = (entity.world.getTotalWorldTime() - start + Minecraft.getMinecraft().getRenderPartialTicks()) / spear.getCharge().attackTicks();
        return part >= 0.0F && part < 1.0F ? part : 0.0F;
    }

    /** Only a change of item lowers a spear, not a blow. */
    public static float swapScale(EntityPlayer player) {
        return MathHelper.clamp((heldTicks + 1.0F) * SWAP_SPEED / player.getCooldownPeriod(), 0.0F, 1.0F);
    }

    // ---- the buttons ----

    /** A click with a spear stabs, whatever stands under the crosshair, and never digs. */
    private static void takeClicks() {
        Minecraft game = Minecraft.getMinecraft();
        if (game.player == null || game.currentScreen != null || !(game.player.getHeldItemMainhand().getItem() instanceof SpearItem)) {
            return;
        }
        KeyBinding attack = game.gameSettings.keyBindAttack;
        while (attack.isPressed()) {
            stab(game.player);
        }
        KeyBinding.setKeyBindState(attack.getKeyCode(), false);
    }

    @SubscribeEvent
    public static void onMouse(InputEvent.MouseInputEvent event) {
        takeClicks();
    }

    @SubscribeEvent
    public static void onKey(InputEvent.KeyInputEvent event) {
        takeClicks();
    }

    private static boolean isCharging(EntityPlayer player) {
        return player.isHandActive() && player.getActiveItemStack().getItem() instanceof SpearItem;
    }

    /** A lowered spear does not slow its bearer, who can also sprint. */
    @SubscribeEvent
    public static void onInput(InputUpdateEvent event) {
        EntityPlayer player = event.getEntityPlayer();
        if (isCharging(player) && !player.isRiding()) {
            if (event.getMovementInput().moveForward >= 0.8F && Minecraft.getMinecraft().gameSettings.keyBindSprint.isKeyDown() && !player.isSprinting()
                    && (player.getFoodStats().getFoodLevel() > 6 || player.capabilities.allowFlying) && !player.isPotionActive(MobEffects.BLINDNESS)) {
                player.setSprinting(true);
            }
            event.getMovementInput().moveForward *= 5.0F;
            event.getMovementInput().moveStrafe *= 5.0F;
        }
    }

    // ---- the picture ----

    @SubscribeEvent
    public static void onDraw(RenderLivingEvent.Pre<EntityLivingBase> event) {
        EntityLivingBase entity = event.getEntity();
        if (event.getRenderer().getMainModel() instanceof ModelBiped model
                && (entity.getHeldItemMainhand().getItem() instanceof SpearItem || entity.getHeldItemOffhand().getItem() instanceof SpearItem)) {
            SpearLimb.install(model);
            List<LayerRenderer<?>> layers = ReflectionHelper.getPrivateValue(RenderLivingBase.class, event.getRenderer(), "layerRenderers", "field_177097_h");
            for (LayerRenderer<?> layer : layers) {
                if (layer instanceof LayerArmorBase<?> armor) {
                    Object legs = ReflectionHelper.getPrivateValue(LayerArmorBase.class, armor, "modelLeggings", "field_177189_c");
                    Object rest = ReflectionHelper.getPrivateValue(LayerArmorBase.class, armor, "modelArmor", "field_177186_d");
                    if (legs instanceof ModelBiped first && rest instanceof ModelBiped second) {
                        SpearLimb.install(first);
                        SpearLimb.install(second);
                    }
                }
            }
            drawn = entity;
            SpearLimb.begin(entity);
        }
    }

    @SubscribeEvent
    public static void onDrawn(RenderLivingEvent.Post<EntityLivingBase> event) {
        drawn = null;
        SpearLimb.end();
    }

    /** The spear itself moves in the hand. */
    static void moveItem(EnumHandSide side) {
        EntityLivingBase entity = drawn;
        if (entity == null || !(itemOn(entity, side).getItem() instanceof SpearItem spear)) {
            return;
        }
        float attack = attack(entity);
        if (attack > 0.0F && entity.getPrimaryHand() == side) {
            SpearAnimation.moveStabbingItem(attack);
        }
        if (isCharging(entity, side)) {
            SpearAnimation.moveChargingItem(entity, spear, side, attack);
        }
    }

    @SubscribeEvent
    public static void onHand(RenderSpecificHandEvent event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof SpearItem)) {
            return;
        }
        event.setCanceled(true);
        EntityPlayerSP player = Minecraft.getMinecraft().player;
        boolean main = event.getHand() == EnumHand.MAIN_HAND;
        EnumHandSide arm = main ? player.getPrimaryHand() : player.getPrimaryHand().opposite();
        boolean right = arm == EnumHandSide.RIGHT;
        boolean charging = isCharging(player, arm);
        // The game lowers every item after a blow. A spear stays up.
        float down = main ? Math.min(event.getEquipProgress(), 1.0F - swapScale(player)) : event.getEquipProgress();
        GlStateManager.pushMatrix();
        GlStateManager.translate(right ? 0.56F : -0.56F, charging ? -0.52F : -0.52F - down * 0.6F, -0.72F);
        if (charging) {
            SpearAnimation.charge(player, stack, arm);
        } else {
            SpearAnimation.stab(arm, main ? attack(player) : 0.0F);
        }
        Minecraft.getMinecraft().getItemRenderer().renderItemSide(player, stack, right ? ItemCameraTransforms.TransformType.FIRST_PERSON_RIGHT_HAND
                : ItemCameraTransforms.TransformType.FIRST_PERSON_LEFT_HAND, !right);
        GlStateManager.popMatrix();
    }

    // ---- time ----

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        EntityPlayerSP player = Minecraft.getMinecraft().player;
        if (event.phase == TickEvent.Phase.START && player != null) {
            Item now = player.getHeldItemMainhand().getItem();
            heldTicks = now == held ? heldTicks + 1 : 0;
            held = now;
        }
    }
}
