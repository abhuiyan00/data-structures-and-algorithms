package dsa.graphs;

import dsa.complexity.Counter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A weighted graph over vertices {@code 0..n-1}, stored as adjacency lists.
 *
 * <h2>Why lists and not a matrix</h2>
 * <p>An adjacency matrix answers "is there an edge from u to v" in constant time and costs
 * {@code n^2} memory whether the graph has a million edges or none. Adjacency lists cost
 * {@code n + m} and answer "what leaves u" in time proportional to the answer, which is the
 * question every traversal in this package actually asks. Real graphs are sparse — road
 * networks, dependency graphs, social graphs all have {@code m} closer to {@code n} than to
 * {@code n^2} — so the list wins on both counts for the workload that exists.
 *
 * <p>The exception is {@link FloydWarshall}, which wants all pairs and so builds a matrix
 * itself. That is the honest way to handle it: the algorithm that needs a matrix constructs
 * one rather than the container carrying it for everyone.
 *
 * <h2>Undirected edges</h2>
 * <p>An undirected graph stores each edge twice, once in each direction. The consequence is
 * that {@link #edgeCount()} counts an undirected edge once while the adjacency lists hold it
 * twice, and every traversal must remember where it came from or it will walk straight back.
 */
public final class Graph {

    /** A directed arc. In an undirected graph both orientations are stored. */
    public record Edge(int from, int to, double weight) {
        public Edge {
            if (from < 0 || to < 0) {
                throw new IllegalArgumentException("vertices must not be negative");
            }
        }

        public Edge reversed() {
            return new Edge(to, from, weight);
        }
    }

    private final List<List<Edge>> adjacency;
    private final boolean directed;
    private int edges;

    public Graph(int vertices, boolean directed) {
        if (vertices < 0) {
            throw new IllegalArgumentException("vertex count must not be negative, was " + vertices);
        }
        this.directed = directed;
        this.adjacency = new ArrayList<>(vertices);
        for (int i = 0; i < vertices; i++) {
            adjacency.add(new ArrayList<>());
        }
    }

    public static Graph directed(int vertices) {
        return new Graph(vertices, true);
    }

    public static Graph undirected(int vertices) {
        return new Graph(vertices, false);
    }

    public Graph addEdge(int from, int to, double weight) {
        checkVertex(from);
        checkVertex(to);
        adjacency.get(from).add(new Edge(from, to, weight));
        if (!directed && from != to) {
            adjacency.get(to).add(new Edge(to, from, weight));
        }
        edges++;
        return this;
    }

    /** Unweighted edges are weighted edges with weight one — one code path, not two. */
    public Graph addEdge(int from, int to) {
        return addEdge(from, to, 1.0);
    }

    public List<Edge> neighbours(int v, Counter c) {
        checkVertex(v);
        c.probe();
        return Collections.unmodifiableList(adjacency.get(v));
    }

    /** Every arc, each undirected edge appearing once in the orientation it was added. */
    public List<Edge> edgeList() {
        List<Edge> out = new ArrayList<>(edges);
        for (int v = 0; v < vertexCount(); v++) {
            for (Edge e : adjacency.get(v)) {
                if (directed || e.from() <= e.to()) {
                    out.add(e);
                }
            }
        }
        return out;
    }

    public int vertexCount() {
        return adjacency.size();
    }

    /** Undirected edges count once, however they are stored. */
    public int edgeCount() {
        return edges;
    }

    public boolean isDirected() {
        return directed;
    }

    public int degree(int v) {
        checkVertex(v);
        return adjacency.get(v).size();
    }

    /** In-degrees of every vertex — what {@link TopologicalSort} starts from. */
    public int[] inDegrees(Counter c) {
        int[] in = new int[vertexCount()];
        for (int v = 0; v < vertexCount(); v++) {
            for (Edge e : adjacency.get(v)) {
                c.probe();
                in[e.to()]++;
            }
        }
        return in;
    }

    /** Same vertices, every arc reversed. Needed by Kosaraju's second pass. */
    public Graph reversed() {
        Graph out = new Graph(vertexCount(), directed);
        for (int v = 0; v < vertexCount(); v++) {
            for (Edge e : adjacency.get(v)) {
                if (directed) {
                    out.adjacency.get(e.to()).add(e.reversed());
                    out.edges++;
                }
            }
        }
        return directed ? out : this;
    }

    private void checkVertex(int v) {
        if (v < 0 || v >= adjacency.size()) {
            throw new IndexOutOfBoundsException("vertex " + v + " outside [0, " + adjacency.size() + ")");
        }
    }

    @Override
    public String toString() {
        return (directed ? "digraph" : "graph") + "(" + vertexCount() + " vertices, " + edges + " edges)";
    }
}
