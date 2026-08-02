package dsa.collections;

import dsa.complexity.Counter;

/**
 * The list contract from lecture 2, stated once so the array and linked implementations
 * can be measured against each other.
 *
 * <p>Every operation takes a {@link Counter}. That is the unusual part of this interface
 * and the reason it exists: the syllabus claims that {@code get} is constant time on an
 * array list and linear on a linked list, and the only way to hold that claim to account
 * is to make the cost observable at the call site.
 */
public interface IList<T> extends Iterable<T> {

    int size(Counter c);

    boolean isEmpty(Counter c);

    T get(int index, Counter c);

    T set(int index, T value, Counter c);

    void add(T value, Counter c);

    void insert(int index, T value, Counter c);

    T remove(int index, Counter c);

    int indexOf(T value, Counter c);

    void clear(Counter c);

    default boolean contains(T value, Counter c) {
        return indexOf(value, c) >= 0;
    }
}
