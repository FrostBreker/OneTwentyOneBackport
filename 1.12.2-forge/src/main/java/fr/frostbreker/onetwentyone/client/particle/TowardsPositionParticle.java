package fr.frostbreker.onetwentyone.client.particle;

import fr.frostbreker.onetwentyone.common.compat.C;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** A particle that starts away from its place and flies back to it: the link of a vault to a player and the omen of an item spawner. */
@SideOnly(Side.CLIENT)
public class TowardsPositionParticle extends ModParticle {
    private final double startX;
    private final double startY;
    private final double startZ;
    private final boolean vault;

    public TowardsPositionParticle(World level, double x, double y, double z, double dx, double dy, double dz, TextureAtlasSprite[] sprites, boolean vault) {
        super(level, x, y, z, sprites);
        this.vault = vault;
        this.motionX = dx;
        this.motionY = dy;
        this.motionZ = dz;
        this.startX = x;
        this.startY = y;
        this.startZ = z;
        this.posX = this.prevPosX = x + dx;
        this.posY = this.prevPosY = y + dy;
        this.posZ = this.prevPosZ = z + dz;
        float size = 0.1F * (this.rand.nextFloat() * 0.5F + 0.2F);
        this.canCollide = false;
        if (vault) {
            float shade = this.rand.nextFloat() * 0.6F + 0.4F;
            this.setRBGColorF(0.9F * shade, 0.9F * shade, shade);
            this.particleMaxAge = (int) (Math.random() * 10.0D) + 30;
            this.setQuadSize(size * 1.5F);
            this.setAlphaF(0.0F);
        } else {
            this.particleMaxAge = (int) (Math.random() * 5.0D) + 25;
            this.setQuadSize(size * MathHelper.nextFloat(this.rand, 3.0F, 5.0F));
        }
    }

    @Override
    public boolean shouldDisableDepth() {
        return this.vault;
    }

    @Override
    public int getBrightnessForRender(float partialTick) {
        return 240;
    }

    @Override
    public void onUpdate() {
        this.savePosition();
        if (this.particleAge++ >= this.particleMaxAge) {
            this.setExpired();
            return;
        }
        float progress = (float) this.particleAge / this.particleMaxAge;
        float left = 1.0F - progress;
        this.posX = this.startX + this.motionX * left;
        this.posY = this.startY + this.motionY * left - (this.vault ? progress * progress * progress * progress * 1.2F : 0.0F);
        this.posZ = this.startZ + this.motionZ * left;
        if (!this.vault) {
            // From the blue of the omen (0x45AEFE) to white.
            this.setRBGColorF(C.lerp(progress, 0x45 / 255.0F, 1.0F), C.lerp(progress, 0xAE / 255.0F, 1.0F), C.lerp(progress, 0xFE / 255.0F, 1.0F));
        }
    }

    @Override
    public void renderParticle(BufferBuilder buffer, Entity camera, float partialTick, float x, float z, float yz, float xy, float xz) {
        if (this.vault) {
            float progress = MathHelper.clamp((this.particleAge + partialTick) / this.particleMaxAge, 0.0F, 1.0F);
            this.setAlphaF(MathHelper.clamp((progress - 0.25F) / 0.75F, 0.0F, 1.0F) * 0.6F);
        }
        super.renderParticle(buffer, camera, partialTick, x, z, yz, xy, xz);
    }
}
