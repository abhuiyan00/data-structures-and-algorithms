package dsa.strings;

import dsa.complexity.Counter;
import java.util.List;

/**
 * Finding a pattern inside a text.
 *
 * <p>Four algorithms with the same signature and four different ideas about what to do after
 * a mismatch. The naive one throws away everything it learned and restarts one character
 * later; the other three each keep a different part of it. Running them through one
 * interface makes the comparison a measurement rather than an argument: same text, same
 * pattern, counted comparisons side by side.
 *
 * <p>All of them return every occurrence, including overlapping ones. That matters for the
 * tests — searching for {@code "aa"} in {@code "aaaa"} has three answers, not two, and an
 * implementation that skips by the pattern length after a match gets it wrong.
 */
public interface PatternSearch {

    /** @return the starting index of every occurrence, ascending; overlaps included */
    List<Integer> findAll(String text, String pattern, Counter c);

    String name();

    /** First occurrence, or {@code -1}. */
    default int indexOf(String text, String pattern, Counter c) {
        List<Integer> all = findAll(text, pattern, c);
        return all.isEmpty() ? -1 : all.get(0);
    }

    static List<PatternSearch> all() {
        return List.of(
                new NaiveSearch(),
                new KnuthMorrisPratt(),
                new RabinKarp(),
                new BoyerMooreHorspool());
    }

    /** One character comparison, charged. */
    static boolean equalAt(String text, int i, String pattern, int j, Counter c) {
        c.comparison();
        return text.charAt(i) == pattern.charAt(j);
    }
}
