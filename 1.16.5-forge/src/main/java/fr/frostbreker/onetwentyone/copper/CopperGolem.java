package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.compat.Cliffs;
import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.compat.WeatheringCopper.WeatherState;
import fr.frostbreker.onetwentyone.entity.AnimationState;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mixin.ChestBlockEntityAccessor;
import fr.frostbreker.onetwentyone.util.J8;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.IShearable;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.brain.BrainUtil;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.OpenDoorGoal;
import net.minecraft.entity.ai.goal.PanicGoal;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.passive.GolemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.GroundPathNavigator;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.state.properties.ChestType;
import net.minecraft.tileentity.ChestTileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.IForgeShearable;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/** Sorts items from copper chests into wooden chests, oxidizes with time, and ends as a statue. */
public class CopperGolem extends GolemEntity implements IShearable, IForgeShearable {
    private static final long WAXED = -2L;
    private static final long NOT_SCHEDULED = -1L;
    private static final DataParameter<Integer> AGE = EntityDataManager.defineId(CopperGolem.class, DataSerializers.INT);
    private static final DataParameter<Integer> ACTION = EntityDataManager.defineId(CopperGolem.class, DataSerializers.INT);
    /** The flower on the antenna. Later versions keep it in the slot of the saddle. */
    private static final DataParameter<ItemStack> ANTENNA = EntityDataManager.defineId(CopperGolem.class, DataSerializers.ITEM_STACK);

    public final AnimationState spinAnimation = new AnimationState();
    private final AnimationState[] actionAnimations = new AnimationState[Action.values().length];
    private int spinTick;
    private long nextAgeTick = NOT_SCHEDULED;
    private int porterCooldown;
    @Nullable
    private BlockPos openedChest;
    @Nullable
    private UUID lastLightning;

    public CopperGolem(EntityType<? extends CopperGolem> type, World level) {
        super(type, level);
        for (int i = 0; i < this.actionAnimations.length; i++) {
            this.actionAnimations[i] = new AnimationState();
        }
        ((GroundPathNavigator) this.getNavigation()).setCanOpenDoors(true);
        this.setPersistenceRequired();
        this.maxUpStep = (1.0F);
        this.setPathfindingMalus(PathNodeType.DANGER_FIRE, 16.0F);
        this.setPathfindingMalus(PathNodeType.DANGER_OTHER, 16.0F);
        this.setPathfindingMalus(PathNodeType.DAMAGE_FIRE, -1.0F);
        this.porterCooldown = Later.nextInt(this.random, 60, 100);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MobEntity.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.2D).add(Attributes.MAX_HEALTH, 12.0D).add(Attributes.FOLLOW_RANGE, 48.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new PanicGoal(this, 1.5D));
        this.goalSelector.addGoal(0, new OpenDoorGoal(this, true));
        this.goalSelector.addGoal(1, new PorterGoal(this));
        this.goalSelector.addGoal(2, new LookAtGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.addGoal(3, new IdleStrollGoal(this));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(AGE, 0);
        this.entityData.define(ACTION, 0);
        this.entityData.define(ANTENNA, ItemStack.EMPTY);
    }

    public WeatherState getAge() {
        return WeatherState.values()[MathHelper.clamp(this.entityData.get(AGE), 0, 3)];
    }

    public void setAge(WeatherState age) {
        this.entityData.set(AGE, age.ordinal());
    }

    public Action getAction() {
        return Action.values()[this.entityData.get(ACTION)];
    }

    void setAction(Action action) {
        this.entityData.set(ACTION, action.ordinal());
    }

    public ItemStack getAntennaItem() {
        return this.entityData.get(ANTENNA);
    }

    public void setAntennaItem(ItemStack stack) {
        this.entityData.set(ANTENNA, stack);
    }

    public AnimationState getAnimation(Action action) {
        return this.actionAnimations[action.ordinal()];
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putLong("next_weather_age", this.nextAgeTick);
        tag.putString("weather_state", this.getAge().name().toLowerCase(java.util.Locale.ROOT));
        if (!this.getAntennaItem().isEmpty()) {
            tag.put("antenna", this.getAntennaItem().save(new CompoundNBT()));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        this.nextAgeTick = tag.contains("next_weather_age") ? tag.getLong("next_weather_age") : NOT_SCHEDULED;
        for (WeatherState age : WeatherState.values()) {
            if (age.name().equalsIgnoreCase(tag.getString("weather_state"))) {
                this.setAge(age);
            }
        }
        this.setAntennaItem(ItemStack.of(tag.getCompound("antenna")));
    }

    // ---- life ----

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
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
    public void tick() {
        super.tick();
        if (this.level instanceof ServerWorld level) {
            this.grow(level, level.getGameTime());
        } else if (!this.isNoAi()) {
            this.animate();
        }
    }

    private void grow(ServerWorld level, long time) {
        if (this.nextAgeTick == WAXED) {
            return;
        }
        if (this.nextAgeTick == NOT_SCHEDULED) {
            this.nextAgeTick = time + randomDelay(this.random);
            return;
        }
        if (this.getAge() == WeatherState.OXIDIZED) {
            if (level.getBlockState(this.blockPosition()).isAir() && this.random.nextFloat() <= 0.0058F) {
                this.becomeStatue(level);
            }
        } else if (time >= this.nextAgeTick) {
            WeatherState next = WeatherState.values()[this.getAge().ordinal() + 1];
            this.setAge(next);
            this.nextAgeTick = next == WeatherState.OXIDIZED ? 0L : this.nextAgeTick + randomDelay(this.random);
        }
    }

    private static long randomDelay(Random random) {
        return MathHelper.nextInt(random, 504000, 552000);
    }

    private void becomeStatue(ServerWorld level) {
        BlockPos pos = this.blockPosition();
        CopperStatueBlock.Pose[] poses = CopperStatueBlock.Pose.values();
        level.setBlock(pos, CopperAge.STATUES.aging(WeatherState.OXIDIZED).defaultBlockState().setValue(CopperStatueBlock.POSE, poses[this.random.nextInt(poses.length)])
                .setValue(CopperStatueBlock.FACING, Direction.fromYRot(this.yRot)), 3);
        if (level.getBlockEntity(pos) instanceof CopperStatueBlockEntity statue) {
            statue.setCustomName(this.getCustomName());
            this.dropBelongings();
            this.remove();
            this.playSound(ModSounds.COPPER_GOLEM_BECOME_STATUE.get(), 1.0F, 1.0F);
            if (this.isLeashed()) {
                this.dropLeash(true, true);
            }
        }
    }

    private void dropBelongings() {
        this.spawnAtLocation(this.getMainHandItem());
        this.setItemSlot(EquipmentSlotType.MAINHAND, ItemStack.EMPTY);
        this.spawnAtLocation(this.getAntennaItem());
        this.setAntennaItem(ItemStack.EMPTY);
    }

    @Override
    protected void dropEquipment() {
        super.dropEquipment();
        this.dropBelongings();
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean byPlayer) {
        ItemStack held = this.getMainHandItem();
        this.setItemSlot(EquipmentSlotType.MAINHAND, ItemStack.EMPTY);
        super.dropCustomDeathLoot(source, looting, byPlayer);
        this.setItemSlot(EquipmentSlotType.MAINHAND, held);
    }

    @Override
    protected void actuallyHurt(DamageSource source, float amount) {
        super.actuallyHurt(source, amount);
        this.setAction(Action.IDLE);
    }

    @Override
    public void thunderHit(ServerWorld level, LightningBoltEntity bolt) {
        super.thunderHit(level, bolt);
        if (!bolt.getUUID().equals(this.lastLightning)) {
            this.lastLightning = bolt.getUUID();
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

    @Nullable
    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld level, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData group, @Nullable CompoundNBT tag) {
        this.playSpawnSound();
        return super.finalizeSpawn(level, difficulty, reason, group, tag);
    }

    // ---- players ----

    @Override
    protected ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        World level = this.level;
        if (stack.isEmpty() && !this.getMainHandItem().isEmpty()) {
            BrainUtil.throwItem(this, this.getMainHandItem(), player.position());
            this.setItemInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            return ActionResultType.sidedSuccess(level.isClientSide);
        }
        if (level.isClientSide) {
            return ActionResultType.PASS;
        }
        if (Later.is(stack, Items.HONEYCOMB) && this.nextAgeTick != WAXED) {
            level.levelEvent(null, 3003, this.blockPosition(), 0);
            this.nextAgeTick = WAXED;
            this.usePlayerItem(player, hand, stack);
            return ActionResultType.SUCCESS;
        }
        if (Later.isAxe(stack) && (this.nextAgeTick == WAXED || this.getAge() != WeatherState.UNAFFECTED)) {
            boolean waxed = this.nextAgeTick == WAXED;
            this.nextAgeTick = NOT_SCHEDULED;
            if (!waxed) {
                this.rejuvenate();
            }
            level.playSound(null, this, Cliffs.axeScrape(), this.getSoundSource(), 1.0F, 1.0F);
            level.levelEvent(null, waxed ? 3004 : 3005, this.blockPosition(), 0);
            stack.hurtAndBreak(1, player, user -> user.broadcastBreakEvent(hand));
            return ActionResultType.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    private void usePlayerItem(PlayerEntity player, Hand hand, ItemStack stack) {
        if (!player.abilities.instabuild) {
            stack.shrink(1);
        }
    }

    @Override
    public boolean readyForShearing() {
        return this.isAlive() && Later.is(this.getAntennaItem(), CopperAge.SHEARABLE_FROM_GOLEM);
    }

    @Override
    public void shear(SoundCategory source) {
        for (ItemStack flower : this.cutFlower(source)) {
            this.spawnAtLocation(flower, 1.5F);
        }
    }

    private List<ItemStack> cutFlower(SoundCategory source) {
        this.level.playSound(null, this, ModSounds.COPPER_GOLEM_SHEAR.get(), source, 1.0F, 1.0F);
        ItemStack flower = this.getAntennaItem();
        this.setAntennaItem(ItemStack.EMPTY);
        return J8.listOf(flower);
    }

    @Override
    public boolean isShearable(@Nonnull ItemStack item, World level, BlockPos pos) {
        return this.readyForShearing();
    }

    @Nonnull
    @Override
    public List<ItemStack> onSheared(@Nullable PlayerEntity player, @Nonnull ItemStack item, World level, BlockPos pos, int fortune) {
        if (level.isClientSide) {
            return Collections.emptyList();
        }
        GameEvent.post(this, GameEvent.SHEAR, player);
        return this.cutFlower(player == null ? SoundCategory.BLOCKS : SoundCategory.PLAYERS);
    }

    // ---- chests ----

    /** Opens or closes a chest, and its other half if it has one. */
    void useChest(BlockPos pos, boolean open) {
        this.openedChest = open ? pos : null;
        this.countOpener(pos, open);
        BlockState state = this.level.getBlockState(pos);
        if (isDouble(state)) {
            this.countOpener(pos.relative(ChestBlock.getConnectedDirection(state)), open);
        }
    }

    private void countOpener(BlockPos pos, boolean open) {
        if (this.level.getBlockEntity(pos) instanceof ChestTileEntity chest) {
            ChestBlockEntityAccessor counter = (ChestBlockEntityAccessor) chest;
            counter.onetwentyone$setOpenCount(Math.max(0, counter.onetwentyone$getOpenCount() + (open ? 1 : -1)));
            Block block = chest.getBlockState().getBlock();
            this.level.blockEvent(pos, block, 1, counter.onetwentyone$getOpenCount());
            this.level.updateNeighborsAt(pos, block);
        }
    }

    void forgetChest() {
        this.openedChest = null;
    }

    static boolean isDouble(BlockState state) {
        return state.getBlock() instanceof ChestBlock && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE;
    }

    /** Asked by the chest every few ticks, to know if somebody still has it open. */
    public boolean hasChestOpen(BlockPos pos) {
        if (this.openedChest == null || !this.isAlive()) {
            return false;
        }
        BlockState state = this.level.getBlockState(this.openedChest);
        return this.openedChest.equals(pos) || isDouble(state) && this.openedChest.relative(ChestBlock.getConnectedDirection(state)).equals(pos);
    }

    // ---- animations and sounds ----

    private void animate() {
        Action current = this.getAction();
        for (Action action : Action.values()) {
            if (action == current && action != Action.IDLE) {
                this.getAnimation(action).startIfStopped(this.tickCount);
            } else {
                this.getAnimation(action).stop();
            }
        }
        if (current != Action.IDLE) {
            this.spinAnimation.stop();
            this.spinTick = 0;
        } else if (this.spinTick == 0) {
            this.spinTick = this.tickCount + Later.nextInt(this.random, 200, 240);
        } else if (this.spinTick == this.tickCount) {
            this.spinAnimation.start(this.tickCount);
        } else if (this.tickCount == this.spinTick + 10) {
            this.spinTick = 0;
            if (!this.isSilent()) {
                this.level.playLocalSound(this.getX(), this.getY(), this.getZ(), this.pick(ModSounds.COPPER_GOLEM_SPIN.get(),
                        ModSounds.COPPER_GOLEM_WEATHERED_SPIN.get(), ModSounds.COPPER_GOLEM_OXIDIZED_SPIN.get()), this.getSoundSource(), 1.0F, 1.0F, false);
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
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(this.pick(ModSounds.COPPER_GOLEM_STEP.get(), ModSounds.COPPER_GOLEM_WEATHERED_STEP.get(), ModSounds.COPPER_GOLEM_OXIDIZED_STEP.get()), 1.0F, 1.0F);
    }

    @Override
    protected float getStandingEyeHeight(net.minecraft.entity.Pose pose, net.minecraft.entity.EntitySize size) {
        return 0.8125F;
    }

    @Override
    public Vector3d getLeashOffset() {
        return new Vector3d(0.0D, 0.75F * this.getEyeHeight(), 0.0D);
    }

    public enum Action {
        IDLE, GETTING_ITEM, GETTING_NO_ITEM, DROPPING_ITEM, DROPPING_NO_ITEM
    }
}
