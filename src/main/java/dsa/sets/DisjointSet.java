package dsa.sets;

import dsa.complexity.Counter;

/**
 * Union-find over {@code 0..n-1}, with union by rank and path compression.
 *
 * <p>The structure answers one question — are these two elements in the same set — and
 * supports one mutation — merge two sets. That is exactly what Kruskal's algorithm needs to
 * decide whether an edge closes a cycle, and it is why a minimum spanning tree can be built
 * by sorting the edges and then doing almost no work per edge.
 *
 * <p>Both optimisations are needed and neither is sufficient alone.
 * <ul>
 *   <li><b>Union by rank</b> hangs the shorter tree under the taller, so the height only
 *       grows when two equal-height trees merge, which bounds it by {@code log n}.
 *   <li><b>Path compression</b> repoints every node visited during a find straight at the
 *       root, so the walk that discovered the depth also removes it. The work is not extra —
 *       it is done during a traversal that already happened.
 * </ul>
 *
 * <p>Together they give an amortised cost of {@code O(alpha(n))}, the inverse Ackermann
 * function, which is below 5 for any {@code n} that fits in this universe. It is not
 * constant, and the distinction is real, but no measurement at any size this test can run
 * will distinguish it from constant — so the counted test asserts that {@code n} unions and
 * finds fit a <em>linear</em> total, i.e. constant per operation, and the class comment
 * carries the honest statement that the true bound is slightly worse.
 *
 * <p>{@code rank} is an upper bound on height, not the height itself: path compression
 * shortens trees without updating ranks. Keeping it as a bound rather than a measurement is
 * deliberate — maintaining exact heights would cost more than the imprecision does.
 */
public final class DisjointSet {

    private final int[] parent;
    private final int[] rank;
    private final int[] setSize;
    private int components;

    public DisjointSet(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("size must not be negative, was " + n);
        }
        parent = new int[n];
        rank = new int[n];
        setSize = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            setSize[i] = 1;
        }
        components = n;
    }

    /** The representative of {@code x}'s set, flattening the path on the way out. */
    public int find(int x, Counter c) {
        checkElement(x);
        int root = x;
        while (parent[root] != root) {
            c.probe();
            root = parent[root];
        }
        while (parent[x] != root) {
            c.move();
            int next = parent[x];
            parent[x] = root;
            x = next;
        }
        return root;
    }

    /** @return false when the two were already in the same set — the cycle test Kruskal needs */
    public boolean union(int a, int b, Counter c) {
        int ra = find(a, c);
        int rb = find(b, c);
        c.comparison();
        if (ra == rb) {
            return false;
        }
        c.comparison();
        if (rank[ra] < rank[rb]) {
            int t = ra;
            ra = rb;
            rb = t;
        }
        c.move();
        parent[rb] = ra;
        setSize[ra] += setSize[rb];
        if (rank[ra] == rank[rb]) {
            rank[ra]++;
        }
        components--;
        return true;
    }

    public boolean connected(int a, int b, Counter c) {
        return find(a, c) == find(b, c);
    }

    /** Number of elements in {@code x}'s set. */
    public int sizeOf(int x, Counter c) {
        return setSize[find(x, c)];
    }

    /** Number of disjoint sets remaining. Starts at {@code n}, one per element. */
    public int components() {
        return components;
    }

    public int elements() {
        return parent.length;
    }

    private void checkElement(int x) {
        if (x < 0 || x >= parent.length) {
            throw new IndexOutOfBoundsException("element " + x + " outside [0, " + parent.length + ")");
        }
    }
}
