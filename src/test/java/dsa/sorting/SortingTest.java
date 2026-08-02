package dsa.sorting;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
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

/**
 * Every sorter faces the same correctness tests, and then each faces the claim its own
 * javadoc makes.
 *
 * <p>The inputs are generated from a fixed seed. That is not laziness about randomness — it
 * is the same commitment the counter makes: a failing test must fail again on the next run,
 * on someone else's machine, with the same array.
 */
class SortingTest {

    private static final long SEED = 20250802L;
    private static final Comparator<Integer> NATURAL = Comparator.naturalOrder();

    static Stream<Sorter> sorters() {
        return Sorters.all().stream();
    }

    static Stream<Sorter> stableSorters() {
        return Sorters.stable().stream();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("sorters")
    @DisplayName("sorts a shuffled array")
    void sortsShuffled(Sorter sorter) {
        Integer[] a = shuffled(500);
        Integer[] expected = a.clone();
        Arrays.sort(expected);
        sorter.sort(a, NATURAL, new Counter());
        assertArrayEquals(expected, a);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("sorters")
    @DisplayName("handles the degenerate inputs: empty, single, sorted, reversed, all equal")
    void sortsDegenerateInputs(Sorter sorter) {
        assertSorted(sorter, new Integer[0]);
        assertSorted(sorter, new Integer[] {42});
        assertSorted(sorter, ascending(200));
        assertSorted(sorter, descending(200));
        Integer[] equal = new Integer[200];
        Arrays.fill(equal, 7);
        assertSorted(sorter, equal);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("sorters")
    @DisplayName("sorts arrays with many duplicates")
    void sortsWithDuplicates(Sorter sorter) {
        Random random = new Random(SEED);
        Integer[] a = new Integer[400];
        for (int i = 0; i < a.length; i++) {
            a[i] = random.nextInt(5);
        }
        assertSorted(sorter, a);
    }

    /** A key that carries a tag, so an unstable swap of equal keys is observable. */
    private record Tagged(int key, int tag) {
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("stableSorters")
    @DisplayName("stable sorts keep equal keys in their original order")
    void stableSortsAreStable(Sorter sorter) {
        Tagged[] a = new Tagged[200];
        for (int i = 0; i < a.length; i++) {
            a[i] = new Tagged(i % 5, i);
        }
        sorter.sort(a, Comparator.comparingInt(Tagged::key), new Counter());
        for (int i = 1; i < a.length; i++) {
            if (a[i - 1].key() == a[i].key()) {
                assertTrue(a[i - 1].tag() < a[i].tag(),
                        sorter.name() + " reordered equal keys at " + i);
            }
        }
    }

    @Test
    @DisplayName("the quadratic sorts measure quadratic on shuffled input")
    void quadraticSortsAreQuadratic() {
        for (Sorter sorter : List.of(new InsertionSort(), new SelectionSort(), new BubbleSort())) {
            assertEquals(Growth.QUADRATIC, fitOn(sorter, SortingTest::shuffled),
                    sorter.name() + " should measure quadratic on shuffled input");
        }
    }

    @Test
    @DisplayName("the linearithmic sorts measure linearithmic on shuffled input")
    void linearithmicSortsAreLinearithmic() {
        for (Sorter sorter : List.of(new MergeSort(), new HeapSort(), new QuickSort())) {
            assertEquals(Growth.LINEARITHMIC, fitOn(sorter, SortingTest::shuffled),
                    sorter.name() + " should measure linearithmic on shuffled input");
        }
    }

    @Test
    @DisplayName("insertion sort is linear on already sorted input — the property the hybrid exploits")
    void insertionSortIsLinearOnSortedInput() {
        assertEquals(Growth.LINEAR, fitOn(new InsertionSort(), SortingTest::ascending));
    }

    @Test
    @DisplayName("bubble sort's early exit makes sorted input linear")
    void bubbleSortExitsEarly() {
        assertEquals(Growth.LINEAR, fitOn(new BubbleSort(), SortingTest::ascending));
    }

    @Test
    @DisplayName("selection sort's comparison count does not depend on the data at all")
    void selectionSortIsInsensitiveToInput() {
        long shuffled = comparisonsFor(new SelectionSort(), shuffled(300));
        long sorted = comparisonsFor(new SelectionSort(), ascending(300));
        long reversed = comparisonsFor(new SelectionSort(), descending(300));
        assertEquals(300L * 299 / 2, shuffled);
        assertEquals(shuffled, sorted);
        assertEquals(shuffled, reversed);
    }

    @Test
    @DisplayName("the pivot rule decides quicksort's class on sorted input")
    void pivotRuleDecidesQuicksortsFate() {
        assertEquals(Growth.QUADRATIC,
                fitOn(new QuickSort(QuickSort.Pivot.LAST), SortingTest::ascending),
                "taking the last element as pivot must degrade on sorted input");
        assertEquals(Growth.LINEARITHMIC,
                fitOn(new QuickSort(QuickSort.Pivot.MEDIAN_OF_THREE), SortingTest::ascending),
                "median of three must turn sorted input into the best case");
    }

    @Test
    @DisplayName("shell sort beats insertion sort by an order, without reaching a quadratic fit")
    void shellSortEscapesTheQuadratic() {
        Integer[] a = shuffled(2000);
        long shell = totalFor(new ShellSort(), a.clone());
        long insertion = totalFor(new InsertionSort(), a.clone());
        assertTrue(shell * 5 < insertion,
                "shell (" + shell + ") should beat insertion (" + insertion + ") by a wide margin");

        // O(n^(3/2)) is not one of the fitter's candidates, so the honest assertion is the
        // negative one: whatever it is nearest, it is not quadratic.
        assertTrue(fitOn(new ShellSort(), SortingTest::shuffled) != Growth.QUADRATIC,
                "shell sort must not measure quadratic");
    }

    @Test
    @DisplayName("selection sort moves n times, however large n is")
    void selectionSortMinimisesMoves() {
        Counter c = new Counter();
        new SelectionSort().sort(shuffled(500), NATURAL, c);
        assertTrue(c.moves() <= 2L * 500,
                "selection sort should perform at most n swaps, saw " + c.moves() + " moves");
    }

    @Test
    @DisplayName("merge sort's guarantee holds on the input that breaks quicksort")
    void mergeSortHasNoBadInput() {
        assertEquals(Growth.LINEARITHMIC, fitOn(new MergeSort(), SortingTest::ascending));
        assertEquals(Growth.LINEARITHMIC, fitOn(new MergeSort(), SortingTest::descending));
        assertEquals(Growth.LINEARITHMIC, fitOn(new MergeSort(), SortingTest::shuffled));
    }

    private static Growth fitOn(Sorter sorter, java.util.function.IntFunction<Integer[]> generator) {
        return GrowthFit.classify(GrowthFit.measure(GrowthFit.doubling(128, 5),
                (c, n) -> sorter.sort(generator.apply(n), NATURAL, c)));
    }

    private static long comparisonsFor(Sorter sorter, Integer[] input) {
        Counter c = new Counter();
        sorter.sort(input, NATURAL, c);
        return c.comparisons();
    }

    private static long totalFor(Sorter sorter, Integer[] input) {
        Counter c = new Counter();
        sorter.sort(input, NATURAL, c);
        return c.total();
    }

    private static void assertSorted(Sorter sorter, Integer[] input) {
        Integer[] expected = input.clone();
        Arrays.sort(expected);
        sorter.sort(input, NATURAL, new Counter());
        assertArrayEquals(expected, input);
    }

    private static Integer[] shuffled(int n) {
        Random random = new Random(SEED + n);
        Integer[] a = ascending(n);
        for (int i = n - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Integer tmp = a[i];
            a[i] = a[j];
            a[j] = tmp;
        }
        return a;
    }

    private static Integer[] ascending(int n) {
        Integer[] a = new Integer[n];
        for (int i = 0; i < n; i++) {
            a[i] = i;
        }
        return a;
    }

    private static Integer[] descending(int n) {
        Integer[] a = new Integer[n];
        for (int i = 0; i < n; i++) {
            a[i] = n - i;
        }
        return a;
    }
}
