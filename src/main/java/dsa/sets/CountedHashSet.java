package dsa.sets;

import dsa.complexity.Counter;
import dsa.hashing.IMap;
import dsa.hashing.SeparateChainingHashMap;
import java.util.List;

/**
 * A set built on a map, because a set <em>is</em> a map whose values carry no information.
 *
 * <p>The delegation is the lesson. Every operation here is one line, and none of the hash
 * table's difficulty — probing, load factors, tombstones — reappears. Where two abstract
 * data types differ only in what they remember, implementing one in terms of the other is
 * cheaper than a second implementation and cannot drift out of step with it.
 *
 * <p>The set operations at the bottom are the ones from the discrete mathematics course:
 * union, intersection and difference, each linear in the size of the smaller operand
 * because membership is constant.
 */
public final class CountedHashSet<T> {

    private static final Object PRESENT = new Object();

    private final IMap<T, Object> map;

    public CountedHashSet() {
        this(new SeparateChainingHashMap<>());
    }

    public CountedHashSet(IMap<T, Object> backing) {
        this.map = backing;
    }

    /** @return true if the element was not already present */
    public boolean add(T value, Counter c) {
        return map.put(value, PRESENT, c) == null;
    }

    public boolean contains(T value, Counter c) {
        return map.containsKey(value, c);
    }

    /** @return true if the element was present */
    public boolean remove(T value, Counter c) {
        return map.remove(value, c) != null;
    }

    public int size(Counter c) {
        return map.size(c);
    }

    public boolean isEmpty(Counter c) {
        return map.size(c) == 0;
    }

    public List<T> elements(Counter c) {
        return map.keys(c);
    }

    public void clear(Counter c) {
        map.clear(c);
    }

    public CountedHashSet<T> union(CountedHashSet<T> other, Counter c) {
        CountedHashSet<T> out = new CountedHashSet<>();
        for (T value : elements(c)) {
            out.add(value, c);
        }
        for (T value : other.elements(c)) {
            out.add(value, c);
        }
        return out;
    }

    /** Iterates the smaller set — the difference between {@code O(min)} and {@code O(max)}. */
    public CountedHashSet<T> intersection(CountedHashSet<T> other, Counter c) {
        CountedHashSet<T> smaller = size(c) <= other.size(c) ? this : other;
        CountedHashSet<T> larger = smaller == this ? other : this;
        CountedHashSet<T> out = new CountedHashSet<>();
        for (T value : smaller.elements(c)) {
            if (larger.contains(value, c)) {
                out.add(value, c);
            }
        }
        return out;
    }

    public CountedHashSet<T> difference(CountedHashSet<T> other, Counter c) {
        CountedHashSet<T> out = new CountedHashSet<>();
        for (T value : elements(c)) {
            if (!other.contains(value, c)) {
                out.add(value, c);
            }
        }
        return out;
    }

    public boolean isSubsetOf(CountedHashSet<T> other, Counter c) {
        if (size(c) > other.size(c)) {
            return false;
        }
        for (T value : elements(c)) {
            if (!other.contains(value, c)) {
                return false;
            }
        }
        return true;
    }
}
