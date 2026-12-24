package fr.frostbreker.onetwentyone.locator;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.mixin.BooleanRuleInvoker;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.AbstractSkullBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attribute;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.Effects;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.GameRules;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/** The bar of 1.21.6 that shows where the other players are. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class LocatorBar {
    public static final String FEATURE = "onetwentyone:locator_bar";
    public static final GameRules.RuleKey<GameRules.BooleanValue> RULE = GameRules.register("locatorBar", GameRules.Category.PLAYER, BooleanRuleInvoker.create(true));
    private static final double MAX_RANGE = 6.0E7D;
    private static final double REALLY_FAR = 332.0D;
    private static final String ICON_TAG = "locator_bar_icon";
    private static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(ForgeRegistries.ATTRIBUTES, OneTwentyOneMod.MOD_ID);
    public static final RegistryObject<Attribute> TRANSMIT_RANGE = attribute("waypoint_transmit_range");
    public static final RegistryObject<Attribute> RECEIVE_RANGE = attribute("waypoint_receive_range");
    private static final Map<ServerPlayerEntity, List<Waypoint>> SENT = new WeakHashMap<>();

    private LocatorBar() {
    }

    private static RegistryObject<Attribute> attribute(String name) {
        return ATTRIBUTES.register(name, () -> new RangedAttribute("attribute.name." + name, 0.0D, 0.0D, MAX_RANGE).setSyncable(false));
    }

    public static void register(IEventBus modEventBus) {
        ATTRIBUTES.register(modEventBus);
        modEventBus.addListener((EntityAttributeModificationEvent event) -> {
            for (EntityType<? extends LivingEntity> type : event.getTypes()) {
                event.add(type, TRANSMIT_RANGE.get(), type == EntityType.PLAYER ? MAX_RANGE : 0.0D);
            }
            event.add(EntityType.PLAYER, RECEIVE_RANGE.get(), MAX_RANGE);
        });
    }

    // ---- who sees whom ----

    public static List<LivingEntity> transmitters(ServerWorld level) {
        List<LivingEntity> found = new ArrayList<>();
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof LivingEntity living && living.getAttributes().hasAttribute(TRANSMIT_RANGE.get()) && living.getAttributeValue(TRANSMIT_RANGE.get()) > 0.0D) {
                found.add(living);
            }
        }
        return found;
    }

    private static boolean isHidden(LivingEntity source) {
        ItemStack head = source.getItemBySlot(EquipmentSlotType.HEAD);
        return source.isCrouching() || source.hasEffect(Effects.INVISIBILITY) || Later.is(head, Items.CARVED_PUMPKIN)
                || head.getItem() instanceof BlockItem item && item.getBlock() instanceof AbstractSkullBlock;
    }

    private static boolean knows(ServerPlayerEntity receiver, LivingEntity source) {
        if (receiver == source || !source.isAlive() || isHidden(source)) {
            return false;
        }
        if (receiver.isSpectator()) {
            return true;
        }
        return !source.isSpectator() && !source.hasIndirectPassenger(receiver)
                && source.distanceTo(receiver) < Math.min(source.getAttributeValue(TRANSMIT_RANGE.get()), receiver.getAttributeValue(RECEIVE_RANGE.get()));
    }

    private static Waypoint describe(ServerPlayerEntity receiver, LivingEntity source) {
        UUID id = source.getUUID();
        Integer color = getColor(source);
        WaypointStyle style = getStyle(source);
        ChunkPos chunk = new ChunkPos(source.blockPosition());
        int view = receiver.server.getPlayerList().getViewDistance();
        if (chunk.getChessboardDistance(new ChunkPos(receiver.blockPosition())) <= view) {
            return new Waypoint(id, Waypoint.Kind.BLOCK, source.blockPosition().getX(), source.blockPosition().getY(), source.blockPosition().getZ(), 0.0F, color, style);
        }
        if (source.distanceTo(receiver) <= REALLY_FAR) {
            return new Waypoint(id, Waypoint.Kind.CHUNK, chunk.getMinBlockX() + 8, 0, chunk.getMinBlockZ() + 8, 0.0F, color, style);
        }
        double angle = MathHelper.atan2(source.getZ() - receiver.getZ(), source.getX() - receiver.getX()) * Later.RAD_TO_DEG - 90.0D;
        return new Waypoint(id, Waypoint.Kind.DIRECTION, 0, 0, 0, Math.round(angle * 2.0D) / 2.0F, color, style);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.world instanceof ServerWorld level) || level.players().isEmpty()) {
            return;
        }
        boolean on = level.getGameRules().getBoolean(RULE) && BackportCapabilities.isFeatureEnabled(FEATURE);
        List<LivingEntity> sources = on ? transmitters(level) : Collections.emptyList();
        for (ServerPlayerEntity player : level.players()) {
            List<Waypoint> waypoints = new ArrayList<>();
            for (LivingEntity source : sources) {
                if (knows(player, source)) {
                    waypoints.add(describe(player, source));
                }
            }
            if (!waypoints.equals(SENT.getOrDefault(player, Collections.emptyList()))) {
                SENT.put(player, waypoints);
                ModNetwork.sendTo(player, new WaypointPacket(waypoints));
            }
        }
    }

    // ---- color and style ----

    static Integer getColor(LivingEntity source) {
        CompoundNBT icon = source.getPersistentData().getCompound(ICON_TAG);
        if (icon.contains("color")) {
            return icon.getInt("color");
        }
        Integer team = source.getTeam() == null ? null : source.getTeam().getColor().getColor();
        return team != null && team == 0 ? Integer.valueOf(0x303030) : team;
    }

    private static WaypointStyle getStyle(LivingEntity source) {
        String style = source.getPersistentData().getCompound(ICON_TAG).getString("style");
        return style.equals(WaypointStyle.BOWTIE.id()) ? WaypointStyle.BOWTIE : WaypointStyle.DEFAULT;
    }

    static void setColor(LivingEntity source, Integer color) {
        CompoundNBT icon = source.getPersistentData().getCompound(ICON_TAG);
        if (color == null) {
            icon.remove("color");
        } else {
            icon.putInt("color", color);
        }
        source.getPersistentData().put(ICON_TAG, icon);
    }

    static void setStyle(LivingEntity source, WaypointStyle style) {
        CompoundNBT icon = source.getPersistentData().getCompound(ICON_TAG);
        icon.putString("style", style.id());
        source.getPersistentData().put(ICON_TAG, icon);
    }

    /** The icon outlives its player. */
    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        CompoundNBT old = event.getOriginal().getPersistentData();
        if (old.contains(ICON_TAG)) {
            event.getEntity().getPersistentData().put(ICON_TAG, old.getCompound(ICON_TAG).copy());
        }
    }

    /** The client forgets its waypoints when it changes of world. */
    @SubscribeEvent
    public static void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayerEntity player) {
            SENT.remove(player);
        }
    }
}
