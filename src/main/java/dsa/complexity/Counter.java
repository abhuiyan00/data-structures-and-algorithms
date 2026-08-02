package dsa.complexity;

/**
 * A tally of the operations an algorithm performed.
 *
 * <p>Every algorithm in this library takes a {@code Counter} so its cost can be observed
 * without a stopwatch. Wall-clock time on a laptop under load is not a measurement of an
 * algorithm; the number of comparisons it made is. Counts are deterministic for a fixed
 * input, which is what lets {@link GrowthFit} assert an asymptotic claim in a unit test
 * instead of stating it in a javadoc line nobody re-checks.
 */
public final class Counter {

    private long comparisons;
    private long moves;
    private long probes;

    /** One key comparison between two elements. */
    public void comparison() {
        comparisons++;
    }

    /** One element written into a slot. */
    public void move() {
        moves++;
    }

    /** A structural step that is neither a key comparison nor a data move: a pointer hop, a slot probe. */
    public void probe() {
        probes++;
    }

    public long comparisons() {
        return comparisons;
    }

    public long moves() {
        return moves;
    }

    public long probes() {
        return probes;
    }

    /** Every counted step, which is the quantity {@link GrowthFit} normally fits against. */
    public long total() {
        return comparisons + moves + probes;
    }

    public void reset() {
        comparisons = 0;
        moves = 0;
        probes = 0;
    }

    @Override
    public String toString() {
        return "Counter[comparisons=" + comparisons + ", moves=" + moves + ", probes=" + probes + "]";
    }
}
