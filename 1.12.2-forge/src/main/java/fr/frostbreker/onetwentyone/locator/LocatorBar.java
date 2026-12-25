package fr.frostbreker.onetwentyone.locator;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import javax.annotation.Nullable;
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
    public static final String RULE = "locatorBar";
    private static final double MAX_RANGE = 6.0E7D;
    private static final double REALLY_FAR = 332.0D;
    private static final String ICON_TAG = "locator_bar_icon";
    public static final IAttribute TRANSMIT_RANGE = attribute("waypoint_transmit_range");
    public static final IAttribute RECEIVE_RANGE = attribute("waypoint_receive_range");
    private static final Map<EntityPlayerMP, List<Waypoint>> SENT = new WeakHashMap<>();

    private LocatorBar() {
    }

    private static IAttribute attribute(String name) {
        return new RangedAttribute(null, OneTwentyOneMod.MOD_ID + "." + name, 0.0D, 0.0D, MAX_RANGE);
    }

    /** Everything alive can send, and only the players see. The entity asks for its own attributes a moment later. */
    @SubscribeEvent
    public static void onConstruct(EntityEvent.EntityConstructing event) {
        if (event.getEntity() instanceof EntityLivingBase living) {
            boolean isPlayer = living instanceof EntityPlayer;
            living.getAttributeMap().registerAttribute(TRANSMIT_RANGE).setBaseValue(isPlayer ? MAX_RANGE : 0.0D);
            if (isPlayer) {
                living.getAttributeMap().registerAttribute(RECEIVE_RANGE).setBaseValue(MAX_RANGE);
            }
        }
    }

    private static double range(EntityLivingBase entity, IAttribute attribute) {
        IAttributeInstance range = entity.getEntityAttribute(attribute);
        return range == null ? 0.0D : range.getAttributeValue();
    }

    // ---- who sees whom ----

    public static List<EntityLivingBase> transmitters(WorldServer level) {
        List<EntityLivingBase> found = new ArrayList<>();
        for (Entity entity : level.loadedEntityList) {
            if (entity instanceof EntityLivingBase living && range(living, TRANSMIT_RANGE) > 0.0D) {
                found.add(living);
            }
        }
        return found;
    }

    private static boolean isHidden(EntityLivingBase source) {
        ItemStack head = source.getItemStackFromSlot(EntityEquipmentSlot.HEAD);
        return source.isSneaking() || source.isPotionActive(MobEffects.INVISIBILITY) || Later.is(head, Blocks.PUMPKIN) || Later.is(head, Items.SKULL);
    }

    private static boolean knows(EntityPlayerMP receiver, EntityLivingBase source) {
        if (receiver == source || !source.isEntityAlive() || isHidden(source)) {
            return false;
        }
        if (receiver.isSpectator()) {
            return true;
        }
        return !(source instanceof EntityPlayer player && player.isSpectator()) && !source.isRidingOrBeingRiddenBy(receiver)
                && source.getDistance(receiver) < Math.min(range(source, TRANSMIT_RANGE), range(receiver, RECEIVE_RANGE));
    }

    private static Waypoint describe(EntityPlayerMP receiver, EntityLivingBase source) {
        UUID id = source.getUniqueID();
        Integer color = getColor(source);
        WaypointStyle style = getStyle(source);
        ChunkPos chunk = new ChunkPos(source.getPosition());
        int view = receiver.server.getPlayerList().getViewDistance();
        ChunkPos here = new ChunkPos(receiver.getPosition());
        if (Math.max(Math.abs(chunk.x - here.x), Math.abs(chunk.z - here.z)) <= view) {
            return new Waypoint(id, Waypoint.Kind.BLOCK, source.getPosition().getX(), source.getPosition().getY(), source.getPosition().getZ(), 0.0F, color, style);
        }
        if (source.getDistance(receiver) <= REALLY_FAR) {
            return new Waypoint(id, Waypoint.Kind.CHUNK, chunk.getXStart() + 8, 0, chunk.getZStart() + 8, 0.0F, color, style);
        }
        double angle = MathHelper.atan2(source.posZ - receiver.posZ, source.posX - receiver.posX) * Later.RAD_TO_DEG - 90.0D;
        return new Waypoint(id, Waypoint.Kind.DIRECTION, 0, 0, 0, Math.round(angle * 2.0D) / 2.0F, color, style);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.world instanceof WorldServer level) || C.players(level).isEmpty()) {
            return;
        }
        boolean on = level.getGameRules().getBoolean(RULE) && BackportCapabilities.isFeatureEnabled(FEATURE);
        List<EntityLivingBase> sources = on ? transmitters(level) : Collections.emptyList();
        for (EntityPlayerMP player : C.players(level)) {
            List<Waypoint> waypoints = new ArrayList<>();
            for (EntityLivingBase source : sources) {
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

    static Integer getColor(EntityLivingBase source) {
        NBTTagCompound icon = source.getEntityData().getCompoundTag(ICON_TAG);
        if (icon.hasKey("color")) {
            return icon.getInteger("color");
        }
        Integer team = source.getTeam() == null ? null : colorOf(source.getTeam().getColor());
        return team != null && team == 0 ? Integer.valueOf(0x303030) : team;
    }

    /** The color of a team, null for the kinds of text without a color. */
    @Nullable
    static Integer colorOf(TextFormatting format) {
        int index = format.getColorIndex();
        if (index < 0) {
            return null;
        }
        int bright = (index >> 3 & 1) * 85;
        int red = (index >> 2 & 1) * 170 + bright + (index == 6 ? 85 : 0);
        int green = (index >> 1 & 1) * 170 + bright;
        int blue = (index & 1) * 170 + bright;
        return red << 16 | green << 8 | blue;
    }

    private static WaypointStyle getStyle(EntityLivingBase source) {
        String style = source.getEntityData().getCompoundTag(ICON_TAG).getString("style");
        return style.equals(WaypointStyle.BOWTIE.id()) ? WaypointStyle.BOWTIE : WaypointStyle.DEFAULT;
    }

    static void setColor(EntityLivingBase source, Integer color) {
        NBTTagCompound icon = source.getEntityData().getCompoundTag(ICON_TAG);
        if (color == null) {
            icon.removeTag("color");
        } else {
            icon.setInteger("color", color);
        }
        source.getEntityData().setTag(ICON_TAG, icon);
    }

    static void setStyle(EntityLivingBase source, WaypointStyle style) {
        NBTTagCompound icon = source.getEntityData().getCompoundTag(ICON_TAG);
        icon.setString("style", style.id());
        source.getEntityData().setTag(ICON_TAG, icon);
    }

    /** The icon outlives its player. */
    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        NBTTagCompound old = event.getOriginal().getEntityData();
        if (old.hasKey(ICON_TAG)) {
            event.getEntityPlayer().getEntityData().setTag(ICON_TAG, old.getCompoundTag(ICON_TAG).copy());
        }
    }

    /** The client forgets its waypoints when it changes of world. */
    @SubscribeEvent
    public static void onChangeDimension(net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.player instanceof EntityPlayerMP player) {
            SENT.remove(player);
        }
    }
}
