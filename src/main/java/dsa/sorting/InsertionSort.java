package dsa.sorting;

import dsa.complexity.Counter;
import dsa.complexity.Growth;
import java.util.Comparator;

/**
 * Insertion sort: quadratic on average, linear on sorted input, stable.
 *
 * <p>It earns its place in a library that also contains merge sort because of the second
 * property. The number of comparisons it performs is {@code n + inversions}, so on nearly
 * ordered data it beats every {@code O(n log n)} sort in the file — which is why the hybrid
 * quicksort in {@link QuickSort} hands short runs to it instead of recursing further.
 */
public final class InsertionSort implements Sorter {

    @Override
    public <T> void sort(T[] a, Comparator<? super T> cmp, Counter c) {
        sortRange(a, 0, a.length, cmp, c);
    }

    /** Sorts {@code [from, to)}. Exposed so a hybrid sort can finish its small partitions here. */
    public static <T> void sortRange(T[] a, int from, int to, Comparator<? super T> cmp, Counter c) {
        for (int i = from + 1; i < to; i++) {
            c.move();
            T key = a[i];
            int j = i - 1;
            while (j >= from && Sorter.less(cmp, key, a[j], c)) {
                c.move();
                a[j + 1] = a[j];
                j--;
            }
            c.move();
            a[j + 1] = key;
        }
    }

    @Override
    public String name() {
        return "insertion";
    }

    @Override
    public Growth expectedAverage() {
        return Growth.QUADRATIC;
    }

    @Override
    public String toString() {
        return name();
    }
}
