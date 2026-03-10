package it.bitrule.serverpulse.nats.utils;

import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class MultiValuedMap<K, V> {

    private final @NonNull Map<K, List<V>> entries = new ConcurrentHashMap<>();

    /**
     * Put a new value to the map using the associated key
     * @param key the key of the map
     * @param value the value of the map
     */
    public void put(final @NonNull K key, final @NonNull V value) {
        this.entries.computeIfAbsent(key, k -> new ArrayList<>()).add(value);
    }

    public void putAll(final @NonNull K key, final @NonNull List<V> values) {
        this.entries.computeIfAbsent(key, k -> new ArrayList<>()).addAll(values);
    }

    /**
     * Get the values of the map using the associated key
     * @param key the key of the map
     * @return the values of the map
     */
    public @Nullable List<V> get(final @NonNull K key) {
        return this.entries.get(key);
    }

    /**
     * Clear the associated values of the key that match in the map
     * @param key the key of the map
     * @return the values of the map
     */
    public @Nullable List<V> clearKey(final @NonNull K key) {
        return this.entries.remove(key);
    }

    /**
     * Remove the value at the index of the entries associated with the key
     * @param key the key of the map
     * @param index the index of the value
     * @return the value at the index
     */
    public @Nullable V remove(final @NonNull K key, final int index) {
        final List<V> values = this.entries.get(key);
        if (values == null || values.isEmpty()) return null;

        return values.remove(index);
    }

    /**
     * Get the first value of the map using the associated key
     * @param key the key of the map
     * @return the first value of the map
     */
    public @Nullable V getFirst(final @NonNull K key) {
        final List<V> values = this.entries.get(key);
        if (values == null || values.isEmpty()) return null;

        return values.getFirst();
    }

    /**
     * Get the last value of the map using the associated key
     * @param key the key of the map
     * @return the last value of the map
     */
    public @Nullable V getLast(final @NonNull K key) {
        final List<V> values = this.entries.get(key);
        if (values == null || values.isEmpty()) return null;

        return values.getLast();
    }
}