package dsa.collections;

import dsa.complexity.Counter;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * A list over a growable array: constant-time indexing, linear-time insertion at the front.
 *
 * <p>Growth doubles the capacity. That choice is what makes {@code add} amortised constant
 * rather than linear, and it is the worked example of the accounting method from lecture 4:
 * each add pays three tokens, one to store its own element and two banked to pay for the
 * copy of an earlier element when the array next fills. The bank is never overdrawn, so
 * {@code n} adds cost {@code O(n)} moves in total even though one individual add costs
 * {@code n}.
 */
public final class CountedArrayList<T> extends AbstractCountedList<T> {

    private static final int DEFAULT_CAPACITY = 8;

    private Object[] items;
    private int size;

    public CountedArrayList() {
        this(DEFAULT_CAPACITY);
    }

    public CountedArrayList(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be at least 1, was " + capacity);
        }
        this.items = new Object[capacity];
    }

    @Override
    public int size(Counter c) {
        return size;
    }

    @SuppressWarnings("unchecked")
    @Override
    public T get(int index, Counter c) {
        checkIndex(index, size);
        c.probe();
        return (T) items[index];
    }

    @SuppressWarnings("unchecked")
    @Override
    public T set(int index, T value, Counter c) {
        checkIndex(index, size);
        c.move();
        T old = (T) items[index];
        items[index] = value;
        return old;
    }

    @Override
    public void insert(int index, T value, Counter c) {
        checkPosition(index, size);
        ensureCapacity(size + 1, c);
        for (int i = size; i > index; i--) {
            c.move();
            items[i] = items[i - 1];
        }
        c.move();
        items[index] = value;
        size++;
    }

    @SuppressWarnings("unchecked")
    @Override
    public T remove(int index, Counter c) {
        checkIndex(index, size);
        T removed = (T) items[index];
        for (int i = index; i < size - 1; i++) {
            c.move();
            items[i] = items[i + 1];
        }
        items[--size] = null;
        return removed;
    }

    @Override
    public void clear(Counter c) {
        for (int i = 0; i < size; i++) {
            items[i] = null;
        }
        size = 0;
    }

    public int capacity() {
        return items.length;
    }

    private void ensureCapacity(int needed, Counter c) {
        if (needed <= items.length) {
            return;
        }
        Object[] bigger = new Object[Math.max(needed, items.length * 2)];
        for (int i = 0; i < size; i++) {
            c.move();
            bigger[i] = items[i];
        }
        items = bigger;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<>() {
            private int cursor;

            @Override
            public boolean hasNext() {
                return cursor < size;
            }

            @SuppressWarnings("unchecked")
            @Override
            public T next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                return (T) items[cursor++];
            }
        };
    }
}
