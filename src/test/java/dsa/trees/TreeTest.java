package dsa.trees;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dsa.complexity.Counter;
import dsa.complexity.Growth;
import dsa.complexity.GrowthFit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TreeTest {

    @Test
    @DisplayName("a search tree stores, finds and orders its keys")
    void bstStoresAndOrders() {
        Counter c = new Counter();
        BinarySearchTree<Integer> tree = BinarySearchTree.natural();
        List<Integer> keys = shuffled(200);
        for (int key : keys) {
            assertTrue(tree.insert(key, c));
        }
        assertFalse(tree.insert(keys.get(0), c), "a duplicate key must be rejected");
        assertEquals(200, tree.size());
        for (int key : keys) {
            assertTrue(tree.contains(key, c));
        }
        assertFalse(tree.contains(-1, c));
        assertEquals(sorted(200), tree.inOrder(c));
        assertEquals(0, tree.min(c));
        assertEquals(199, tree.max(c));
    }

    @Test
    @DisplayName("removal handles all three cases: leaf, one child, two children")
    void bstRemovesEveryShape() {
        Counter c = new Counter();
        BinarySearchTree<Integer> tree = BinarySearchTree.natural();
        for (int key : new int[] {50, 30, 70, 20, 40, 60, 80, 35, 45}) {
            tree.insert(key, c);
        }
        assertTrue(tree.remove(20, c), "leaf");
        assertTrue(tree.remove(70, c), "two children");
        assertTrue(tree.remove(30, c), "one child after the earlier removals");
        assertFalse(tree.remove(999, c));
        assertEquals(List.of(35, 40, 45, 50, 60, 80), tree.inOrder(c));
        assertEquals(6, tree.size());
    }

    @Test
    @DisplayName("the four traversals visit in the four documented orders")
    void traversalsAreDistinct() {
        Counter c = new Counter();
        BinarySearchTree<Integer> tree = BinarySearchTree.natural();
        for (int key : new int[] {50, 30, 70, 20, 40, 60, 80}) {
            tree.insert(key, c);
        }
        assertEquals(List.of(20, 30, 40, 50, 60, 70, 80), tree.inOrder(c));
        assertEquals(List.of(50, 30, 20, 40, 70, 60, 80), tree.preOrder(c));
        assertEquals(List.of(20, 40, 30, 60, 80, 70, 50), tree.postOrder(c));
        assertEquals(List.of(50, 30, 70, 20, 40, 60, 80), tree.levelOrder(c));
    }

    @Test
    @DisplayName("sorted insertion turns an unbalanced tree into a list")
    void bstDegeneratesOnSortedInput() {
        Counter c = new Counter();
        BinarySearchTree<Integer> degenerate = BinarySearchTree.natural();
        for (int i = 0; i < 500; i++) {
            degenerate.insert(i, c);
        }
        assertEquals(499, degenerate.height(), "ascending keys must produce a right spine");

        BinarySearchTree<Integer> balanced = BinarySearchTree.natural();
        for (int key : shuffled(500)) {
            balanced.insert(key, new Counter());
        }
        assertTrue(balanced.height() < 30,
                "random insertion should stay near log n, height was " + balanced.height());
    }

    @Test
    @DisplayName("lookup is logarithmic on random input and linear on sorted input — same code")
    void bstLookupCostDependsOnInsertionOrder() {
        int[] sizes = GrowthFit.doubling(256, 5);

        assertEquals(Growth.LINEAR, GrowthFit.classify(GrowthFit.measure(sizes, (c, n) -> {
            BinarySearchTree<Integer> tree = BinarySearchTree.natural();
            Counter build = new Counter();
            for (int i = 0; i < n; i++) {
                tree.insert(i, build);
            }
            tree.contains(n - 1, c);
        })));

        assertEquals(Growth.LOGARITHMIC, GrowthFit.classify(GrowthFit.measure(sizes, (c, n) -> {
            BinarySearchTree<Integer> tree = BinarySearchTree.natural();
            Counter build = new Counter();
            for (int key : shuffled(n)) {
                tree.insert(key, build);
            }
            tree.contains(n - 1, c);
        })));
    }

    @Test
    @DisplayName("an AVL tree stays balanced under the input that ruins a plain BST")
    void avlSurvivesSortedInput() {
        Counter c = new Counter();
        AvlTree<Integer> tree = AvlTree.natural();
        for (int i = 0; i < 1000; i++) {
            tree.insert(i, c);
            assertTrue(tree.isBalanced(), "the invariant broke after inserting " + i);
        }
        assertEquals(1000, tree.size());
        assertTrue(tree.height() <= 1.45 * (Math.log(1000) / Math.log(2)) + 1,
                "height " + tree.height() + " exceeds the AVL bound");
        assertTrue(tree.rotations() > 0, "balancing 1000 ascending keys must involve rotations");
        assertEquals(sorted(1000), tree.inOrder(c));
    }

    @Test
    @DisplayName("all four rotation cases restore the invariant")
    void avlHandlesEveryRotationCase() {
        Counter c = new Counter();
        for (int[] keys : new int[][] {
                {30, 20, 10},   // left-left
                {10, 20, 30},   // right-right
                {30, 10, 20},   // left-right
                {10, 30, 20}}) { // right-left
            AvlTree<Integer> tree = AvlTree.natural();
            for (int key : keys) {
                tree.insert(key, c);
            }
            assertTrue(tree.isBalanced());
            assertEquals(1, tree.height(), "three keys must balance to a height of one");
            assertEquals(List.of(10, 20, 30), tree.inOrder(c));
        }
    }

    @Test
    @DisplayName("AVL removal keeps the invariant too")
    void avlRebalancesOnRemoval() {
        Counter c = new Counter();
        AvlTree<Integer> tree = AvlTree.natural();
        for (int i = 0; i < 300; i++) {
            tree.insert(i, c);
        }
        for (int i = 0; i < 300; i += 3) {
            assertTrue(tree.remove(i, c));
            assertTrue(tree.isBalanced(), "the invariant broke after removing " + i);
        }
        assertEquals(200, tree.size());
        assertFalse(tree.contains(0, c));
        assertTrue(tree.contains(1, c));
    }

    @Test
    @DisplayName("AVL lookup is logarithmic whatever the insertion order")
    void avlLookupIsAlwaysLogarithmic() {
        assertEquals(Growth.LOGARITHMIC, GrowthFit.classify(GrowthFit.measure(GrowthFit.doubling(256, 5), (c, n) -> {
            AvlTree<Integer> tree = AvlTree.natural();
            Counter build = new Counter();
            for (int i = 0; i < n; i++) {
                tree.insert(i, build);
            }
            tree.contains(n - 1, c);
        })));
    }

    @Test
    @DisplayName("a heap yields its elements smallest first")
    void heapExtractsInOrder() {
        Counter c = new Counter();
        BinaryHeap<Integer> heap = BinaryHeap.natural();
        for (int key : shuffled(500)) {
            heap.insert(key, c);
            assertTrue(heap.isHeap());
        }
        for (int i = 0; i < 500; i++) {
            assertEquals(i, heap.extractMin(c));
        }
        assertTrue(heap.isEmpty());
    }

    @Test
    @DisplayName("heapify is linear, and so is shuffled insertion — the textbook gap is worst-case only")
    void heapifyIsLinearAndSoIsAverageInsertion() {
        int[] sizes = GrowthFit.doubling(512, 5);

        assertEquals(Growth.LINEAR, GrowthFit.classify(GrowthFit.measure(sizes, (c, n) ->
                BinaryHeap.heapify(shuffled(n), Comparator.<Integer>naturalOrder(), c))),
                "bottom-up construction must be linear");

        assertEquals(Growth.LINEAR, GrowthFit.classify(GrowthFit.measure(sizes, (c, n) -> {
            BinaryHeap<Integer> heap = BinaryHeap.natural();
            for (int key : shuffled(n)) {
                heap.insert(key, c);
            }
        })), "a random key sifts up about one level, so repeated insertion is linear on average too");
    }

    @Test
    @DisplayName("the gap appears on the input that makes every insertion a new minimum")
    void repeatedInsertionIsLinearithmicInTheWorstCase() {
        int[] sizes = GrowthFit.doubling(512, 5);

        assertEquals(Growth.LINEARITHMIC, GrowthFit.classify(GrowthFit.measure(sizes, (c, n) -> {
            BinaryHeap<Integer> heap = BinaryHeap.natural();
            for (int key = n - 1; key >= 0; key--) {
                heap.insert(key, c);
            }
        })), "descending keys make each insertion travel the full height");

        assertEquals(Growth.LINEAR, GrowthFit.classify(GrowthFit.measure(sizes, (c, n) -> {
            List<Integer> descending = new ArrayList<>(sorted(n));
            Collections.reverse(descending);
            BinaryHeap.heapify(descending, Comparator.<Integer>naturalOrder(), c);
        })), "heapify stays linear on the same keys — this is the comparison that is actually true");
    }

    @Test
    @DisplayName("heapify produces a valid heap, not merely a fast one")
    void heapifyIsCorrect() {
        Counter c = new Counter();
        BinaryHeap<Integer> heap = BinaryHeap.heapify(shuffled(400), Comparator.naturalOrder(), c);
        assertTrue(heap.isHeap());
        List<Integer> drained = new ArrayList<>();
        while (!heap.isEmpty()) {
            drained.add(heap.extractMin(c));
        }
        assertEquals(sorted(400), drained);
    }

    private static List<Integer> shuffled(int n) {
        List<Integer> keys = sorted(n);
        Collections.shuffle(keys, new Random(4242L + n));
        return keys;
    }

    private static List<Integer> sorted(int n) {
        List<Integer> keys = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            keys.add(i);
        }
        return keys;
    }
}
