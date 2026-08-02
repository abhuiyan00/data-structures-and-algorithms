package dsa.sorting.integer;

import dsa.complexity.Counter;

/**
 * Least-significant-digit radix sort over base-256 digits.
 *
 * <p>Counting sort escapes the comparison bound but pays for the key range. Radix sort pays
 * for the key <em>width</em> instead: sort by the lowest digit, then the next, and after
 * {@code d} passes the array is ordered. For 32-bit integers in base 256 that is four
 * passes, a constant, so the whole sort is linear in {@code n}.
 *
 * <p>It only works because each pass is stable. When two keys agree on the current digit,
 * stability preserves the order established by the previous, lower digits — which is the
 * entire inductive argument. Replace the per-digit counting sort with an unstable one and
 * the algorithm silently produces garbage, so the test suite sorts arrays whose keys share
 * digits deliberately.
 *
 * <p>Signed keys need one adjustment: two's complement makes negative numbers compare as
 * large unsigned values. Flipping the sign bit before the passes and back afterwards maps
 * the signed order onto the unsigned one, which is cheaper than a separate negative pass.
 */
public final class RadixSort {

    private static final int RADIX = 256;
    private static final int MASK = RADIX - 1;
    private static final int BITS_PER_DIGIT = 8;
    private static final int PASSES = Integer.SIZE / BITS_PER_DIGIT;

    private RadixSort() {
    }

    public static void sort(int[] a, Counter c) {
        if (a.length < 2) {
            return;
        }
        for (int i = 0; i < a.length; i++) {
            c.move();
            a[i] ^= Integer.MIN_VALUE;
        }
        int[] buffer = new int[a.length];
        for (int pass = 0; pass < PASSES; pass++) {
            countingPass(a, buffer, pass * BITS_PER_DIGIT, c);
        }
        for (int i = 0; i < a.length; i++) {
            c.move();
            a[i] ^= Integer.MIN_VALUE;
        }
    }

    private static void countingPass(int[] a, int[] buffer, int shift, Counter c) {
        int[] counts = new int[RADIX];
        for (int value : a) {
            c.probe();
            counts[(value >>> shift) & MASK]++;
        }
        for (int i = 1; i < RADIX; i++) {
            counts[i] += counts[i - 1];
        }
        for (int i = a.length - 1; i >= 0; i--) {
            c.move();
            buffer[--counts[(a[i] >>> shift) & MASK]] = a[i];
        }
        for (int i = 0; i < a.length; i++) {
            c.move();
            a[i] = buffer[i];
        }
    }
}
