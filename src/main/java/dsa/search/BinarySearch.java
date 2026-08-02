package dsa.search;

import dsa.complexity.Counter;
import dsa.complexity.Growth;
import java.util.Comparator;

/**
 * Halve the interval until it is empty. Requires a sorted array.
 *
 * <p>The midpoint is computed as {@code lo + (hi - lo) / 2} rather than {@code (lo + hi) / 2}
 * because the latter overflows once the indices exceed half of {@code Integer.MAX_VALUE} —
 * the bug that sat in the JDK's own binary search for nine years. It is the standard example
 * of a correct algorithm and an incorrect implementation being different things, so the form
 * here is the safe one and this comment is the reason.
 *
 * <p>{@link #insertionPoint} returns where a missing key would go, which is the form a sorted
 * container actually needs: it turns one search into both the lookup and the insert position,
 * rather than searching twice.
 */
public final class BinarySearch implements Search {

    @Override
    public <T> int indexOf(T[] a, T key, Comparator<? super T> cmp, Counter c) {
        int lo = 0;
        int hi = a.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            int sign = Search.compare(cmp, a[mid], key, c);
            if (sign == 0) {
                return mid;
            }
            if (sign < 0) {
                lo = mid + 1;
            } else {
                hi = mid - 1;
            }
        }
        return -1;
    }

    /**
     * The index at which {@code key} would be inserted to keep {@code a} sorted — the count
     * of elements strictly less than it. Equal to {@code a.length} when the key is largest.
     */
    public static <T> int insertionPoint(T[] a, T key, Comparator<? super T> cmp, Counter c) {
        int lo = 0;
        int hi = a.length;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (Search.compare(cmp, a[mid], key, c) < 0) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        return lo;
    }

    /** Recursive form, kept for the recurrence {@code T(n) = T(n/2) + O(1)} it makes literal. */
    public static <T> int recursive(T[] a, T key, int lo, int hi, Comparator<? super T> cmp, Counter c) {
        if (lo > hi) {
            return -1;
        }
        int mid = lo + (hi - lo) / 2;
        int sign = Search.compare(cmp, a[mid], key, c);
        if (sign == 0) {
            return mid;
        }
        return sign < 0
                ? recursive(a, key, mid + 1, hi, cmp, c)
                : recursive(a, key, lo, mid - 1, cmp, c);
    }

    @Override
    public String name() {
        return "binary";
    }

    @Override
    public boolean requiresSorted() {
        return true;
    }

    @Override
    public Growth expected() {
        return Growth.LOGARITHMIC;
    }

    @Override
    public String toString() {
        return name();
    }
}
