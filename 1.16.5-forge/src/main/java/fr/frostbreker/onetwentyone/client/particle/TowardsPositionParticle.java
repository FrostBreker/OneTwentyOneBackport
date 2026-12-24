package fr.frostbreker.onetwentyone.client.particle;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.particle.IAnimatedSprite;
import net.minecraft.client.particle.IParticleRenderType;
import net.minecraft.client.particle.SpriteTexturedParticle;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;

/** A particle that starts away from its place and flies back to it: the link of a vault to a player and the omen of an item spawner. */
public class TowardsPositionParticle extends SpriteTexturedParticle {
    private final double xStart;
    private final double yStart;
    private final double zStart;
    private final boolean vault;

    public TowardsPositionParticle(ClientWorld level, double x, double y, double z, double dx, double dy, double dz, IAnimatedSprite sprites, boolean vault) {
        super(level, x, y, z);
        this.vault = vault;
        this.xd = dx;
        this.yd = dy;
        this.zd = dz;
        this.xStart = x;
        this.yStart = y;
        this.zStart = z;
        this.x = this.xo = x + dx;
        this.y = this.yo = y + dy;
        this.z = this.zo = z + dz;
        this.quadSize = 0.1F * (this.random.nextFloat() * 0.5F + 0.2F);
        this.hasPhysics = false;
        this.pickSprite(sprites);
        if (vault) {
            float shade = this.random.nextFloat() * 0.6F + 0.4F;
            this.setColor(0.9F * shade, 0.9F * shade, shade);
            this.lifetime = (int) (Math.random() * 10.0D) + 30;
            this.scale(1.5F);
            this.setAlpha(0.0F);
        } else {
            this.lifetime = (int) (Math.random() * 5.0D) + 25;
            this.scale(MathHelper.nextFloat(this.random, 3.0F, 5.0F));
        }
    }

    @Override
    public IParticleRenderType getRenderType() {
        return this.vault ? IParticleRenderType.PARTICLE_SHEET_TRANSLUCENT : IParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    @Override
    public int getLightColor(float partialTick) {
        return 240;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }
        float progress = (float) this.age / this.lifetime;
        float left = 1.0F - progress;
        this.x = this.xStart + this.xd * left;
        this.y = this.yStart + this.yd * left - (this.vault ? progress * progress * progress * progress * 1.2F : 0.0F);
        this.z = this.zStart + this.zd * left;
        if (!this.vault) {
            // From the blue of the omen (0x45AEFE) to white.
            this.setColor(MathHelper.lerp(progress, 0x45 / 255.0F, 1.0F), MathHelper.lerp(progress, 0xAE / 255.0F, 1.0F), MathHelper.lerp(progress, 0xFE / 255.0F, 1.0F));
        }
    }

    @Override
    public void render(IVertexBuilder buffer, ActiveRenderInfo camera, float partialTick) {
        if (this.vault) {
            float progress = MathHelper.clamp((this.age + partialTick) / this.lifetime, 0.0F, 1.0F);
            this.setAlpha((float) MathHelper.clampedLerp(0.0F, 0.6F, (progress - 0.25F) / 0.75F));
        }
        super.render(buffer, camera, partialTick);
    }
}
