package dsa.techniques;

import dsa.complexity.Counter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Making an amount from a set of coin denominations, exactly and greedily.
 *
 * <p>Greedy — take the largest coin that fits, repeat — is optimal for the coin systems
 * actual currencies use, and those systems were designed that way. It is not optimal in
 * general: with denominations {@code {1, 3, 4}} and an amount of 6, greedy takes
 * {@code 4 + 1 + 1} and the optimum is {@code 3 + 3}. Two lines of arithmetic, and it kills
 * the intuition that a locally best choice composes into a globally best one.
 *
 * <p>{@link #minimumCoins} is the dynamic program that is always right: for each amount up
 * to the target, try every coin as the last one taken. {@code O(amount * coins)} time,
 * pseudo-polynomial for the same reason as {@link Knapsack}.
 *
 * <p>{@link #countWays} answers a different question — how many distinct combinations sum to
 * the amount — and the loop order is the whole difference. Coins outermost counts
 * combinations; amounts outermost would count permutations, so {@code 1 + 2} and
 * {@code 2 + 1} would be two answers instead of one. The same table, filled in a different
 * order, solves a different problem, which is worth knowing before debugging one that is
 * subtly wrong.
 */
public final class CoinChange {

    private CoinChange() {
    }

    private static final int IMPOSSIBLE = Integer.MAX_VALUE;

    /** @return fewest coins, or {@code -1} when the amount cannot be made */
    public static int minimumCoins(int[] coins, int amount, Counter c) {
        int[] best = new int[amount + 1];
        Arrays.fill(best, IMPOSSIBLE);
        best[0] = 0;
        for (int value = 1; value <= amount; value++) {
            for (int coin : coins) {
                c.comparison();
                if (coin <= value && best[value - coin] != IMPOSSIBLE) {
                    c.move();
                    best[value] = Math.min(best[value], best[value - coin] + 1);
                }
            }
        }
        return best[amount] == IMPOSSIBLE ? -1 : best[amount];
    }

    /** The coins themselves, not only how many. */
    public static List<Integer> minimumCoinList(int[] coins, int amount, Counter c) {
        int[] best = new int[amount + 1];
        int[] lastCoin = new int[amount + 1];
        Arrays.fill(best, IMPOSSIBLE);
        Arrays.fill(lastCoin, -1);
        best[0] = 0;
        for (int value = 1; value <= amount; value++) {
            for (int coin : coins) {
                c.comparison();
                if (coin <= value && best[value - coin] != IMPOSSIBLE && best[value - coin] + 1 < best[value]) {
                    c.move();
                    best[value] = best[value - coin] + 1;
                    lastCoin[value] = coin;
                }
            }
        }
        List<Integer> out = new ArrayList<>();
        if (best[amount] == IMPOSSIBLE) {
            return out;
        }
        for (int value = amount; value > 0; value -= lastCoin[value]) {
            out.add(lastCoin[value]);
        }
        Collections.sort(out);
        return out;
    }

    /**
     * Largest coin first. Optimal for {@code {1, 2, 5}} systems, wrong for {@code {1, 3, 4}}.
     *
     * @return the coins taken, or an empty list when the greedy walk cannot finish
     */
    public static List<Integer> greedy(int[] coins, int amount, Counter c) {
        int[] descending = coins.clone();
        Arrays.sort(descending);
        List<Integer> out = new ArrayList<>();
        int remaining = amount;
        for (int i = descending.length - 1; i >= 0; i--) {
            while (descending[i] <= remaining) {
                c.comparison();
                c.move();
                out.add(descending[i]);
                remaining -= descending[i];
            }
        }
        return remaining == 0 ? out : List.of();
    }

    /** Distinct combinations, not permutations — see the class comment on loop order. */
    public static long countWays(int[] coins, int amount, Counter c) {
        long[] ways = new long[amount + 1];
        ways[0] = 1;
        for (int coin : coins) {
            for (int value = coin; value <= amount; value++) {
                c.move();
                ways[value] += ways[value - coin];
            }
        }
        return ways[amount];
    }
}
