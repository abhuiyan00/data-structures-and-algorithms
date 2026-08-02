package dsa.techniques;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dsa.complexity.Counter;
import dsa.complexity.Growth;
import dsa.complexity.GrowthFit;
import java.math.BigInteger;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TechniquesTest {

    @Test
    @DisplayName("all four Fibonacci implementations agree")
    void fibonacciImplementationsAgree() {
        Counter c = new Counter();
        for (int n = 0; n <= 25; n++) {
            long expected = Fibonacci.iterative(n, c);
            assertEquals(expected, Fibonacci.naive(n, c), "naive disagreed at " + n);
            assertEquals(expected, Fibonacci.memoised(n, c), "memoised disagreed at " + n);
            assertEquals(BigInteger.valueOf(expected), Fibonacci.fast(n, c), "matrix form disagreed at " + n);
        }
        assertEquals(BigInteger.valueOf(12586269025L), Fibonacci.fast(50, c));
    }

    @Test
    @DisplayName("the naive recursion is exponential and memoisation makes it linear")
    void memoisationCollapsesTheExponential() {
        int[] sizes = {10, 12, 14, 16, 18, 20};
        assertEquals(Growth.EXPONENTIAL,
                GrowthFit.classify(GrowthFit.measure(sizes, (c, n) -> Fibonacci.naive(n, c))));
        assertEquals(Growth.LINEAR,
                GrowthFit.classify(GrowthFit.measure(sizes, (c, n) -> Fibonacci.memoised(n, c))));
    }

    @Test
    @DisplayName("the ratio between them at n=30 is four orders of magnitude")
    void memoisationIsNotAConstantFactor() {
        Counter naive = new Counter();
        Fibonacci.naive(30, naive);
        Counter memoised = new Counter();
        Fibonacci.memoised(30, memoised);
        assertTrue(naive.total() > memoised.total() * 1000,
                "naive " + naive.total() + " against memoised " + memoised.total());
    }

    @Test
    @DisplayName("the matrix form uses a logarithmic number of multiplications")
    void matrixFibonacciIsLogarithmic() {
        assertEquals(Growth.LOGARITHMIC, GrowthFit.classify(GrowthFit.measure(GrowthFit.doubling(64, 5),
                (c, n) -> Fibonacci.fast(n, c))));
    }

    @Test
    @DisplayName("edit distance matches the worked examples")
    void editDistanceIsCorrect() {
        Counter c = new Counter();
        assertEquals(3, EditDistance.distance("kitten", "sitting", c));
        assertEquals(0, EditDistance.distance("same", "same", c));
        assertEquals(4, EditDistance.distance("", "abcd", c));
        assertEquals(4, EditDistance.distance("abcd", "", c));
        assertEquals(1, EditDistance.distance("abc", "abx", c));
    }

    @Test
    @DisplayName("the edit script has as many real operations as the distance")
    void editScriptMatchesTheDistance() {
        Counter c = new Counter();
        List<EditDistance.Operation> script = EditDistance.operations("kitten", "sitting", c);
        long edits = script.stream().filter(op -> op != EditDistance.Operation.MATCH).count();
        assertEquals(3, edits);
        assertEquals(EditDistance.distance("kitten", "sitting", c), edits);
    }

    @Test
    @DisplayName("edit distance is quadratic in the string length")
    void editDistanceIsQuadratic() {
        assertEquals(Growth.QUADRATIC, GrowthFit.classify(GrowthFit.measure(GrowthFit.doubling(64, 5), (c, n) ->
                EditDistance.distance("a".repeat(n), "b".repeat(n), c))));
    }

    @Test
    @DisplayName("longest common subsequence matches its definition")
    void longestCommonSubsequenceIsCorrect() {
        Counter c = new Counter();
        assertEquals(3, EditDistance.longestCommonSubsequence("abcde", "ace", c));
        assertEquals(0, EditDistance.longestCommonSubsequence("abc", "xyz", c));
        assertEquals(4, EditDistance.longestCommonSubsequence("AGGTAB", "GXTXAYB", c),
                "the common subsequence is GTAB");
    }

    @Test
    @DisplayName("greedy is optimal for the fractional knapsack and wrong for the 0/1 one")
    void greedyFailsOnTheIndivisibleProblem() {
        Counter c = new Counter();
        List<Knapsack.Item> items = List.of(
                new Knapsack.Item("dense but small", 6, 60),
                new Knapsack.Item("whole capacity", 10, 90));

        assertEquals(90, Knapsack.zeroOne(items, 10, c).value(), "taking the second item alone is optimal");
        assertEquals(60, Knapsack.greedyZeroOne(items, 10, c).value(),
                "greedy takes the denser item and cannot fit the other");
        assertEquals(96.0, Knapsack.fractional(items, 10, c), 1e-9,
                "cutting the second item makes greedy optimal again");
    }

    @Test
    @DisplayName("the 0/1 solution reports which items it took")
    void knapsackReportsItsChoice() {
        Counter c = new Counter();
        List<Knapsack.Item> items = List.of(
                new Knapsack.Item("a", 1, 1),
                new Knapsack.Item("b", 3, 4),
                new Knapsack.Item("c", 4, 5),
                new Knapsack.Item("d", 5, 7));
        Knapsack.Result result = Knapsack.zeroOne(items, 7, c);
        assertEquals(9, result.value());
        assertEquals(7, result.chosen().stream().mapToInt(Knapsack.Item::weight).sum(),
                "the chosen items must fit exactly the reported weight");
        assertEquals(result.value(), result.chosen().stream().mapToInt(Knapsack.Item::value).sum());
    }

    @Test
    @DisplayName("greedy change-making fails on the textbook denomination set")
    void greedyCoinChangeFails() {
        Counter c = new Counter();
        int[] awkward = {1, 3, 4};
        assertEquals(2, CoinChange.minimumCoins(awkward, 6, c), "3 + 3");
        assertEquals(List.of(3, 3), CoinChange.minimumCoinList(awkward, 6, c));
        assertEquals(3, CoinChange.greedy(awkward, 6, c).size(), "4 + 1 + 1");
    }

    @Test
    @DisplayName("greedy change-making succeeds on a currency designed for it")
    void greedyCoinChangeWorksOnRealCurrency() {
        Counter c = new Counter();
        int[] euros = {1, 2, 5, 10, 20, 50};
        for (int amount = 1; amount <= 200; amount++) {
            assertEquals(CoinChange.minimumCoins(euros, amount, c), CoinChange.greedy(euros, amount, c).size(),
                    "greedy differed from the optimum at " + amount);
        }
    }

    @Test
    @DisplayName("an amount that cannot be made is reported, not approximated")
    void impossibleAmountsAreReported() {
        Counter c = new Counter();
        assertEquals(-1, CoinChange.minimumCoins(new int[] {5, 10}, 3, c));
        assertEquals(List.of(), CoinChange.minimumCoinList(new int[] {5, 10}, 3, c));
        assertEquals(List.of(), CoinChange.greedy(new int[] {5, 10}, 3, c));
    }

    @Test
    @DisplayName("counting ways counts combinations, not permutations")
    void countsCombinations() {
        Counter c = new Counter();
        assertEquals(4, CoinChange.countWays(new int[] {1, 2, 3}, 4, c),
                "1+1+1+1, 1+1+2, 2+2, 1+3 — and not 2+1+1 as a fifth");
        assertEquals(1, CoinChange.countWays(new int[] {2}, 4, c));
        assertEquals(0, CoinChange.countWays(new int[] {2}, 5, c));
    }

    @Test
    @DisplayName("n-queens finds the known number of solutions")
    void nQueensCountsAreKnown() {
        Counter c = new Counter();
        assertEquals(0, NQueens.solve(2, c).count());
        assertEquals(0, NQueens.solve(3, c).count());
        assertEquals(2, NQueens.solve(4, c).count());
        assertEquals(10, NQueens.solve(5, c).count());
        assertEquals(4, NQueens.solve(6, c).count());
        assertEquals(40, NQueens.solve(7, c).count());
        assertEquals(92, NQueens.solve(8, c).count());
    }

    @Test
    @DisplayName("every reported solution really is a solution")
    void nQueensSolutionsAreValid() {
        Counter c = new Counter();
        for (int[] solution : NQueens.solve(8, c).solutions()) {
            for (int row = 0; row < solution.length; row++) {
                for (int other = row + 1; other < solution.length; other++) {
                    assertTrue(solution[row] != solution[other], "two queens share a column");
                    assertTrue(Math.abs(solution[row] - solution[other]) != other - row,
                            "two queens share a diagonal");
                }
            }
        }
        assertEquals(8, NQueens.render(NQueens.solve(8, c).solutions().get(0)).lines().count());
    }

    @Test
    @DisplayName("pruning visits a small fraction of the permutations")
    void backtrackingPrunesMost() {
        Counter c = new Counter();
        NQueens.Result result = NQueens.solve(8, c);
        long permutations = 40320;
        assertTrue(result.nodesVisited() < permutations,
                "backtracking visited " + result.nodesVisited() + " nodes against " + permutations
                        + " one-queen-per-column placements");
        assertTrue(NQueens.first(8, c).nodesVisited() < result.nodesVisited(),
                "stopping at the first solution must examine fewer nodes than finding all of them");
    }

    @Test
    @DisplayName("earliest finish time is optimal where shortest duration is not")
    void activitySelectionPrefersEarliestFinish() {
        Counter c = new Counter();
        List<ActivitySelection.Activity> activities = List.of(
                new ActivitySelection.Activity("long start", 0, 10),
                new ActivitySelection.Activity("short middle", 9, 12),
                new ActivitySelection.Activity("long end", 11, 20));

        assertEquals(2, ActivitySelection.select(activities, c).size(),
                "the two long activities do not overlap each other");
        assertEquals(1, ActivitySelection.byShortestDuration(activities, c).size(),
                "the short one straddles the boundary and blocks both");
    }

    @Test
    @DisplayName("the selected activities really are compatible")
    void selectedActivitiesDoNotOverlap() {
        Counter c = new Counter();
        List<ActivitySelection.Activity> activities = List.of(
                new ActivitySelection.Activity("a", 1, 4),
                new ActivitySelection.Activity("b", 3, 5),
                new ActivitySelection.Activity("c", 0, 6),
                new ActivitySelection.Activity("d", 5, 7),
                new ActivitySelection.Activity("e", 3, 9),
                new ActivitySelection.Activity("f", 5, 9),
                new ActivitySelection.Activity("g", 6, 10),
                new ActivitySelection.Activity("h", 8, 11),
                new ActivitySelection.Activity("i", 8, 12),
                new ActivitySelection.Activity("j", 2, 14),
                new ActivitySelection.Activity("k", 12, 16));

        List<ActivitySelection.Activity> chosen = ActivitySelection.select(activities, c);
        assertEquals(4, chosen.size(), "the known optimum for this instance");
        for (int i = 0; i < chosen.size(); i++) {
            for (int j = i + 1; j < chosen.size(); j++) {
                assertTrue(!chosen.get(i).overlaps(chosen.get(j)),
                        chosen.get(i).name() + " overlaps " + chosen.get(j).name());
            }
        }
    }
}
