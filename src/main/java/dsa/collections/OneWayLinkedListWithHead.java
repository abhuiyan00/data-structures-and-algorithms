package dsa.collections;

import dsa.complexity.Counter;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * A singly linked list with a head reference and no sentinel — lecture 2's first linked
 * structure, kept because its defects are the argument for the second one.
 *
 * <p>Two costs are visible here that the array list does not have. Indexing walks, so
 * {@code get(i)} is {@code O(i)}. And every mutation has to special-case the head, because
 * inserting before the first node changes the field {@code head} rather than some node's
 * {@code next}. That second cost is not asymptotic — it is a branch — and it is exactly
 * what {@link TwoWayCycledListWithSentinel} exists to delete.
 */
public final class OneWayLinkedListWithHead<T> extends AbstractCountedList<T> {

    private static final class Node<T> {
        T value;
        Node<T> next;

        Node(T value, Node<T> next) {
            this.value = value;
            this.next = next;
        }
    }

    private Node<T> head;
    private int size;

    @Override
    public int size(Counter c) {
        return size;
    }

    private Node<T> nodeAt(int index, Counter c) {
        Node<T> n = head;
        for (int i = 0; i < index; i++) {
            c.probe();
            n = n.next;
        }
        return n;
    }

    @Override
    public T get(int index, Counter c) {
        checkIndex(index, size);
        return nodeAt(index, c).value;
    }

    @Override
    public T set(int index, T value, Counter c) {
        checkIndex(index, size);
        Node<T> n = nodeAt(index, c);
        T old = n.value;
        c.move();
        n.value = value;
        return old;
    }

    @Override
    public void insert(int index, T value, Counter c) {
        checkPosition(index, size);
        c.move();
        if (index == 0) {
            head = new Node<>(value, head);
        } else {
            Node<T> before = nodeAt(index - 1, c);
            before.next = new Node<>(value, before.next);
        }
        size++;
    }

    @Override
    public T remove(int index, Counter c) {
        checkIndex(index, size);
        Node<T> removed;
        if (index == 0) {
            removed = head;
            head = head.next;
        } else {
            Node<T> before = nodeAt(index - 1, c);
            removed = before.next;
            before.next = removed.next;
        }
        size--;
        return removed.value;
    }

    @Override
    public void clear(Counter c) {
        head = null;
        size = 0;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<>() {
            private Node<T> cursor = head;

            @Override
            public boolean hasNext() {
                return cursor != null;
            }

            @Override
            public T next() {
                if (cursor == null) {
                    throw new NoSuchElementException();
                }
                T v = cursor.value;
                cursor = cursor.next;
                return v;
            }
        };
    }
}
