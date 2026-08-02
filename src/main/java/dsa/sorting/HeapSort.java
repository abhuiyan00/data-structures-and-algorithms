package dsa.sorting;

import dsa.complexity.Counter;
import dsa.complexity.Growth;
import java.util.Comparator;

/**
 * Heap sort: linearithmic in the worst case and in place — the combination merge sort and
 * quicksort each miss.
 *
 * <p>The array is read as a complete binary tree, children of {@code i} at {@code 2i + 1}
 * and {@code 2i + 2}, so the tree costs no pointers at all. Build the heap bottom-up, then
 * repeatedly swap the root to the end of the unsorted prefix and sift down.
 *
 * <p>The bottom-up build is linear, not linearithmic, and the reason is worth stating
 * because the loop looks like it should be {@code n log n}: half the nodes are leaves and
 * sift down zero levels, a quarter sift at most one, and the sum {@code n * sum(k / 2^k)}
 * converges to {@code 2n}. The sort phase is what costs {@code n log n}. The counted test
 * separates the two phases so the linear build is visible rather than absorbed.
 */
public final class HeapSort implements Sorter {

    @Override
    public <T> void sort(T[] a, Comparator<? super T> cmp, Counter c) {
        int n = a.length;
        buildHeap(a, cmp, c);
        for (int end = n - 1; end > 0; end--) {
            Sorter.swap(a, 0, end, c);
            siftDown(a, 0, end, cmp, c);
        }
    }

    /** Bottom-up heapification. Linear, despite appearances — see the class comment. */
    public static <T> void buildHeap(T[] a, Comparator<? super T> cmp, Counter c) {
        for (int i = a.length / 2 - 1; i >= 0; i--) {
            siftDown(a, i, a.length, cmp, c);
        }
    }

    /** Restores the heap property at {@code root} within {@code [0, size)}. */
    public static <T> void siftDown(T[] a, int root, int size, Comparator<? super T> cmp, Counter c) {
        while (true) {
            int left = 2 * root + 1;
            if (left >= size) {
                return;
            }
            int largest = left;
            int right = left + 1;
            if (right < size && Sorter.less(cmp, a[left], a[right], c)) {
                largest = right;
            }
            if (!Sorter.less(cmp, a[root], a[largest], c)) {
                return;
            }
            Sorter.swap(a, root, largest, c);
            root = largest;
        }
    }

    @Override
    public String name() {
        return "heap";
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
