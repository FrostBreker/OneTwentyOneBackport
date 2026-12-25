package fr.frostbreker.onetwentyone.common.compat;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.passive.EntityZombieHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityEntryBuilder;
import net.minecraftforge.registries.IForgeRegistryEntry;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/** A kind of entity, as the later versions describe it. The kinds of the game and of other mods are made on demand. */
public final class EntityType<T extends Entity> extends IForgeRegistryEntry.Impl<EntityType<?>> {
    private static final Map<Class<?>, EntityType<?>> BY_CLASS = new HashMap<>();
    private static int nextId;
    public static final EntityType<EntityArmorStand> ARMOR_STAND = of(EntityArmorStand.class);
    public static final EntityType<EntityBat> BAT = of(EntityBat.class);
    public static final EntityType<EntityChicken> CHICKEN = of(EntityChicken.class);
    public static final EntityType<EntityCow> COW = of(EntityCow.class);
    public static final EntityType<EntityEnderCrystal> END_CRYSTAL = of(EntityEnderCrystal.class);
    public static final EntityType<EntityIronGolem> IRON_GOLEM = of(EntityIronGolem.class);
    public static final EntityType<EntityLightningBolt> LIGHTNING_BOLT = of(EntityLightningBolt.class);
    public static final EntityType<EntityMooshroom> MOOSHROOM = of(EntityMooshroom.class);
    public static final EntityType<EntityPig> PIG = of(EntityPig.class);
    public static final EntityType<EntityPlayer> PLAYER = of(EntityPlayer.class);
    public static final EntityType<EntitySheep> SHEEP = of(EntitySheep.class);
    public static final EntityType<EntitySilverfish> SILVERFISH = of(EntitySilverfish.class);
    public static final EntityType<EntitySlime> SLIME = of(EntitySlime.class);
    public static final EntityType<EntityWolf> WOLF = of(EntityWolf.class);
    public static final EntityType<EntityZombie> ZOMBIE = of(EntityZombie.class);
    public static final EntityType<EntityZombieHorse> ZOMBIE_HORSE = of(EntityZombieHorse.class);
    private final Class<T> entity;
    private final @Nullable Function<World, ? extends T> factory;
    private EnumCreatureType category = EnumCreatureType.CREATURE;
    private float width;
    private float height;
    private int range = 5;
    private int interval = 3;
    private boolean fireproof;
    private @Nullable ResourceLocation id;
    private @Nullable String key;

    private EntityType(Class<T> entity, @Nullable Function<World, ? extends T> factory) {
        this.entity = entity;
        this.factory = factory;
        BY_CLASS.put(entity, this);
    }

    @SuppressWarnings("unchecked")
    private static <T extends Entity> EntityType<T> of(Class<T> entity) {
        EntityType<?> known = BY_CLASS.get(entity);
        return known == null ? new EntityType<>(entity, null) : (EntityType<T>) known;
    }

    public static EntityType<?> of(Entity entity) {
        return entity instanceof EntityPlayer ? PLAYER : of(entity.getClass());
    }

    public Class<T> entityClass() {
        return this.entity;
    }

    public float getWidth() {
        return this.width;
    }

    public float getHeight() {
        return this.height;
    }

    public EnumCreatureType getCategory() {
        return this.category;
    }

    public boolean fireImmune() {
        return this.fireproof;
    }

    public @Nullable T create(World level) {
        return this.factory == null ? this.entity.cast(EntityList.newEntity(this.entity, level)) : this.factory.apply(level);
    }

    /** Gives this kind the name of one of the game, whose place it takes. */
    public EntityType<T> replace(ResourceLocation id, String key) {
        this.id = id;
        this.key = key;
        return this;
    }

    /** The entry that the registry of the game wants. */
    @SuppressWarnings("unchecked")
    public EntityEntry entry() {
        ResourceLocation id = this.id == null ? this.getRegistryName() : this.id;
        return EntityEntryBuilder.create().entity(this.entity).factory((Function<World, Entity>) (Function<?, ?>) this.factory).id(id, nextId++)
                .name(this.key == null ? id.getNamespace() + "." + id.getPath() : this.key).tracker(this.range * 16, this.interval, true).build();
    }

    /** The description of an entity of the mod. */
    public static final class Builder<T extends Entity> {
        private final EntityType<T> type;

        private Builder(EntityType<T> type) {
            this.type = type;
        }

        public static <T extends Entity> Builder<T> of(Class<T> entity, Function<World, ? extends T> factory, @Nullable EnumCreatureType category) {
            EntityType<T> type = new EntityType<>(entity, factory);
            type.category = category;
            return new Builder<>(type);
        }

        public Builder<T> sized(float width, float height) {
            this.type.width = width;
            this.type.height = height;
            return this;
        }

        /** In chunks. */
        public Builder<T> clientTrackingRange(int chunks) {
            this.type.range = chunks;
            return this;
        }

        public Builder<T> updateInterval(int ticks) {
            this.type.interval = ticks;
            return this;
        }

        public Builder<T> fireImmune() {
            this.type.fireproof = true;
            return this;
        }

        public EntityType<T> build(String name) {
            return this.type;
        }
    }
}
