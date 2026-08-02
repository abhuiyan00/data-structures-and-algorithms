package dsa.search;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dsa.complexity.Counter;
import dsa.complexity.Growth;
import dsa.complexity.GrowthFit;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class SearchTest {

    private static final Comparator<Integer> NATURAL = Comparator.naturalOrder();

    static Stream<Search> searches() {
        return Stream.of(new LinearSearch(), new BinarySearch(), new JumpSearch());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("searches")
    @DisplayName("finds every element that is present")
    void findsPresentElements(Search search) {
        Counter c = new Counter();
        Integer[] a = evens(200);
        for (int i = 0; i < a.length; i++) {
            assertEquals(i, search.indexOf(a, a[i], NATURAL, c),
                    search.name() + " lost the element at " + i);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("searches")
    @DisplayName("reports -1 for what is absent, including outside the range")
    void reportsAbsentElements(Search search) {
        Counter c = new Counter();
        Integer[] a = evens(200);
        assertEquals(-1, search.indexOf(a, 7, NATURAL, c));
        assertEquals(-1, search.indexOf(a, -1, NATURAL, c));
        assertEquals(-1, search.indexOf(a, 100_000, NATURAL, c));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("searches")
    @DisplayName("handles the empty and single-element arrays")
    void handlesTinyArrays(Search search) {
        Counter c = new Counter();
        assertEquals(-1, search.indexOf(new Integer[0], 1, NATURAL, c));
        assertEquals(0, search.indexOf(new Integer[] {5}, 5, NATURAL, c));
        assertEquals(-1, search.indexOf(new Integer[] {5}, 4, NATURAL, c));
    }

    @Test
    @DisplayName("binary search is logarithmic, linear search is linear — same data, same query")
    void searchCostsDiffer() {
        int[] sizes = GrowthFit.doubling(1024, 6);

        assertEquals(Growth.LOGARITHMIC, GrowthFit.classify(GrowthFit.measure(sizes, (c, n) -> {
            Integer[] a = evens(n);
            new BinarySearch().indexOf(a, 2 * (n - 1), NATURAL, c);
        })));

        assertEquals(Growth.LINEAR, GrowthFit.classify(GrowthFit.measure(sizes, (c, n) -> {
            Integer[] a = evens(n);
            new LinearSearch().indexOf(a, 2 * (n - 1), NATURAL, c);
        })));
    }

    @Test
    @DisplayName("an unsuccessful linear search always costs the full n")
    void unsuccessfulLinearSearchCostsN() {
        Counter c = new Counter();
        new LinearSearch().indexOf(evens(500), 7, NATURAL, c);
        assertEquals(500, c.comparisons());
    }

    @Test
    @DisplayName("jump search doubles its cost when n quadruples — the sqrt(n) signature")
    void jumpSearchGrowsAsSquareRoot() {
        long small = worstCaseComparisons(new JumpSearch(), 4096);
        long large = worstCaseComparisons(new JumpSearch(), 16384);
        double ratio = (double) large / small;
        assertTrue(ratio > 1.5 && ratio < 2.5,
                "quadrupling n should roughly double the cost, ratio was " + ratio);
    }

    @Test
    @DisplayName("the insertion point is where a missing key would go")
    void insertionPointIsExact() {
        Counter c = new Counter();
        Integer[] a = {10, 20, 30, 40};
        assertEquals(0, BinarySearch.insertionPoint(a, 5, NATURAL, c));
        assertEquals(1, BinarySearch.insertionPoint(a, 15, NATURAL, c));
        assertEquals(4, BinarySearch.insertionPoint(a, 45, NATURAL, c));
        assertEquals(1, BinarySearch.insertionPoint(a, 20, NATURAL, c), "ties go to the left");
    }

    @Test
    @DisplayName("the recursive and iterative binary searches agree, cost included")
    void recursiveMatchesIterative() {
        Integer[] a = evens(1000);
        for (int key : new int[] {0, 998, 1998, 777}) {
            Counter iterative = new Counter();
            Counter recursive = new Counter();
            assertEquals(new BinarySearch().indexOf(a, key, NATURAL, iterative),
                    BinarySearch.recursive(a, key, 0, a.length - 1, NATURAL, recursive));
            assertEquals(iterative.total(), recursive.total());
        }
    }

    @Test
    @DisplayName("quickselect finds the k-th smallest without sorting")
    void quickSelectMatchesTheSortedArray() {
        Random random = new Random(11L);
        Integer[] a = new Integer[301];
        for (int i = 0; i < a.length; i++) {
            a[i] = random.nextInt(1000);
        }
        Integer[] sorted = a.clone();
        Arrays.sort(sorted);
        for (int k : List.of(0, 1, 150, 299, 300)) {
            Counter c = new Counter();
            assertEquals(sorted[k], QuickSelect.select(a.clone(), k, NATURAL, c),
                    "rank " + k + " disagreed with the sorted array");
        }
        Counter c = new Counter();
        assertEquals(sorted[150], QuickSelect.median(a.clone(), NATURAL, c));
    }

    @Test
    @DisplayName("quickselect is linear where sorting would be linearithmic")
    void quickSelectIsLinear() {
        assertEquals(Growth.LINEAR, GrowthFit.classify(GrowthFit.measure(GrowthFit.doubling(512, 5), (c, n) -> {
            Random random = new Random(7L);
            Integer[] a = new Integer[n];
            for (int i = 0; i < n; i++) {
                a[i] = random.nextInt();
            }
            QuickSelect.median(a, NATURAL, c);
        })));
    }

    @Test
    @DisplayName("an out-of-range rank throws rather than returning an edge element")
    void quickSelectRejectsBadRank() {
        Integer[] a = {3, 1, 2};
        Counter c = new Counter();
        assertThrows(IndexOutOfBoundsException.class, () -> QuickSelect.select(a, 3, NATURAL, c));
        assertThrows(IndexOutOfBoundsException.class, () -> QuickSelect.select(a, -1, NATURAL, c));
    }

    private static long worstCaseComparisons(Search search, int n) {
        Counter c = new Counter();
        Integer[] a = evens(n);
        search.indexOf(a, 2 * (n - 1), NATURAL, c);
        return c.comparisons();
    }

    /** {@code 0, 2, 4, ...} — sorted, and with the odd numbers guaranteed absent. */
    private static Integer[] evens(int n) {
        Integer[] a = new Integer[n];
        for (int i = 0; i < n; i++) {
            a[i] = 2 * i;
        }
        return a;
    }
}
