package dsa.complexity;

/** One point on a cost curve: an input size, and the operations the algorithm spent on it. */
public record Measurement(int n, long operations) {

    public Measurement {
        if (n <= 0) {
            throw new IllegalArgumentException("input size must be positive, was " + n);
        }
        if (operations < 0) {
            throw new IllegalArgumentException("operation count must not be negative, was " + operations);
        }
    }
}
