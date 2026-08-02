package dsa.npc;

import dsa.complexity.Counter;
import java.util.ArrayList;
import java.util.List;

/**
 * Subset sum: is there a subset of these integers that adds up to the target?
 *
 * <p>The problem is NP-complete, and it is the smallest statement of that in the syllabus —
 * no graphs, no formulas, just a list of numbers. Verifying a claimed subset is one addition
 * per element, so the problem is in NP; finding one appears to need search.
 *
 * <p>Three solvers are here because the contrast between them is what "NP-complete" means
 * operationally.
 *
 * <ul>
 *   <li>{@link #exhaustive} enumerates all {@code 2^n} subsets. Honest, hopeless past about
 *       thirty elements, and the counted test fits it to exponential.
 *   <li>{@link #meetInTheMiddle} splits the set in half, enumerates each half separately and
 *       matches the halves: {@code O(2^(n/2) * n)}. Still exponential — but it doubles the
 *       instance size that fits in a given budget, which is a real and useful win that
 *       changes nothing about the complexity class.
 *   <li>{@link #dynamicProgramming} runs in {@code O(n * target)}, which is polynomial in
 *       the <em>value</em> of the target and exponential in its number of digits. This is
 *       weak NP-completeness: the problem is only hard when the numbers are large, and an
 *       instance with a small target is easy no matter how many elements it has.
 * </ul>
 *
 * <p>That last distinction is the one worth carrying away. "NP-complete" is a statement about
 * the worst case over the encoded input length, not a promise that every instance is hard.
 */
public final class SubsetSum {

    private SubsetSum() {
    }

    /** All {@code 2^n} subsets, by bitmask. */
    public static boolean exhaustive(int[] values, int target, Counter c) {
        int n = values.length;
        if (n > 30) {
            throw new IllegalArgumentException(
                    "exhaustive search over " + n + " elements would need " + (1L << n) + " subsets");
        }
        for (int mask = 0; mask < (1 << n); mask++) {
            int sum = 0;
            for (int i = 0; i < n; i++) {
                c.probe();
                if ((mask & (1 << i)) != 0) {
                    sum += values[i];
                }
            }
            c.comparison();
            if (sum == target) {
                return true;
            }
        }
        return false;
    }

    /** The subset itself, or empty when there is none. Same exhaustive cost. */
    public static List<Integer> witness(int[] values, int target, Counter c) {
        int n = values.length;
        for (int mask = 0; mask < (1 << n); mask++) {
            int sum = 0;
            for (int i = 0; i < n; i++) {
                c.probe();
                if ((mask & (1 << i)) != 0) {
                    sum += values[i];
                }
            }
            c.comparison();
            if (sum == target) {
                List<Integer> subset = new ArrayList<>();
                for (int i = 0; i < n; i++) {
                    if ((mask & (1 << i)) != 0) {
                        subset.add(values[i]);
                    }
                }
                return subset;
            }
        }
        return List.of();
    }

    /**
     * Split, enumerate both halves, sort one and binary-search it for each element of the
     * other. {@code O(2^(n/2) * n)}: the same class, half the exponent.
     */
    public static boolean meetInTheMiddle(int[] values, int target, Counter c) {
        int n = values.length;
        int half = n / 2;
        long[] left = sums(values, 0, half, c);
        long[] right = sums(values, half, n, c);
        java.util.Arrays.sort(right);
        for (long l : left) {
            if (contains(right, target - l, c)) {
                return true;
            }
        }
        return false;
    }

    /** Counted binary search, so the log factor of the matching step is measured too. */
    private static boolean contains(long[] sorted, long value, Counter c) {
        int lo = 0;
        int hi = sorted.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            c.comparison();
            if (sorted[mid] == value) {
                return true;
            }
            if (sorted[mid] < value) {
                lo = mid + 1;
            } else {
                hi = mid - 1;
            }
        }
        return false;
    }

    private static long[] sums(int[] values, int from, int to, Counter c) {
        int n = to - from;
        long[] out = new long[1 << n];
        for (int mask = 0; mask < (1 << n); mask++) {
            long sum = 0;
            for (int i = 0; i < n; i++) {
                c.probe();
                if ((mask & (1 << i)) != 0) {
                    sum += values[from + i];
                }
            }
            out[mask] = sum;
        }
        return out;
    }

    /**
     * Pseudo-polynomial: {@code O(n * target)} time, {@code O(target)} space.
     *
     * <p>The inner loop counts down deliberately. Counting up would let one element be used
     * more than once — that version solves the <em>unbounded</em> problem, which is a
     * different problem with a different answer. One character of difference, entirely
     * different semantics.
     *
     * @throws IllegalArgumentException on negative values, which this formulation cannot handle
     */
    public static boolean dynamicProgramming(int[] values, int target, Counter c) {
        if (target < 0) {
            return false;
        }
        for (int v : values) {
            if (v < 0) {
                throw new IllegalArgumentException(
                        "negative value " + v + "; shift the instance or use the exhaustive solver");
            }
        }
        boolean[] reachable = new boolean[target + 1];
        reachable[0] = true;
        for (int v : values) {
            for (int sum = target; sum >= v; sum--) {
                c.comparison();
                if (reachable[sum - v]) {
                    c.move();
                    reachable[sum] = true;
                }
            }
        }
        return reachable[target];
    }
}
