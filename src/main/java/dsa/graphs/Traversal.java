package dsa.graphs;

import dsa.complexity.Counter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

/**
 * Breadth-first and depth-first search, and the things each one is uniquely good at.
 *
 * <p>The two algorithms differ in one line — a queue against a stack — and the difference in
 * what they can compute is total. Breadth-first visits in order of edge count from the
 * source, so on an unweighted graph the first time it reaches a vertex is by a shortest
 * path. Depth-first follows one branch to exhaustion, so its finishing order is a
 * topological order on a DAG and its back edges are exactly the cycles.
 *
 * <p>Both are {@code O(n + m)}: every vertex is dequeued once and every adjacency list is
 * walked once. The counted test builds graphs where {@code m} grows with {@code n} and
 * checks the sum, not the vertex count alone — a fit against {@code n} would pass on a
 * sparse graph and hide the edge term entirely.
 */
public final class Traversal {

    private Traversal() {
    }

    /** Distance in edges from the source, and the tree of predecessors that realises it. */
    public record Paths(int source, int[] distance, int[] parent) {

        public static final int UNREACHABLE = -1;

        public boolean reachable(int v) {
            return distance[v] != UNREACHABLE;
        }

        /** The path from source to {@code v}, or an empty list when unreachable. */
        public List<Integer> pathTo(int v) {
            List<Integer> path = new ArrayList<>();
            if (!reachable(v)) {
                return path;
            }
            for (int at = v; at != -1; at = parent[at]) {
                path.add(at);
            }
            java.util.Collections.reverse(path);
            return path;
        }
    }

    /**
     * Breadth-first search from {@code source}.
     *
     * <p>Vertices are marked on <em>enqueue</em>, not on dequeue. Marking on dequeue is the
     * classic bug: a vertex reachable from two frontier vertices is then queued twice, the
     * queue grows past {@code n}, and the bound degrades. The mark belongs where the
     * decision to visit is made.
     */
    public static Paths bfs(Graph g, int source, Counter c) {
        int n = g.vertexCount();
        int[] distance = new int[n];
        int[] parent = new int[n];
        Arrays.fill(distance, Paths.UNREACHABLE);
        Arrays.fill(parent, -1);

        Deque<Integer> queue = new ArrayDeque<>();
        distance[source] = 0;
        queue.add(source);
        while (!queue.isEmpty()) {
            int v = queue.remove();
            c.probe();
            for (Graph.Edge e : g.neighbours(v, c)) {
                c.comparison();
                if (distance[e.to()] == Paths.UNREACHABLE) {
                    distance[e.to()] = distance[v] + 1;
                    parent[e.to()] = v;
                    queue.add(e.to());
                }
            }
        }
        return new Paths(source, distance, parent);
    }

    /**
     * Depth-first search from {@code source}, iterative.
     *
     * <p>The recursion is the natural form and it is not used here, because the recursion
     * depth equals the longest path: a path graph of a hundred thousand vertices overflows
     * the stack, and that is a plausible graph rather than a contrived one. An explicit
     * stack moves the frames to the heap and removes the limit.
     *
     * @return vertices in the order they were first visited
     */
    public static List<Integer> dfs(Graph g, int source, Counter c) {
        boolean[] seen = new boolean[g.vertexCount()];
        List<Integer> order = new ArrayList<>();
        Deque<Integer> stack = new ArrayDeque<>();
        stack.push(source);
        while (!stack.isEmpty()) {
            int v = stack.pop();
            c.probe();
            if (seen[v]) {
                continue;
            }
            seen[v] = true;
            order.add(v);
            List<Graph.Edge> neighbours = g.neighbours(v, c);
            for (int i = neighbours.size() - 1; i >= 0; i--) {
                c.comparison();
                if (!seen[neighbours.get(i).to()]) {
                    stack.push(neighbours.get(i).to());
                }
            }
        }
        return order;
    }

    /** Connected components of an undirected graph, as a component id per vertex. */
    public static int[] components(Graph g, Counter c) {
        int[] component = new int[g.vertexCount()];
        Arrays.fill(component, -1);
        int next = 0;
        for (int v = 0; v < g.vertexCount(); v++) {
            if (component[v] == -1) {
                for (int reached : dfs(g, v, c)) {
                    component[reached] = next;
                }
                next++;
            }
        }
        return component;
    }

    /**
     * Whether the graph contains a cycle.
     *
     * <p>The two cases are genuinely different and share no code. In a directed graph a
     * cycle is a back edge to a vertex still on the recursion stack — reaching an already
     * finished vertex is a cross edge and means nothing. In an undirected graph every edge
     * looks like a back edge because it is stored twice, so the parent has to be excluded
     * explicitly.
     */
    public static boolean hasCycle(Graph g, Counter c) {
        return g.isDirected() ? directedCycle(g, c) : undirectedCycle(g, c);
    }

    private static boolean directedCycle(Graph g, Counter c) {
        int n = g.vertexCount();
        byte[] state = new byte[n];
        for (int v = 0; v < n; v++) {
            if (state[v] == 0 && directedCycleFrom(g, v, state, c)) {
                return true;
            }
        }
        return false;
    }

    /** 0 = unseen, 1 = on the current path, 2 = finished. */
    private static boolean directedCycleFrom(Graph g, int v, byte[] state, Counter c) {
        state[v] = 1;
        for (Graph.Edge e : g.neighbours(v, c)) {
            c.comparison();
            if (state[e.to()] == 1) {
                return true;
            }
            if (state[e.to()] == 0 && directedCycleFrom(g, e.to(), state, c)) {
                return true;
            }
        }
        state[v] = 2;
        return false;
    }

    private static boolean undirectedCycle(Graph g, Counter c) {
        boolean[] seen = new boolean[g.vertexCount()];
        for (int v = 0; v < g.vertexCount(); v++) {
            if (!seen[v] && undirectedCycleFrom(g, v, -1, seen, c)) {
                return true;
            }
        }
        return false;
    }

    private static boolean undirectedCycleFrom(Graph g, int v, int parent, boolean[] seen, Counter c) {
        seen[v] = true;
        for (Graph.Edge e : g.neighbours(v, c)) {
            c.comparison();
            if (e.to() == parent) {
                continue;
            }
            if (seen[e.to()] || undirectedCycleFrom(g, e.to(), v, seen, c)) {
                return true;
            }
        }
        return false;
    }
}
