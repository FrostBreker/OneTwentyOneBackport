package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.pot.PotStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

/** Makes the pot a container of one stack, which hoppers can fill and a loot table can choose. */
@Mixin(DecoratedPotBlockEntity.class)
public abstract class DecoratedPotBlockEntityMixin extends BlockEntity implements Container, PotStorage {
    @Unique
    private static final int ONETWENTYONE_WOBBLE_EVENT = 1;

    @Unique
    private ItemStack onetwentyone$stack = ItemStack.EMPTY;
    @Nullable
    @Unique
    private ResourceLocation onetwentyone$lootTable;
    @Unique
    private long onetwentyone$lootSeed;
    @Unique
    private int onetwentyone$wobble = -1;
    @Unique
    private long onetwentyone$wobbleStart;

    private DecoratedPotBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void onetwentyone$save(CompoundTag tag, CallbackInfo info) {
        if (this.onetwentyone$lootTable != null) {
            tag.putString("LootTable", this.onetwentyone$lootTable.toString());
            if (this.onetwentyone$lootSeed != 0L) {
                tag.putLong("LootTableSeed", this.onetwentyone$lootSeed);
            }
        } else if (!this.onetwentyone$stack.isEmpty()) {
            tag.put("item", this.onetwentyone$stack.save(new CompoundTag()));
        }
    }

    @Inject(method = "load", at = @At("TAIL"))
    private void onetwentyone$load(CompoundTag tag, CallbackInfo info) {
        this.onetwentyone$lootTable = tag.contains("LootTable", 8) ? new ResourceLocation(tag.getString("LootTable")) : null;
        this.onetwentyone$lootSeed = tag.getLong("LootTableSeed");
        this.onetwentyone$stack = this.onetwentyone$lootTable == null ? ItemStack.of(tag.getCompound("item")) : ItemStack.EMPTY;
    }

    @Unique
    private void onetwentyone$unpackLoot() {
        if (this.onetwentyone$lootTable != null && this.level instanceof ServerLevel server) {
            ResourceLocation table = this.onetwentyone$lootTable;
            this.onetwentyone$lootTable = null;
            LootParams params = new LootParams.Builder(server).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(this.worldPosition)).create(LootContextParamSets.CHEST);
            server.getServer().getLootData().getLootTable(table).fill(this, params, this.onetwentyone$lootSeed);
        }
    }

    @Override
    public ItemStack onetwentyone$getStack() {
        this.onetwentyone$unpackLoot();
        return this.onetwentyone$stack;
    }

    @Override
    public void onetwentyone$setStack(ItemStack stack) {
        this.onetwentyone$unpackLoot();
        this.onetwentyone$stack = stack;
        this.setChanged();
    }

    @Override
    public void onetwentyone$wobble(int style) {
        if (this.level != null && !this.level.isClientSide) {
            this.level.blockEvent(this.worldPosition, this.getBlockState().getBlock(), ONETWENTYONE_WOBBLE_EVENT, style);
        }
    }

    @Override
    public int onetwentyone$getWobble() {
        return this.onetwentyone$wobble;
    }

    @Override
    public long onetwentyone$getWobbleStart() {
        return this.onetwentyone$wobbleStart;
    }

    @Override
    public boolean triggerEvent(int event, int style) {
        if (this.level != null && event == ONETWENTYONE_WOBBLE_EVENT && (style == TOOK || style == REFUSED)) {
            this.onetwentyone$wobbleStart = this.level.getGameTime();
            this.onetwentyone$wobble = style;
            return true;
        }
        return super.triggerEvent(event, style);
    }

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return this.onetwentyone$getStack().isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot == 0 ? this.onetwentyone$getStack() : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        ItemStack taken = this.getItem(slot).split(count);
        if (!taken.isEmpty()) {
            this.setChanged();
        }
        return taken;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return this.removeItem(slot, this.getMaxStackSize());
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot == 0) {
            this.onetwentyone$setStack(stack);
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        this.onetwentyone$setStack(ItemStack.EMPTY);
    }
}
