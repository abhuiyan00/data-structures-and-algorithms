package dsa.collections;

import dsa.complexity.Counter;
import java.util.NoSuchElementException;

/**
 * A LIFO stack over a growable array.
 *
 * <p>The interesting decision is which end of the array is the top. Pushing at index
 * {@code size} and popping from {@code size - 1} costs one move each; pushing at index 0
 * would cost {@code n} moves per operation for exactly the same abstract data type. The
 * amortised constant here is the array list's doubling argument reused, and
 * {@link #pushCost} exists so a test can assert it rather than trust it.
 */
public final class CountedStack<T> {

    private final CountedArrayList<T> items = new CountedArrayList<>();

    public void push(T value, Counter c) {
        items.add(value, c);
    }

    public T pop(Counter c) {
        requireNonEmpty();
        return items.remove(items.size(c) - 1, c);
    }

    public T peek(Counter c) {
        requireNonEmpty();
        return items.get(items.size(c) - 1, c);
    }

    public int size(Counter c) {
        return items.size(c);
    }

    public boolean isEmpty(Counter c) {
        return items.isEmpty(c);
    }

    public void clear(Counter c) {
        items.clear(c);
    }

    /** Moves charged by one push at the current size — one, except when the array grows. */
    public long pushCost(T value) {
        Counter c = new Counter();
        push(value, c);
        return c.total();
    }

    private void requireNonEmpty() {
        if (items.size(new Counter()) == 0) {
            throw new NoSuchElementException("stack is empty");
        }
    }

    @Override
    public String toString() {
        return items.toString();
    }
}
