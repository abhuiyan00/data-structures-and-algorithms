package dsa.sorting;

import dsa.complexity.Counter;
import dsa.complexity.Growth;
import java.util.Comparator;

/**
 * Shell sort over Knuth's {@code 3h + 1} gap sequence.
 *
 * <p>Insertion sort moves an element one position per swap, so an element far from home
 * costs a walk proportional to the distance. Shell sort attacks the distance instead of the
 * walk: sort every {@code h}-th element first, so a single move covers {@code h} positions,
 * then shrink {@code h} to one, at which point the array is nearly ordered and the final
 * insertion pass is close to linear.
 *
 * <p>Its complexity depends on the gap sequence and has no simple closed form. With this
 * sequence the known bound is {@code O(n^(3/2))} — between the linearithmic and quadratic
 * candidates the fitter offers, which is exactly why this class does not assert a fit and
 * asserts an ordering instead: fewer operations than insertion sort, more than merge sort.
 * When the honest answer is "between two candidates", the test should say so rather than
 * force the measurement into a box.
 */
public final class ShellSort implements Sorter {

    @Override
    public <T> void sort(T[] a, Comparator<? super T> cmp, Counter c) {
        int h = 1;
        while (h < a.length / 3) {
            h = 3 * h + 1;
        }
        while (h >= 1) {
            for (int i = h; i < a.length; i++) {
                c.move();
                T key = a[i];
                int j = i - h;
                while (j >= 0 && Sorter.less(cmp, key, a[j], c)) {
                    c.move();
                    a[j + h] = a[j];
                    j -= h;
                }
                c.move();
                a[j + h] = key;
            }
            h /= 3;
        }
    }

    @Override
    public String name() {
        return "shell";
    }

    /** Not a real claim — {@code O(n^(3/2))} is not in the candidate set. See the class comment. */
    @Override
    public Growth expectedAverage() {
        return Growth.LINEARITHMIC;
    }

    @Override
    public String toString() {
        return name();
    }
}
