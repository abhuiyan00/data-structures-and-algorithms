package dsa.techniques;

import dsa.complexity.Counter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * The knapsack problem in both of its forms, kept in one file because the difference between
 * them is the point.
 *
 * <p><b>Fractional.</b> Items may be cut. Sorting by value density and filling greedily is
 * <em>optimal</em>, and the exchange argument is short: in any solution that skips some of a
 * denser item to include a less dense one, swapping a unit of weight between them cannot
 * lower the total. Cost is the sort, {@code O(n log n)}.
 *
 * <p><b>0/1.</b> Items are indivisible. The same greedy rule is now merely a heuristic and
 * can be arbitrarily bad — capacity 10 with items {@code (6, 60)} and {@code (10, 90)} makes
 * greedy take the denser small item and finish at 60 against an optimum of 90.
 * {@link #greedyZeroOne} is included precisely so a test can demonstrate that failure, since
 * "greedy does not work here" is a claim best met with a counterexample.
 *
 * <p>The exact 0/1 solution is dynamic programming over capacity, {@code O(n * W)}. That
 * looks polynomial and is not: the input length of {@code W} is its number of digits, so the
 * cost is exponential in the size of the encoded input. This is the standard example of
 * <em>pseudo-polynomial</em> time, and it is why 0/1 knapsack is NP-hard while this table
 * still solves useful instances quickly — see {@link dsa.npc.SubsetSum} for the same
 * phenomenon stated as a decision problem.
 */
public final class Knapsack {

    private Knapsack() {
    }

    /** @param weight must be positive; a zero-weight item has infinite density */
    public record Item(String name, int weight, int value) {
        public Item {
            if (weight <= 0) {
                throw new IllegalArgumentException("weight must be positive, was " + weight);
            }
            if (value < 0) {
                throw new IllegalArgumentException("value must not be negative, was " + value);
            }
        }

        public double density() {
            return (double) value / weight;
        }
    }

    public record Result(int value, List<Item> chosen) {
    }

    /** Exact. {@code O(n * capacity)} time and space — pseudo-polynomial, see the class comment. */
    public static Result zeroOne(List<Item> items, int capacity, Counter c) {
        int n = items.size();
        int[][] best = new int[n + 1][capacity + 1];
        for (int i = 1; i <= n; i++) {
            Item item = items.get(i - 1);
            for (int w = 0; w <= capacity; w++) {
                c.comparison();
                if (item.weight() > w) {
                    best[i][w] = best[i - 1][w];
                } else {
                    c.move();
                    best[i][w] = Math.max(best[i - 1][w], best[i - 1][w - item.weight()] + item.value());
                }
            }
        }

        List<Item> chosen = new ArrayList<>();
        int w = capacity;
        for (int i = n; i > 0; i--) {
            c.comparison();
            if (best[i][w] != best[i - 1][w]) {
                Item item = items.get(i - 1);
                chosen.add(item);
                w -= item.weight();
            }
        }
        Collections.reverse(chosen);
        return new Result(best[n][capacity], chosen);
    }

    /**
     * Optimal for the fractional problem. The returned value may be fractional; the chosen
     * list holds the whole items taken, with the partially taken one last.
     */
    public static double fractional(List<Item> items, int capacity, Counter c) {
        List<Item> byDensity = new ArrayList<>(items);
        byDensity.sort((x, y) -> {
            c.comparison();
            return Double.compare(y.density(), x.density());
        });
        double total = 0.0;
        int remaining = capacity;
        for (Item item : byDensity) {
            c.comparison();
            if (item.weight() <= remaining) {
                c.move();
                total += item.value();
                remaining -= item.weight();
            } else {
                total += item.density() * remaining;
                break;
            }
        }
        return total;
    }

    /**
     * Greedy applied to the 0/1 problem: fast, and not optimal.
     *
     * <p>Kept so the gap can be measured rather than asserted. It is also a genuine
     * technique — for large instances where the exact table will not fit, a heuristic with a
     * known failure mode beats no answer.
     */
    public static Result greedyZeroOne(List<Item> items, int capacity, Counter c) {
        List<Item> byDensity = new ArrayList<>(items);
        byDensity.sort(Comparator.comparingDouble(Item::density).reversed());
        List<Item> chosen = new ArrayList<>();
        int total = 0;
        int remaining = capacity;
        for (Item item : byDensity) {
            c.comparison();
            if (item.weight() <= remaining) {
                c.move();
                chosen.add(item);
                total += item.value();
                remaining -= item.weight();
            }
        }
        return new Result(total, chosen);
    }
}
