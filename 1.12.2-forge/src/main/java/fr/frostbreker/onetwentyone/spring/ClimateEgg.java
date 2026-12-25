package fr.frostbreker.onetwentyone.spring;

import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.ParticleTypes;
import fr.frostbreker.onetwentyone.common.entity.Extras;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

/** A thrown egg of a warm or a cold place. Its chick looks like the chicken that laid it. */
public class ClimateEgg extends EntityEgg {
    private Climate climate = Climate.TEMPERATE;

    public ClimateEgg(World level) {
        super(level);
    }

    public ClimateEgg(World level, EntityLivingBase thrower, Climate climate) {
        super(level, thrower);
        this.climate = climate;
    }

    public ClimateEgg(World level, double x, double y, double z, Climate climate) {
        super(level, x, y, z);
        this.climate = climate;
    }

    @Override
    protected void onImpact(RayTraceResult hit) {
        if (hit.entityHit != null) {
            hit.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, this.getThrower()), 0.0F);
        }
        if (this.world.isRemote) {
            return;
        }
        if (this.rand.nextInt(8) == 0) {
            for (int count = this.rand.nextInt(32) == 0 ? 4 : 1; count > 0; count--) {
                EntityChicken chick = new EntityChicken(this.world);
                chick.setGrowingAge(-24000);
                chick.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rotationYaw, 0.0F);
                Extras.of(chick).climate = this.climate;
                this.world.spawnEntity(chick);
            }
        }
        C.sendParticles(this.world, ParticleTypes.item(this.getItem()), this.posX, this.posY, this.posZ, 8, 0.0D, 0.0D, 0.0D, 0.05D);
        this.setDead();
    }

    public ItemStack getItem() {
        return new ItemStack((Item) SpringToLife.egg(this.climate, Items.EGG));
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setString("climate", this.climate.id());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.climate = Climate.byName(tag.getString("climate"));
    }
}
