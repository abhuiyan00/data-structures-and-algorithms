package dsa.hashing;

import dsa.complexity.Counter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A hash table that resolves collisions inside the table itself, with the probe sequence as
 * a parameter.
 *
 * <p>Chaining pays a pointer and an allocation per entry and never runs out of room. Open
 * addressing pays neither, keeps the entries contiguous — which is why it is usually faster
 * in practice despite identical asymptotics — and in exchange must never exceed a load
 * factor of one and must answer two awkward questions: which slot to try next, and what to
 * leave behind when an entry is deleted.
 *
 * <h2>Probe sequences</h2>
 * <ul>
 *   <li>{@link Probe#LINEAR} tries {@code h, h+1, h+2, ...}. Cache-friendly and simple, but
 *       it suffers <em>primary clustering</em>: any two keys whose probes meet share the
 *       entire remaining sequence, so occupied runs merge and grow, and each merge makes the
 *       next collision likelier. The counted test shows the probe count rising sharply as
 *       the load factor approaches the limit.
 *   <li>{@link Probe#QUADRATIC} tries {@code h + i(i+1)/2}. The triangular offsets are not
 *       decoration: for a power-of-two table that particular sequence is guaranteed to visit
 *       every slot, whereas the obvious {@code h + i*i} visits only half and can loop
 *       forever on a table that still has free slots. It breaks up primary clusters but
 *       keys that hash to the same slot still share a sequence — secondary clustering.
 *   <li>{@link Probe#DOUBLE_HASHING} tries {@code h1 + i * h2(key)} with {@code h2} forced
 *       odd so it is coprime with the power-of-two capacity and the sequence therefore
 *       covers the whole table. Two keys now share a sequence only if they agree on both
 *       hashes, which removes secondary clustering too.
 * </ul>
 *
 * <h2>Deletion</h2>
 * <p>A deleted slot cannot simply be emptied. A lookup stops at the first empty slot, so
 * emptying a slot in the middle of a probe run makes every key after it in that run
 * unreachable — the entry is still present and {@code get} returns null. The fix is a
 * tombstone: a marker that is skipped by lookup but reused by insertion. The price is that
 * tombstones count towards the effective load, so a table with many deletions must be
 * rebuilt even though its size never grew, which {@link #rehash} does on the next resize.
 */
public final class OpenAddressingHashMap<K, V> implements IMap<K, V> {

    public enum Probe {
        LINEAR,
        QUADRATIC,
        DOUBLE_HASHING
    }

    private static final int DEFAULT_CAPACITY = 16;
    private static final double DEFAULT_MAX_LOAD = 0.5;

    /** Distinguishes "never used" from "used and deleted" — see the class comment. */
    private static final Object TOMBSTONE = new Object();

    private Object[] keys;
    private Object[] values;
    private int size;
    private int used;
    private final Probe probe;
    private final double maxLoad;

    public OpenAddressingHashMap() {
        this(Probe.DOUBLE_HASHING, DEFAULT_CAPACITY, DEFAULT_MAX_LOAD);
    }

    public OpenAddressingHashMap(Probe probe) {
        this(probe, DEFAULT_CAPACITY, DEFAULT_MAX_LOAD);
    }

    public OpenAddressingHashMap(Probe probe, int capacity, double maxLoad) {
        if (Integer.bitCount(capacity) != 1) {
            throw new IllegalArgumentException("capacity must be a power of two, was " + capacity);
        }
        if (maxLoad <= 0.0 || maxLoad >= 1.0) {
            throw new IllegalArgumentException("max load must lie in (0, 1), was " + maxLoad);
        }
        this.probe = probe;
        this.maxLoad = maxLoad;
        this.keys = new Object[capacity];
        this.values = new Object[capacity];
    }

    private int slot(K key, int attempt) {
        int mask = keys.length - 1;
        int h = SeparateChainingHashMap.spread(key);
        return switch (probe) {
            case LINEAR -> (h + attempt) & mask;
            case QUADRATIC -> (h + (attempt * (attempt + 1)) / 2) & mask;
            case DOUBLE_HASHING -> (h + attempt * secondHash(h)) & mask;
        };
    }

    /** Forced odd, so it is coprime with a power-of-two capacity and the probe covers the table. */
    private static int secondHash(int h) {
        return ((h >>> 7) | 1);
    }

    @SuppressWarnings("unchecked")
    @Override
    public V put(K key, V value, Counter c) {
        int firstTombstone = -1;
        for (int attempt = 0; attempt < keys.length; attempt++) {
            int i = slot(key, attempt);
            c.probe();
            Object k = keys[i];
            if (k == null) {
                int target = firstTombstone >= 0 ? firstTombstone : i;
                c.move();
                if (keys[target] == null) {
                    used++;
                }
                keys[target] = key;
                values[target] = value;
                size++;
                if ((double) used / keys.length > maxLoad) {
                    rehash(keys.length * 2, c);
                }
                return null;
            }
            if (k == TOMBSTONE) {
                if (firstTombstone < 0) {
                    firstTombstone = i;
                }
                continue;
            }
            c.comparison();
            if (Objects.equals(k, key)) {
                V old = (V) values[i];
                c.move();
                values[i] = value;
                return old;
            }
        }
        rehash(keys.length * 2, c);
        return put(key, value, c);
    }

    @SuppressWarnings("unchecked")
    @Override
    public V get(K key, Counter c) {
        int i = find(key, c);
        return i < 0 ? null : (V) values[i];
    }

    @Override
    public boolean containsKey(K key, Counter c) {
        return find(key, c) >= 0;
    }

    @SuppressWarnings("unchecked")
    @Override
    public V remove(K key, Counter c) {
        int i = find(key, c);
        if (i < 0) {
            return null;
        }
        V old = (V) values[i];
        c.move();
        keys[i] = TOMBSTONE;
        values[i] = null;
        size--;
        return old;
    }

    /** @return the slot holding {@code key}, or {@code -1}. Stops at the first never-used slot. */
    private int find(K key, Counter c) {
        for (int attempt = 0; attempt < keys.length; attempt++) {
            int i = slot(key, attempt);
            c.probe();
            Object k = keys[i];
            if (k == null) {
                return -1;
            }
            if (k == TOMBSTONE) {
                continue;
            }
            c.comparison();
            if (Objects.equals(k, key)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int size(Counter c) {
        return size;
    }

    @SuppressWarnings("unchecked")
    @Override
    public List<K> keys(Counter c) {
        List<K> out = new ArrayList<>(size);
        for (Object k : keys) {
            if (k != null && k != TOMBSTONE) {
                c.probe();
                out.add((K) k);
            }
        }
        return out;
    }

    @Override
    public void clear(Counter c) {
        keys = new Object[DEFAULT_CAPACITY];
        values = new Object[DEFAULT_CAPACITY];
        size = 0;
        used = 0;
    }

    @Override
    public double loadFactor() {
        return (double) size / keys.length;
    }

    public int capacity() {
        return keys.length;
    }

    /** Slots occupied by a live entry or a tombstone. What the resize decision actually watches. */
    public double occupancy() {
        return (double) used / keys.length;
    }

    /** Rebuilds at the new capacity, which is also the only thing that clears tombstones. */
    @SuppressWarnings("unchecked")
    private void rehash(int newCapacity, Counter c) {
        Object[] oldKeys = keys;
        Object[] oldValues = values;
        keys = new Object[newCapacity];
        values = new Object[newCapacity];
        size = 0;
        used = 0;
        for (int i = 0; i < oldKeys.length; i++) {
            Object k = oldKeys[i];
            if (k != null && k != TOMBSTONE) {
                put((K) k, (V) oldValues[i], c);
            }
        }
    }
}
