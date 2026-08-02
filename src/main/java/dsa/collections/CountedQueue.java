package dsa.collections;

import dsa.complexity.Counter;
import java.util.NoSuchElementException;

/**
 * A FIFO queue over a circular buffer.
 *
 * <p>A queue built on a plain array list is the standard trap: {@code remove(0)} shifts
 * every remaining element, so {@code n} dequeues cost {@code O(n^2)} moves. The fix is not
 * a faster shift but the absence of one — keep a head index, let it wrap, and the buffer
 * becomes a ring in which neither end is privileged. Both operations are then amortised
 * constant, which the growth test checks by dequeuing {@code n} elements and refusing any
 * fit above linear.
 */
public final class CountedQueue<T> {

    private static final int DEFAULT_CAPACITY = 8;

    private Object[] items;
    private int head;
    private int size;

    public CountedQueue() {
        this(DEFAULT_CAPACITY);
    }

    public CountedQueue(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be at least 1, was " + capacity);
        }
        this.items = new Object[capacity];
    }

    public void enqueue(T value, Counter c) {
        ensureCapacity(size + 1, c);
        c.move();
        items[(head + size) % items.length] = value;
        size++;
    }

    @SuppressWarnings("unchecked")
    public T dequeue(Counter c) {
        requireNonEmpty();
        c.move();
        T value = (T) items[head];
        items[head] = null;
        head = (head + 1) % items.length;
        size--;
        return value;
    }

    @SuppressWarnings("unchecked")
    public T peek(Counter c) {
        requireNonEmpty();
        c.probe();
        return (T) items[head];
    }

    public int size(Counter c) {
        return size;
    }

    public boolean isEmpty(Counter c) {
        return size == 0;
    }

    public int capacity() {
        return items.length;
    }

    public void clear(Counter c) {
        items = new Object[DEFAULT_CAPACITY];
        head = 0;
        size = 0;
    }

    /**
     * Growing a ring cannot be a straight copy: the elements are two runs, not one, so the
     * copy also unwraps them back to index zero.
     */
    private void ensureCapacity(int needed, Counter c) {
        if (needed <= items.length) {
            return;
        }
        Object[] bigger = new Object[Math.max(needed, items.length * 2)];
        for (int i = 0; i < size; i++) {
            c.move();
            bigger[i] = items[(head + i) % items.length];
        }
        items = bigger;
        head = 0;
    }

    private void requireNonEmpty() {
        if (size == 0) {
            throw new NoSuchElementException("queue is empty");
        }
    }
}
