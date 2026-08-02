package dsa.strings;

import dsa.complexity.Counter;
import java.util.ArrayList;
import java.util.List;

/**
 * Compare from the right and skip on the bad character: sublinear on typical text.
 *
 * <p>Every other search here reads at least every character of the text once. This one does
 * not, and that is the whole idea. Align the pattern, compare its <em>last</em> character
 * first, and on a mismatch shift by however far that text character sits from the end of the
 * pattern — if it does not occur in the pattern at all, shift by the entire pattern length
 * and skip {@code m} characters unread.
 *
 * <p>So the longer the pattern, the faster the search, which inverts the intuition every
 * other algorithm builds. On English text with a pattern of ten characters it reads well
 * under a fifth of them, and the counted test asserts fewer comparisons than the text
 * length — a claim no other implementation in this package can make.
 *
 * <p>This is Horspool's simplification: the bad-character rule only, no good-suffix table.
 * It keeps the average-case win and drops roughly half the code, at the cost of a worst case
 * that stays {@code O(n * m)} where full Boyer–Moore is linear. For a library meant to be
 * read that is the right point on the curve, and the omission is stated here rather than
 * left for the reader to discover.
 */
public final class BoyerMooreHorspool implements PatternSearch {

    private static final int ALPHABET = 65536;

    /**
     * Distance from each character's last occurrence to the end of the pattern.
     *
     * <p>The final character is excluded deliberately: it is the one being compared, so
     * including it would give a shift of zero and the search would not advance.
     */
    public static int[] shiftTable(String pattern, Counter c) {
        int m = pattern.length();
        int[] shift = new int[ALPHABET];
        java.util.Arrays.fill(shift, m);
        for (int i = 0; i < m - 1; i++) {
            c.move();
            shift[pattern.charAt(i)] = m - 1 - i;
        }
        return shift;
    }

    @Override
    public List<Integer> findAll(String text, String pattern, Counter c) {
        List<Integer> hits = new ArrayList<>();
        int n = text.length();
        int m = pattern.length();
        if (m == 0 || m > n) {
            return hits;
        }
        int[] shift = shiftTable(pattern, c);

        int i = 0;
        while (i + m <= n) {
            int j = m - 1;
            while (j >= 0 && PatternSearch.equalAt(text, i + j, pattern, j, c)) {
                j--;
            }
            if (j < 0) {
                hits.add(i);
                // Advance by one so overlapping occurrences are not skipped; the shift table
                // is a mismatch rule and says nothing useful after a full match.
                i++;
            } else {
                c.probe();
                i += Math.max(1, shift[text.charAt(i + m - 1)]);
            }
        }
        return hits;
    }

    @Override
    public String name() {
        return "boyer-moore-horspool";
    }
}
