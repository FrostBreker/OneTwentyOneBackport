package fr.frostbreker.onetwentyone.common.compat;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.init.ModCreativeTabs;
import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.registries.IForgeRegistryEntry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/** The objects of one registry, in registration order. */
public final class DeferredRegister<R> {
    private static final List<DeferredRegister<?>> ALL = new ArrayList<>();
    private final Class<?> type;
    private final List<RegistryObject<? extends R>> entries = new ArrayList<>();

    private DeferredRegister(Class<?> type) {
        this.type = type;
        ALL.add(this);
    }

    public static <R> DeferredRegister<R> create(Class<? super R> type) {
        return new DeferredRegister<>(type);
    }

    /** Registers every object of the type of the event. */
    public static <R extends IForgeRegistryEntry<R>> void onRegister(RegistryEvent.Register<R> event) {
        // Not with iterators: the first use of a class can add entries to the lists of the other registries.
        for (int i = 0; i < ALL.size(); i++) {
            DeferredRegister<?> register = ALL.get(i);
            if (register.type == event.getGenericType()) {
                for (int entry = 0; entry < register.entries.size(); entry++) {
                    RegistryObject<?> holder = register.entries.get(entry);
                    @SuppressWarnings("unchecked")
                    R value = (R) holder.get();
                    if (value.getRegistryName() == null) {
                        value.setRegistryName(holder.getId());
                    }
                    event.getRegistry().register(value);
                }
            }
        }
    }

    public <T extends R> RegistryObject<T> register(String name, Supplier<? extends T> factory) {
        ResourceLocation id = OneTwentyOneMod.id(name);
        RegistryObject<T> holder = new RegistryObject<>(id, () -> named(factory.get(), OneTwentyOneMod.MOD_ID + "." + name));
        this.entries.add(holder);
        return holder;
    }

    private static <T> T named(T made, String key) {
        if (made instanceof Block block) {
            block.setTranslationKey(key);
        } else if (made instanceof Item item) {
            if (!(item instanceof ItemBlock)) {
                item.setTranslationKey(key);
            }
            item.setCreativeTab(ModCreativeTabs.MAIN);
        } else if (made instanceof Enchantment enchantment) {
            enchantment.setName(key);
        }
        return made;
    }

    public List<RegistryObject<? extends R>> getEntries() {
        return Collections.unmodifiableList(this.entries);
    }
}
