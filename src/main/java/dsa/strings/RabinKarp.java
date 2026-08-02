package dsa.strings;

import dsa.complexity.Counter;
import java.util.ArrayList;
import java.util.List;

/**
 * Rolling-hash search: compare fingerprints, and only compare characters when they agree.
 *
 * <p>The hash of a window is computed from the previous one in constant time — drop the
 * leading character's contribution, shift, add the trailing character — so all {@code n - m}
 * windows cost {@code O(n)} together rather than {@code O(n * m)}.
 *
 * <p>Two properties are worth stating precisely.
 *
 * <p><b>It is not probabilistic.</b> A hash match is <em>verified</em> character by character
 * before being reported, so the answer is always exact. What the hash affects is only the
 * running time: with a bad modulus and an adversarial text every window collides, every
 * window is verified, and the cost degrades to the naive {@code O(n * m)}.
 *
 * <p><b>It generalises where the others do not.</b> Searching for any of {@code k} patterns
 * of the same length costs one rolling hash and {@code k} set lookups — the same {@code O(n)}
 * — whereas KMP needs {@code k} separate automata. That is why this algorithm is the basis
 * of plagiarism detectors and of {@code rsync}'s block matching.
 *
 * <p>The modulus is a large prime and the arithmetic is done in {@code long} to keep the
 * intermediate {@code hash * BASE + ch} from overflowing, which is the ordinary way this
 * algorithm is got wrong.
 */
public final class RabinKarp implements PatternSearch {

    private static final long BASE = 256L;
    private static final long MODULUS = 1_000_000_007L;

    @Override
    public List<Integer> findAll(String text, String pattern, Counter c) {
        List<Integer> hits = new ArrayList<>();
        int n = text.length();
        int m = pattern.length();
        if (m == 0 || m > n) {
            return hits;
        }

        long highOrder = 1;
        for (int i = 1; i < m; i++) {
            highOrder = (highOrder * BASE) % MODULUS;
        }

        long patternHash = 0;
        long windowHash = 0;
        for (int i = 0; i < m; i++) {
            c.probe();
            patternHash = (patternHash * BASE + pattern.charAt(i)) % MODULUS;
            windowHash = (windowHash * BASE + text.charAt(i)) % MODULUS;
        }

        for (int i = 0; i + m <= n; i++) {
            c.comparison();
            if (windowHash == patternHash && matchesAt(text, i, pattern, c)) {
                hits.add(i);
            }
            if (i + m < n) {
                c.probe();
                windowHash = (windowHash - text.charAt(i) * highOrder % MODULUS + MODULUS) % MODULUS;
                windowHash = (windowHash * BASE + text.charAt(i + m)) % MODULUS;
            }
        }
        return hits;
    }

    /** The verification step. Without it the algorithm would be fast and occasionally wrong. */
    private static boolean matchesAt(String text, int at, String pattern, Counter c) {
        for (int j = 0; j < pattern.length(); j++) {
            if (!PatternSearch.equalAt(text, at + j, pattern, j, c)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String name() {
        return "rabin-karp";
    }
}
