package dsa.collections;

import dsa.complexity.Counter;
import java.util.Objects;

/**
 * The operations that are the same whatever the storage is.
 *
 * <p>{@code indexOf} walks the list and compares; that is linear regardless of how the
 * elements are held. {@code toString} is here for the same reason. Anything whose cost
 * depends on the representation stays abstract, which keeps the honest asymmetry between
 * the two implementations visible instead of hiding it behind a shared helper.
 */
public abstract class AbstractCountedList<T> implements IList<T> {

    @Override
    public boolean isEmpty(Counter c) {
        return size(c) == 0;
    }

    @Override
    public int indexOf(T value, Counter c) {
        int n = size(c);
        for (int i = 0; i < n; i++) {
            c.comparison();
            if (Objects.equals(get(i, c), value)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public void add(T value, Counter c) {
        insert(size(c), value, c);
    }

    protected void checkIndex(int index, int size) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("index " + index + " outside [0, " + size + ")");
        }
    }

    protected void checkPosition(int index, int size) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("position " + index + " outside [0, " + size + "]");
        }
    }

    @Override
    public String toString() {
        Counter ignored = new Counter();
        StringBuilder sb = new StringBuilder("[");
        int n = size(ignored);
        for (int i = 0; i < n; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(get(i, ignored));
        }
        return sb.append(']').toString();
    }
}
