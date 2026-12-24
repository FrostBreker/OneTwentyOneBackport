package fr.frostbreker.onetwentyone.client.particle;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.init.ModParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.BreakingParticle;
import net.minecraft.client.particle.SpellParticle;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particles.ItemParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ParticleFactoryRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientParticles {
    private ClientParticles() {
    }

    @SubscribeEvent
    public static void onRegisterProviders(ParticleFactoryRegisterEvent event) {
        Minecraft.getInstance().particleEngine.register(ModParticles.GUST.get(), sprites -> (type, level, x, y, z, xd, yd, zd) -> new GustParticle(level, x, y, z, sprites, 1.0F));
        Minecraft.getInstance().particleEngine.register(ModParticles.SMALL_GUST.get(), sprites -> (type, level, x, y, z, xd, yd, zd) -> new GustParticle(level, x, y, z, sprites, 0.15F));
        Minecraft.getInstance().particleEngine.register(ModParticles.GUST_EMITTER_LARGE.get(), (type, level, x, y, z, xd, yd, zd) -> new GustParticle.Emitter(level, x, y, z, 3.0D, 7, 0));
        Minecraft.getInstance().particleEngine.register(ModParticles.GUST_EMITTER_SMALL.get(), (type, level, x, y, z, xd, yd, zd) -> new GustParticle.Emitter(level, x, y, z, 1.0D, 3, 2));
        Minecraft.getInstance().particleEngine.register(ModParticles.INFESTED.get(), SpellParticle.Factory::new);
        Minecraft.getInstance().particleEngine.register(ModParticles.RAID_OMEN.get(), SpellParticle.Factory::new);
        Minecraft.getInstance().particleEngine.register(ModParticles.TRIAL_OMEN.get(), SpellParticle.Factory::new);
        Minecraft.getInstance().particleEngine.register(ModParticles.ITEM_COBWEB.get(), (type, level, x, y, z, xd, yd, zd) -> new BreakingParticle.Factory()
                .createParticle(new ItemParticleData(ParticleTypes.ITEM, new ItemStack(Items.COBWEB)), level, x, y, z, 0.0D, 0.0D, 0.0D));
        Minecraft.getInstance().particleEngine.register(ModParticles.WHITE_SMOKE.get(), sprites -> (type, level, x, y, z, xd, yd, zd) -> PlumeParticle.whiteSmoke(level, x, y, z, xd, yd, zd, sprites));
        Minecraft.getInstance().particleEngine.register(ModParticles.DUST_PLUME.get(), sprites -> (type, level, x, y, z, xd, yd, zd) -> PlumeParticle.dust(level, x, y, z, xd, yd, zd, sprites));
        Minecraft.getInstance().particleEngine.register(ModParticles.TRIAL_SPAWNER_DETECTION.get(), sprites -> (type, level, x, y, z, xd, yd, zd) ->
                new TrialSpawnerDetectionParticle(level, x, y, z, xd, yd, zd, 1.5F, sprites));
        Minecraft.getInstance().particleEngine.register(ModParticles.TRIAL_SPAWNER_DETECTION_OMINOUS.get(), sprites -> (type, level, x, y, z, xd, yd, zd) ->
                new TrialSpawnerDetectionParticle(level, x, y, z, xd, yd, zd, 1.5F, sprites));
        Minecraft.getInstance().particleEngine.register(ModParticles.VAULT_CONNECTION.get(), sprites -> (type, level, x, y, z, xd, yd, zd) ->
                new TowardsPositionParticle(level, x, y, z, xd, yd, zd, sprites, true));
        Minecraft.getInstance().particleEngine.register(ModParticles.OMINOUS_SPAWNING.get(), sprites -> (type, level, x, y, z, xd, yd, zd) ->
                new TowardsPositionParticle(level, x, y, z, xd, yd, zd, sprites, false));
        Minecraft.getInstance().particleEngine.register(ModParticles.DUST_PILLAR.get(), (type, level, x, y, z, xd, yd, zd) -> BlockDustParticle.create(type, level, x, y, z,
                level.random.nextGaussian() / 30.0D, yd + level.random.nextGaussian() / 2.0D, level.random.nextGaussian() / 30.0D, level.random.nextInt(20) + 20));
    }
}
