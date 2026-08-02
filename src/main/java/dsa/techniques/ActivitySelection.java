package dsa.techniques;

import dsa.complexity.Counter;
import java.util.ArrayList;
import java.util.List;

/**
 * The scheduling problem where greedy is provably optimal, and the three rules that are not.
 *
 * <p>Given intervals with start and finish times, pick the largest set that do not overlap.
 * Sorting by <em>finish time</em> and taking every compatible activity is optimal, and the
 * exchange argument is the reason: if some optimal solution does not start with the activity
 * that finishes first, replacing its first activity with that one keeps the count and cannot
 * create an overlap, because the replacement finishes no later. Induct.
 *
 * <p>The rules that fail are worth keeping in mind, since each is the first thing someone
 * proposes:
 * <ul>
 *   <li>earliest start — one long activity starting at zero blocks everything;
 *   <li>shortest duration — one short activity can straddle the boundary between two long
 *       compatible ones and eliminate both;
 *   <li>fewest conflicts — fails on constructed instances, though it takes a larger example.
 * </ul>
 * {@link #byShortestDuration} is here so the second of those can be tested rather than
 * described, on the instance in its own javadoc.
 *
 * <p>Cost is the sort, {@code O(n log n)}, and one linear pass after it.
 */
public final class ActivitySelection {

    private ActivitySelection() {
    }

    public record Activity(String name, int start, int finish) {
        public Activity {
            if (finish < start) {
                throw new IllegalArgumentException("activity " + name + " finishes before it starts");
            }
        }

        public boolean overlaps(Activity other) {
            return start < other.finish && other.start < finish;
        }

        public int duration() {
            return finish - start;
        }
    }

    /** Optimal: earliest finish time first. */
    public static List<Activity> select(List<Activity> activities, Counter c) {
        List<Activity> byFinish = new ArrayList<>(activities);
        byFinish.sort((x, y) -> {
            c.comparison();
            return Integer.compare(x.finish(), y.finish());
        });

        List<Activity> chosen = new ArrayList<>();
        int lastFinish = Integer.MIN_VALUE;
        for (Activity a : byFinish) {
            c.comparison();
            if (a.start() >= lastFinish) {
                c.move();
                chosen.add(a);
                lastFinish = a.finish();
            }
        }
        return chosen;
    }

    /**
     * Shortest first — a plausible rule that is not optimal.
     *
     * <p>The counterexample is three activities: {@code (0, 10)}, {@code (9, 12)},
     * {@code (11, 20)}. The middle one is shortest, taking it rules out both others for a
     * total of one, and the optimum is two.
     */
    public static List<Activity> byShortestDuration(List<Activity> activities, Counter c) {
        List<Activity> byLength = new ArrayList<>(activities);
        byLength.sort((x, y) -> {
            c.comparison();
            return Integer.compare(x.duration(), y.duration());
        });

        List<Activity> chosen = new ArrayList<>();
        for (Activity a : byLength) {
            boolean clashes = false;
            for (Activity already : chosen) {
                c.comparison();
                if (a.overlaps(already)) {
                    clashes = true;
                    break;
                }
            }
            if (!clashes) {
                c.move();
                chosen.add(a);
            }
        }
        return chosen;
    }
}
