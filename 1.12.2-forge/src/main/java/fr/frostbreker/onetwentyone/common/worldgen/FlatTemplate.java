package fr.frostbreker.onetwentyone.common.worldgen;

import com.github.bsideup.jabel.Desugar;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.Flat;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityLockableLoot;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;

import javax.annotation.Nullable;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.BiFunction;

/** A structure file of the later versions: blocks by name, placed with their nearest equivalent. */
public final class FlatTemplate {
    private static final Map<ResourceLocation, FlatTemplate> CACHE = new HashMap<>();

    @Desugar
    public record Info(BlockPos pos, @Nullable IBlockState state, @Nullable NBTTagCompound nbt) {
    }

    /** A connection to another piece: it points to the direction of {@code front}. */
    @Desugar
    public record Jigsaw(BlockPos pos, EnumFacing front, EnumFacing top, String name, String target, String pool, boolean rollable, int placementPriority,
                         int selectionPriority) {
        public Jigsaw rotate(Rotation rotation) {
            return new Jigsaw(FlatTemplate.rotate(this.pos, rotation), rotation.rotate(this.front), rotation.rotate(this.top), this.name, this.target, this.pool,
                    this.rollable, this.placementPriority, this.selectionPriority);
        }

        /** Whether the two places face each other and have matching names. */
        public boolean canAttach(Jigsaw other) {
            return this.front == other.front.getOpposite() && (this.rollable || this.top == other.top) && this.target.equals(other.name);
        }
    }

    private final BlockPos size;
    private final List<Info> blocks = new ArrayList<>();
    private final List<Jigsaw> jigsaws = new ArrayList<>();
    private final List<NBTTagCompound> entities = new ArrayList<>();

    private FlatTemplate(NBTTagCompound tag) {
        this.size = pos(tag.getTagList("size", 3));
        NBTTagList palette = tag.getTagList("palette", 10);
        for (NBTBase entry : tag.getTagList("blocks", 10)) {
            NBTTagCompound block = (NBTTagCompound) entry;
            NBTTagCompound state = palette.getCompoundTagAt(block.getInteger("state"));
            BlockPos pos = pos(block.getTagList("pos", 3));
            NBTTagCompound nbt = block.hasKey("nbt") ? block.getCompoundTag("nbt") : null;
            Map<String, String> properties = new HashMap<>();
            NBTTagCompound values = state.getCompoundTag("Properties");
            for (String key : values.getKeySet()) {
                properties.put(key, values.getString(key));
            }
            if (state.getString("Name").equals("minecraft:jigsaw") && nbt != null) {
                String[] orientation = properties.get("orientation").split("_");
                this.jigsaws.add(new Jigsaw(pos, EnumFacing.byName(orientation[0]), EnumFacing.byName(orientation[1]), nbt.getString("name"), nbt.getString("target"),
                        nbt.getString("pool"), nbt.getString("joint").equals("rollable"), nbt.getInteger("placement_priority"), nbt.getInteger("selection_priority")));
                this.blocks.add(new Info(pos, finalState(nbt.getString("final_state")), null));
            } else {
                String name = state.getString("Name");
                this.blocks.add(new Info(pos, Flat.state(name, properties), data(name, nbt)));
            }
        }
        this.openBarrels();
        for (NBTBase entity : tag.getTagList("entities", 10)) {
            this.entities.add((NBTTagCompound) entity);
        }
    }

    /** The game has no barrels yet, and a chest under a full block never opens: a dropper stands there. */
    private void openBarrels() {
        Map<BlockPos, IBlockState> states = new HashMap<>();
        this.blocks.forEach(info -> states.put(info.pos, info.state));
        this.blocks.replaceAll(info -> {
            IBlockState above = states.get(info.pos.up());
            boolean isShut = info.nbt != null && info.nbt.getString("id").equals("minecraft:barrel") && above != null && above.isNormalCube();
            return isShut ? new Info(info.pos, Blocks.DROPPER.getDefaultState().withProperty(BlockDispenser.FACING, EnumFacing.UP), info.nbt) : info;
        });
    }

    private static @Nullable IBlockState finalState(String text) {
        Map<String, String> properties = new HashMap<>();
        int start = text.indexOf('[');
        if (start >= 0) {
            for (String part : text.substring(start + 1, text.length() - 1).split(",")) {
                properties.put(part.substring(0, part.indexOf('=')), part.substring(part.indexOf('=') + 1));
            }
        }
        return Flat.state(start < 0 ? text : text.substring(0, start), properties);
    }

    /** The color of a bed and the plant in a pot are in the names of the later blocks, and in the block entities of this version. */
    private static @Nullable NBTTagCompound data(String name, @Nullable NBTTagCompound nbt) {
        if (name.endsWith("_bed")) {
            String color = name.substring(name.indexOf(':') + 1, name.length() - 4);
            NBTTagCompound bed = new NBTTagCompound();
            for (EnumDyeColor dye : EnumDyeColor.values()) {
                if (dye.getName().equals(color.equals("light_gray") ? "silver" : color)) {
                    bed.setInteger("color", dye.getMetadata());
                }
            }
            return bed;
        }
        if (name.equals("minecraft:potted_dead_bush")) {
            NBTTagCompound pot = new NBTTagCompound();
            pot.setString("Item", "minecraft:deadbush");
            return pot;
        }
        return nbt;
    }

    public static FlatTemplate get(ResourceLocation id) {
        return CACHE.computeIfAbsent(id, key -> {
            String path = "/data/" + key.getNamespace() + "/structures/" + key.getPath() + ".nbt";
            try (InputStream in = FlatTemplate.class.getResourceAsStream(path)) {
                if (in == null) {
                    throw new IllegalStateException("Missing structure " + path);
                }
                return new FlatTemplate(CompressedStreamTools.readCompressed(in));
            } catch (IOException e) {
                throw new IllegalStateException("Cannot read " + path, e);
            }
        });
    }

    private static BlockPos pos(NBTTagList list) {
        return new BlockPos(list.getIntAt(0), list.getIntAt(1), list.getIntAt(2));
    }

    public BlockPos size() {
        return this.size;
    }

    public List<Jigsaw> jigsaws() {
        return this.jigsaws;
    }

    /** A position of the template after the rotation around its first corner. */
    public static BlockPos rotate(BlockPos pos, Rotation rotation) {
        return switch (rotation) {
            case CLOCKWISE_90 -> new BlockPos(-pos.getZ(), pos.getY(), pos.getX());
            case CLOCKWISE_180 -> new BlockPos(-pos.getX(), pos.getY(), -pos.getZ());
            case COUNTERCLOCKWISE_90 -> new BlockPos(pos.getZ(), pos.getY(), -pos.getX());
            default -> pos;
        };
    }

    public StructureBoundingBox bounds(BlockPos origin, Rotation rotation) {
        BlockPos end = origin.add(rotate(this.size.add(-1, -1, -1), rotation));
        return StructureBoundingBox.createProper(origin.getX(), origin.getY(), origin.getZ(), end.getX(), end.getY(), end.getZ());
    }

    /**
     * Builds the part of a room that lies within the area. The neighbors of the blocks are not told, and nothing falls off a wall that is not there yet.
     *
     * @param change the block to place instead of another
     */
    public void place(World level, BlockPos origin, Rotation rotation, StructureBoundingBox area, BiFunction<IBlockState, Random, IBlockState> change) {
        List<BlockPos> places = new ArrayList<>();
        List<IBlockState> states = new ArrayList<>();
        boolean restoring = level.restoringBlockSnapshots;
        level.restoringBlockSnapshots = true;
        for (boolean isSolid : new boolean[]{true, false}) {
            for (Info info : this.blocks) {
                IBlockState state = info.state == null ? Blocks.AIR.getDefaultState() : info.state;
                BlockPos pos = origin.add(rotate(info.pos, rotation));
                if (state.isFullCube() != isSolid || !area.isVecInside(pos)) {
                    continue;
                }
                Random random = new Random(MathHelper.getPositionRandom(pos));
                state = change.apply(state, random).withRotation(rotation);
                level.setBlockState(pos, state, 2 | 16);
                TileEntity tile = info.nbt == null ? null : level.getTileEntity(pos);
                if (tile != null) {
                    load(tile, info.nbt, pos, random);
                }
                if (!isSolid && !C.isAir(state)) {
                    places.add(pos);
                    states.add(state);
                }
            }
        }
        // Chests turn to each other, and hooks without their wall are gone.
        for (int i = 0; i < places.size(); i++) {
            IBlockState there = level.getBlockState(places.get(i));
            if (there != states.get(i) && (C.isAir(there) || there.getBlock() instanceof BlockChest)) {
                level.setBlockState(places.get(i), states.get(i), 2 | 16);
            }
        }
        level.restoringBlockSnapshots = restoring;
    }

    private static void load(TileEntity tile, NBTTagCompound nbt, BlockPos pos, Random random) {
        NBTTagCompound tag = tile.writeToNBT(new NBTTagCompound());
        tag.merge(nbt);
        tag.setInteger("x", pos.getX());
        tag.setInteger("y", pos.getY());
        tag.setInteger("z", pos.getZ());
        if (tag.hasKey("LootTable")) {
            tag.setLong("LootTableSeed", random.nextLong());
        }
        tile.readFromNBT(tag);
        tile.markDirty();
    }

    /** @param air false: the air of the template leaves the blocks of the world */
    public void place(World level, BlockPos origin, Rotation rotation, Random random, boolean air) {
        List<BlockPos> updates = new ArrayList<>();
        for (Info info : this.blocks) {
            if (info.state == null || !air && C.isAir(info.state)) {
                continue;
            }
            BlockPos pos = origin.add(rotate(info.pos, rotation));
            IBlockState state = info.state.withRotation(rotation);
            level.setBlockState(pos, state, 2 | 16);
            if (info.nbt != null && info.nbt.hasKey("LootTable") && level.getTileEntity(pos) instanceof TileEntityLockableLoot container) {
                container.setLootTable(new ResourceLocation(info.nbt.getString("LootTable")), random.nextLong());
            }
        }
        for (BlockPos pos : updates) {
            level.neighborChanged(pos, level.getBlockState(pos).getBlock(), pos);
        }
        for (NBTTagCompound entity : this.entities) {
            NBTTagCompound nbt = entity.getCompoundTag("nbt").copy();
            NBTTagList at = entity.getTagList("pos", 6);
            double x = at.getDoubleAt(0);
            double z = at.getDoubleAt(2);
            Vec3d turned = switch (rotation) {
                case CLOCKWISE_90 -> new Vec3d(1.0D - z, at.getDoubleAt(1), x);
                case CLOCKWISE_180 -> new Vec3d(1.0D - x, at.getDoubleAt(1), 1.0D - z);
                case COUNTERCLOCKWISE_90 -> new Vec3d(z, at.getDoubleAt(1), 1.0D - x);
                default -> new Vec3d(x, at.getDoubleAt(1), z);
            };
            nbt.removeTag("UUID");
            nbt.removeTag("Pos");
            Entity created = EntityList.createEntityFromNBT(nbt, level);
            if (created != null) {
                created.setLocationAndAngles(origin.getX() + turned.x, origin.getY() + turned.y, origin.getZ() + turned.z,
                        created.getRotatedYaw(rotation), created.rotationPitch);
                level.spawnEntity(created);
            }
        }
    }
}
