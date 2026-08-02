package dsa.techniques;

import dsa.complexity.Counter;
import java.util.ArrayList;
import java.util.List;

/**
 * Backtracking, with the pruning made measurable.
 *
 * <p>Placing {@code n} queens on an {@code n x n} board with no two attacking each other has
 * {@code n^n} raw placements and {@code n!} if one queen per column is assumed. Backtracking
 * beats both by abandoning a partial placement the moment it becomes unsatisfiable, so whole
 * subtrees of the search are never entered.
 *
 * <p>{@link #nodesVisited} on the result is what makes that concrete. For {@code n = 8} the
 * permutation count is 40,320 and the search visits about two thousand nodes — the rest were
 * pruned. Backtracking does not change the worst case, which is still exponential; it
 * changes how much of the worst case is ever reached, and the only honest way to state that
 * is with a count.
 *
 * <p>The conflict test is the other half. Storing the column of the queen in each row makes
 * a row conflict impossible by construction, a column conflict a single comparison, and a
 * diagonal conflict the observation that two queens share a diagonal exactly when the
 * difference in their rows equals the difference in their columns.
 */
public final class NQueens {

    private NQueens() {
    }

    /**
     * @param solutions   each solution as {@code columns[row] = column}
     * @param nodesVisited partial placements examined — the number pruning reduces
     */
    public record Result(List<int[]> solutions, long nodesVisited) {

        public int count() {
            return solutions.size();
        }
    }

    /** Every solution. */
    public static Result solve(int n, Counter c) {
        List<int[]> solutions = new ArrayList<>();
        int[] columns = new int[n];
        long[] nodes = {0};
        place(0, n, columns, solutions, nodes, false, c);
        return new Result(solutions, nodes[0]);
    }

    /** The first solution only — the same search, stopped early. */
    public static Result first(int n, Counter c) {
        List<int[]> solutions = new ArrayList<>();
        int[] columns = new int[n];
        long[] nodes = {0};
        place(0, n, columns, solutions, nodes, true, c);
        return new Result(solutions, nodes[0]);
    }

    private static boolean place(int row, int n, int[] columns, List<int[]> solutions,
                                 long[] nodes, boolean stopAtFirst, Counter c) {
        if (row == n) {
            solutions.add(columns.clone());
            return true;
        }
        for (int col = 0; col < n; col++) {
            nodes[0]++;
            c.probe();
            if (safe(row, col, columns, c)) {
                c.move();
                columns[row] = col;
                if (place(row + 1, n, columns, solutions, nodes, stopAtFirst, c) && stopAtFirst) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean safe(int row, int col, int[] columns, Counter c) {
        for (int earlier = 0; earlier < row; earlier++) {
            c.comparison();
            if (columns[earlier] == col || Math.abs(columns[earlier] - col) == row - earlier) {
                return false;
            }
        }
        return true;
    }

    /** Renders a solution as a board, for the tests and for reading. */
    public static String render(int[] columns) {
        StringBuilder sb = new StringBuilder();
        for (int col : columns) {
            for (int i = 0; i < columns.length; i++) {
                sb.append(i == col ? 'Q' : '.');
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
