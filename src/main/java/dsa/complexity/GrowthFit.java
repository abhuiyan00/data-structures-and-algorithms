package dsa.complexity;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.ObjIntConsumer;

/**
 * Fits measured operation counts to a growth class.
 *
 * <p>The method is deliberately plain. For each candidate function {@code g}, take the
 * scale {@code c} that best explains the data — the mean of {@code ops(n) / g(n)} — then
 * score the candidate by its mean relative error. Lowest error wins.
 *
 * <p>Two properties matter more here than sophistication. It is <em>scale-free</em>: a
 * constant factor cannot make a linear algorithm look quadratic, so the fit reports an
 * order and nothing else, which is exactly the claim asymptotic notation makes. And it is
 * <em>deterministic</em>: it consumes counts, never times, so the same source yields the
 * same verdict on a fast machine, a loaded CI runner, and a laptop on battery.
 *
 * <p>It is not a proof. It measures the sizes it was given, over the inputs it was given.
 * A quadratic worst case hiding behind a linear average is a property of the input
 * generator, not of the fitter — which is why the quicksort test feeds it an already
 * sorted array on purpose.
 */
public final class GrowthFit {

    private GrowthFit() {
    }

    /**
     * Runs {@code work} at each size and records what the counter saw.
     *
     * @param sizes input sizes, normally a doubling series
     * @param work  the algorithm under measurement; it receives a fresh counter per size
     */
    public static List<Measurement> measure(int[] sizes, ObjIntConsumer<Counter> work) {
        List<Measurement> out = new ArrayList<>(sizes.length);
        for (int n : sizes) {
            Counter counter = new Counter();
            work.accept(counter, n);
            out.add(new Measurement(n, counter.total()));
        }
        return out;
    }

    /** Mean relative error of the best-scaled candidate. Lower is a better explanation. */
    public static double error(List<Measurement> data, Growth candidate) {
        if (data.size() < 3) {
            throw new IllegalArgumentException("need at least three sizes to distinguish growth classes");
        }
        double scale = 0.0;
        for (Measurement m : data) {
            scale += m.operations() / candidate.at(m.n());
        }
        scale /= data.size();

        double error = 0.0;
        for (Measurement m : data) {
            double predicted = scale * candidate.at(m.n());
            double actual = Math.max(1.0, m.operations());
            error += Math.abs(actual - predicted) / actual;
        }
        return error / data.size();
    }

    /** The growth class that explains the measurements best. */
    public static Growth classify(List<Measurement> data) {
        Growth best = null;
        double bestError = Double.MAX_VALUE;
        for (Growth g : Growth.values()) {
            double e = error(data, g);
            if (e < bestError) {
                bestError = e;
                best = g;
            }
        }
        return best;
    }

    /** Every candidate's score, for a test that wants to report why a fit was rejected. */
    public static Map<Growth, Double> report(List<Measurement> data) {
        Map<Growth, Double> out = new EnumMap<>(Growth.class);
        for (Growth g : Growth.values()) {
            out.put(g, error(data, g));
        }
        return out;
    }

    /** Sizes {@code start, 2*start, 4*start, ...} — the series that makes cost ratios readable. */
    public static int[] doubling(int start, int steps) {
        int[] sizes = new int[steps];
        int n = start;
        for (int i = 0; i < steps; i++) {
            sizes[i] = n;
            n *= 2;
        }
        return sizes;
    }
}
