package dsa.graphs;

import dsa.complexity.Counter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

/**
 * Kahn's algorithm: an order in which every arc points forwards, or nothing if none exists.
 *
 * <p>This is the build-order problem, the module-initialisation problem and the task-schedule
 * problem, and they are the same problem. Repeatedly take a vertex with no remaining
 * incoming arcs, emit it, and remove its outgoing arcs. Each vertex is emitted once and each
 * arc removed once, so the cost is {@code O(n + m)}.
 *
 * <p>Termination is the interesting half. If the queue empties before all {@code n} vertices
 * are emitted, the vertices left all have an incoming arc from another vertex left, and
 * following those arcs backwards through a finite set must repeat — a cycle. So the
 * algorithm does not need a separate cycle check: failing to produce an order <em>is</em> the
 * proof that no order exists. Returning {@link Optional#empty()} rather than a partial list
 * makes that outcome impossible to ignore.
 */
public final class TopologicalSort {

    private TopologicalSort() {
    }

    /** @return an order, or empty when the graph has a cycle */
    public static Optional<List<Integer>> order(Graph g, Counter c) {
        if (!g.isDirected()) {
            throw new IllegalArgumentException("topological order is defined for directed graphs");
        }
        int n = g.vertexCount();
        int[] inDegree = g.inDegrees(c);
        Deque<Integer> ready = new ArrayDeque<>();
        for (int v = 0; v < n; v++) {
            c.comparison();
            if (inDegree[v] == 0) {
                ready.add(v);
            }
        }

        List<Integer> out = new ArrayList<>(n);
        while (!ready.isEmpty()) {
            int v = ready.remove();
            c.probe();
            out.add(v);
            for (Graph.Edge e : g.neighbours(v, c)) {
                c.comparison();
                if (--inDegree[e.to()] == 0) {
                    ready.add(e.to());
                }
            }
        }
        return out.size() == n ? Optional.of(out) : Optional.empty();
    }

    /**
     * Longest path through a DAG, in edges — the critical path of a schedule.
     *
     * <p>Longest path is NP-hard in general and linear here, and the whole difference is
     * acyclicity: with a topological order in hand each vertex can be finalised in one pass
     * because everything that reaches it has already been finalised. It is the clearest case
     * in the syllabus of a structural restriction collapsing a hard problem.
     */
    public static int[] longestPaths(Graph g, Counter c) {
        List<Integer> order = order(g, c)
                .orElseThrow(() -> new IllegalArgumentException("graph has a cycle; longest path is unbounded"));
        int[] longest = new int[g.vertexCount()];
        for (int v : order) {
            for (Graph.Edge e : g.neighbours(v, c)) {
                c.comparison();
                if (longest[v] + 1 > longest[e.to()]) {
                    c.move();
                    longest[e.to()] = longest[v] + 1;
                }
            }
        }
        return longest;
    }
}
