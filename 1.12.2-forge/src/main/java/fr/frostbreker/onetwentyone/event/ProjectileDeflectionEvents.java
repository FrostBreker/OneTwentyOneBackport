package fr.frostbreker.onetwentyone.event;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.entity.AbstractWindCharge;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.init.ModTags;
import net.minecraft.entity.Entity;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Map;
import java.util.WeakHashMap;

/** Projectiles, except wind charges, bounce off the entities of the tag {@code deflects_projectiles}. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class ProjectileDeflectionEvents {
    /** The entity that sent a projectile back last: it does not meet that projectile again. */
    private static final Map<Entity, Entity> DEFLECTED_BY = new WeakHashMap<>();

    private ProjectileDeflectionEvents() {
    }

    @SubscribeEvent
    public static void onImpact(ProjectileImpactEvent event) {
        if (event.getEntity() instanceof AbstractWindCharge || event.getRayTraceResult() == null || event.getRayTraceResult().entityHit == null
                || !C.is(event.getRayTraceResult().entityHit, ModTags.DEFLECTS_PROJECTILES)) {
            return;
        }
        event.setCanceled(true);
        Entity projectile = event.getEntity();
        Entity breeze = event.getRayTraceResult().entityHit;
        if (projectile.world.isRemote || DEFLECTED_BY.put(projectile, breeze) == breeze) {
            return;
        }
        breeze.world.playSound(null, breeze.posX, breeze.posY, breeze.posZ, ModSounds.BREEZE_DEFLECT.get(), breeze.getSoundCategory(), 1.0F, 1.0F);
        float turn = 170.0F + projectile.world.rand.nextFloat() * 20.0F;
        C.setDeltaMovement(projectile, C.getDeltaMovement(projectile).scale(-0.5D));
        projectile.rotationYaw = projectile.rotationYaw + turn;
        projectile.prevRotationYaw += turn;
        projectile.isAirBorne = true;
        projectile.velocityChanged = true;
    }
}
