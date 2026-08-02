package dsa.collections;

import dsa.complexity.Counter;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * A doubly linked circular list with a sentinel node — lecture 3's answer to the branches
 * in {@link OneWayLinkedListWithHead}.
 *
 * <p>The sentinel is one permanently allocated node that belongs to no element. The list is
 * a ring through it, so <em>every</em> position has a real predecessor and a real successor,
 * including the first and the last. Insertion and removal therefore have no special case at
 * all: unlink is four pointer writes, whichever node it is, and the empty list is simply the
 * ring of length one.
 *
 * <p>The asymptotics are unchanged — indexing still walks. What changes is the count of
 * distinct code paths that can be wrong, which drops from three to one. That is a
 * correctness argument, not a performance one.
 */
public final class TwoWayCycledListWithSentinel<T> extends AbstractCountedList<T> {

    static final class Node<T> {
        T value;
        Node<T> prev;
        Node<T> next;

        Node(T value) {
            this.value = value;
            this.prev = this;
            this.next = this;
        }
    }

    private final Node<T> sentinel = new Node<>(null);
    private int size;

    @Override
    public int size(Counter c) {
        return size;
    }

    /** Walks from whichever end is closer — the one asymptotic gain a backward link buys. */
    private Node<T> nodeAt(int index, Counter c) {
        Node<T> n;
        if (index < size / 2) {
            n = sentinel.next;
            for (int i = 0; i < index; i++) {
                c.probe();
                n = n.next;
            }
        } else {
            n = sentinel;
            for (int i = size; i > index; i--) {
                c.probe();
                n = n.prev;
            }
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
        Node<T> successor = index == size ? sentinel : nodeAt(index, c);
        linkBefore(value, successor, c);
    }

    private void linkBefore(T value, Node<T> successor, Counter c) {
        Node<T> node = new Node<>(value);
        c.move();
        node.prev = successor.prev;
        node.next = successor;
        successor.prev.next = node;
        successor.prev = node;
        size++;
    }

    @Override
    public T remove(int index, Counter c) {
        checkIndex(index, size);
        return unlink(nodeAt(index, c), c);
    }

    private T unlink(Node<T> node, Counter c) {
        c.move();
        node.prev.next = node.next;
        node.next.prev = node.prev;
        node.prev = node;
        node.next = node;
        size--;
        return node.value;
    }

    /** Constant time at both ends — the operation a singly linked list cannot offer. */
    public void addFirst(T value, Counter c) {
        linkBefore(value, sentinel.next, c);
    }

    public void addLast(T value, Counter c) {
        linkBefore(value, sentinel, c);
    }

    public T removeFirst(Counter c) {
        requireNonEmpty();
        return unlink(sentinel.next, c);
    }

    public T removeLast(Counter c) {
        requireNonEmpty();
        return unlink(sentinel.prev, c);
    }

    public T first(Counter c) {
        requireNonEmpty();
        c.probe();
        return sentinel.next.value;
    }

    public T last(Counter c) {
        requireNonEmpty();
        c.probe();
        return sentinel.prev.value;
    }

    private void requireNonEmpty() {
        if (size == 0) {
            throw new NoSuchElementException("list is empty");
        }
    }

    @Override
    public void clear(Counter c) {
        sentinel.next = sentinel;
        sentinel.prev = sentinel;
        size = 0;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<>() {
            private Node<T> cursor = sentinel.next;

            @Override
            public boolean hasNext() {
                return cursor != sentinel;
            }

            @Override
            public T next() {
                if (cursor == sentinel) {
                    throw new NoSuchElementException();
                }
                T v = cursor.value;
                cursor = cursor.next;
                return v;
            }
        };
    }
}
