package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.entity.AnimationState;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mixin.ChestBlockEntityAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.IForgeShearable;
import net.minecraftforge.common.ToolActions;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/** Sorts items from copper chests into wooden chests, oxidizes with time, and ends as a statue. */
public class CopperGolem extends AbstractGolem implements Shearable, IForgeShearable {
    private static final long WAXED = -2L;
    private static final long NOT_SCHEDULED = -1L;
    private static final EntityDataAccessor<Integer> AGE = SynchedEntityData.defineId(CopperGolem.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ACTION = SynchedEntityData.defineId(CopperGolem.class, EntityDataSerializers.INT);
    /** The flower on the antenna. Later versions keep it in the slot of the saddle. */
    private static final EntityDataAccessor<ItemStack> ANTENNA = SynchedEntityData.defineId(CopperGolem.class, EntityDataSerializers.ITEM_STACK);

    public final AnimationState spinAnimation = new AnimationState();
    private final AnimationState[] actionAnimations = new AnimationState[Action.values().length];
    private int spinTick;
    private long nextAgeTick = NOT_SCHEDULED;
    private int porterCooldown;
    @Nullable
    private BlockPos openedChest;
    @Nullable
    private UUID lastLightning;

    public CopperGolem(EntityType<? extends CopperGolem> type, Level level) {
        super(type, level);
        for (int i = 0; i < this.actionAnimations.length; i++) {
            this.actionAnimations[i] = new AnimationState();
        }
        ((GroundPathNavigation) this.getNavigation()).setCanOpenDoors(true);
        this.setPersistenceRequired();
        this.maxUpStep = (1.0F);
        this.setPathfindingMalus(BlockPathTypes.DANGER_FIRE, 16.0F);
        this.setPathfindingMalus(BlockPathTypes.DANGER_OTHER, 16.0F);
        this.setPathfindingMalus(BlockPathTypes.DAMAGE_FIRE, -1.0F);
        this.porterCooldown = this.random.nextInt(60, 100);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.2D).add(Attributes.MAX_HEALTH, 12.0D).add(Attributes.FOLLOW_RANGE, 48.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new PanicGoal(this, 1.5D));
        this.goalSelector.addGoal(0, new OpenDoorGoal(this, true));
        this.goalSelector.addGoal(1, new PorterGoal(this));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 6.0F));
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
        return WeatherState.values()[Mth.clamp(this.entityData.get(AGE), 0, 3)];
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
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putLong("next_weather_age", this.nextAgeTick);
        tag.putString("weather_state", this.getAge().name().toLowerCase(java.util.Locale.ROOT));
        if (!this.getAntennaItem().isEmpty()) {
            tag.put("antenna", this.getAntennaItem().save(new CompoundTag()));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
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
        if (this.level instanceof ServerLevel level) {
            this.grow(level, level.getGameTime());
        } else if (!this.isNoAi()) {
            this.animate();
        }
    }

    private void grow(ServerLevel level, long time) {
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
        return Mth.randomBetweenInclusive(random, 504000, 552000);
    }

    private void becomeStatue(ServerLevel level) {
        BlockPos pos = this.blockPosition();
        CopperStatueBlock.Pose[] poses = CopperStatueBlock.Pose.values();
        level.setBlock(pos, CopperAge.STATUES.aging(WeatherState.OXIDIZED).defaultBlockState().setValue(CopperStatueBlock.POSE, poses[this.random.nextInt(poses.length)])
                .setValue(CopperStatueBlock.FACING, Direction.fromYRot(this.getYRot())), 3);
        if (level.getBlockEntity(pos) instanceof CopperStatueBlockEntity statue) {
            statue.setCustomName(this.getCustomName());
            this.dropBelongings();
            this.discard();
            this.playSound(ModSounds.COPPER_GOLEM_BECOME_STATUE.get(), 1.0F, 1.0F);
            if (this.isLeashed()) {
                this.dropLeash(true, true);
            }
        }
    }

    private void dropBelongings() {
        this.spawnAtLocation(this.getMainHandItem());
        this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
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
        this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        super.dropCustomDeathLoot(source, looting, byPlayer);
        this.setItemSlot(EquipmentSlot.MAINHAND, held);
    }

    @Override
    protected void actuallyHurt(DamageSource source, float amount) {
        super.actuallyHurt(source, amount);
        this.setAction(Action.IDLE);
    }

    @Override
    public void thunderHit(ServerLevel level, LightningBolt bolt) {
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
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData group, @Nullable CompoundTag tag) {
        this.playSpawnSound();
        return super.finalizeSpawn(level, difficulty, reason, group, tag);
    }

    // ---- players ----

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Level level = this.level;
        if (stack.isEmpty() && !this.getMainHandItem().isEmpty()) {
            BehaviorUtils.throwItem(this, this.getMainHandItem(), player.position());
            this.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (level.isClientSide) {
            return InteractionResult.PASS;
        }
        if (stack.is(Items.HONEYCOMB) && this.nextAgeTick != WAXED) {
            level.levelEvent(null, 3003, this.blockPosition(), 0);
            this.nextAgeTick = WAXED;
            this.usePlayerItem(player, hand, stack);
            return InteractionResult.SUCCESS;
        }
        if (stack.canPerformAction(ToolActions.AXE_SCRAPE) && (this.nextAgeTick == WAXED || this.getAge() != WeatherState.UNAFFECTED)) {
            boolean waxed = this.nextAgeTick == WAXED;
            this.nextAgeTick = NOT_SCHEDULED;
            if (!waxed) {
                this.rejuvenate();
            }
            level.playSound(null, this, SoundEvents.AXE_SCRAPE, this.getSoundSource(), 1.0F, 1.0F);
            level.levelEvent(null, waxed ? 3004 : 3005, this.blockPosition(), 0);
            stack.hurtAndBreak(1, player, user -> user.broadcastBreakEvent(hand));
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    private void usePlayerItem(Player player, InteractionHand hand, ItemStack stack) {
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
    }

    @Override
    public boolean readyForShearing() {
        return this.isAlive() && this.getAntennaItem().is(CopperAge.SHEARABLE_FROM_GOLEM);
    }

    @Override
    public void shear(SoundSource source) {
        for (ItemStack flower : this.cutFlower(source)) {
            this.spawnAtLocation(flower, 1.5F);
        }
    }

    private List<ItemStack> cutFlower(SoundSource source) {
        this.level.playSound(null, this, ModSounds.COPPER_GOLEM_SHEAR.get(), source, 1.0F, 1.0F);
        ItemStack flower = this.getAntennaItem();
        this.setAntennaItem(ItemStack.EMPTY);
        return List.of(flower);
    }

    @Override
    public boolean isShearable(@NotNull ItemStack item, Level level, BlockPos pos) {
        return this.readyForShearing();
    }

    @NotNull
    @Override
    public List<ItemStack> onSheared(@Nullable Player player, @NotNull ItemStack item, Level level, BlockPos pos, int fortune) {
        if (level.isClientSide) {
            return List.of();
        }
        this.gameEvent(GameEvent.SHEAR, player);
        return this.cutFlower(player == null ? SoundSource.BLOCKS : SoundSource.PLAYERS);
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
        if (this.level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
            if (open) {
                ((ChestBlockEntityAccessor) chest).getOpenersCounter().incrementOpeners(null, this.level, pos, chest.getBlockState());
            } else if (ChestBlockEntity.getOpenCount(this.level, pos) > 0) {
                ((ChestBlockEntityAccessor) chest).getOpenersCounter().decrementOpeners(null, this.level, pos, chest.getBlockState());
            }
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
            this.spinTick = this.tickCount + this.random.nextInt(200, 240);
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
    protected float getStandingEyeHeight(net.minecraft.world.entity.Pose pose, net.minecraft.world.entity.EntityDimensions size) {
        return 0.8125F;
    }

    @Override
    public Vec3 getLeashOffset() {
        return new Vec3(0.0D, 0.75F * this.getEyeHeight(), 0.0D);
    }

    public enum Action {
        IDLE, GETTING_ITEM, GETTING_NO_ITEM, DROPPING_ITEM, DROPPING_NO_ITEM
    }
}
