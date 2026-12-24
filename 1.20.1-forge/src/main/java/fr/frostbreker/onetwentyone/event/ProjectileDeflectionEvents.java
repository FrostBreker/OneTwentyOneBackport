package fr.frostbreker.onetwentyone.event;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.entity.AbstractWindCharge;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.init.ModTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.WeakHashMap;

/** Projectiles, except wind charges, bounce off the entities of the tag {@code deflects_projectiles}. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class ProjectileDeflectionEvents {
    /** The entity that sent a projectile back last: it does not meet that projectile again. */
    private static final Map<Projectile, Entity> DEFLECTED_BY = new WeakHashMap<>();

    private ProjectileDeflectionEvents() {
    }

    @SubscribeEvent
    public static void onImpact(ProjectileImpactEvent event) {
        Projectile projectile = event.getProjectile();
        if (projectile instanceof AbstractWindCharge || !(event.getRayTraceResult() instanceof EntityHitResult hit)
                || !hit.getEntity().getType().is(ModTags.DEFLECTS_PROJECTILES)) {
            return;
        }
        event.setCanceled(true);
        Entity breeze = hit.getEntity();
        if (projectile.level().isClientSide || DEFLECTED_BY.put(projectile, breeze) == breeze) {
            return;
        }
        breeze.level().playSound(null, breeze, ModSounds.BREEZE_DEFLECT.get(), breeze.getSoundSource(), 1.0F, 1.0F);
        float turn = 170.0F + projectile.level().random.nextFloat() * 20.0F;
        projectile.setDeltaMovement(projectile.getDeltaMovement().scale(-0.5D));
        projectile.setYRot(projectile.getYRot() + turn);
        projectile.yRotO += turn;
        projectile.hasImpulse = true;
        projectile.hurtMarked = true;
    }
}
