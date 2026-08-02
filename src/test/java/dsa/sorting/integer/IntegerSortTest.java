package dsa.sorting.integer;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import dsa.complexity.Counter;
import dsa.complexity.Growth;
import dsa.complexity.GrowthFit;
import java.util.Arrays;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The sorts that do not compare keys, and the lower bound they walk around.
 */
class IntegerSortTest {

    @Test
    @DisplayName("counting sort orders keys within a known range")
    void countingSortOrders() {
        Counter c = new Counter();
        int[] a = {4, 2, 2, 8, 3, 3, 1, 0, 9, 5};
        int[] expected = a.clone();
        Arrays.sort(expected);
        CountingSort.sort(a, 0, 9, c);
        assertArrayEquals(expected, a);
    }

    @Test
    @DisplayName("counting sort performs no key comparisons at all")
    void countingSortComparesNothing() {
        Counter c = new Counter();
        int[] a = randomInts(2000, 100);
        CountingSort.sort(a, 0, 99, c);
        assertEquals(0, c.comparisons(),
                "the n log n bound applies to comparison sorts; this one makes no comparisons");
    }

    @Test
    @DisplayName("the convenience overload pays n comparisons to discover the range")
    void countingSortRangeScanCosts() {
        Counter c = new Counter();
        int[] a = randomInts(500, 50);
        CountingSort.sort(a, c);
        assertEquals(500, c.comparisons(), "finding min and max is a linear scan, and it is charged");
    }

    @Test
    @DisplayName("counting sort is linear in n plus the key range")
    void countingSortIsLinear() {
        assertEquals(Growth.LINEAR, GrowthFit.classify(GrowthFit.measure(GrowthFit.doubling(512, 5), (c, n) ->
                CountingSort.sort(randomInts(n, 100), 0, 99, c))));
    }

    @Test
    @DisplayName("a key outside the declared range is rejected, not written out of bounds")
    void countingSortRejectsOutOfRangeKeys() {
        Counter c = new Counter();
        int[] a = {1, 2, 300};
        assertThrows(IllegalArgumentException.class, () -> CountingSort.sort(a, 0, 9, c));
    }

    @Test
    @DisplayName("radix sort orders arbitrary ints, negatives included")
    void radixSortHandlesNegatives() {
        Counter c = new Counter();
        int[] a = {5, -3, 0, Integer.MAX_VALUE, Integer.MIN_VALUE, -1, 17, -100000, 99999};
        int[] expected = a.clone();
        Arrays.sort(expected);
        RadixSort.sort(a, c);
        assertArrayEquals(expected, a, "two's complement makes negatives look large unsigned");
    }

    @Test
    @DisplayName("radix sort agrees with the library sort on random data")
    void radixSortMatchesReference() {
        Random random = new Random(31L);
        for (int trial = 0; trial < 20; trial++) {
            int[] a = new int[1 + random.nextInt(500)];
            for (int i = 0; i < a.length; i++) {
                a[i] = random.nextInt();
            }
            int[] expected = a.clone();
            Arrays.sort(expected);
            RadixSort.sort(a, new Counter());
            assertArrayEquals(expected, a, "trial " + trial);
        }
    }

    @Test
    @DisplayName("radix sort is linear in n — four passes is a constant, not a log")
    void radixSortIsLinear() {
        assertEquals(Growth.LINEAR, GrowthFit.classify(GrowthFit.measure(GrowthFit.doubling(1024, 5), (c, n) ->
                RadixSort.sort(randomInts(n, Integer.MAX_VALUE), c))));
    }

    @Test
    @DisplayName("keys that share low digits still come out ordered — the stability the algorithm needs")
    void radixSortDependsOnStablePasses() {
        Counter c = new Counter();
        int[] a = new int[600];
        for (int i = 0; i < a.length; i++) {
            // Every key ends in the same low byte, so the first pass cannot separate them and
            // the later passes must preserve what the earlier ones decided.
            a[i] = ((a.length - i) << 8) | 0x5A;
        }
        int[] expected = a.clone();
        Arrays.sort(expected);
        RadixSort.sort(a, c);
        assertArrayEquals(expected, a);
    }

    @Test
    @DisplayName("both integer sorts handle the empty and single-element arrays")
    void handlesTinyArrays() {
        Counter c = new Counter();
        int[] empty = {};
        CountingSort.sort(empty, c);
        RadixSort.sort(empty, c);
        assertArrayEquals(new int[0], empty);

        int[] one = {7};
        CountingSort.sort(one, c);
        RadixSort.sort(one, c);
        assertArrayEquals(new int[] {7}, one);
    }

    private static int[] randomInts(int n, int bound) {
        Random random = new Random(1234L + n);
        int[] a = new int[n];
        for (int i = 0; i < n; i++) {
            a[i] = bound == Integer.MAX_VALUE ? random.nextInt() : random.nextInt(bound);
        }
        return a;
    }
}
