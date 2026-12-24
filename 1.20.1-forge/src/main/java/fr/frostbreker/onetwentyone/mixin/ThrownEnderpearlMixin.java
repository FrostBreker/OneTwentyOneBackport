package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.rule.WorldRules;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Comparator;

/** Since 1.21.2 a pearl keeps the chunks on its way loaded, and it may outlive its thrower. */
@Mixin(ThrownEnderpearl.class)
public abstract class ThrownEnderpearlMixin extends ThrowableItemProjectile {
    @Unique
    private static final int ONETWENTYONE_TICKET_TIME = 40;
    @Unique
    private static final TicketType<ChunkPos> ONETWENTYONE_TICKET = TicketType.create("onetwentyone_ender_pearl", Comparator.comparingLong(ChunkPos::toLong), ONETWENTYONE_TICKET_TIME);

    private ThrownEnderpearlMixin(EntityType<? extends ThrowableItemProjectile> type, Level level) {
        super(type, level);
    }

    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;isAlive()Z"))
    private boolean onetwentyone$outliveOwner(Entity owner) {
        return owner.isAlive() || !WorldRules.allows(this.level(), WorldRules.PEARLS_VANISH_ON_DEATH);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void onetwentyone$loadChunks(CallbackInfo info) {
        if (this.level() instanceof ServerLevel server && this.isAlive() && this.getOwner() instanceof ServerPlayer) {
            ChunkPos here = this.chunkPosition();
            server.getChunkSource().addRegionTicket(ONETWENTYONE_TICKET, here, 2, here);
        }
    }

    @Inject(method = "onHit", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;resetFallDistance()V"))
    private void onetwentyone$sound(HitResult hit, CallbackInfo info) {
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.PLAYER_TELEPORT.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
    }
}
