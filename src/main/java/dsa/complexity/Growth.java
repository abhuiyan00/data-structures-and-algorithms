package dsa.complexity;

import java.util.function.DoubleUnaryOperator;

/**
 * The growth classes the syllabus names, as functions that can be evaluated.
 *
 * <p>Lecture 3 draws them as a hierarchy: constant below logarithmic below linear below
 * linearithmic below quadratic below cubic below exponential. Making the hierarchy an enum
 * rather than a comment lets a test name the class it expects, and lets {@link GrowthFit}
 * rank candidates against measured counts.
 */
public enum Growth {

    CONSTANT("O(1)", n -> 1.0),
    LOGARITHMIC("O(log n)", n -> Math.max(1.0, log2(n))),
    LINEAR("O(n)", n -> n),
    LINEARITHMIC("O(n log n)", n -> n * Math.max(1.0, log2(n))),
    QUADRATIC("O(n^2)", n -> n * n),
    CUBIC("O(n^3)", n -> n * n * n),
    EXPONENTIAL("O(2^n)", n -> Math.pow(2.0, n));

    private final String notation;
    private final DoubleUnaryOperator f;

    Growth(String notation, DoubleUnaryOperator f) {
        this.notation = notation;
        this.f = f;
    }

    public double at(int n) {
        return f.applyAsDouble(n);
    }

    public String notation() {
        return notation;
    }

    static double log2(double n) {
        return Math.log(n) / Math.log(2.0);
    }
}
