package dsa.complexity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The fitter is the instrument every other test in this repository reads. It is calibrated
 * here against sequences whose growth is known by construction, because an instrument that
 * has not been checked against a known quantity cannot be used to check anything else.
 */
class GrowthFitTest {

    private static List<Measurement> synthetic(int[] sizes, java.util.function.IntToLongFunction ops) {
        return GrowthFit.measure(sizes, (counter, n) -> {
            long total = ops.applyAsLong(n);
            for (long i = 0; i < total; i++) {
                counter.comparison();
            }
        });
    }

    @Test
    @DisplayName("a sequence built to be linear is classified linear")
    void classifiesLinear() {
        assertEquals(Growth.LINEAR, GrowthFit.classify(synthetic(GrowthFit.doubling(32, 5), n -> n)));
    }

    @Test
    @DisplayName("a sequence built to be quadratic is classified quadratic")
    void classifiesQuadratic() {
        assertEquals(Growth.QUADRATIC, GrowthFit.classify(synthetic(GrowthFit.doubling(16, 5), n -> (long) n * n)));
    }

    @Test
    @DisplayName("a sequence built to be linearithmic is told apart from both its neighbours")
    void classifiesLinearithmic() {
        List<Measurement> data = synthetic(GrowthFit.doubling(64, 6),
                n -> (long) (n * (Math.log(n) / Math.log(2))));
        assertEquals(Growth.LINEARITHMIC, GrowthFit.classify(data));

        Map<Growth, Double> report = GrowthFit.report(data);
        assertTrue(report.get(Growth.LINEARITHMIC) < report.get(Growth.LINEAR),
                "n log n must explain the data better than n");
        assertTrue(report.get(Growth.LINEARITHMIC) < report.get(Growth.QUADRATIC),
                "n log n must explain the data better than n^2");
    }

    @Test
    @DisplayName("a multiplicative constant cannot change the reported order")
    void isScaleFree() {
        int[] sizes = GrowthFit.doubling(32, 5);
        assertEquals(Growth.LINEAR, GrowthFit.classify(synthetic(sizes, n -> n)));
        assertEquals(Growth.LINEAR, GrowthFit.classify(synthetic(sizes, n -> 37L * n)));
        assertEquals(Growth.LINEAR, GrowthFit.classify(synthetic(sizes, n -> n / 4)));
    }

    @Test
    @DisplayName("an additive constant does change it, until the sizes are large enough to swamp it")
    void additiveConstantsDominateSmallSizes() {
        // n/4 + 1000 is linear, and at these sizes it is not: the constant is between four
        // and thirty times the linear term, so CONSTANT genuinely explains the data better.
        // The fitter is reporting what it was shown. This is the instrument's real limit and
        // the reason every growth assertion in this repository picks sizes where the term
        // under test dominates — asymptotic behaviour is a statement about large n, and a
        // measurement at small n is entitled to disagree with it.
        assertEquals(Growth.CONSTANT,
                GrowthFit.classify(synthetic(GrowthFit.doubling(32, 5), n -> n / 4 + 1000)));
        assertEquals(Growth.LINEAR,
                GrowthFit.classify(synthetic(GrowthFit.doubling(8192, 5), n -> n / 4 + 1000)));
    }

    @Test
    @DisplayName("the same source measured twice gives byte-identical counts")
    void isDeterministic() {
        int[] sizes = GrowthFit.doubling(16, 4);
        List<Measurement> first = synthetic(sizes, n -> (long) n * n);
        List<Measurement> second = synthetic(sizes, n -> (long) n * n);
        assertEquals(first, second);
    }

    @Test
    @DisplayName("two sizes cannot distinguish a growth class, so the fitter refuses")
    void refusesTooFewSizes() {
        List<Measurement> data = List.of(new Measurement(1, 1), new Measurement(2, 4));
        assertThrows(IllegalArgumentException.class, () -> GrowthFit.classify(data));
    }

    @Test
    @DisplayName("a measurement with a non-positive size is rejected at construction")
    void rejectsInvalidMeasurement() {
        assertThrows(IllegalArgumentException.class, () -> new Measurement(0, 10));
        assertThrows(IllegalArgumentException.class, () -> new Measurement(10, -1));
    }

    @Test
    @DisplayName("the counter separates the three kinds of work it charges")
    void counterSeparatesKinds() {
        Counter c = new Counter();
        c.comparison();
        c.comparison();
        c.move();
        c.probe();
        c.probe();
        c.probe();
        assertEquals(2, c.comparisons());
        assertEquals(1, c.moves());
        assertEquals(3, c.probes());
        assertEquals(6, c.total());
        c.reset();
        assertEquals(0, c.total());
    }
}
