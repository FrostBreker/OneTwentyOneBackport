package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.leash.BoatLeash;
import fr.frostbreker.onetwentyone.leash.LeashedBoat;
import fr.frostbreker.onetwentyone.leash.Leashes;
import fr.frostbreker.onetwentyone.network.BoatLeashPacket;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

/** Boats can be leashed. */
@Mixin(Boat.class)
public abstract class BoatMixin extends Entity implements LeashedBoat {
    @Unique
    private static final int ONETWENTYONE_WAIT = 100;
    @Unique
    private Entity onetwentyone$holder;
    @Unique
    private CompoundTag onetwentyone$savedHolder;
    @Unique
    private int onetwentyone$holderId = BoatLeashPacket.NOBODY;
    @Unique
    private double onetwentyone$spin;

    private BoatMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Nullable
    @Override
    public Entity onetwentyone$getHolder() {
        if (this.onetwentyone$holder == null && this.onetwentyone$holderId != BoatLeashPacket.NOBODY) {
            this.onetwentyone$holder = this.level().getEntity(this.onetwentyone$holderId);
        }
        return this.onetwentyone$holder;
    }

    @Override
    public void onetwentyone$setHolderId(int holder) {
        this.onetwentyone$holder = null;
        this.onetwentyone$holderId = holder;
    }

    @Override
    public void onetwentyone$tieTo(Entity holder) {
        Entity before = this.onetwentyone$holder;
        this.onetwentyone$holder = holder;
        this.onetwentyone$savedHolder = null;
        this.onetwentyone$sync(holder.getId());
        if (before != holder) {
            Leashes.released(before);
        }
        if (this.isPassenger()) {
            this.stopRiding();
        }
    }

    @Override
    public void onetwentyone$untie(boolean dropLead) {
        Entity before = this.onetwentyone$holder;
        if (before != null) {
            this.onetwentyone$holder = null;
            this.onetwentyone$sync(BoatLeashPacket.NOBODY);
            if (dropLead) {
                this.spawnAtLocation(Items.LEAD);
            }
            Leashes.released(before);
        }
    }

    @Unique
    private void onetwentyone$sync(int holder) {
        if (!this.level().isClientSide) {
            ModNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> this), new BoatLeashPacket(this.getId(), holder));
        }
    }

    @Override
    public boolean onetwentyone$canBeTied(Player player) {
        return true;
    }

    @Override
    public double onetwentyone$getSpin() {
        return this.onetwentyone$spin;
    }

    @Override
    public void onetwentyone$setSpin(double spin) {
        this.onetwentyone$spin = spin;
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void onetwentyone$tickLeash(CallbackInfo info) {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        if (this.onetwentyone$savedHolder != null) {
            Entity holder = BoatLeash.find(level, this.onetwentyone$savedHolder);
            if (holder != null) {
                this.onetwentyone$tieTo(holder);
            } else if (this.tickCount > ONETWENTYONE_WAIT) {
                this.spawnAtLocation(Items.LEAD);
                this.onetwentyone$savedHolder = null;
            }
        }
        if (this.onetwentyone$holder != null) {
            if (!this.isAlive() || !this.onetwentyone$holder.isAlive()) {
                this.onetwentyone$untie(true);
            } else {
                Leashes.tick(this);
            }
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void onetwentyone$save(CompoundTag tag, CallbackInfo info) {
        if (this.onetwentyone$holder != null) {
            tag.put("Leash", BoatLeash.save(this.onetwentyone$holder));
        } else if (this.onetwentyone$savedHolder != null) {
            tag.put("Leash", this.onetwentyone$savedHolder.copy());
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void onetwentyone$load(CompoundTag tag, CallbackInfo info) {
        if (tag.contains("Leash", Tag.TAG_COMPOUND)) {
            this.onetwentyone$savedHolder = tag.getCompound("Leash");
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!this.level().isClientSide && reason.shouldDestroy()) {
            this.onetwentyone$untie(true);
        }
        super.remove(reason);
    }
}
