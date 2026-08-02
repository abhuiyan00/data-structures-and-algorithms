package dsa.trees;

import dsa.complexity.Counter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * A binary min-heap over an array: the priority queue behind Dijkstra, Prim and Huffman.
 *
 * <p>The heap order — every node no greater than its children — is strictly weaker than a
 * sort, and that weakness is the point. It costs {@code log n} to maintain instead of
 * {@code n} to re-sort, and it answers the only question a priority queue is ever asked:
 * which element is smallest. Asking a heap for the third smallest is a category error; it
 * genuinely does not know.
 *
 * <p>A complete binary tree stored in an array needs no pointers at all: the children of
 * {@code i} are at {@code 2i + 1} and {@code 2i + 2}, the parent at {@code (i - 1) / 2}.
 * Completeness is what makes that arithmetic total — no gaps to skip — and completeness is
 * also why the height is exactly {@code floor(log2 n)}.
 *
 * <p>{@link #heapify} builds from an existing array in linear time. The usual next sentence —
 * "which beats {@code n} separate insertions at {@code log n} each" — is only true of the
 * worst case, and the measurement says so: inserting {@code n} <em>shuffled</em> keys one at
 * a time also comes out linear, because a random key lands near the bottom of the heap and
 * sifts up barely more than one level on average. The gap appears when the keys arrive in
 * descending order, where every new key is a new minimum and travels the full height; that
 * input measures linearithmic, and {@link #heapify} on the same keys stays linear.
 *
 * <p>The distinction is worth the extra test. "Repeated insertion is {@code O(n log n)}" is a
 * statement about the worst case that is routinely repeated as though it described the
 * typical one, and a counted measurement is what tells them apart.
 */
public final class BinaryHeap<T> {

    private final List<T> items = new ArrayList<>();
    private final Comparator<? super T> cmp;

    public BinaryHeap(Comparator<? super T> cmp) {
        this.cmp = cmp;
    }

    public static <T extends Comparable<T>> BinaryHeap<T> natural() {
        return new BinaryHeap<>(Comparator.naturalOrder());
    }

    /** Bottom-up construction. Linear, unlike {@code n} calls to {@link #insert}. */
    public static <T> BinaryHeap<T> heapify(List<T> values, Comparator<? super T> cmp, Counter c) {
        BinaryHeap<T> heap = new BinaryHeap<>(cmp);
        heap.items.addAll(values);
        for (int i = heap.items.size() / 2 - 1; i >= 0; i--) {
            heap.siftDown(i, c);
        }
        return heap;
    }

    public void insert(T value, Counter c) {
        c.move();
        items.add(value);
        siftUp(items.size() - 1, c);
    }

    public T peek(Counter c) {
        requireNonEmpty();
        c.probe();
        return items.get(0);
    }

    public T extractMin(Counter c) {
        requireNonEmpty();
        T min = items.get(0);
        T last = items.remove(items.size() - 1);
        if (!items.isEmpty()) {
            c.move();
            items.set(0, last);
            siftDown(0, c);
        }
        return min;
    }

    public int size() {
        return items.size();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    private void siftUp(int i, Counter c) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            c.comparison();
            if (cmp.compare(items.get(i), items.get(parent)) >= 0) {
                return;
            }
            swap(i, parent, c);
            i = parent;
        }
    }

    private void siftDown(int i, Counter c) {
        int n = items.size();
        while (true) {
            int left = 2 * i + 1;
            if (left >= n) {
                return;
            }
            int smallest = left;
            int right = left + 1;
            if (right < n) {
                c.comparison();
                if (cmp.compare(items.get(right), items.get(left)) < 0) {
                    smallest = right;
                }
            }
            c.comparison();
            if (cmp.compare(items.get(i), items.get(smallest)) <= 0) {
                return;
            }
            swap(i, smallest, c);
            i = smallest;
        }
    }

    private void swap(int i, int j, Counter c) {
        c.move();
        c.move();
        T tmp = items.get(i);
        items.set(i, items.get(j));
        items.set(j, tmp);
    }

    /** Verifies the heap order at every node. Used by the tests after each mutation. */
    public boolean isHeap() {
        for (int i = 0; i < items.size(); i++) {
            int left = 2 * i + 1;
            int right = left + 1;
            if (left < items.size() && cmp.compare(items.get(i), items.get(left)) > 0) {
                return false;
            }
            if (right < items.size() && cmp.compare(items.get(i), items.get(right)) > 0) {
                return false;
            }
        }
        return true;
    }

    private void requireNonEmpty() {
        if (items.isEmpty()) {
            throw new NoSuchElementException("heap is empty");
        }
    }
}
