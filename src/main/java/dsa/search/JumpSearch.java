package dsa.search;

import dsa.complexity.Counter;
import dsa.complexity.Growth;
import java.util.Comparator;

/**
 * Step forward in blocks of {@code sqrt(n)}, then scan the block found. Requires sorting.
 *
 * <p>With a block of size {@code b} the cost is {@code n/b + b} comparisons, minimised at
 * {@code b = sqrt(n)} for a total of {@code 2*sqrt(n)}. That is worse than binary search and
 * the algorithm is still worth knowing, because it only ever moves forward: on a medium
 * where seeking backwards is expensive — a tape, a singly linked list, a streamed file — a
 * bound that never rewinds can beat a better bound that does.
 *
 * <p>The fitter classifies this as linear rather than as {@code sqrt(n)}, which is not in
 * the candidate set. The test therefore asserts the ratio directly: quadrupling {@code n}
 * must roughly double the comparisons.
 */
public final class JumpSearch implements Search {

    @Override
    public <T> int indexOf(T[] a, T key, Comparator<? super T> cmp, Counter c) {
        int n = a.length;
        if (n == 0) {
            return -1;
        }
        int step = Math.max(1, (int) Math.sqrt(n));
        int prev = 0;
        int current = Math.min(step, n) - 1;
        while (Search.compare(cmp, a[current], key, c) < 0) {
            prev = current + 1;
            if (prev >= n) {
                return -1;
            }
            current = Math.min(current + step, n - 1);
        }
        for (int i = prev; i <= current; i++) {
            if (Search.compare(cmp, a[i], key, c) == 0) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public String name() {
        return "jump";
    }

    @Override
    public boolean requiresSorted() {
        return true;
    }

    @Override
    public Growth expected() {
        return Growth.LINEAR;
    }

    @Override
    public String toString() {
        return name();
    }
}
