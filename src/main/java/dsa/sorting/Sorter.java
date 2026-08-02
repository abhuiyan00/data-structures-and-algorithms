package dsa.sorting;

import dsa.complexity.Counter;
import dsa.complexity.Growth;
import java.util.Comparator;

/**
 * A comparison sort, stated so that the whole family can be run through one test.
 *
 * <p>Each sorter declares the growth its lecture claims for it. The suite then sorts
 * arrays at a doubling series of sizes, fits the measured counts, and fails if the fit
 * disagrees with the declaration — so a claim in a javadoc comment cannot drift away from
 * the code underneath it.
 *
 * <p>The two primitives below are the only places where work is charged. Keeping them here
 * rather than in each implementation means every sorter is measured on the same scale, which
 * is the precondition for comparing them at all.
 */
public interface Sorter {

    <T> void sort(T[] a, Comparator<? super T> cmp, Counter c);

    /** Name used in test reports. Implementations return this from {@code toString} too. */
    String name();

    /** The growth claimed for random input of size n. */
    Growth expectedAverage();

    /** One comparison, charged. */
    static <T> boolean less(Comparator<? super T> cmp, T x, T y, Counter c) {
        c.comparison();
        return cmp.compare(x, y) < 0;
    }

    /** One comparison, charged. */
    static <T> boolean lessOrEqual(Comparator<? super T> cmp, T x, T y, Counter c) {
        c.comparison();
        return cmp.compare(x, y) <= 0;
    }

    /** A swap is two element writes; the temporary is not a slot in the array. */
    static <T> void swap(T[] a, int i, int j, Counter c) {
        if (i == j) {
            return;
        }
        c.move();
        c.move();
        T tmp = a[i];
        a[i] = a[j];
        a[j] = tmp;
    }
}
