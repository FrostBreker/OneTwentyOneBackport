package fr.frostbreker.onetwentyone.map;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** The map to the trial chambers that a journeyman cartographer sells. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class TrialMaps {
    private static final TagKey<Structure> DESTINATIONS = TagKey.create(Registries.STRUCTURE, OneTwentyOneMod.id("on_trial_chambers_maps"));
    private static final int COLOR = 0xC26B4C;
    /** A red cross with this turn is drawn as the mark of the trial chambers: the kinds of marks of 1.20.1 are a closed list. */
    private static final byte MARK_TURN = 4;

    private TrialMaps() {
    }

    public static boolean isTrialMark(MapDecoration mark) {
        return mark.getType() == MapDecoration.Type.RED_X && mark.getRot() == MARK_TURN;
    }

    @SubscribeEvent
    public static void onTrades(VillagerTradesEvent event) {
        if (event.getType() == VillagerProfession.CARTOGRAPHER) {
            event.getTrades().get(3).add(TrialMaps::offer);
        }
    }

    private static MerchantOffer offer(Entity trader, RandomSource random) {
        if (!(trader.level() instanceof ServerLevel level)) {
            return null;
        }
        BlockPos chambers = level.findNearestMapStructure(DESTINATIONS, trader.blockPosition(), 100, true);
        return chambers == null ? null : new MerchantOffer(new ItemStack(Items.EMERALD, 12), new ItemStack(Items.COMPASS), create(level, chambers), 12, 10, 0.2F);
    }

    public static ItemStack create(ServerLevel level, BlockPos chambers) {
        ItemStack map = MapItem.create(level, chambers.getX(), chambers.getZ(), (byte) 2, true, true);
        MapItem.renderBiomePreviewMap(level, map);
        CompoundTag mark = new CompoundTag();
        mark.putString("id", "+");
        mark.putByte("type", MapDecoration.Type.RED_X.getIcon());
        mark.putDouble("x", chambers.getX());
        mark.putDouble("z", chambers.getZ());
        mark.putDouble("rot", 90.0D);
        ListTag marks = new ListTag();
        marks.add(mark);
        map.getOrCreateTag().put("Decorations", marks);
        map.getOrCreateTagElement("display").putInt("MapColor", COLOR);
        map.setHoverName(Component.translatable("filled_map.onetwentyone.trial_chambers"));
        return map;
    }
}
