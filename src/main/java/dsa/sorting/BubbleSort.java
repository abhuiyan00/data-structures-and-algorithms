package dsa.sorting;

import dsa.complexity.Counter;
import dsa.complexity.Growth;
import java.util.Comparator;

/**
 * Bubble sort with the early exit.
 *
 * <p>The early exit is the whole reason to keep it: without the {@code swapped} flag the
 * cost is quadratic on every input, with it the best case is a single linear pass. The
 * growth test therefore fits this sorter twice, once on shuffled input where it must come
 * out quadratic and once on sorted input where it must come out linear, and a single
 * implementation that satisfies both is proof the flag actually short-circuits.
 */
public final class BubbleSort implements Sorter {

    @Override
    public <T> void sort(T[] a, Comparator<? super T> cmp, Counter c) {
        for (int end = a.length - 1; end > 0; end--) {
            boolean swapped = false;
            for (int i = 0; i < end; i++) {
                if (Sorter.less(cmp, a[i + 1], a[i], c)) {
                    Sorter.swap(a, i, i + 1, c);
                    swapped = true;
                }
            }
            if (!swapped) {
                return;
            }
        }
    }

    @Override
    public String name() {
        return "bubble";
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
