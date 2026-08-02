package dsa.techniques;

import dsa.complexity.Counter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Levenshtein distance: the fewest single-character insertions, deletions and substitutions
 * that turn one string into another.
 *
 * <p>The recurrence is three lines and the whole method is in them. To align
 * {@code a[0..i]} with {@code b[0..j]}, the last operation is one of exactly four things —
 * the characters match and cost nothing, or one of substitute, delete, insert costs one —
 * and each leaves a strictly smaller subproblem. Take the cheapest. Because the subproblems
 * overlap heavily, filling the table bottom-up costs {@code O(n * m)} where the naive
 * recursion costs exponential.
 *
 * <p>{@link #distance} keeps two rows rather than the full table, since row {@code i} only
 * reads row {@code i - 1}: {@code O(min(n, m))} space. {@link #operations} keeps the whole
 * table because reconstructing the edit script requires walking backwards through it, which
 * is the standard trade — the distance is cheap, the explanation of the distance is not.
 */
public final class EditDistance {

    private EditDistance() {
    }

    public enum Operation {
        MATCH,
        SUBSTITUTE,
        DELETE,
        INSERT
    }

    /** Two rows, so the space is linear in the shorter string. */
    public static int distance(String a, String b, Counter c) {
        if (a.length() < b.length()) {
            return distance(b, a, c);
        }
        int[] previous = new int[b.length() + 1];
        int[] current = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) {
            previous[j] = j;
        }
        for (int i = 1; i <= a.length(); i++) {
            current[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                c.comparison();
                int substitute = previous[j - 1] + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1);
                c.move();
                current[j] = Math.min(substitute, Math.min(previous[j] + 1, current[j - 1] + 1));
            }
            int[] swap = previous;
            previous = current;
            current = swap;
        }
        return previous[b.length()];
    }

    /** The edit script itself, which needs the whole table kept. */
    public static List<Operation> operations(String a, String b, Counter c) {
        int n = a.length();
        int m = b.length();
        int[][] d = new int[n + 1][m + 1];
        for (int i = 0; i <= n; i++) {
            d[i][0] = i;
        }
        for (int j = 0; j <= m; j++) {
            d[0][j] = j;
        }
        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= m; j++) {
                c.comparison();
                int substitute = d[i - 1][j - 1] + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1);
                c.move();
                d[i][j] = Math.min(substitute, Math.min(d[i - 1][j] + 1, d[i][j - 1] + 1));
            }
        }

        List<Operation> script = new ArrayList<>();
        int i = n;
        int j = m;
        while (i > 0 || j > 0) {
            c.probe();
            if (i > 0 && j > 0 && a.charAt(i - 1) == b.charAt(j - 1) && d[i][j] == d[i - 1][j - 1]) {
                script.add(Operation.MATCH);
                i--;
                j--;
            } else if (i > 0 && j > 0 && d[i][j] == d[i - 1][j - 1] + 1) {
                script.add(Operation.SUBSTITUTE);
                i--;
                j--;
            } else if (i > 0 && d[i][j] == d[i - 1][j] + 1) {
                script.add(Operation.DELETE);
                i--;
            } else {
                script.add(Operation.INSERT);
                j--;
            }
        }
        Collections.reverse(script);
        return script;
    }

    /**
     * Longest common subsequence length — the same table shape with a different recurrence.
     *
     * <p>Kept beside edit distance on purpose: the two problems look different and are the
     * same dynamic program with the operations weighted differently, which is the observation
     * that makes the technique transferable rather than a set of memorised tables.
     */
    public static int longestCommonSubsequence(String a, String b, Counter c) {
        int[] previous = new int[b.length() + 1];
        int[] current = new int[b.length() + 1];
        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                c.comparison();
                if (a.charAt(i - 1) == b.charAt(j - 1)) {
                    c.move();
                    current[j] = previous[j - 1] + 1;
                } else {
                    c.move();
                    current[j] = Math.max(previous[j], current[j - 1]);
                }
            }
            int[] swap = previous;
            previous = current;
            current = swap;
            java.util.Arrays.fill(current, 0);
        }
        return previous[b.length()];
    }
}
