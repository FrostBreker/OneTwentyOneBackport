package fr.frostbreker.onetwentyone.block.tile;

import fr.frostbreker.onetwentyone.block.BlockTrialSpawner;
import fr.frostbreker.onetwentyone.entity.EntityBogged;
import fr.frostbreker.onetwentyone.entity.EntityBreeze;
import fr.frostbreker.onetwentyone.init.ModEffects;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ITickable;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.WorldServer;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class TileEntityTrialSpawner extends TileEntity implements ITickable {
    private final Set<UUID> activeMobs = new HashSet<>();
    private final Set<UUID> detectedPlayers = new HashSet<>();
    private String mobKind = "breeze";
    private int totalMobsToSpawn = 4;
    private int spawnedCount = 0;
    private int spawnDelay = 40;
    private int cooldownTicks = 0;

    public void setMobKind(String kind) { this.mobKind = kind; markDirty(); }

    @Override
    public void update() {
        if (world == null || world.isRemote || world.getTotalWorldTime() % 10 != 0) return;
        IBlockState state = world.getBlockState(pos);
        if (!(state.getBlock() instanceof BlockTrialSpawner)) return;

        if (cooldownTicks > 0) {
            cooldownTicks -= 10;
            if (cooldownTicks <= 0) {
                activeMobs.clear();
                detectedPlayers.clear();
                spawnedCount = 0;
                world.setBlockState(pos, state.withProperty(BlockTrialSpawner.ACTIVE, false).withProperty(BlockTrialSpawner.OMINOUS, false), 3);
            }
            return;
        }

        List<EntityPlayer> players = world.getEntitiesWithinAABB(EntityPlayer.class, new AxisAlignedBB(pos).grow(14),
                p -> p != null && !p.isCreative() && !p.isSpectator() && p.isEntityAlive());
        if (players.isEmpty()) {
            if (state.getValue(BlockTrialSpawner.ACTIVE) && activeMobs.isEmpty()) {
                world.setBlockState(pos, state.withProperty(BlockTrialSpawner.ACTIVE, false), 3);
            }
            return;
        }

        boolean ominous = state.getValue(BlockTrialSpawner.OMINOUS);
        for (EntityPlayer p : players) {
            detectedPlayers.add(p.getUniqueID());
            if (!ominous && p.isPotionActive(ModEffects.TRIAL_OMEN)) ominous = true;
        }

        if (!state.getValue(BlockTrialSpawner.ACTIVE)) {
            totalMobsToSpawn = (ominous ? 5 : 4) + Math.max(0, detectedPlayers.size() - 1) * 2;
            spawnedCount = 0;
            spawnDelay = 20;
            world.setBlockState(pos, state.withProperty(BlockTrialSpawner.ACTIVE, true).withProperty(BlockTrialSpawner.OMINOUS, ominous), 3);
            world.playSound(null, pos, ominous ? ModSounds.TRIAL_SPAWNER_OMINOUS_ACTIVATE : SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.BLOCKS, 1.0F, 1.0F);
            return;
        }

        WorldServer ws = (WorldServer) world;
        activeMobs.removeIf(uuid -> {
            Entity e = ws.getEntityFromUuid(uuid);
            return e == null || !e.isEntityAlive();
        });

        if (spawnedCount < totalMobsToSpawn && activeMobs.size() < 3) {
            spawnDelay -= 10;
            if (spawnDelay <= 0) {
                spawnMob(ws, ominous);
                spawnedCount++;
                spawnDelay = 40;
                markDirty();
            }
        }

        if (ominous && !players.isEmpty() && world.getTotalWorldTime() % 160 == 0) {
            EntityPlayer target = players.get(world.rand.nextInt(players.size()));
            spawnOminousProjectile(ws, target);
        }

        if (spawnedCount >= totalMobsToSpawn && activeMobs.isEmpty()) {
            int count = Math.max(1, detectedPlayers.size());
            for (int i = 0; i < count; i++) {
                eject(new ItemStack(ominous ? ModItems.OMINOUS_TRIAL_KEY : ModItems.TRIAL_KEY));
                if (world.rand.nextFloat() < 0.5F) eject(new ItemStack(Items.EMERALD, 1 + world.rand.nextInt(3)));
                if (ominous && world.rand.nextFloat() < 0.35F) eject(new ItemStack(ModItems.OMINOUS_BOTTLE));
            }
            world.playSound(null, pos, ModSounds.TRIAL_SPAWNER_EJECT, SoundCategory.BLOCKS, 1.0F, 1.0F);
            cooldownTicks = 36000;
            world.setBlockState(pos, state.withProperty(BlockTrialSpawner.ACTIVE, false).withProperty(BlockTrialSpawner.OMINOUS, false), 3);
            markDirty();
        }
    }

    private void spawnMob(WorldServer ws, boolean ominous) {
        EntityLiving mob;
        if ("breeze".equals(mobKind)) mob = new EntityBreeze(ws);
        else if ("bogged".equals(mobKind)) mob = new EntityBogged(ws);
        else if ("zombie".equals(mobKind)) mob = new EntityZombie(ws);
        else if ("husk".equals(mobKind)) mob = new net.minecraft.entity.monster.EntityHusk(ws);
        else if ("stray".equals(mobKind)) mob = new net.minecraft.entity.monster.EntityStray(ws);
        else if ("spider".equals(mobKind)) mob = new net.minecraft.entity.monster.EntitySpider(ws);
        else if ("cave_spider".equals(mobKind)) mob = new net.minecraft.entity.monster.EntityCaveSpider(ws);
        else if ("slime".equals(mobKind)) mob = new net.minecraft.entity.monster.EntitySlime(ws);
        else if ("silverfish".equals(mobKind)) mob = new net.minecraft.entity.monster.EntitySilverfish(ws);
        else mob = new EntitySkeleton(ws);

        double x = pos.getX() + 0.5 + (ws.rand.nextDouble() - 0.5) * 4.0;
        double y = pos.getY() + 1.0;
        double z = pos.getZ() + 0.5 + (ws.rand.nextDouble() - 0.5) * 4.0;
        mob.setLocationAndAngles(x, y, z, ws.rand.nextFloat() * 360.0F, 0.0F);
        mob.onInitialSpawn(ws.getDifficultyForLocation(pos), null);
        mob.enablePersistence();
        if (ominous && !(mob instanceof EntityBreeze)) {
            mob.setItemStackToSlot(EntityEquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
            mob.setItemStackToSlot(EntityEquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
        }
        ws.spawnEntity(mob);
        activeMobs.add(mob.getUniqueID());
        ws.spawnParticle(EnumParticleTypes.FLAME, x, y + 0.5, z, 12, 0.3, 0.4, 0.3, 0.05);
        ws.playSound(null, pos, ModSounds.TRIAL_SPAWNER_SPAWN, SoundCategory.BLOCKS, 1.0F, 1.0F);
    }

    private void spawnOminousProjectile(WorldServer ws, EntityPlayer target) {
        double px = target.posX + (ws.rand.nextDouble() - 0.5) * 2.0;
        double py = target.posY + 3.2;
        double pz = target.posZ + (ws.rand.nextDouble() - 0.5) * 2.0;
        int pick = ws.rand.nextInt(6);
        if (pick == 0) {
            fr.frostbreker.onetwentyone.entity.EntityWindCharge wc = new fr.frostbreker.onetwentyone.entity.EntityWindCharge(ws);
            wc.setPosition(px, py, pz);
            wc.motionY = -0.5;
            ws.spawnEntity(wc);
        } else {
            net.minecraft.potion.PotionType pot;
            if (pick == 1) pot = ModEffects.WIND_CHARGED_POTION;
            else if (pick == 2) pot = ModEffects.WEAVING_POTION;
            else if (pick == 3) pot = ModEffects.OOZING_POTION;
            else if (pick == 4) pot = ModEffects.INFESTED_POTION;
            else pot = net.minecraft.init.PotionTypes.SLOWNESS;
            ItemStack potStack = net.minecraft.potion.PotionUtils.addPotionToItemStack(new ItemStack(Items.LINGERING_POTION), pot);
            net.minecraft.entity.projectile.EntityPotion tp = new net.minecraft.entity.projectile.EntityPotion(ws, px, py, pz, potStack);
            tp.motionY = -0.35;
            ws.spawnEntity(tp);
        }
        ws.spawnParticle(EnumParticleTypes.FLAME, px, py, pz, 8, 0.25, 0.25, 0.25, 0.02);
    }

    private void eject(ItemStack stack) {
        EntityItem ei = new EntityItem(world, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, stack);
        ei.motionX = (world.rand.nextDouble() - 0.5) * 0.2;
        ei.motionY = 0.35;
        ei.motionZ = (world.rand.nextDouble() - 0.5) * 0.2;
        world.spawnEntity(ei);
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setString("mob_kind", mobKind);
        tag.setInteger("cooldown", cooldownTicks);
        return tag;
    }

    /** Keep the content when only a property of the block changes. */
    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        if (tag.hasKey("mob_kind")) mobKind = tag.getString("mob_kind");
        cooldownTicks = tag.getInteger("cooldown");
    }
}
