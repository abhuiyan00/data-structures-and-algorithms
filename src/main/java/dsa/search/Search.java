package dsa.search;

import dsa.complexity.Counter;
import dsa.complexity.Growth;
import java.util.Comparator;

/**
 * Searching an array for a key.
 *
 * <p>Every implementation but {@link LinearSearch} requires the array to be sorted, and none
 * of them checks. That precondition is the whole trade: sorting costs {@code n log n} once,
 * after which each of {@code m} lookups costs {@code log n} instead of {@code n}. For a
 * single lookup on unsorted data linear search wins outright, and the break-even point is
 * the calculation this package exists to make visible.
 */
public interface Search {

    /**
     * @return index of {@code key}, or {@code -1} if absent. Which index, when the key
     *         occurs more than once, is not specified.
     */
    <T> int indexOf(T[] a, T key, Comparator<? super T> cmp, Counter c);

    String name();

    /** Whether the array must be sorted before the call. */
    boolean requiresSorted();

    Growth expected();

    static <T> int compare(Comparator<? super T> cmp, T x, T y, Counter c) {
        c.comparison();
        return cmp.compare(x, y);
    }
}
