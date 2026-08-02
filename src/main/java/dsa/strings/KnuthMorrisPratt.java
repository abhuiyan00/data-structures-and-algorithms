package dsa.strings;

import dsa.complexity.Counter;
import java.util.ArrayList;
import java.util.List;

/**
 * Linear-time search: {@code O(n + m)}, never backing up in the text.
 *
 * <p>The insight is that a mismatch is information. If the first {@code j} characters of the
 * pattern matched, the text at those positions is known — it is the pattern's own prefix —
 * so how far the pattern can shift is a property of the <em>pattern alone</em> and can be
 * precomputed once.
 *
 * <p>That precomputation is {@link #failureTable}: {@code table[j]} is the length of the
 * longest proper prefix of {@code pattern[0..j]} that is also a suffix of it. On a mismatch
 * after {@code j} matched characters, the pattern shifts so that this border lines up, and
 * the text index never moves backwards.
 *
 * <p>Never backing up is the property that matters beyond the asymptotics: the algorithm can
 * run on a stream that cannot be rewound. The table is built by running the pattern against
 * itself with the same loop, which is the part worth reading twice — the construction is the
 * search.
 */
public final class KnuthMorrisPratt implements PatternSearch {

    /**
     * {@code table[j]} = length of the longest proper border of {@code pattern[0..j]}.
     *
     * <p>Public because the table is the interesting object. For {@code "ababaca"} it is
     * {@code [0,0,1,2,3,0,1]}, and reading that off by hand is the fastest way to understand
     * what the algorithm knows.
     */
    public static int[] failureTable(String pattern, Counter c) {
        int m = pattern.length();
        int[] table = new int[m];
        int length = 0;
        for (int i = 1; i < m; i++) {
            while (length > 0 && !PatternSearch.equalAt(pattern, i, pattern, length, c)) {
                length = table[length - 1];
            }
            if (PatternSearch.equalAt(pattern, i, pattern, length, c)) {
                length++;
            }
            c.move();
            table[i] = length;
        }
        return table;
    }

    @Override
    public List<Integer> findAll(String text, String pattern, Counter c) {
        List<Integer> hits = new ArrayList<>();
        int n = text.length();
        int m = pattern.length();
        if (m == 0 || m > n) {
            return hits;
        }
        int[] table = failureTable(pattern, c);
        int j = 0;
        for (int i = 0; i < n; i++) {
            while (j > 0 && !PatternSearch.equalAt(text, i, pattern, j, c)) {
                j = table[j - 1];
            }
            if (PatternSearch.equalAt(text, i, pattern, j, c)) {
                j++;
            }
            if (j == m) {
                hits.add(i - m + 1);
                // Fall back to the border rather than to zero, so overlapping matches are found.
                j = table[j - 1];
            }
        }
        return hits;
    }

    @Override
    public String name() {
        return "kmp";
    }
}
