package dsa.search;

import dsa.complexity.Counter;
import java.util.Comparator;

/**
 * The {@code k}-th smallest element in expected linear time.
 *
 * <p>Sorting to find a median costs {@code n log n}, and the sorted array is thrown away.
 * Quickselect recurses into one partition instead of two, so the work is
 * {@code n + n/2 + n/4 + ... = 2n} rather than {@code n log n} — the same partition step as
 * quicksort with half the recursion, which is the cleanest illustration in the syllabus of
 * a divide-and-conquer that discards a branch.
 *
 * <p>The pivot rule matters as much as it does for the sort: the worst case is still
 * quadratic, so this class uses median-of-three and the test that matters feeds it sorted
 * input to show the choice holding.
 *
 * <p>The array is reordered in place. That is a real side effect, not an implementation
 * detail, so callers who need the original order must copy first — the alternative would be
 * an allocation the caller may not want.
 */
public final class QuickSelect {

    private QuickSelect() {
    }

    /**
     * @param k zero-based rank; {@code k = 0} is the minimum, {@code k = a.length - 1} the maximum
     * @throws IndexOutOfBoundsException if {@code k} is not a valid rank
     */
    public static <T> T select(T[] a, int k, Comparator<? super T> cmp, Counter c) {
        if (k < 0 || k >= a.length) {
            throw new IndexOutOfBoundsException("rank " + k + " outside [0, " + a.length + ")");
        }
        int lo = 0;
        int hi = a.length - 1;
        while (lo < hi) {
            int p = partition(a, lo, hi, cmp, c);
            if (p == k) {
                return a[k];
            }
            if (p < k) {
                lo = p + 1;
            } else {
                hi = p - 1;
            }
        }
        return a[k];
    }

    /** The median of an odd-length array, and the lower of the two middles when even. */
    public static <T> T median(T[] a, Comparator<? super T> cmp, Counter c) {
        return select(a, (a.length - 1) / 2, cmp, c);
    }

    private static <T> int partition(T[] a, int lo, int hi, Comparator<? super T> cmp, Counter c) {
        int mid = lo + (hi - lo) / 2;
        if (Search.compare(cmp, a[mid], a[lo], c) < 0) {
            swap(a, lo, mid, c);
        }
        if (Search.compare(cmp, a[hi], a[lo], c) < 0) {
            swap(a, lo, hi, c);
        }
        if (Search.compare(cmp, a[hi], a[mid], c) < 0) {
            swap(a, mid, hi, c);
        }
        swap(a, mid, hi, c);

        T pivot = a[hi];
        int store = lo;
        for (int i = lo; i < hi; i++) {
            if (Search.compare(cmp, a[i], pivot, c) < 0) {
                swap(a, i, store, c);
                store++;
            }
        }
        swap(a, store, hi, c);
        return store;
    }

    private static <T> void swap(T[] a, int i, int j, Counter c) {
        if (i == j) {
            return;
        }
        c.move();
        c.move();
        T tmp = a[i];
        a[i] = a[j];
        a[j] = tmp;
    }
}
