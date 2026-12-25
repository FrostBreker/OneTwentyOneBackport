package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.common.compat.AttributeModifierMap;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.J8;
import fr.frostbreker.onetwentyone.compat.Cliffs;
import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.compat.Struck;
import fr.frostbreker.onetwentyone.compat.WeatheringCopper.WeatherState;
import fr.frostbreker.onetwentyone.entity.AnimationState;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIOpenDoor;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.monster.EntityGolem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.IShearable;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.UUID;

/** Sorts items from copper chests into wooden chests, oxidizes with time, and ends as a statue. */
public class CopperGolem extends EntityGolem implements IShearable, Struck {
    private static final long WAXED = -2L;
    private static final long NOT_SCHEDULED = -1L;
    private static final DataParameter<Integer> AGE = EntityDataManager.createKey(CopperGolem.class, DataSerializers.VARINT);
    private static final DataParameter<Integer> ACTION = EntityDataManager.createKey(CopperGolem.class, DataSerializers.VARINT);
    /** The flower on the antenna. Later versions keep it in the slot of the saddle. */
    private static final DataParameter<ItemStack> ANTENNA = EntityDataManager.createKey(CopperGolem.class, DataSerializers.ITEM_STACK);

    public final AnimationState spinAnimation = new AnimationState();
    private final AnimationState[] actionAnimations = new AnimationState[Action.values().length];
    private int spinTick;
    private long nextAgeTick = NOT_SCHEDULED;
    private int porterCooldown;
    @Nullable
    private BlockPos openedChest;
    @Nullable
    private UUID lastLightning;

    public CopperGolem(World level) {
        super(level);
        this.setSize(0.49F, 0.98F);
        for (int i = 0; i < this.actionAnimations.length; i++) {
            this.actionAnimations[i] = new AnimationState();
        }
        ((PathNavigateGround) this.getNavigator()).setEnterDoors(true);
        this.enablePersistence();
        this.stepHeight = 1.0F;
        this.setPathPriority(PathNodeType.DANGER_FIRE, 16.0F);
        this.setPathPriority(PathNodeType.DANGER_OTHER, 16.0F);
        this.setPathPriority(PathNodeType.DAMAGE_FIRE, -1.0F);
        this.porterCooldown = Later.nextInt(this.rand, 60, 100);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return new AttributeModifierMap.MutableAttribute().add(SharedMonsterAttributes.MOVEMENT_SPEED, 0.2D).add(SharedMonsterAttributes.MAX_HEALTH, 12.0D).add(SharedMonsterAttributes.FOLLOW_RANGE, 48.0D);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        createAttributes().apply(this);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(0, new EntityAIPanic(this, 1.5D));
        this.tasks.addTask(0, new EntityAIOpenDoor(this, true));
        this.tasks.addTask(1, new PorterGoal(this));
        this.tasks.addTask(2, new EntityAIWatchClosest(this, EntityPlayer.class, 6.0F));
        this.tasks.addTask(3, new IdleStrollGoal(this));
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(AGE, 0);
        this.dataManager.register(ACTION, 0);
        this.dataManager.register(ANTENNA, ItemStack.EMPTY);
    }

    public WeatherState getAge() {
        return WeatherState.values()[MathHelper.clamp(this.dataManager.get(AGE), 0, 3)];
    }

    public void setAge(WeatherState age) {
        this.dataManager.set(AGE, age.ordinal());
    }

    public Action getAction() {
        return Action.values()[this.dataManager.get(ACTION)];
    }

    void setAction(Action action) {
        this.dataManager.set(ACTION, action.ordinal());
    }

    public ItemStack getAntennaItem() {
        return this.dataManager.get(ANTENNA);
    }

    public void setAntennaItem(ItemStack stack) {
        this.dataManager.set(ANTENNA, stack);
    }

    public AnimationState getAnimation(Action action) {
        return this.actionAnimations[action.ordinal()];
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setLong("next_weather_age", this.nextAgeTick);
        tag.setString("weather_state", this.getAge().name().toLowerCase(Locale.ROOT));
        if (!this.getAntennaItem().isEmpty()) {
            tag.setTag("antenna", this.getAntennaItem().writeToNBT(new NBTTagCompound()));
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.nextAgeTick = tag.hasKey("next_weather_age") ? tag.getLong("next_weather_age") : NOT_SCHEDULED;
        for (WeatherState age : WeatherState.values()) {
            if (age.name().equalsIgnoreCase(tag.getString("weather_state"))) {
                this.setAge(age);
            }
        }
        this.setAntennaItem(new ItemStack(tag.getCompoundTag("antenna")));
    }

    // ---- life ----

    @Override
    protected void updateAITasks() {
        super.updateAITasks();
        if (this.porterCooldown > 0) {
            this.porterCooldown--;
        }
    }

    boolean isResting() {
        return this.porterCooldown > 0;
    }

    void rest(int ticks) {
        this.porterCooldown = ticks;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.world instanceof WorldServer level) {
            this.holdChestOpen();
            this.grow(level, level.getTotalWorldTime());
        } else if (!this.isAIDisabled()) {
            this.animate();
        }
    }

    private void grow(WorldServer level, long time) {
        if (this.nextAgeTick == WAXED) {
            return;
        }
        if (this.nextAgeTick == NOT_SCHEDULED) {
            this.nextAgeTick = time + randomDelay(this.rand);
            return;
        }
        if (this.getAge() == WeatherState.OXIDIZED) {
            if (level.getBlockState(this.getPosition()).getMaterial() == Material.AIR && this.rand.nextFloat() <= 0.0058F) {
                this.becomeStatue(level);
            }
        } else if (time >= this.nextAgeTick) {
            WeatherState next = WeatherState.values()[this.getAge().ordinal() + 1];
            this.setAge(next);
            this.nextAgeTick = next == WeatherState.OXIDIZED ? 0L : this.nextAgeTick + randomDelay(this.rand);
        }
    }

    private static long randomDelay(Random random) {
        return MathHelper.getInt(random, 504000, 552000);
    }

    private void becomeStatue(WorldServer level) {
        BlockPos pos = this.getPosition();
        CopperStatueBlock.Pose[] poses = CopperStatueBlock.Pose.values();
        IBlockState statueState = CopperAge.STATUES.aging(WeatherState.OXIDIZED).getDefaultState().withProperty(CopperStatueBlock.POSE, poses[this.rand.nextInt(poses.length)])
                .withProperty(CopperStatueBlock.FACING, EnumFacing.fromAngle(this.rotationYaw));
        level.setBlockState(pos, statueState, 3);
        if (level.getTileEntity(pos) instanceof CopperStatueBlockEntity statue) {
            statue.setCustomName(this.getCustomNameTag());
            this.dropBelongings();
            this.setDead();
            this.playSound(ModSounds.COPPER_GOLEM_BECOME_STATUE.get(), 1.0F, 1.0F);
            if (this.getLeashed()) {
                this.clearLeashed(true, true);
            }
        }
    }

    private void dropBelongings() {
        for (ItemStack stack : J8.listOf(this.getHeldItemMainhand(), this.getAntennaItem())) {
            if (!stack.isEmpty()) {
                this.entityDropItem(stack, 0.0F);
            }
        }
        this.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, ItemStack.EMPTY);
        this.setAntennaItem(ItemStack.EMPTY);
    }

    @Override
    protected void dropLoot(boolean byPlayer, int looting, DamageSource source) {
        ItemStack ingots = new ItemStack(Cliffs.item("copper_ingot"), 1 + this.rand.nextInt(3) + Math.round(looting * this.rand.nextFloat()));
        if (!ingots.isEmpty()) {
            this.entityDropItem(ingots, 0.0F);
        }
        this.dropBelongings();
    }

    @Override
    protected void damageEntity(DamageSource source, float amount) {
        super.damageEntity(source, amount);
        this.setAction(Action.IDLE);
    }

    @Override
    public void onStruckByLightning(EntityLightningBolt bolt) {
        super.onStruckByLightning(bolt);
        if (!bolt.getUniqueID().equals(this.lastLightning)) {
            this.lastLightning = bolt.getUniqueID();
            this.rejuvenate();
        }
    }

    private boolean rejuvenate() {
        if (this.getAge() == WeatherState.UNAFFECTED) {
            return false;
        }
        this.nextAgeTick = NOT_SCHEDULED;
        this.setAge(WeatherState.values()[this.getAge().ordinal() - 1]);
        return true;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public @Nullable IEntityLivingData onInitialSpawn(DifficultyInstance difficulty, @Nullable IEntityLivingData data) {
        this.playSpawnSound();
        return super.onInitialSpawn(difficulty, data);
    }

    // ---- players ----

    @Override
    protected boolean processInteract(EntityPlayer player, EnumHand hand) {
        return this.interact(player, hand) != EnumActionResult.PASS;
    }

    private EnumActionResult interact(EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        World level = this.world;
        if (stack.isEmpty() && !this.getHeldItemMainhand().isEmpty()) {
            if (!level.isRemote) {
                C.throwItem(this, this.getHeldItemMainhand(), player.getPositionVector());
                this.setHeldItem(EnumHand.MAIN_HAND, ItemStack.EMPTY);
            }
            return EnumActionResult.SUCCESS;
        }
        if (level.isRemote) {
            return EnumActionResult.PASS;
        }
        if (Cliffs.isWax(stack) && this.nextAgeTick != WAXED) {
            Cliffs.onFaces(level, this.getPosition(), "WAX_ON");
            level.playSound(null, this.posX, this.posY, this.posZ, Cliffs.waxOn(), this.getSoundCategory(), 1.0F, 1.0F);
            this.nextAgeTick = WAXED;
            this.usePlayerItem(player, hand, stack);
            return EnumActionResult.SUCCESS;
        }
        if (Later.isAxe(stack) && (this.nextAgeTick == WAXED || this.getAge() != WeatherState.UNAFFECTED)) {
            boolean waxed = this.nextAgeTick == WAXED;
            this.nextAgeTick = NOT_SCHEDULED;
            if (!waxed) {
                this.rejuvenate();
            }
            level.playSound(null, this.posX, this.posY, this.posZ, waxed ? Cliffs.axeWaxOff() : Cliffs.axeScrape(), this.getSoundCategory(), 1.0F, 1.0F);
            Cliffs.onFaces(level, this.getPosition(), waxed ? "WAX_OFF" : "SCRAPE");
            stack.damageItem(1, player);
            return EnumActionResult.SUCCESS;
        }
        return EnumActionResult.PASS;
    }

    private void usePlayerItem(EntityPlayer player, EnumHand hand, ItemStack stack) {
        if (!player.capabilities.isCreativeMode) {
            stack.shrink(1);
        }
    }

    public boolean readyForShearing() {
        return this.isEntityAlive() && Later.is(this.getAntennaItem(), CopperAge.SHEARABLE_FROM_GOLEM);
    }

    public void shear(SoundCategory source) {
        for (ItemStack flower : this.cutFlower(source)) {
            this.entityDropItem(flower, 1.5F);
        }
    }

    private List<ItemStack> cutFlower(SoundCategory source) {
        this.world.playSound(null, this.posX, this.posY, this.posZ, ModSounds.COPPER_GOLEM_SHEAR.get(), source, 1.0F, 1.0F);
        ItemStack flower = this.getAntennaItem();
        this.setAntennaItem(ItemStack.EMPTY);
        return J8.listOf(flower);
    }

    @Override
    public boolean isShearable(ItemStack item, IBlockAccess level, BlockPos pos) {
        return this.readyForShearing();
    }


    @Override
    public List<ItemStack> onSheared(ItemStack item, IBlockAccess level, BlockPos pos, int fortune) {
        if (this.world.isRemote) {
            return Collections.emptyList();
        }
        GameEvent.post(this, GameEvent.SHEAR);
        return this.cutFlower(SoundCategory.PLAYERS);
    }

    // ---- chests ----

    /** Opens or closes a chest, and its other half if it has one. */
    void useChest(BlockPos pos, boolean open) {
        this.openedChest = open ? pos : null;
        if (this.world.getTileEntity(pos) instanceof TileEntityChest chest) {
            count(chest, open);
            TileEntityChest other = CopperChestBlockEntity.otherHalf(chest);
            if (other != null) {
                count(other, open);
            }
        }
    }

    private static void count(TileEntityChest chest, boolean open) {
        chest.numPlayersUsing = Math.max(0, chest.numPlayersUsing + (open ? 1 : -1));
        chest.getWorld().addBlockEvent(chest.getPos(), chest.getBlockType(), 1, chest.numPlayersUsing);
        chest.getWorld().notifyNeighborsOfStateChange(chest.getPos(), chest.getBlockType(), false);
    }

    /** A chest counts the players around now and then, and does not know of golems. */
    private void holdChestOpen() {
        if (this.openedChest != null && this.world.getTileEntity(this.openedChest) instanceof TileEntityChest chest && chest.numPlayersUsing == 0) {
            this.useChest(this.openedChest, true);
        }
    }

    void forgetChest() {
        this.openedChest = null;
    }

    // ---- animations and sounds ----

    private void animate() {
        Action current = this.getAction();
        for (Action action : Action.values()) {
            if (action == current && action != Action.IDLE) {
                this.getAnimation(action).startIfStopped(this.ticksExisted);
            } else {
                this.getAnimation(action).stop();
            }
        }
        if (current != Action.IDLE) {
            this.spinAnimation.stop();
            this.spinTick = 0;
        } else if (this.spinTick == 0) {
            this.spinTick = this.ticksExisted + Later.nextInt(this.rand, 200, 240);
        } else if (this.spinTick == this.ticksExisted) {
            this.spinAnimation.start(this.ticksExisted);
        } else if (this.ticksExisted == this.spinTick + 10) {
            this.spinTick = 0;
            if (!this.isSilent()) {
                this.world.playSound(this.posX, this.posY, this.posZ, this.pick(ModSounds.COPPER_GOLEM_SPIN.get(),
                        ModSounds.COPPER_GOLEM_WEATHERED_SPIN.get(), ModSounds.COPPER_GOLEM_OXIDIZED_SPIN.get()), this.getSoundCategory(), 1.0F, 1.0F, false);
            }
        }
    }

    public void playSpawnSound() {
        this.playSound(ModSounds.COPPER_GOLEM_SPAWN.get(), 1.0F, 1.0F);
    }

    private SoundEvent pick(SoundEvent young, SoundEvent weathered, SoundEvent oxidized) {
        return switch (this.getAge()) {
            case WEATHERED -> weathered;
            case OXIDIZED -> oxidized;
            default -> young;
        };
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.pick(ModSounds.COPPER_GOLEM_HURT.get(), ModSounds.COPPER_GOLEM_WEATHERED_HURT.get(), ModSounds.COPPER_GOLEM_OXIDIZED_HURT.get());
    }

    @Override
    protected SoundEvent getDeathSound() {
        return this.pick(ModSounds.COPPER_GOLEM_DEATH.get(), ModSounds.COPPER_GOLEM_WEATHERED_DEATH.get(), ModSounds.COPPER_GOLEM_OXIDIZED_DEATH.get());
    }

    @Override
    protected void playStepSound(BlockPos pos, Block block) {
        this.playSound(this.pick(ModSounds.COPPER_GOLEM_STEP.get(), ModSounds.COPPER_GOLEM_WEATHERED_STEP.get(), ModSounds.COPPER_GOLEM_OXIDIZED_STEP.get()), 1.0F, 1.0F);
    }

    @Override
    public float getEyeHeight() {
        return 0.8125F;
    }

    public enum Action {
        IDLE, GETTING_ITEM, GETTING_NO_ITEM, DROPPING_ITEM, DROPPING_NO_ITEM
    }
}
