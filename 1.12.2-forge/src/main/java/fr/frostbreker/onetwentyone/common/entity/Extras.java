package fr.frostbreker.onetwentyone.common.entity;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.leash.BoatLeash;
import fr.frostbreker.onetwentyone.network.BoatLeashPacket;
import fr.frostbreker.onetwentyone.spring.Climate;
import fr.frostbreker.onetwentyone.wolf.WolfVariant;
import fr.frostbreker.onetwentyone.wolf.WolfVoice;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import javax.annotation.Nullable;

/** What the later versions know about an animal or a boat and this one does not. Saved with the entity. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class Extras implements ICapabilitySerializable<NBTTagCompound> {
    @CapabilityInject(Extras.class)
    private static Capability<Extras> capability;
    private static final ResourceLocation KEY = OneTwentyOneMod.id("extras");

    private final Entity owner;
    /** The coat of a wolf, or null as long as nobody chose one. */
    public @Nullable WolfVariant coat;
    /** The voice of a wolf, or null as long as nobody chose one. */
    public @Nullable WolfVoice voice;
    public ItemStack wolfArmor = ItemStack.EMPTY;
    /** Not saved: a wolf that somebody tamed right now gets its new health. */
    public boolean isJustTamed;
    /** The look of a farm animal, or null as long as nobody chose one. */
    public @Nullable Climate climate;
    /** The game made this animal by itself, and it has not lived yet. */
    public boolean isFresh;
    /** The time that a young squid still needs to grow up, as a negative number. The client only knows 0 and -1. */
    public int waterAge;
    /** How fast the leash turns the entity, in degrees per tick. */
    public double leashSpin;
    /** Where the mob was one tick ago, and the way that it made since. */
    public @Nullable Vec3d lastPlace;
    public Vec3d speed = Vec3d.ZERO;
    /** The holder of the leash, as it was saved. */
    public @Nullable NBTTagCompound savedHolder;
    /** Who holds the leash of a boat. */
    private @Nullable Entity boatHolder;
    private int boatHolderId = BoatLeashPacket.NOBODY;

    private Extras(Entity owner) {
        this.owner = owner;
    }

    public static void register() {
        CapabilityManager.INSTANCE.register(Extras.class, new Capability.IStorage<Extras>() {
            @Override
            public @Nullable NBTBase writeNBT(Capability<Extras> type, Extras instance, EnumFacing side) {
                return instance.serializeNBT();
            }

            @Override
            public void readNBT(Capability<Extras> type, Extras instance, EnumFacing side, NBTBase tag) {
                instance.deserializeNBT((NBTTagCompound) tag);
            }
        }, () -> {
            throw new UnsupportedOperationException("The extras need their entity");
        });
    }

    @SubscribeEvent
    public static void onAttach(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof EntityLiving || event.getObject() instanceof EntityBoat) {
            event.addCapability(KEY, new Extras(event.getObject()));
        }
    }

    /** The extras of a mob or a boat. */
    public static Extras of(Entity entity) {
        return entity.getCapability(capability, null);
    }

    @Override
    public boolean hasCapability(Capability<?> asked, @Nullable EnumFacing side) {
        return asked == capability;
    }

    @Override
    public <T> @Nullable T getCapability(Capability<T> asked, @Nullable EnumFacing side) {
        return asked == capability ? capability.cast(this) : null;
    }

    public @Nullable Entity getBoatHolder() {
        if (this.boatHolder == null && this.boatHolderId != BoatLeashPacket.NOBODY) {
            this.boatHolder = this.owner.world.getEntityByID(this.boatHolderId);
        }
        return this.boatHolder;
    }

    public void setBoatHolder(@Nullable Entity holder) {
        this.boatHolder = holder;
        this.boatHolderId = BoatLeashPacket.NOBODY;
    }

    /** The client side of a boat with a leash. */
    public void setHolderId(int holder) {
        this.boatHolder = null;
        this.boatHolderId = holder;
    }

    @Override
    public NBTTagCompound serializeNBT() {
        NBTTagCompound tag = new NBTTagCompound();
        if (this.coat != null) {
            tag.setString("variant", "minecraft:" + this.coat.id());
        }
        if (this.voice != null) {
            tag.setString("sound_variant", "minecraft:" + this.voice.id());
        }
        if (!this.wolfArmor.isEmpty()) {
            tag.setTag("body_armor_item", this.wolfArmor.writeToNBT(new NBTTagCompound()));
        }
        if (this.climate != null) {
            tag.setString("climate", "minecraft:" + this.climate.id());
        }
        if (this.isFresh) {
            tag.setBoolean("fresh", true);
        }
        if (this.waterAge < 0) {
            tag.setInteger("Age", this.waterAge);
        }
        Entity holder = this.owner instanceof EntityLiving mob ? mob.getLeashHolder() : this.boatHolder;
        if (holder != null && (holder instanceof EntityBoat || this.owner instanceof EntityBoat)) {
            tag.setTag("Leash", BoatLeash.save(holder));
        } else if (this.savedHolder != null) {
            tag.setTag("Leash", this.savedHolder.copy());
        }
        return tag;
    }

    @Override
    public void deserializeNBT(NBTTagCompound tag) {
        this.coat = tag.hasKey("variant") ? WolfVariant.byName(tag.getString("variant")) : null;
        this.voice = tag.hasKey("sound_variant") ? WolfVoice.byName(tag.getString("sound_variant")) : null;
        this.wolfArmor = new ItemStack(tag.getCompoundTag("body_armor_item"));
        this.climate = tag.hasKey("climate") ? Climate.byName(tag.getString("climate")) : null;
        this.isFresh = tag.getBoolean("fresh");
        this.waterAge = Math.min(0, tag.getInteger("Age"));
        this.savedHolder = tag.hasKey("Leash", Constants.NBT.TAG_COMPOUND) ? tag.getCompoundTag("Leash") : null;
    }
}
