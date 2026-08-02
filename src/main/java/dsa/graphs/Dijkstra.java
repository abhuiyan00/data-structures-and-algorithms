package dsa.graphs;

import dsa.complexity.Counter;
import dsa.trees.BinaryHeap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Single-source shortest paths with non-negative weights, {@code O((n + m) log n)}.
 *
 * <p>The algorithm is greedy and the greed is justified by one fact: with non-negative
 * weights, the closest unsettled vertex cannot be improved by any path through a vertex
 * further away, because that path is already at least as long before it even arrives. Remove
 * the non-negativity and the justification collapses — a negative edge later on can make a
 * longer prefix pay off — which is precisely the case {@link BellmanFord} exists for.
 * {@link #run} therefore rejects negative weights rather than silently returning a wrong
 * answer, because a wrong shortest path is indistinguishable from a right one to a caller.
 *
 * <h2>Lazy deletion</h2>
 * <p>The textbook version needs a priority queue with {@code decrease-key}. This one pushes
 * a new entry instead and ignores stale ones on the way out, which is why {@link #run}
 * checks {@code d > distance[v]} immediately after each extraction. The heap can then hold
 * up to {@code m} entries rather than {@code n}, so the bound is {@code O(m log m)} — and
 * since {@code m < n^2}, {@code log m < 2 log n}, so the order is unchanged. Trading a
 * constant factor for the absence of an indexed heap is the right trade in a library meant
 * to be read.
 */
public final class Dijkstra {

    private Dijkstra() {
    }

    private record Entry(int vertex, double distance) {
    }

    /** Distances from the source and the predecessor tree; {@code parent[source] == -1}. */
    public record Result(int source, double[] distance, int[] parent) {

        public boolean reachable(int v) {
            return distance[v] != Double.POSITIVE_INFINITY;
        }

        public List<Integer> pathTo(int v) {
            List<Integer> path = new ArrayList<>();
            if (!reachable(v)) {
                return path;
            }
            for (int at = v; at != -1; at = parent[at]) {
                path.add(at);
            }
            Collections.reverse(path);
            return path;
        }
    }

    /**
     * @throws IllegalArgumentException if any edge has a negative weight
     */
    public static Result run(Graph g, int source, Counter c) {
        int n = g.vertexCount();
        double[] distance = new double[n];
        int[] parent = new int[n];
        boolean[] settled = new boolean[n];
        Arrays.fill(distance, Double.POSITIVE_INFINITY);
        Arrays.fill(parent, -1);
        distance[source] = 0.0;

        BinaryHeap<Entry> queue = new BinaryHeap<>(Comparator.comparingDouble(Entry::distance));
        queue.insert(new Entry(source, 0.0), c);

        while (!queue.isEmpty()) {
            Entry entry = queue.extractMin(c);
            int v = entry.vertex();
            c.comparison();
            if (settled[v]) {
                continue;
            }
            settled[v] = true;
            for (Graph.Edge e : g.neighbours(v, c)) {
                if (e.weight() < 0.0) {
                    throw new IllegalArgumentException(
                            "negative weight " + e.weight() + " on edge " + e.from() + "->" + e.to()
                                    + "; use BellmanFord");
                }
                double candidate = distance[v] + e.weight();
                c.comparison();
                if (candidate < distance[e.to()]) {
                    c.move();
                    distance[e.to()] = candidate;
                    parent[e.to()] = v;
                    queue.insert(new Entry(e.to(), candidate), c);
                }
            }
        }
        return new Result(source, distance, parent);
    }
}
