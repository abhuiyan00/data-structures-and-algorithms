package dsa.hashing;

import dsa.complexity.Counter;
import java.util.List;

/**
 * A key-to-value dictionary, counted.
 *
 * <p>The claim every hash table makes is amortised constant lookup, and it is conditional in
 * a way the interface cannot express: it holds while the load factor is bounded and the hash
 * function spreads the keys. Both implementations here take a load-factor limit in their
 * constructor, and the test suite includes an adversarial hash — every key colliding — so
 * the conditions are visible as parameters rather than assumed.
 */
public interface IMap<K, V> {

    /** @return the previous value, or {@code null} if the key is new */
    V put(K key, V value, Counter c);

    V get(K key, Counter c);

    /** @return the removed value, or {@code null} if the key was absent */
    V remove(K key, Counter c);

    int size(Counter c);

    boolean containsKey(K key, Counter c);

    List<K> keys(Counter c);

    void clear(Counter c);

    /** Entries divided by buckets. The number the amortised claim is conditional on. */
    double loadFactor();
}
