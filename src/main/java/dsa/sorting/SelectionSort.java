package dsa.sorting;

import dsa.complexity.Counter;
import dsa.complexity.Growth;
import java.util.Comparator;

/**
 * Selection sort: quadratic comparisons whatever the input, but only {@code n} swaps.
 *
 * <p>Its comparison count is completely insensitive to the data — sorted, reversed and
 * random inputs all cost exactly {@code n(n-1)/2}. That makes it the clearest illustration
 * of the difference between best case and worst case being a property of the algorithm
 * rather than a fact about sorting, and the counted test asserts the insensitivity directly
 * by comparing three inputs at one size.
 *
 * <p>The low move count is not a curiosity. Where a comparison is cheap and moving an
 * element is not — large records held by value — the sort that minimises writes can win
 * despite the quadratic comparisons.
 */
public final class SelectionSort implements Sorter {

    @Override
    public <T> void sort(T[] a, Comparator<? super T> cmp, Counter c) {
        for (int i = 0; i < a.length - 1; i++) {
            int min = i;
            for (int j = i + 1; j < a.length; j++) {
                if (Sorter.less(cmp, a[j], a[min], c)) {
                    min = j;
                }
            }
            Sorter.swap(a, i, min, c);
        }
    }

    @Override
    public String name() {
        return "selection";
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
