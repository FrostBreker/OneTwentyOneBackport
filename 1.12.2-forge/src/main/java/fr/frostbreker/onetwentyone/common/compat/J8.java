package fr.frostbreker.onetwentyone.common.compat;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Unmodifiable collections: the factory methods of later Java versions. */
public final class J8 {
    private J8() {
    }

    @SafeVarargs
    public static <T> List<T> listOf(T... values) {
        return Collections.unmodifiableList(Arrays.asList(values));
    }

    @SafeVarargs
    public static <T> Set<T> setOf(T... values) {
        return Collections.unmodifiableSet(new HashSet<>(Arrays.asList(values)));
    }

    /** Key, value, key, value... */
    @SuppressWarnings("unchecked")
    public static <K, V> Map<K, V> mapOf(K key, V value, Object... more) {
        Map<K, V> map = new HashMap<>();
        map.put(key, value);
        for (int i = 0; i < more.length; i += 2) {
            map.put((K) more[i], (V) more[i + 1]);
        }
        return Collections.unmodifiableMap(map);
    }
}
