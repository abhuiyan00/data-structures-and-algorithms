package dsa.sets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dsa.complexity.Counter;
import dsa.complexity.Growth;
import dsa.complexity.GrowthFit;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SetTest {

    @Test
    @DisplayName("union-find merges sets and answers connectivity")
    void unionFindMergesAndAnswers() {
        Counter c = new Counter();
        DisjointSet sets = new DisjointSet(10);
        assertEquals(10, sets.components());
        assertFalse(sets.connected(0, 1, c));

        assertTrue(sets.union(0, 1, c));
        assertTrue(sets.union(1, 2, c));
        assertTrue(sets.connected(0, 2, c), "connectivity must be transitive");
        assertEquals(8, sets.components());
        assertEquals(3, sets.sizeOf(2, c));

        assertFalse(sets.union(0, 2, c), "merging a set with itself must report no change");
        assertEquals(8, sets.components(), "a rejected union must not change the count");
    }

    @Test
    @DisplayName("path compression flattens the tree the find walked")
    void pathCompressionFlattens() {
        Counter c = new Counter();
        DisjointSet sets = new DisjointSet(1024);
        // Merging equal-ranked trees pairwise is the one order that makes union by rank
        // build depth: each round joins two trees of the same height, so the height rises by
        // one. Chained unions (0-1, 1-2, ...) would produce a flat star instead, and would
        // therefore prove nothing about compression.
        for (int step = 1; step < 1024; step *= 2) {
            for (int i = 0; i + step < 1024; i += 2 * step) {
                sets.union(i, i + step, c);
            }
        }

        Counter first = new Counter();
        sets.find(1023, first);
        Counter second = new Counter();
        sets.find(1023, second);
        assertTrue(second.total() < first.total(),
                "the second find must be cheaper: " + first + " then " + second);
        assertTrue(second.total() <= 4, "after compression a find is a hop or two, was " + second);
    }

    @Test
    @DisplayName("n unions and n finds cost O(n) in total — near-constant per operation")
    void unionFindIsAlmostConstantPerOperation() {
        assertEquals(Growth.LINEAR, GrowthFit.classify(GrowthFit.measure(GrowthFit.doubling(512, 5), (c, n) -> {
            DisjointSet sets = new DisjointSet(n);
            for (int i = 0; i + 1 < n; i++) {
                sets.union(i, i + 1, c);
            }
            for (int i = 0; i < n; i++) {
                sets.find(i, c);
            }
        })), "the true bound is O(alpha(n)) per operation, which no measurement here can tell from constant");
    }

    @Test
    @DisplayName("an element outside the universe is rejected")
    void rejectsUnknownElements() {
        Counter c = new Counter();
        DisjointSet sets = new DisjointSet(4);
        assertThrows(IndexOutOfBoundsException.class, () -> sets.find(4, c));
        assertThrows(IndexOutOfBoundsException.class, () -> sets.find(-1, c));
    }

    @Test
    @DisplayName("a hash set stores each element once")
    void hashSetIsIdempotent() {
        Counter c = new Counter();
        CountedHashSet<String> set = new CountedHashSet<>();
        assertTrue(set.add("a", c));
        assertFalse(set.add("a", c), "adding an element twice must report no change");
        assertEquals(1, set.size(c));
        assertTrue(set.contains("a", c));
        assertTrue(set.remove("a", c));
        assertFalse(set.remove("a", c));
        assertTrue(set.isEmpty(c));
    }

    @Test
    @DisplayName("union, intersection and difference match their definitions")
    void setAlgebraHolds() {
        Counter c = new Counter();
        CountedHashSet<Integer> a = setOf(1, 2, 3, 4);
        CountedHashSet<Integer> b = setOf(3, 4, 5, 6);

        assertEquals(Set.of(1, 2, 3, 4, 5, 6), asSet(a.union(b, c), c));
        assertEquals(Set.of(3, 4), asSet(a.intersection(b, c), c));
        assertEquals(Set.of(1, 2), asSet(a.difference(b, c), c));
        assertEquals(Set.of(5, 6), asSet(b.difference(a, c), c));

        assertTrue(setOf(3, 4).isSubsetOf(a, c));
        assertFalse(setOf(3, 9).isSubsetOf(a, c));
        assertTrue(setOf().isSubsetOf(a, c), "the empty set is a subset of everything");
    }

    @Test
    @DisplayName("intersection walks the smaller operand")
    void intersectionWalksTheSmallerSide() {
        CountedHashSet<Integer> small = new CountedHashSet<>();
        CountedHashSet<Integer> large = new CountedHashSet<>();
        Counter build = new Counter();
        for (int i = 0; i < 5; i++) {
            small.add(i, build);
        }
        for (int i = 0; i < 5000; i++) {
            large.add(i, build);
        }

        Counter smallFirst = new Counter();
        small.intersection(large, smallFirst);
        Counter largeFirst = new Counter();
        large.intersection(small, largeFirst);
        assertEquals(smallFirst.total(), largeFirst.total(),
                "the cost must not depend on which side the caller wrote first");
        assertTrue(smallFirst.total() < 200,
                "intersecting 5 elements with 5000 should cost O(5), was " + smallFirst.total());
    }

    private static CountedHashSet<Integer> setOf(int... values) {
        Counter c = new Counter();
        CountedHashSet<Integer> set = new CountedHashSet<>();
        for (int value : values) {
            set.add(value, c);
        }
        return set;
    }

    private static Set<Integer> asSet(CountedHashSet<Integer> set, Counter c) {
        List<Integer> elements = set.elements(c);
        return new HashSet<>(elements);
    }
}
