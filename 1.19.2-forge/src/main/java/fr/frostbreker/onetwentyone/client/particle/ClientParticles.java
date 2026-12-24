package fr.frostbreker.onetwentyone.client.particle;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.init.ModParticles;
import net.minecraft.client.particle.BreakingItemParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpellParticle;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientParticles {
    private ClientParticles() {
    }

    @SubscribeEvent
    public static void onRegisterProviders(RegisterParticleProvidersEvent event) {
        event.register(ModParticles.GUST.get(), sprites -> (type, level, x, y, z, xd, yd, zd) -> new GustParticle(level, x, y, z, sprites, 1.0F));
        event.register(ModParticles.SMALL_GUST.get(), sprites -> (type, level, x, y, z, xd, yd, zd) -> new GustParticle(level, x, y, z, sprites, 0.15F));
        event.register(ModParticles.GUST_EMITTER_LARGE.get(), (type, level, x, y, z, xd, yd, zd) -> new GustParticle.Emitter(level, x, y, z, 3.0D, 7, 0));
        event.register(ModParticles.GUST_EMITTER_SMALL.get(), (type, level, x, y, z, xd, yd, zd) -> new GustParticle.Emitter(level, x, y, z, 1.0D, 3, 2));
        event.register(ModParticles.INFESTED.get(), SpellParticle.Provider::new);
        event.register(ModParticles.RAID_OMEN.get(), SpellParticle.Provider::new);
        event.register(ModParticles.TRIAL_OMEN.get(), SpellParticle.Provider::new);
        event.register(ModParticles.ITEM_COBWEB.get(), (type, level, x, y, z, xd, yd, zd) -> new BreakingItemParticle.Provider()
                .createParticle(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.COBWEB)), level, x, y, z, 0.0D, 0.0D, 0.0D));
        event.register(ModParticles.WHITE_SMOKE.get(), sprites -> (type, level, x, y, z, xd, yd, zd) -> PlumeParticle.whiteSmoke(level, x, y, z, xd, yd, zd, sprites));
        event.register(ModParticles.DUST_PLUME.get(), sprites -> (type, level, x, y, z, xd, yd, zd) -> PlumeParticle.dust(level, x, y, z, xd, yd, zd, sprites));
        event.register(ModParticles.TRIAL_SPAWNER_DETECTION.get(), sprites -> (type, level, x, y, z, xd, yd, zd) ->
                new TrialSpawnerDetectionParticle(level, x, y, z, xd, yd, zd, 1.5F, sprites));
        event.register(ModParticles.TRIAL_SPAWNER_DETECTION_OMINOUS.get(), sprites -> (type, level, x, y, z, xd, yd, zd) ->
                new TrialSpawnerDetectionParticle(level, x, y, z, xd, yd, zd, 1.5F, sprites));
        event.register(ModParticles.VAULT_CONNECTION.get(), sprites -> (type, level, x, y, z, xd, yd, zd) ->
                new TowardsPositionParticle(level, x, y, z, xd, yd, zd, sprites, true));
        event.register(ModParticles.OMINOUS_SPAWNING.get(), sprites -> (type, level, x, y, z, xd, yd, zd) ->
                new TowardsPositionParticle(level, x, y, z, xd, yd, zd, sprites, false));
        event.register(ModParticles.DUST_PILLAR.get(), (type, level, x, y, z, xd, yd, zd) -> {
            Particle particle = new TerrainParticle.Provider().createParticle(type, level, x, y, z, xd, yd, zd);
            if (particle != null) {
                particle.setParticleSpeed(level.random.nextGaussian() / 30.0D, yd + level.random.nextGaussian() / 2.0D, level.random.nextGaussian() / 30.0D);
                particle.setLifetime(level.random.nextInt(20) + 20);
            }
            return particle;
        });
    }
}
