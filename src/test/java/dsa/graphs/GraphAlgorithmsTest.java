package dsa.graphs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dsa.complexity.Counter;
import dsa.complexity.Growth;
import dsa.complexity.GrowthFit;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GraphAlgorithmsTest {

    /**
     * A small weighted digraph used by the shortest-path tests, with the answers worked out
     * by hand so the algorithms are checked against arithmetic rather than against each
     * other.
     *
     * <pre>
     *   0 --4--> 1 --1--> 3
     *   |        ^        ^
     *   1        2        5
     *   v        |        |
     *   2 -------+        |
     *   |                 |
     *   +--------8--------+
     * </pre>
     * Shortest 0 to 3: 0-2-1-3 = 1 + 2 + 1 = 4, beating 0-1-3 = 5 and 0-2-3 = 9.
     */
    private static Graph weightedDigraph() {
        return Graph.directed(4)
                .addEdge(0, 1, 4)
                .addEdge(0, 2, 1)
                .addEdge(2, 1, 2)
                .addEdge(1, 3, 1)
                .addEdge(2, 3, 8);
    }

    @Test
    @DisplayName("breadth-first search finds shortest paths in edges")
    void bfsFindsShortestUnweightedPaths() {
        Counter c = new Counter();
        Graph g = Graph.undirected(6)
                .addEdge(0, 1)
                .addEdge(0, 2)
                .addEdge(1, 3)
                .addEdge(2, 3)
                .addEdge(3, 4);

        Traversal.Paths paths = Traversal.bfs(g, 0, c);
        assertEquals(0, paths.distance()[0]);
        assertEquals(1, paths.distance()[1]);
        assertEquals(2, paths.distance()[3]);
        assertEquals(3, paths.distance()[4]);
        assertFalse(paths.reachable(5), "an isolated vertex is not reachable");
        assertEquals(List.of(0, 1, 3, 4), pathOfLength(paths, 4));
    }

    @Test
    @DisplayName("depth-first search reaches everything breadth-first does")
    void dfsReachesTheSameVertices() {
        Counter c = new Counter();
        Graph g = Graph.undirected(6)
                .addEdge(0, 1)
                .addEdge(0, 2)
                .addEdge(1, 3)
                .addEdge(2, 3)
                .addEdge(3, 4);
        List<Integer> visited = Traversal.dfs(g, 0, c);
        assertEquals(5, visited.size());
        assertEquals(0, visited.get(0));
        assertTrue(visited.containsAll(List.of(0, 1, 2, 3, 4)));
        assertFalse(visited.contains(5));
    }

    @Test
    @DisplayName("depth-first search survives a path graph that would overflow the stack")
    void dfsIsIterative() {
        Counter c = new Counter();
        int n = 100_000;
        Graph path = Graph.undirected(n);
        for (int i = 0; i + 1 < n; i++) {
            path.addEdge(i, i + 1);
        }
        assertEquals(n, Traversal.dfs(path, 0, c).size(),
                "a recursive implementation would throw StackOverflowError here");
    }

    @Test
    @DisplayName("traversal is linear in vertices plus edges")
    void traversalIsLinearInVerticesAndEdges() {
        assertEquals(Growth.LINEAR, GrowthFit.classify(GrowthFit.measure(GrowthFit.doubling(256, 5), (c, n) -> {
            Graph g = Graph.undirected(n);
            for (int i = 0; i + 1 < n; i++) {
                g.addEdge(i, i + 1);
            }
            for (int i = 0; i + 2 < n; i += 2) {
                g.addEdge(i, i + 2);
            }
            Traversal.bfs(g, 0, c);
        })));
    }

    @Test
    @DisplayName("connected components are found and counted")
    void findsConnectedComponents() {
        Counter c = new Counter();
        Graph g = Graph.undirected(6)
                .addEdge(0, 1)
                .addEdge(2, 3)
                .addEdge(3, 4);
        int[] component = Traversal.components(g, c);
        assertEquals(component[0], component[1]);
        assertEquals(component[2], component[4]);
        assertTrue(component[0] != component[2]);
        assertEquals(3, (int) java.util.Arrays.stream(component).distinct().count());
    }

    @Test
    @DisplayName("cycle detection distinguishes a back edge from a doubly stored one")
    void detectsCyclesInBothKinds() {
        Counter c = new Counter();

        Graph tree = Graph.undirected(3).addEdge(0, 1).addEdge(1, 2);
        assertFalse(Traversal.hasCycle(tree, c), "a tree traversed twice per edge is not a cycle");

        Graph ring = Graph.undirected(3).addEdge(0, 1).addEdge(1, 2).addEdge(2, 0);
        assertTrue(Traversal.hasCycle(ring, c));

        Graph dag = Graph.directed(3).addEdge(0, 1).addEdge(0, 2).addEdge(1, 2);
        assertFalse(Traversal.hasCycle(dag, c), "a cross edge is not a back edge");

        Graph directedRing = Graph.directed(3).addEdge(0, 1).addEdge(1, 2).addEdge(2, 0);
        assertTrue(Traversal.hasCycle(directedRing, c));
    }

    @Test
    @DisplayName("a topological order puts every arc's tail before its head")
    void topologicalOrderIsValid() {
        Counter c = new Counter();
        Graph g = Graph.directed(6)
                .addEdge(5, 2)
                .addEdge(5, 0)
                .addEdge(4, 0)
                .addEdge(4, 1)
                .addEdge(2, 3)
                .addEdge(3, 1);
        List<Integer> order = TopologicalSort.order(g, c).orElseThrow();
        assertEquals(6, order.size());
        for (Graph.Edge e : g.edgeList()) {
            assertTrue(order.indexOf(e.from()) < order.indexOf(e.to()),
                    "arc " + e.from() + "->" + e.to() + " points backwards in " + order);
        }
    }

    @Test
    @DisplayName("a cyclic graph has no topological order, and says so")
    void topologicalOrderReportsCycles() {
        Counter c = new Counter();
        Graph cyclic = Graph.directed(3).addEdge(0, 1).addEdge(1, 2).addEdge(2, 0);
        assertEquals(Optional.empty(), TopologicalSort.order(cyclic, c));
        assertThrows(IllegalArgumentException.class, () -> TopologicalSort.longestPaths(cyclic, c));
        assertThrows(IllegalArgumentException.class,
                () -> TopologicalSort.order(Graph.undirected(2).addEdge(0, 1), c));
    }

    @Test
    @DisplayName("the critical path through a DAG is its longest path")
    void longestPathThroughDag() {
        Counter c = new Counter();
        Graph g = Graph.directed(5)
                .addEdge(0, 1)
                .addEdge(1, 2)
                .addEdge(2, 3)
                .addEdge(0, 4)
                .addEdge(4, 3);
        int[] longest = TopologicalSort.longestPaths(g, c);
        assertEquals(0, longest[0]);
        assertEquals(3, longest[3], "0-1-2-3 is three edges, 0-4-3 is two");
    }

    @Test
    @DisplayName("Dijkstra finds the cheaper detour, not the shorter hop count")
    void dijkstraPrefersCheapPaths() {
        Counter c = new Counter();
        Dijkstra.Result result = Dijkstra.run(weightedDigraph(), 0, c);
        assertEquals(0.0, result.distance()[0]);
        assertEquals(1.0, result.distance()[2]);
        assertEquals(3.0, result.distance()[1], "0-2-1 costs 3, the direct arc costs 4");
        assertEquals(4.0, result.distance()[3]);
        assertEquals(List.of(0, 2, 1, 3), result.pathTo(3));
    }

    @Test
    @DisplayName("Dijkstra refuses a negative weight rather than answering wrongly")
    void dijkstraRejectsNegativeWeights() {
        Counter c = new Counter();
        Graph g = Graph.directed(3).addEdge(0, 1, 2).addEdge(1, 2, -5).addEdge(0, 2, 1);
        assertThrows(IllegalArgumentException.class, () -> Dijkstra.run(g, 0, c));
    }

    @Test
    @DisplayName("Bellman-Ford agrees with Dijkstra where both apply")
    void bellmanFordAgreesWithDijkstra() {
        Counter c = new Counter();
        Graph g = weightedDigraph();
        double[] dijkstra = Dijkstra.run(g, 0, c).distance();
        double[] bellman = BellmanFord.run(g, 0, c).distance();
        assertArrayEqualsExactly(dijkstra, bellman);
    }

    @Test
    @DisplayName("Bellman-Ford handles the negative edge Dijkstra refuses")
    void bellmanFordHandlesNegativeEdges() {
        Counter c = new Counter();
        Graph g = Graph.directed(3).addEdge(0, 1, 2).addEdge(1, 2, -5).addEdge(0, 2, 1);
        BellmanFord.Result result = BellmanFord.run(g, 0, c);
        assertFalse(result.negativeCycle());
        assertEquals(-3.0, result.distance()[2], "0-1-2 costs -3, which beats the direct arc's 1");
    }

    @Test
    @DisplayName("a negative cycle is reported rather than silently producing numbers")
    void bellmanFordDetectsNegativeCycles() {
        Counter c = new Counter();
        Graph g = Graph.directed(3)
                .addEdge(0, 1, 1)
                .addEdge(1, 2, -3)
                .addEdge(2, 1, 1);
        BellmanFord.Result result = BellmanFord.run(g, 0, c);
        assertTrue(result.negativeCycle());
        assertTrue(result.pathTo(2).isEmpty(), "no path exists when the distance is unbounded");
    }

    @Test
    @DisplayName("Floyd-Warshall agrees with Dijkstra run from every vertex")
    void floydWarshallAgreesWithDijkstra() {
        Counter c = new Counter();
        Graph g = weightedDigraph();
        FloydWarshall.Result all = FloydWarshall.run(g, c);
        for (int v = 0; v < g.vertexCount(); v++) {
            double[] single = Dijkstra.run(g, v, c).distance();
            assertArrayEqualsExactly(single, all.distance()[v]);
        }
        assertEquals(List.of(0, 2, 1, 3), all.pathBetween(0, 3));
        assertFalse(all.negativeCycle());
    }

    @Test
    @DisplayName("Kruskal and Prim find spanning trees of the same weight")
    void kruskalAndPrimAgree() {
        Counter c = new Counter();
        Graph g = Graph.undirected(7)
                .addEdge(0, 1, 7)
                .addEdge(0, 3, 5)
                .addEdge(1, 2, 8)
                .addEdge(1, 3, 9)
                .addEdge(1, 4, 7)
                .addEdge(2, 4, 5)
                .addEdge(3, 4, 15)
                .addEdge(3, 5, 6)
                .addEdge(4, 5, 8)
                .addEdge(4, 6, 9)
                .addEdge(5, 6, 11);

        MinimumSpanningTree.Result kruskal = MinimumSpanningTree.kruskal(g, c);
        MinimumSpanningTree.Result prim = MinimumSpanningTree.prim(g, 0, c);
        assertEquals(39.0, kruskal.weight(), "the known minimum for this textbook graph");
        assertEquals(kruskal.weight(), prim.weight());
        assertTrue(kruskal.spans(g));
        assertTrue(prim.spans(g));
    }

    @Test
    @DisplayName("the two spanning-tree algorithms agree on random graphs too")
    void kruskalAndPrimAgreeOnRandomGraphs() {
        Random random = new Random(99L);
        for (int trial = 0; trial < 20; trial++) {
            Counter c = new Counter();
            int n = 12;
            Graph g = Graph.undirected(n);
            for (int i = 1; i < n; i++) {
                g.addEdge(i, random.nextInt(i), 1 + random.nextInt(50));
            }
            for (int extra = 0; extra < 20; extra++) {
                g.addEdge(random.nextInt(n), random.nextInt(n), 1 + random.nextInt(50));
            }
            assertEquals(MinimumSpanningTree.kruskal(g, c).weight(),
                    MinimumSpanningTree.prim(g, 0, c).weight(),
                    "trial " + trial + " disagreed");
        }
    }

    @Test
    @DisplayName("a disconnected graph yields a forest, and the result admits it")
    void spanningTreeOfDisconnectedGraph() {
        Counter c = new Counter();
        Graph g = Graph.undirected(4).addEdge(0, 1, 1).addEdge(2, 3, 1);
        MinimumSpanningTree.Result forest = MinimumSpanningTree.kruskal(g, c);
        assertEquals(2, forest.edges().size());
        assertFalse(forest.spans(g), "two components cannot be spanned by one tree");

        MinimumSpanningTree.Result oneComponent = MinimumSpanningTree.prim(g, 0, c);
        assertEquals(1, oneComponent.edges().size(), "Prim only sees the component it started in");
    }

    @Test
    @DisplayName("a spanning tree is undefined for a directed graph, and the call says so")
    void spanningTreeRejectsDigraphs() {
        Counter c = new Counter();
        Graph digraph = Graph.directed(2).addEdge(0, 1, 1);
        assertThrows(IllegalArgumentException.class, () -> MinimumSpanningTree.kruskal(digraph, c));
        assertThrows(IllegalArgumentException.class, () -> MinimumSpanningTree.prim(digraph, 0, c));
    }

    /** Compares distances including the unreachable ones, where a delta comparison of two
     *  infinities would be a NaN rather than a match. */
    private static void assertArrayEqualsExactly(double[] expected, double[] actual) {
        assertEquals(expected.length, actual.length);
        for (int i = 0; i < expected.length; i++) {
            boolean same = Double.compare(expected[i], actual[i]) == 0
                    || Math.abs(expected[i] - actual[i]) < 1e-9;
            assertTrue(same, "distance to " + i + ": expected " + expected[i] + " but was " + actual[i]);
        }
    }

    private static List<Integer> pathOfLength(Traversal.Paths paths, int target) {
        return paths.pathTo(target);
    }
}
