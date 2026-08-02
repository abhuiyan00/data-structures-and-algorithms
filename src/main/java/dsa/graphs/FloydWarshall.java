package dsa.graphs;

import dsa.complexity.Counter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * All-pairs shortest paths in {@code O(n^3)} time and {@code O(n^2)} space.
 *
 * <p>Three nested loops, and the order of them is the algorithm. The outer loop ranges over
 * an <em>intermediate</em> vertex {@code k}, and the invariant after iteration {@code k} is:
 * {@code d[i][j]} is the shortest path from {@code i} to {@code j} using only vertices
 * {@code 0..k} in between. Writing the loops in any other nesting breaks that invariant and
 * produces a plausible wrong answer — which is why the {@code k} loop is outermost and why
 * this comment exists.
 *
 * <p>Against running Dijkstra from every vertex ({@code O(n * (n + m) log n)}) this wins on
 * dense graphs and on graphs with negative edges, and loses on sparse ones. It also detects
 * negative cycles for free: a vertex with a negative distance to itself sits on one.
 */
public final class FloydWarshall {

    private FloydWarshall() {
    }

    /**
     * @param distance {@code distance[i][j]}, infinite when unreachable
     * @param next     {@code next[i][j]} is the first hop on a shortest {@code i -> j} path,
     *                 or {@code -1} — the compact form that reconstructs paths without
     *                 storing {@code n^2} lists
     */
    public record Result(double[][] distance, int[][] next, boolean negativeCycle) {

        public List<Integer> pathBetween(int from, int to) {
            List<Integer> path = new ArrayList<>();
            if (next[from][to] == -1) {
                return path;
            }
            path.add(from);
            int at = from;
            while (at != to) {
                at = next[at][to];
                path.add(at);
            }
            return path;
        }

        /** The eccentricity of the graph — the longest of all shortest paths. */
        public double diameter() {
            double worst = 0.0;
            for (double[] row : distance) {
                for (double d : row) {
                    if (d != Double.POSITIVE_INFINITY) {
                        worst = Math.max(worst, d);
                    }
                }
            }
            return worst;
        }
    }

    public static Result run(Graph g, Counter c) {
        int n = g.vertexCount();
        double[][] d = new double[n][n];
        int[][] next = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                d[i][j] = i == j ? 0.0 : Double.POSITIVE_INFINITY;
                next[i][j] = i == j ? i : -1;
            }
        }
        for (int v = 0; v < n; v++) {
            for (Graph.Edge e : g.neighbours(v, c)) {
                c.move();
                // Parallel edges: keep the cheapest, since a shortest path never uses the
                // dearer of two arcs between the same pair.
                if (e.weight() < d[e.from()][e.to()]) {
                    d[e.from()][e.to()] = e.weight();
                    next[e.from()][e.to()] = e.to();
                }
            }
        }

        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                if (d[i][k] == Double.POSITIVE_INFINITY) {
                    continue;
                }
                for (int j = 0; j < n; j++) {
                    c.comparison();
                    double through = d[i][k] + d[k][j];
                    if (through < d[i][j]) {
                        c.move();
                        d[i][j] = through;
                        next[i][j] = next[i][k];
                    }
                }
            }
        }

        boolean negativeCycle = false;
        for (int i = 0; i < n; i++) {
            if (d[i][i] < 0.0) {
                negativeCycle = true;
                break;
            }
        }
        return new Result(d, next, negativeCycle);
    }
}
