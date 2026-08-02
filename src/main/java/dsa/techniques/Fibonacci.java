package dsa.techniques;

import dsa.complexity.Counter;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

/**
 * The same recurrence computed four ways: exponential, linear, linear in constant space, and
 * logarithmic.
 *
 * <p>This class exists because the gap between {@link #naive} and {@link #memoised} is the
 * single most convincing demonstration in the syllabus that an algorithm's cost is a
 * property of its structure and not of its size. Both compute {@code F(n)} from the identical
 * recurrence. One is {@code O(2^n)} and the other {@code O(n)}, and the only difference is
 * that the second one refuses to answer the same question twice.
 *
 * <p>The counted test fits {@link #naive} to exponential and {@link #memoised} to linear on
 * the same inputs. At {@code n = 40} the first performs on the order of a billion calls and
 * the second forty — a ratio no constant-factor optimisation could ever close, which is what
 * "asymptotically better" means in practice.
 *
 * <p>{@link #fast} uses the matrix identity
 * {@code [[1,1],[1,0]]^n = [[F(n+1),F(n)],[F(n),F(n-1)]]} with exponentiation by squaring,
 * which gets to {@code O(log n)} multiplications. It is here as the reminder that the
 * obvious linear algorithm is not always the floor.
 */
public final class Fibonacci {

    private Fibonacci() {
    }

    /**
     * Top-down, no memory. {@code O(phi^n)} calls — the golden ratio, not two, but the
     * fitter's exponential candidate is close enough to win by a wide margin.
     */
    public static long naive(int n, Counter c) {
        c.probe();
        if (n < 2) {
            return n;
        }
        c.comparison();
        return naive(n - 1, c) + naive(n - 2, c);
    }

    /** Top-down with a cache. Each subproblem is solved once, so the cost is linear. */
    public static long memoised(int n, Counter c) {
        return memoised(n, new HashMap<>(), c);
    }

    private static long memoised(int n, Map<Integer, Long> cache, Counter c) {
        c.probe();
        if (n < 2) {
            return n;
        }
        Long cached = cache.get(n);
        c.comparison();
        if (cached != null) {
            return cached;
        }
        long value = memoised(n - 1, cache, c) + memoised(n - 2, cache, c);
        c.move();
        cache.put(n, value);
        return value;
    }

    /**
     * Bottom-up, two variables.
     *
     * <p>Same linear cost as {@link #memoised} and constant space instead of linear, because
     * the recurrence only ever looks two steps back — so the table it fills is a table with
     * two rows. Recognising that a DP table's live window is smaller than the table is the
     * standard way to turn an {@code O(n)}-space solution into an {@code O(1)}-space one.
     */
    public static long iterative(int n, Counter c) {
        if (n < 2) {
            return n;
        }
        long previous = 0;
        long current = 1;
        for (int i = 2; i <= n; i++) {
            c.move();
            long next = previous + current;
            previous = current;
            current = next;
        }
        return current;
    }

    /** Exponentiation by squaring on the Fibonacci matrix: {@code O(log n)} multiplications. */
    public static BigInteger fast(int n, Counter c) {
        BigInteger[][] result = {{BigInteger.ONE, BigInteger.ZERO}, {BigInteger.ZERO, BigInteger.ONE}};
        BigInteger[][] base = {{BigInteger.ONE, BigInteger.ONE}, {BigInteger.ONE, BigInteger.ZERO}};
        int power = n;
        while (power > 0) {
            c.comparison();
            if ((power & 1) == 1) {
                result = multiply(result, base, c);
            }
            base = multiply(base, base, c);
            power >>= 1;
        }
        return result[0][1];
    }

    private static BigInteger[][] multiply(BigInteger[][] x, BigInteger[][] y, Counter c) {
        BigInteger[][] out = new BigInteger[2][2];
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                c.move();
                out[i][j] = x[i][0].multiply(y[0][j]).add(x[i][1].multiply(y[1][j]));
            }
        }
        return out;
    }
}
