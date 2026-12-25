package fr.frostbreker.onetwentyone.spring;

import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.common.util.Constants;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/** The cacti of full height that will flower, and when. */
public class CactusBuds extends WorldSavedData {
    private static final String NAME = "onetwentyone_cactus_buds";
    private final Map<BlockPos, Long> buds = new HashMap<>();

    public CactusBuds(String name) {
        super(name);
    }

    static CactusBuds of(World level) {
        CactusBuds data = (CactusBuds) level.getPerWorldStorage().getOrLoadData(CactusBuds.class, NAME);
        if (data == null) {
            data = new CactusBuds(NAME);
            level.getPerWorldStorage().setData(NAME, data);
        }
        return data;
    }

    /** The flower opens after eight turns of the random ticks. */
    void add(World level, BlockPos cactus) {
        int speed = Math.max(level.getGameRules().getInt("randomTickSpeed"), 1);
        double wait = 0.0D;
        for (int i = 0; i < 8; i++) {
            wait -= Math.log(1.0D - level.rand.nextDouble()) * 4096.0D / speed;
        }
        this.buds.put(cactus.toImmutable(), level.getTotalWorldTime() + (long) wait);
        this.markDirty();
    }

    void tick(World level) {
        if (this.buds.isEmpty()) {
            return;
        }
        for (Iterator<Map.Entry<BlockPos, Long>> entries = this.buds.entrySet().iterator(); entries.hasNext(); ) {
            Map.Entry<BlockPos, Long> bud = entries.next();
            if (bud.getValue() <= level.getTotalWorldTime() && level.isBlockLoaded(bud.getKey())) {
                if (level.getBlockState(bud.getKey()).getBlock() == Blocks.CACTUS) {
                    SpringEvents.flower(level, bud.getKey());
                }
                entries.remove();
                this.markDirty();
            }
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        NBTTagList list = tag.getTagList("buds", Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < list.tagCount(); i++) {
            this.buds.put(NBTUtil.getPosFromTag(list.getCompoundTagAt(i)), list.getCompoundTagAt(i).getLong("time"));
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        NBTTagList list = new NBTTagList();
        this.buds.forEach((pos, time) -> {
            NBTTagCompound bud = NBTUtil.createPosTag(pos);
            bud.setLong("time", time);
            list.appendTag(bud);
        });
        tag.setTag("buds", list);
        return tag;
    }
}
