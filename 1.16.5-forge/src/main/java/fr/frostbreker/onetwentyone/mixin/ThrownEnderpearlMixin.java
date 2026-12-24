package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.rule.WorldRules;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.item.EnderPearlEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.projectile.ProjectileItemEntity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.server.TicketType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Comparator;

/** Since 1.21.2 a pearl keeps the chunks on its way loaded, and it may outlive its thrower. */
@Mixin(EnderPearlEntity.class)
public abstract class ThrownEnderpearlMixin extends ProjectileItemEntity {
    @Unique
    private static final int ONETWENTYONE_TICKET_TIME = 40;
    @Unique
    private static final TicketType<ChunkPos> ONETWENTYONE_TICKET = TicketType.create("onetwentyone_ender_pearl", Comparator.comparingLong(ChunkPos::toLong), ONETWENTYONE_TICKET_TIME);

    private ThrownEnderpearlMixin(EntityType<? extends ProjectileItemEntity> type, World level) {
        super(type, level);
    }

    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;isAlive()Z"))
    private boolean onetwentyone$outliveOwner(Entity owner) {
        return owner.isAlive() || !WorldRules.allows(this.level, WorldRules.PEARLS_VANISH_ON_DEATH);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void onetwentyone$loadChunks(CallbackInfo info) {
        if (this.level instanceof ServerWorld server && this.isAlive() && this.getOwner() instanceof ServerPlayerEntity) {
            ChunkPos here = new ChunkPos(this.blockPosition());
            server.getChunkSource().addRegionTicket(ONETWENTYONE_TICKET, here, 2, here);
        }
    }

    @Inject(method = "onHit", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;teleportTo(DDD)V", shift = At.Shift.AFTER))
    private void onetwentyone$sound(RayTraceResult hit, CallbackInfo info) {
        this.level.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.PLAYER_TELEPORT.get(), SoundCategory.PLAYERS, 1.0F, 1.0F);
    }
}
