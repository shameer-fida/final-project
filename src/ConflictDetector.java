import java.util.ArrayList;
import java.util.List;

/**
 * ConflictDetector
 *
 * Uses the MuscleGraph to check a WeeklyPlan for recovery problems. Two kinds
 * of clashes are reported:
 *
 *   1. Same-day clash    -> two conflicting muscle groups trained on one day.
 *   2. Back-to-back clash -> conflicting groups trained on consecutive days
 *                            (e.g. Chest on Mon and Triceps on Tue).
 *
 * The week is treated as a straight line Mon..Sun (Sunday does NOT wrap back
 * around to Monday), which keeps the rules simple and predictable.
 */
public class ConflictDetector {

    private MuscleGraph graph;

    public ConflictDetector(MuscleGraph graph) {
        this.graph = graph;
    }

    /**
     * Scan the whole plan and return a list of human-readable warnings.
     * An empty list means the plan looks good.
     */
    public List<String> findConflicts(WeeklyPlan plan) {
        List<String> warnings = new ArrayList<>();

        // 1. Same-day clashes: compare every pair of groups trained on that day.
        for (int day = 0; day < 7; day++) {
            List<String> groups = plan.muscleGroupsOnDay(day);
            for (int i = 0; i < groups.size(); i++) {
                for (int j = i + 1; j < groups.size(); j++) {
                    if (graph.conflicts(groups.get(i), groups.get(j))) {
                        warnings.add("Same day (" + WeeklyPlan.DAY_NAMES[day] + "): "
                                + groups.get(i) + " and " + groups.get(j)
                                + " should not be trained together.");
                    }
                }
            }
        }

        // 2. Back-to-back clashes: compare each day with the next day.
        for (int day = 0; day < 6; day++) {
            List<String> today = plan.muscleGroupsOnDay(day);
            List<String> tomorrow = plan.muscleGroupsOnDay(day + 1);
            for (String a : today) {
                for (String b : tomorrow) {
                    if (graph.conflicts(a, b)) {
                        warnings.add("Back-to-back (" + WeeklyPlan.DAY_NAMES[day]
                                + " -> " + WeeklyPlan.DAY_NAMES[day + 1] + "): "
                                + a + " then " + b + " need more recovery time.");
                    }
                }
            }
        }

        return warnings;
    }

    /**
     * Check whether adding a muscle group to a given day would cause a clash.
     * Looks at the same day, the day before and the day after.
     *
     * Returns a warning message, or null if the move is safe.
     */
    public String checkBeforeAdding(WeeklyPlan plan, int dayIndex, String muscle) {
        // same day
        for (String g : plan.muscleGroupsOnDay(dayIndex)) {
            if (graph.conflicts(muscle, g)) {
                return muscle + " conflicts with " + g + " already on "
                        + WeeklyPlan.DAY_NAMES[dayIndex] + ".";
            }
        }
        // day before
        if (dayIndex - 1 >= 0) {
            for (String g : plan.muscleGroupsOnDay(dayIndex - 1)) {
                if (graph.conflicts(muscle, g)) {
                    return muscle + " conflicts with " + g + " on the previous day ("
                            + WeeklyPlan.DAY_NAMES[dayIndex - 1] + ").";
                }
            }
        }
        // day after
        if (dayIndex + 1 <= 6) {
            for (String g : plan.muscleGroupsOnDay(dayIndex + 1)) {
                if (graph.conflicts(muscle, g)) {
                    return muscle + " conflicts with " + g + " on the next day ("
                            + WeeklyPlan.DAY_NAMES[dayIndex + 1] + ").";
                }
            }
        }
        return null; // safe to add
    }
}
