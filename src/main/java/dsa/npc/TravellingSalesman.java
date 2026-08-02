package dsa.npc;

import dsa.complexity.Counter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The travelling salesman problem: exactly, cleverly, and approximately.
 *
 * <p>Three solvers, and the arithmetic between them is the lesson of the whole final lecture.
 *
 * <ul>
 *   <li>{@link #bruteForce} tries every permutation: {@code (n-1)!} tours. At {@code n = 12}
 *       that is forty million; at {@code n = 20} it is more than the age of the universe in
 *       nanoseconds.
 *   <li>{@link #heldKarp} is dynamic programming over subsets: {@code O(2^n * n^2)}. At
 *       {@code n = 20} that is around four hundred million — large, and finite. Still
 *       exponential, still the same complexity class, and the difference between "runs in a
 *       minute" and "never finishes".
 *   <li>{@link #nearestNeighbour} is greedy: {@code O(n^2)}, no optimality guarantee, and in
 *       practice within a small factor of the optimum. On instances whose distances obey the
 *       triangle inequality this is the honest engineering answer, and the test measures its
 *       ratio to the exact tour rather than claiming a bound it does not have.
 * </ul>
 *
 * <p>Held–Karp is worth reading closely because the state is the interesting part: the
 * subproblem is "the cheapest path that starts at 0, visits exactly this set of cities, and
 * ends at this one". The set is a bitmask, so the table is {@code 2^n} by {@code n}, and the
 * exponential is in the <em>memory</em> as much as in the time — which is why it stops being
 * usable around twenty-five cities regardless of how long one is willing to wait.
 */
public final class TravellingSalesman {

    private TravellingSalesman() {
    }

    public record Tour(List<Integer> cities, double length) {
    }

    /** Exact, {@code O(n!)}. Refuses inputs it could not finish. */
    public static Tour bruteForce(double[][] distance, Counter c) {
        int n = distance.length;
        if (n > 11) {
            throw new IllegalArgumentException(
                    "brute force over " + n + " cities is " + factorial(n - 1) + " tours; use heldKarp");
        }
        int[] order = new int[n - 1];
        for (int i = 1; i < n; i++) {
            order[i - 1] = i;
        }
        double[] best = {Double.POSITIVE_INFINITY};
        int[] bestOrder = new int[n - 1];
        permute(order, 0, distance, best, bestOrder, c);

        List<Integer> tour = new ArrayList<>(n + 1);
        tour.add(0);
        for (int city : bestOrder) {
            tour.add(city);
        }
        tour.add(0);
        return new Tour(tour, best[0]);
    }

    private static void permute(int[] order, int at, double[][] distance,
                                double[] best, int[] bestOrder, Counter c) {
        if (at == order.length) {
            double length = tourLength(order, distance, c);
            c.comparison();
            if (length < best[0]) {
                best[0] = length;
                System.arraycopy(order, 0, bestOrder, 0, order.length);
            }
            return;
        }
        for (int i = at; i < order.length; i++) {
            swap(order, at, i, c);
            permute(order, at + 1, distance, best, bestOrder, c);
            swap(order, at, i, c);
        }
    }

    private static double tourLength(int[] order, double[][] distance, Counter c) {
        double total = distance[0][order[0]];
        for (int i = 1; i < order.length; i++) {
            c.probe();
            total += distance[order[i - 1]][order[i]];
        }
        return total + distance[order[order.length - 1]][0];
    }

    /**
     * Exact, {@code O(2^n * n^2)} time and {@code O(2^n * n)} space.
     *
     * <p>{@code best[mask][last]} is the cheapest path from city 0 that visits exactly the
     * cities in {@code mask} and stops at {@code last}. Every subproblem is solved once,
     * which is the same trick as {@link dsa.techniques.Fibonacci#memoised} applied to a
     * state space that happens to be exponential.
     */
    public static Tour heldKarp(double[][] distance, Counter c) {
        int n = distance.length;
        if (n > 20) {
            throw new IllegalArgumentException(
                    "Held-Karp needs a table of 2^" + n + " by " + n + "; that will not fit");
        }
        int full = 1 << n;
        double[][] best = new double[full][n];
        int[][] parent = new int[full][n];
        for (double[] row : best) {
            Arrays.fill(row, Double.POSITIVE_INFINITY);
        }
        best[1][0] = 0.0;

        for (int mask = 1; mask < full; mask++) {
            if ((mask & 1) == 0) {
                continue;
            }
            for (int last = 0; last < n; last++) {
                if ((mask & (1 << last)) == 0 || best[mask][last] == Double.POSITIVE_INFINITY) {
                    continue;
                }
                for (int next = 1; next < n; next++) {
                    if ((mask & (1 << next)) != 0) {
                        continue;
                    }
                    int nextMask = mask | (1 << next);
                    double candidate = best[mask][last] + distance[last][next];
                    c.comparison();
                    if (candidate < best[nextMask][next]) {
                        c.move();
                        best[nextMask][next] = candidate;
                        parent[nextMask][next] = last;
                    }
                }
            }
        }

        int allVisited = full - 1;
        double bestLength = Double.POSITIVE_INFINITY;
        int bestLast = 0;
        for (int last = 1; last < n; last++) {
            c.comparison();
            double candidate = best[allVisited][last] + distance[last][0];
            if (candidate < bestLength) {
                bestLength = candidate;
                bestLast = last;
            }
        }

        List<Integer> reversed = new ArrayList<>();
        int mask = allVisited;
        int at = bestLast;
        while (at != 0) {
            reversed.add(at);
            int previous = parent[mask][at];
            mask ^= (1 << at);
            at = previous;
        }
        reversed.add(0);
        List<Integer> tour = new ArrayList<>(reversed.size() + 1);
        for (int i = reversed.size() - 1; i >= 0; i--) {
            tour.add(reversed.get(i));
        }
        tour.add(0);
        return new Tour(tour, bestLength);
    }

    /** Greedy: always hop to the closest unvisited city. {@code O(n^2)}, no guarantee. */
    public static Tour nearestNeighbour(double[][] distance, int start, Counter c) {
        int n = distance.length;
        boolean[] visited = new boolean[n];
        List<Integer> tour = new ArrayList<>(n + 1);
        int at = start;
        visited[at] = true;
        tour.add(at);
        double total = 0.0;

        for (int step = 1; step < n; step++) {
            int nearest = -1;
            double nearestDistance = Double.POSITIVE_INFINITY;
            for (int candidate = 0; candidate < n; candidate++) {
                c.comparison();
                if (!visited[candidate] && distance[at][candidate] < nearestDistance) {
                    nearest = candidate;
                    nearestDistance = distance[at][candidate];
                }
            }
            c.move();
            visited[nearest] = true;
            tour.add(nearest);
            total += nearestDistance;
            at = nearest;
        }
        total += distance[at][start];
        tour.add(start);
        return new Tour(tour, total);
    }

    /** Euclidean distance matrix from points, the usual way to build a test instance. */
    public static double[][] euclidean(double[][] points) {
        int n = points.length;
        double[][] d = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                d[i][j] = Math.hypot(points[i][0] - points[j][0], points[i][1] - points[j][1]);
            }
        }
        return d;
    }

    private static void swap(int[] a, int i, int j, Counter c) {
        if (i == j) {
            return;
        }
        c.move();
        c.move();
        int tmp = a[i];
        a[i] = a[j];
        a[j] = tmp;
    }

    private static long factorial(int n) {
        long out = 1;
        for (int i = 2; i <= n; i++) {
            out *= i;
        }
        return out;
    }
}
