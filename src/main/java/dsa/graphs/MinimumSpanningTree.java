package dsa.graphs;

import dsa.complexity.Counter;
import dsa.sets.DisjointSet;
import dsa.trees.BinaryHeap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Kruskal's and Prim's algorithms — two greedy strategies for the same problem, kept
 * together because the comparison is the lesson.
 *
 * <p>Both are justified by the cut property: for any partition of the vertices into two
 * sides, the lightest edge crossing it belongs to some minimum spanning tree. Kruskal
 * applies it globally, taking the lightest remaining edge anywhere that does not close a
 * cycle. Prim applies it locally, growing one tree and always taking the lightest edge
 * leaving it. Same theorem, opposite bookkeeping.
 *
 * <p>The bookkeeping is what differs in cost. Kruskal needs the edges in sorted order and a
 * disjoint-set structure to test for cycles: {@code O(m log m)}, dominated by the sort. Prim
 * needs a priority queue over the frontier: {@code O(m log n)}. They agree asymptotically on
 * sparse graphs; Prim pulls ahead on dense ones, where sorting {@code n^2} edges to use
 * {@code n - 1} of them is obvious waste.
 *
 * <p>Neither returns a spanning tree when the graph is disconnected — there is none. Kruskal
 * returns a spanning forest and the caller can see it from the edge count; Prim returns only
 * the component containing its start vertex. The tests assert both behaviours rather than
 * treating a disconnected input as out of contract, because a graph arriving disconnected is
 * a fact about the data, not an error in the call.
 */
public final class MinimumSpanningTree {

    private MinimumSpanningTree() {
    }

    public record Result(List<Graph.Edge> edges, double weight) {

        /** True when the result really spans the graph rather than one component of it. */
        public boolean spans(Graph g) {
            return edges.size() == g.vertexCount() - 1;
        }
    }

    /** Sort by weight, take every edge that joins two different components. */
    public static Result kruskal(Graph g, Counter c) {
        requireUndirected(g);
        List<Graph.Edge> edges = new ArrayList<>(g.edgeList());
        // Counted comparator, so the sort that dominates this algorithm's cost shows up in
        // the measurement instead of hiding inside the library call.
        edges.sort((x, y) -> {
            c.comparison();
            return Double.compare(x.weight(), y.weight());
        });

        DisjointSet sets = new DisjointSet(g.vertexCount());
        List<Graph.Edge> chosen = new ArrayList<>(Math.max(0, g.vertexCount() - 1));
        double total = 0.0;
        for (Graph.Edge e : edges) {
            if (sets.union(e.from(), e.to(), c)) {
                c.move();
                chosen.add(e);
                total += e.weight();
                if (chosen.size() == g.vertexCount() - 1) {
                    break;
                }
            }
        }
        return new Result(chosen, total);
    }

    /**
     * Grow one tree from {@code start}, always taking the cheapest edge leaving it.
     *
     * <p>Lazy again: an edge whose far end is already in the tree is discarded on
     * extraction rather than being removed when the vertex joined. Same trade as
     * {@link Dijkstra} — a larger heap in exchange for not needing {@code decrease-key}.
     */
    public static Result prim(Graph g, int start, Counter c) {
        requireUndirected(g);
        boolean[] inTree = new boolean[g.vertexCount()];
        BinaryHeap<Graph.Edge> frontier = new BinaryHeap<>(Comparator.comparingDouble(Graph.Edge::weight));
        List<Graph.Edge> chosen = new ArrayList<>();
        double total = 0.0;

        inTree[start] = true;
        for (Graph.Edge e : g.neighbours(start, c)) {
            frontier.insert(e, c);
        }

        while (!frontier.isEmpty() && chosen.size() < g.vertexCount() - 1) {
            Graph.Edge e = frontier.extractMin(c);
            c.comparison();
            if (inTree[e.to()]) {
                continue;
            }
            inTree[e.to()] = true;
            c.move();
            chosen.add(e);
            total += e.weight();
            for (Graph.Edge next : g.neighbours(e.to(), c)) {
                c.comparison();
                if (!inTree[next.to()]) {
                    frontier.insert(next, c);
                }
            }
        }
        return new Result(chosen, total);
    }

    private static void requireUndirected(Graph g) {
        if (g.isDirected()) {
            throw new IllegalArgumentException(
                    "a spanning tree is defined for undirected graphs; the directed analogue is an arborescence");
        }
    }
}
