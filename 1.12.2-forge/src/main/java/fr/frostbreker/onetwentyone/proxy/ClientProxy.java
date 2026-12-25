package fr.frostbreker.onetwentyone.proxy;

import fr.frostbreker.onetwentyone.block.entity.TrialSpawnerBlockEntity;
import fr.frostbreker.onetwentyone.block.entity.VaultBlockEntity;
import fr.frostbreker.onetwentyone.client.BlockModels;
import fr.frostbreker.onetwentyone.client.ClientEvents;
import fr.frostbreker.onetwentyone.client.particle.ParticleSprites;
import fr.frostbreker.onetwentyone.client.renderer.ArmadilloRenderer;
import fr.frostbreker.onetwentyone.client.renderer.BatRenderer;
import fr.frostbreker.onetwentyone.client.renderer.BoggedRenderer;
import fr.frostbreker.onetwentyone.client.renderer.BreezeRenderer;
import fr.frostbreker.onetwentyone.client.renderer.ModPaintingRenderer;
import fr.frostbreker.onetwentyone.client.renderer.OminousItemSpawnerRenderer;
import fr.frostbreker.onetwentyone.client.renderer.TrialSpawnerRenderer;
import fr.frostbreker.onetwentyone.client.renderer.VaultRenderer;
import fr.frostbreker.onetwentyone.client.renderer.WindChargeRenderer;
import fr.frostbreker.onetwentyone.client.screen.CrafterScreen;
import fr.frostbreker.onetwentyone.common.compat.ParticleType;
import fr.frostbreker.onetwentyone.copper.client.CopperClient;
import fr.frostbreker.onetwentyone.entity.ArmadilloEntity;
import fr.frostbreker.onetwentyone.entity.BoggedEntity;
import fr.frostbreker.onetwentyone.entity.BreezeEntity;
import fr.frostbreker.onetwentyone.entity.BreezeWindCharge;
import fr.frostbreker.onetwentyone.entity.OminousItemSpawner;
import fr.frostbreker.onetwentyone.entity.WindCharge;
import fr.frostbreker.onetwentyone.garden.client.GardenClient;
import fr.frostbreker.onetwentyone.ghast.client.GhastClient;
import fr.frostbreker.onetwentyone.mannequin.Mannequin;
import fr.frostbreker.onetwentyone.mannequin.client.MannequinRenderer;
import fr.frostbreker.onetwentyone.map.client.MarkRenderer;
import fr.frostbreker.onetwentyone.menu.CrafterMenu;
import fr.frostbreker.onetwentyone.mounts.client.MountsClient;
import fr.frostbreker.onetwentyone.mounts.client.NautilusScreen;
import fr.frostbreker.onetwentyone.mounts.nautilus.NautilusMenu;
import fr.frostbreker.onetwentyone.spring.client.SpringClient;
import fr.frostbreker.onetwentyone.water.WaterLife;
import fr.frostbreker.onetwentyone.wolf.client.WolfCoatRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityPainting;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

@SideOnly(Side.CLIENT)
public class ClientProxy extends CommonProxy {
    private static final double PARTICLE_DISTANCE = 64.0D;

    @Override
    public void preInit() {
        MinecraftForge.EVENT_BUS.register(BlockModels.class);
        MinecraftForge.EVENT_BUS.register(ClientEvents.class);
        RenderingRegistry.registerEntityRenderingHandler(WindCharge.class, WindChargeRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(BreezeWindCharge.class, WindChargeRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(OminousItemSpawner.class, OminousItemSpawnerRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(BreezeEntity.class, BreezeRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(BoggedEntity.class, BoggedRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ArmadilloEntity.class, ArmadilloRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(Mannequin.class, MannequinRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityBat.class, BatRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityPainting.class, ModPaintingRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityWolf.class, WolfCoatRenderer::new);
        GardenClient.preInit();
        SpringClient.preInit();
        GhastClient.preInit();
        CopperClient.preInit();
        MountsClient.preInit();
    }

    @Override
    public void init() {
        ClientRegistry.bindTileEntitySpecialRenderer(VaultBlockEntity.class, new VaultRenderer());
        ClientRegistry.bindTileEntitySpecialRenderer(TrialSpawnerBlockEntity.class, new TrialSpawnerRenderer());
        CopperClient.init();
        SpringClient.init();
        MarkRenderer.install();
    }

    @Override
    public void spawnParticle(ParticleType type, double x, double y, double z, double dx, double dy, double dz) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.world == null) {
            return;
        }
        if (type.vanilla != null) {
            minecraft.world.spawnParticle(type.vanilla, x, y, z, dx, dy, dz, type.intArgs());
            return;
        }
        Entity camera = minecraft.getRenderViewEntity();
        if (camera == null || camera.getDistanceSq(x, y, z) > PARTICLE_DISTANCE * PARTICLE_DISTANCE) {
            return;
        }
        Particle particle = ParticleSprites.create(type, minecraft.world, x, y, z, dx, dy, dz);
        if (particle != null) {
            minecraft.effectRenderer.addEffect(particle);
        }
    }

    @Override
    public void runOnClient(Runnable task) {
        Minecraft.getMinecraft().addScheduledTask(task);
    }

    @Override
    public void setEntityValue(int id, String key, int value) {
        World level = Minecraft.getMinecraft().world;
        if (key.equals(WaterLife.YOUNG) && level != null && level.getEntityByID(id) instanceof EntitySquid squid) {
            WaterLife.setAge(squid, -value);
        }
    }

    @Override
    public boolean isLocalPlayer(Entity entity) {
        return entity == Minecraft.getMinecraft().player;
    }

    @Nullable
    @Override
    public Object screen(Object menu, EntityPlayer player) {
        if (menu instanceof CrafterMenu crafter) {
            return new CrafterScreen(crafter, player.inventory);
        }
        return menu instanceof NautilusMenu nautilus ? new NautilusScreen(nautilus, player.inventory) : null;
    }
}
