package dsa.sorting;

import dsa.complexity.Counter;
import dsa.complexity.Growth;
import java.util.Arrays;
import java.util.Comparator;

/**
 * Top-down merge sort: linearithmic on every input, stable, and not in place.
 *
 * <p>This is the divide-and-conquer recurrence {@code T(n) = 2T(n/2) + O(n)} in executable
 * form, and the guarantee is unconditional — unlike quicksort there is no input that
 * degrades it. The price is the auxiliary array, {@code n} extra references live for the
 * whole sort.
 *
 * <p>Two details are deliberate. The auxiliary buffer is allocated once and passed down
 * rather than allocated per merge, because an allocation inside the recursion turns a
 * linearithmic sort into a linearithmic sort that also allocates {@code n} arrays. And the
 * merge takes {@code a[j]} only when it is strictly less than {@code a[i]}, which is what
 * makes the sort stable: on a tie the element from the left half, the one that was already
 * earlier, goes first.
 */
public final class MergeSort implements Sorter {

    @Override
    public <T> void sort(T[] a, Comparator<? super T> cmp, Counter c) {
        if (a.length < 2) {
            return;
        }
        T[] aux = Arrays.copyOf(a, a.length);
        sort(a, aux, 0, a.length - 1, cmp, c);
    }

    private <T> void sort(T[] a, T[] aux, int lo, int hi, Comparator<? super T> cmp, Counter c) {
        if (lo >= hi) {
            return;
        }
        int mid = lo + (hi - lo) / 2;
        sort(a, aux, lo, mid, cmp, c);
        sort(a, aux, mid + 1, hi, cmp, c);
        merge(a, aux, lo, mid, hi, cmp, c);
    }

    private <T> void merge(T[] a, T[] aux, int lo, int mid, int hi, Comparator<? super T> cmp, Counter c) {
        for (int k = lo; k <= hi; k++) {
            c.move();
            aux[k] = a[k];
        }
        int i = lo;
        int j = mid + 1;
        for (int k = lo; k <= hi; k++) {
            c.move();
            if (i > mid) {
                a[k] = aux[j++];
            } else if (j > hi) {
                a[k] = aux[i++];
            } else if (Sorter.less(cmp, aux[j], aux[i], c)) {
                a[k] = aux[j++];
            } else {
                a[k] = aux[i++];
            }
        }
    }

    @Override
    public String name() {
        return "merge";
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
