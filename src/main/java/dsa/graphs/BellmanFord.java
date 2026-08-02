package dsa.graphs;

import dsa.complexity.Counter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Single-source shortest paths that tolerate negative weights, {@code O(n * m)}.
 *
 * <p>Where Dijkstra settles vertices in order and never revisits them, this relaxes every
 * edge {@code n - 1} times. The bound comes from the shape of the answer rather than from
 * the algorithm: a shortest path in a graph with no negative cycle is simple, so it has at
 * most {@code n - 1} edges, and after {@code k} rounds every shortest path of {@code k} edges
 * is final. It is slower for the same reason it is more general — it assumes nothing about
 * the weights, so it can exploit nothing about them.
 *
 * <h2>Negative cycles</h2>
 * <p>With a negative cycle reachable from the source there is no shortest path at all: going
 * round once more is always cheaper. The {@code n}-th round detects it — any edge that still
 * relaxes after {@code n - 1} rounds proves a path with {@code n} edges, which must repeat a
 * vertex. Reporting that as a distinct outcome rather than returning whatever the array
 * happens to hold is the difference between an answer and a number.
 */
public final class BellmanFord {

    private BellmanFord() {
    }

    /**
     * @param negativeCycle true when the distances are meaningless because a reachable cycle
     *                      has negative total weight
     */
    public record Result(int source, double[] distance, int[] parent, boolean negativeCycle) {

        public boolean reachable(int v) {
            return distance[v] != Double.POSITIVE_INFINITY;
        }

        public List<Integer> pathTo(int v) {
            List<Integer> path = new ArrayList<>();
            if (negativeCycle || !reachable(v)) {
                return path;
            }
            for (int at = v; at != -1; at = parent[at]) {
                path.add(at);
            }
            Collections.reverse(path);
            return path;
        }
    }

    public static Result run(Graph g, int source, Counter c) {
        int n = g.vertexCount();
        double[] distance = new double[n];
        int[] parent = new int[n];
        Arrays.fill(distance, Double.POSITIVE_INFINITY);
        Arrays.fill(parent, -1);
        distance[source] = 0.0;

        List<Graph.Edge> edges = allArcs(g, c);

        for (int round = 0; round < n - 1; round++) {
            boolean changed = false;
            for (Graph.Edge e : edges) {
                c.comparison();
                if (distance[e.from()] == Double.POSITIVE_INFINITY) {
                    continue;
                }
                double candidate = distance[e.from()] + e.weight();
                c.comparison();
                if (candidate < distance[e.to()]) {
                    c.move();
                    distance[e.to()] = candidate;
                    parent[e.to()] = e.from();
                    changed = true;
                }
            }
            // A round that changes nothing means every distance is final; the remaining
            // rounds cannot change that, so stopping early is exact rather than a heuristic.
            if (!changed) {
                return new Result(source, distance, parent, false);
            }
        }

        for (Graph.Edge e : edges) {
            c.comparison();
            if (distance[e.from()] != Double.POSITIVE_INFINITY
                    && distance[e.from()] + e.weight() < distance[e.to()]) {
                return new Result(source, distance, parent, true);
            }
        }
        return new Result(source, distance, parent, false);
    }

    /** Both orientations of an undirected edge, because either may be the one relaxed. */
    private static List<Graph.Edge> allArcs(Graph g, Counter c) {
        List<Graph.Edge> arcs = new ArrayList<>(g.edgeCount() * 2);
        for (int v = 0; v < g.vertexCount(); v++) {
            arcs.addAll(g.neighbours(v, c));
        }
        return arcs;
    }
}
