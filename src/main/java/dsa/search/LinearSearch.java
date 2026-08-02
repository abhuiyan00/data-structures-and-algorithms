package dsa.search;

import dsa.complexity.Counter;
import dsa.complexity.Growth;
import java.util.Comparator;

/**
 * Scan from the start. The only search here with no precondition on the data.
 *
 * <p>A successful search over uniformly distributed keys costs {@code (n + 1) / 2}
 * comparisons on average and {@code n} in the worst case; an unsuccessful one always costs
 * {@code n}. The gap between those two numbers is why the counted test measures both — an
 * average-case claim that is never checked against its own worst case is half a claim.
 */
public final class LinearSearch implements Search {

    @Override
    public <T> int indexOf(T[] a, T key, Comparator<? super T> cmp, Counter c) {
        for (int i = 0; i < a.length; i++) {
            if (Search.compare(cmp, a[i], key, c) == 0) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public String name() {
        return "linear";
    }

    @Override
    public boolean requiresSorted() {
        return false;
    }

    @Override
    public Growth expected() {
        return Growth.LINEAR;
    }

    @Override
    public String toString() {
        return name();
    }
}
