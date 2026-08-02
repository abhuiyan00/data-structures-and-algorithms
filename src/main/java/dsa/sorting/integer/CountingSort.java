package dsa.sorting.integer;

import dsa.complexity.Counter;

/**
 * Counting sort — {@code O(n + k)} for {@code n} keys drawn from {@code k} values.
 *
 * <p>The {@code n log n} lower bound for sorting is a statement about <em>comparison</em>
 * sorts: a decision tree with {@code n!} leaves has depth at least {@code log(n!)}. This
 * sort performs no comparisons between keys at all — it uses each key as an array index —
 * so the bound simply does not apply to it. That is the lesson, and it is why the counted
 * test asserts zero comparisons rather than only asserting the growth.
 *
 * <p>The cost of escaping the bound is the dependence on {@code k}. Sorting a thousand
 * 32-bit integers this way would allocate four billion buckets; the range has to be small
 * or known, which is exactly the condition {@link RadixSort} removes by processing digits.
 *
 * <p>The prefix-sum pass followed by a backwards placement pass is not decoration: walking
 * the input from the end while decrementing the bucket index is what makes the sort stable,
 * and stability is what {@link RadixSort} depends on to work at all.
 */
public final class CountingSort {

    private CountingSort() {
    }

    /**
     * Sorts {@code a} in place. Keys must lie in {@code [min, max]}.
     *
     * @throws IllegalArgumentException if a key falls outside the declared range
     */
    public static void sort(int[] a, int min, int max, Counter c) {
        if (min > max) {
            throw new IllegalArgumentException("empty key range [" + min + ", " + max + "]");
        }
        int k = max - min + 1;
        int[] counts = new int[k];
        for (int value : a) {
            if (value < min || value > max) {
                throw new IllegalArgumentException("key " + value + " outside [" + min + ", " + max + "]");
            }
            c.probe();
            counts[value - min]++;
        }
        for (int i = 1; i < k; i++) {
            c.probe();
            counts[i] += counts[i - 1];
        }
        int[] out = new int[a.length];
        for (int i = a.length - 1; i >= 0; i--) {
            c.move();
            out[--counts[a[i] - min]] = a[i];
        }
        for (int i = 0; i < a.length; i++) {
            c.move();
            a[i] = out[i];
        }
    }

    /** Convenience for callers that have not tracked the range themselves. */
    public static void sort(int[] a, Counter c) {
        if (a.length == 0) {
            return;
        }
        int min = a[0];
        int max = a[0];
        for (int value : a) {
            c.comparison();
            min = Math.min(min, value);
            max = Math.max(max, value);
        }
        sort(a, min, max, c);
    }
}
