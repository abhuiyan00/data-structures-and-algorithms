package dsa.npc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dsa.complexity.Counter;
import dsa.complexity.Growth;
import dsa.complexity.GrowthFit;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The final lecture, as arithmetic.
 *
 * <p>Each problem here has an exact solver whose cost is exponential and a cleverer one whose
 * cost is also exponential, and the tests exist to make the difference between those two
 * sentences legible: the class does not change, the reachable instance size doubles.
 */
class NpHardTest {

    @Test
    @DisplayName("the three subset-sum solvers agree on random instances")
    void subsetSumSolversAgree() {
        Random random = new Random(2026L);
        for (int trial = 0; trial < 40; trial++) {
            int n = 4 + random.nextInt(8);
            int[] values = new int[n];
            for (int i = 0; i < n; i++) {
                values[i] = 1 + random.nextInt(60);
            }
            int target = random.nextInt(200);

            Counter c = new Counter();
            boolean exhaustive = SubsetSum.exhaustive(values, target, c);
            assertEquals(exhaustive, SubsetSum.meetInTheMiddle(values, target, c),
                    "meet in the middle disagreed on trial " + trial);
            assertEquals(exhaustive, SubsetSum.dynamicProgramming(values, target, c),
                    "the dynamic program disagreed on trial " + trial);
        }
    }

    @Test
    @DisplayName("a witness really sums to the target")
    void witnessIsValid() {
        Counter c = new Counter();
        int[] values = {3, 34, 4, 12, 5, 2};
        List<Integer> subset = SubsetSum.witness(values, 9, c);
        assertEquals(9, subset.stream().mapToInt(Integer::intValue).sum());
        assertTrue(SubsetSum.witness(values, 1, c).isEmpty(), "no subset sums to 1");
    }

    @Test
    @DisplayName("exhaustive search is exponential in the number of elements")
    void exhaustiveSearchIsExponential() {
        int[] sizes = {8, 10, 12, 14, 16};
        assertEquals(Growth.EXPONENTIAL, GrowthFit.classify(GrowthFit.measure(sizes, (c, n) -> {
            int[] values = new int[n];
            for (int i = 0; i < n; i++) {
                values[i] = i + 1;
            }
            SubsetSum.exhaustive(values, Integer.MAX_VALUE, c);
        })));
    }

    @Test
    @DisplayName("meeting in the middle halves the exponent it cannot remove")
    void meetInTheMiddleHalvesTheExponent() {
        Counter exhaustive = new Counter();
        Counter halved = new Counter();
        int[] values = new int[20];
        for (int i = 0; i < values.length; i++) {
            values[i] = i + 1;
        }
        SubsetSum.exhaustive(values, Integer.MAX_VALUE, exhaustive);
        SubsetSum.meetInTheMiddle(values, Integer.MAX_VALUE, halved);
        assertTrue(halved.total() * 50 < exhaustive.total(),
                "meet in the middle cost " + halved.total() + " against " + exhaustive.total());
    }

    @Test
    @DisplayName("the dynamic program is polynomial in the target's value, not in its length")
    void dynamicProgrammingIsPseudoPolynomial() {
        // Fixed element count, growing target: the cost tracks the target linearly, which is
        // exponential in the number of digits it takes to write the target down.
        assertEquals(Growth.LINEAR, GrowthFit.classify(GrowthFit.measure(GrowthFit.doubling(1024, 5), (c, target) -> {
            int[] values = {3, 34, 4, 12, 5, 2, 77, 91};
            SubsetSum.dynamicProgramming(values, target, c);
        })), "one more digit on the target multiplies the work by ten");
    }

    @Test
    @DisplayName("the dynamic program solves instances the exhaustive search never could")
    void dynamicProgrammingScalesInElementCount() {
        Counter c = new Counter();
        int[] values = new int[2000];
        for (int i = 0; i < values.length; i++) {
            values[i] = 1 + (i % 40);
        }
        assertTrue(SubsetSum.dynamicProgramming(values, 5000, c),
                "2000 elements is 2^2000 subsets; the table finishes anyway");
    }

    @Test
    @DisplayName("negative values are refused rather than silently mishandled")
    void dynamicProgrammingRejectsNegatives() {
        Counter c = new Counter();
        assertThrows(IllegalArgumentException.class,
                () -> SubsetSum.dynamicProgramming(new int[] {-1, 5}, 4, c));
        assertFalse(SubsetSum.dynamicProgramming(new int[] {1, 5}, -4, c));
    }

    @Test
    @DisplayName("exhaustive subset-sum refuses an instance it could not finish")
    void exhaustiveSearchRefusesHugeInstances() {
        Counter c = new Counter();
        assertThrows(IllegalArgumentException.class,
                () -> SubsetSum.exhaustive(new int[40], 1, c));
    }

    @Test
    @DisplayName("Held-Karp and brute force find tours of the same length")
    void heldKarpMatchesBruteForce() {
        Random random = new Random(4242L);
        for (int trial = 0; trial < 5; trial++) {
            double[][] points = new double[8][2];
            for (double[] point : points) {
                point[0] = random.nextDouble() * 100;
                point[1] = random.nextDouble() * 100;
            }
            double[][] distance = TravellingSalesman.euclidean(points);

            Counter c = new Counter();
            TravellingSalesman.Tour brute = TravellingSalesman.bruteForce(distance, c);
            TravellingSalesman.Tour exact = TravellingSalesman.heldKarp(distance, c);
            assertEquals(brute.length(), exact.length(), 1e-9, "trial " + trial);
        }
    }

    @Test
    @DisplayName("a returned tour visits every city once and comes home")
    void tourIsWellFormed() {
        Random random = new Random(11L);
        double[][] points = new double[9][2];
        for (double[] point : points) {
            point[0] = random.nextDouble() * 50;
            point[1] = random.nextDouble() * 50;
        }
        double[][] distance = TravellingSalesman.euclidean(points);
        Counter c = new Counter();

        for (TravellingSalesman.Tour tour : List.of(
                TravellingSalesman.heldKarp(distance, c),
                TravellingSalesman.nearestNeighbour(distance, 0, c))) {
            assertEquals(10, tour.cities().size(), "nine cities plus the return");
            assertEquals(tour.cities().get(0), tour.cities().get(9), "the tour must close");
            assertEquals(9, tour.cities().subList(0, 9).stream().distinct().count(),
                    "every city exactly once");
            assertEquals(tour.length(), measure(tour, distance), 1e-9,
                    "the reported length must be the length of the reported tour");
        }
    }

    @Test
    @DisplayName("the greedy tour is never shorter than the optimum, and not far off it")
    void nearestNeighbourIsAHeuristic() {
        Random random = new Random(808L);
        double worstRatio = 1.0;
        for (int trial = 0; trial < 10; trial++) {
            double[][] points = new double[9][2];
            for (double[] point : points) {
                point[0] = random.nextDouble() * 100;
                point[1] = random.nextDouble() * 100;
            }
            double[][] distance = TravellingSalesman.euclidean(points);
            Counter c = new Counter();
            double optimal = TravellingSalesman.heldKarp(distance, c).length();
            double greedy = TravellingSalesman.nearestNeighbour(distance, 0, c).length();
            assertTrue(greedy >= optimal - 1e-9, "a heuristic cannot beat the optimum");
            worstRatio = Math.max(worstRatio, greedy / optimal);
        }
        assertTrue(worstRatio < 2.0,
                "on Euclidean instances the greedy tour stays within a small factor; worst was " + worstRatio);
    }

    @Test
    @DisplayName("Held-Karp is exponential, and cheaper than brute force by orders of magnitude")
    void heldKarpIsExponentialButBetter() {
        int[] sizes = {6, 7, 8, 9, 10};
        assertEquals(Growth.EXPONENTIAL, GrowthFit.classify(GrowthFit.measure(sizes, (c, n) ->
                TravellingSalesman.heldKarp(ring(n), c))));

        Counter brute = new Counter();
        Counter held = new Counter();
        TravellingSalesman.bruteForce(ring(11), brute);
        TravellingSalesman.heldKarp(ring(11), held);
        assertTrue(held.total() * 20 < brute.total(),
                "Held-Karp cost " + held.total() + " against brute force's " + brute.total());
    }

    @Test
    @DisplayName("brute force refuses instances that would not finish")
    void bruteForceRefusesHugeInstances() {
        Counter c = new Counter();
        assertThrows(IllegalArgumentException.class, () -> TravellingSalesman.bruteForce(ring(15), c));
        assertThrows(IllegalArgumentException.class, () -> TravellingSalesman.heldKarp(ring(25), c));
    }

    /** Cities evenly spaced on a circle, so the optimal tour is the circle itself. */
    private static double[][] ring(int n) {
        double[][] points = new double[n][2];
        for (int i = 0; i < n; i++) {
            double angle = 2 * Math.PI * i / n;
            points[i][0] = Math.cos(angle) * 100;
            points[i][1] = Math.sin(angle) * 100;
        }
        return TravellingSalesman.euclidean(points);
    }

    private static double measure(TravellingSalesman.Tour tour, double[][] distance) {
        double total = 0.0;
        for (int i = 1; i < tour.cities().size(); i++) {
            total += distance[tour.cities().get(i - 1)][tour.cities().get(i)];
        }
        return total;
    }
}
