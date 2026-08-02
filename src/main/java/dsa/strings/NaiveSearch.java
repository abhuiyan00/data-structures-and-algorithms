package dsa.strings;

import dsa.complexity.Counter;
import java.util.ArrayList;
import java.util.List;

/**
 * Try every alignment, compare left to right, restart from scratch on a mismatch.
 *
 * <p>{@code O(n * m)} in the worst case and close to {@code O(n)} on natural language, where
 * a mismatch usually happens on the first character. That gap is why the algorithm survives:
 * it is optimal for the input people actually search, and its worst case needs a text and a
 * pattern that share long runs — {@code "aaaa...ab"} in {@code "aaaa...a"} — which is common
 * in DNA and rare in prose.
 *
 * <p>The counted test uses exactly that adversarial pair, because an algorithm's worst case
 * is only a claim until something has produced it.
 */
public final class NaiveSearch implements PatternSearch {

    @Override
    public List<Integer> findAll(String text, String pattern, Counter c) {
        List<Integer> hits = new ArrayList<>();
        int n = text.length();
        int m = pattern.length();
        if (m == 0 || m > n) {
            return hits;
        }
        for (int i = 0; i + m <= n; i++) {
            int j = 0;
            while (j < m && PatternSearch.equalAt(text, i + j, pattern, j, c)) {
                j++;
            }
            if (j == m) {
                hits.add(i);
            }
        }
        return hits;
    }

    @Override
    public String name() {
        return "naive";
    }
}
