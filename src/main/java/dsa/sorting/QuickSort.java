package dsa.sorting;

import dsa.complexity.Counter;
import dsa.complexity.Growth;
import java.util.Comparator;

/**
 * Quicksort with a selectable pivot rule, because the pivot rule is the algorithm.
 *
 * <p>Partitioning is the same in both cases: Lomuto's scheme, one pass, everything less than
 * the pivot pushed to the left. What differs is which element is chosen, and that choice
 * decides whether the recursion halves the problem or shaves one element off it.
 *
 * <ul>
 *   <li>{@link Pivot#LAST} takes {@code a[hi]}. On a sorted array every partition is empty
 *       on one side, the recursion is {@code n} deep, and the cost is quadratic — the
 *       textbook worst case, reachable by the single most likely input in practice.
 *   <li>{@link Pivot#MEDIAN_OF_THREE} takes the median of first, middle and last. Sorted
 *       input becomes the <em>best</em> case, because the middle element of a sorted range
 *       is its exact median.
 * </ul>
 *
 * <p>Both are in the test suite on the same sorted input, and the fit comes out quadratic
 * for the first and linearithmic for the second. That pair of assertions is the point of
 * this class: it converts "choose your pivot carefully" from advice into a measurement.
 *
 * <p>Below {@link #CUTOFF} elements the partition is finished by insertion sort. The
 * constant-factor argument is real — insertion sort wins on short nearly ordered runs — but
 * it does not change the order, and the fit confirms it does not.
 */
public final class QuickSort implements Sorter {

    /** Partitions shorter than this are finished by insertion sort. */
    public static final int CUTOFF = 8;

    public enum Pivot {
        /** The last element. Quadratic on sorted input. */
        LAST,
        /** Median of first, middle and last. Best case on sorted input. */
        MEDIAN_OF_THREE
    }

    private final Pivot pivot;

    public QuickSort() {
        this(Pivot.MEDIAN_OF_THREE);
    }

    public QuickSort(Pivot pivot) {
        this.pivot = pivot;
    }

    @Override
    public <T> void sort(T[] a, Comparator<? super T> cmp, Counter c) {
        sort(a, 0, a.length - 1, cmp, c);
    }

    private <T> void sort(T[] a, int lo, int hi, Comparator<? super T> cmp, Counter c) {
        if (lo >= hi) {
            return;
        }
        if (hi - lo + 1 <= CUTOFF) {
            InsertionSort.sortRange(a, lo, hi + 1, cmp, c);
            return;
        }
        int p = partition(a, lo, hi, cmp, c);
        sort(a, lo, p - 1, cmp, c);
        sort(a, p + 1, hi, cmp, c);
    }

    private <T> int partition(T[] a, int lo, int hi, Comparator<? super T> cmp, Counter c) {
        if (pivot == Pivot.MEDIAN_OF_THREE) {
            Sorter.swap(a, medianOfThree(a, lo, hi, cmp, c), hi, c);
        }
        T pivotValue = a[hi];
        int store = lo;
        for (int i = lo; i < hi; i++) {
            if (Sorter.less(cmp, a[i], pivotValue, c)) {
                Sorter.swap(a, i, store, c);
                store++;
            }
        }
        Sorter.swap(a, store, hi, c);
        return store;
    }

    private <T> int medianOfThree(T[] a, int lo, int hi, Comparator<? super T> cmp, Counter c) {
        int mid = lo + (hi - lo) / 2;
        if (Sorter.less(cmp, a[mid], a[lo], c)) {
            int t = lo;
            lo = mid;
            mid = t;
        }
        if (Sorter.less(cmp, a[hi], a[lo], c)) {
            return lo;
        }
        return Sorter.less(cmp, a[hi], a[mid], c) ? hi : mid;
    }

    @Override
    public String name() {
        return "quick(" + pivot.name().toLowerCase() + ")";
    }

    @Override
    public Growth expectedAverage() {
        return Growth.LINEARITHMIC;
    }

    @Override
    public String toString() {
        return name();
    }
}
