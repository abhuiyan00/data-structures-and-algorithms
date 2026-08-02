package dsa.hashing;

import dsa.complexity.Counter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A hash table that resolves collisions by chaining: each bucket holds a list.
 *
 * <p>The cost of a lookup is one hash plus a walk of the chain, so the expected cost is
 * {@code 1 + load factor} and the worst case is {@code n} when every key collides. Rehashing
 * at a load factor of {@link #DEFAULT_MAX_LOAD} keeps the expectation constant; the counted
 * test forces the worst case with a hash that returns zero for every key and shows the
 * lookup degrading to linear, because a structure whose guarantee is probabilistic should be
 * measured on the input that breaks it, not only on the one that flatters it.
 *
 * <p>{@code spread} exists because {@code hashCode} is written by the key's author and is
 * often poor in its low bits — sequential integers, for instance, hash to themselves.
 * Masking with {@code buckets - 1} would then use only those bits. Mixing the high bits down
 * before masking costs one shift and one xor and removes a whole class of pathological
 * input, which is the same fix the JDK's own {@code HashMap} applies.
 */
public final class SeparateChainingHashMap<K, V> implements IMap<K, V> {

    /** Rehash once the table is this full. */
    public static final double DEFAULT_MAX_LOAD = 0.75;

    private static final int DEFAULT_CAPACITY = 16;

    private static final class Entry<K, V> {
        final K key;
        V value;
        Entry<K, V> next;

        Entry(K key, V value, Entry<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private Entry<K, V>[] buckets;
    private int size;
    private final double maxLoad;

    public SeparateChainingHashMap() {
        this(DEFAULT_CAPACITY, DEFAULT_MAX_LOAD);
    }

    @SuppressWarnings("unchecked")
    public SeparateChainingHashMap(int capacity, double maxLoad) {
        if (Integer.bitCount(capacity) != 1) {
            throw new IllegalArgumentException("capacity must be a power of two, was " + capacity);
        }
        if (maxLoad <= 0.0) {
            throw new IllegalArgumentException("max load must be positive, was " + maxLoad);
        }
        this.buckets = new Entry[capacity];
        this.maxLoad = maxLoad;
    }

    /** Mixes the high bits down so a key with poor low bits still spreads. */
    static int spread(Object key) {
        int h = key == null ? 0 : key.hashCode();
        return (h ^ (h >>> 16)) & 0x7fffffff;
    }

    private int bucketOf(K key) {
        return spread(key) & (buckets.length - 1);
    }

    @Override
    public V put(K key, V value, Counter c) {
        c.probe();
        int index = bucketOf(key);
        for (Entry<K, V> e = buckets[index]; e != null; e = e.next) {
            c.comparison();
            if (Objects.equals(e.key, key)) {
                V old = e.value;
                c.move();
                e.value = value;
                return old;
            }
        }
        c.move();
        buckets[index] = new Entry<>(key, value, buckets[index]);
        size++;
        if (loadFactor() > maxLoad) {
            rehash(buckets.length * 2, c);
        }
        return null;
    }

    @Override
    public V get(K key, Counter c) {
        c.probe();
        for (Entry<K, V> e = buckets[bucketOf(key)]; e != null; e = e.next) {
            c.comparison();
            if (Objects.equals(e.key, key)) {
                return e.value;
            }
        }
        return null;
    }

    @Override
    public V remove(K key, Counter c) {
        c.probe();
        int index = bucketOf(key);
        Entry<K, V> previous = null;
        for (Entry<K, V> e = buckets[index]; e != null; e = e.next) {
            c.comparison();
            if (Objects.equals(e.key, key)) {
                c.move();
                if (previous == null) {
                    buckets[index] = e.next;
                } else {
                    previous.next = e.next;
                }
                size--;
                return e.value;
            }
            previous = e;
        }
        return null;
    }

    @Override
    public boolean containsKey(K key, Counter c) {
        c.probe();
        for (Entry<K, V> e = buckets[bucketOf(key)]; e != null; e = e.next) {
            c.comparison();
            if (Objects.equals(e.key, key)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int size(Counter c) {
        return size;
    }

    @Override
    public List<K> keys(Counter c) {
        List<K> out = new ArrayList<>(size);
        for (Entry<K, V> bucket : buckets) {
            for (Entry<K, V> e = bucket; e != null; e = e.next) {
                c.probe();
                out.add(e.key);
            }
        }
        return out;
    }

    @SuppressWarnings("unchecked")
    @Override
    public void clear(Counter c) {
        buckets = new Entry[DEFAULT_CAPACITY];
        size = 0;
    }

    @Override
    public double loadFactor() {
        return (double) size / buckets.length;
    }

    public int capacity() {
        return buckets.length;
    }

    /** Rehashing is linear and happens on a doubling schedule, so it amortises to constant. */
    @SuppressWarnings("unchecked")
    private void rehash(int newCapacity, Counter c) {
        Entry<K, V>[] old = buckets;
        buckets = new Entry[newCapacity];
        for (Entry<K, V> bucket : old) {
            Entry<K, V> e = bucket;
            while (e != null) {
                Entry<K, V> next = e.next;
                int index = bucketOf(e.key);
                c.move();
                e.next = buckets[index];
                buckets[index] = e;
                e = next;
            }
        }
    }
}
