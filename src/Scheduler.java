import java.util.ArrayList;
import java.util.List;

/**
 * Scheduler
 *
 * Builds a full weekly workout plan. This is the part that ties the data
 * structures together into one real algorithm: greedy GRAPH COLORING.
 *
 * Idea:
 *   - Treat each muscle group as something that needs a "day" (like a colour).
 *   - Groups that conflict in the MuscleGraph must not land on the same day,
 *     or on two days right next to each other.
 *   - We handle the hardest groups first (the ones with the most conflicts),
 *     because they have the fewest valid days left. This "most constrained
 *     first" ordering is a classic greedy-colouring trick.
 *
 * After a muscle group is placed on a day, we use the RankingHeap (a max-heap)
 * to pick that group's best exercises for the user's chosen goal.
 */
public class Scheduler {

    // We keep a day light and realistic: at most 2 muscle groups per day,
    // and a few exercises per group.
    private static final int MAX_GROUPS_PER_DAY = 2;
    private static final int EXERCISES_PER_MUSCLE = 3;

    private ExerciseDB db;

    public Scheduler(ExerciseDB db) {
        this.db = db;
    }

    /**
     * Generate a weekly plan for a goal ("strength", "fatburn" or "balanced").
     */
    public WeeklyPlan generatePlan(String goal) {
        WeeklyPlan plan = new WeeklyPlan();
        MuscleGraph graph = db.getMuscleGraph();

        // Hardest-to-place muscle groups go first.
        List<String> muscles = sortByDegreeDescending(graph.getAllMuscles(), graph);

        for (String muscle : muscles) {
            int day = findSafeDay(plan, graph, muscle);
            if (day == -1) {
                // No perfectly safe day was free; fall back to the emptiest day
                // so the plan stays as spread out as possible.
                day = emptiestDay(plan);
            }
            addBestExercises(plan, day, muscle, goal);
        }
        return plan;
    }

    /**
     * Selection sort that orders muscle groups by their conflict count (degree),
     * highest first. Written out by hand so the sorting step is visible.
     */
    private List<String> sortByDegreeDescending(List<String> muscles, MuscleGraph graph) {
        List<String> list = new ArrayList<>(muscles);
        for (int i = 0; i < list.size(); i++) {
            int maxIndex = i;
            for (int j = i + 1; j < list.size(); j++) {
                if (graph.degree(list.get(j)) > graph.degree(list.get(maxIndex))) {
                    maxIndex = j;
                }
            }
            String temp = list.get(i);
            list.set(i, list.get(maxIndex));
            list.set(maxIndex, temp);
        }
        return list;
    }

    /**
     * Find the earliest day where this muscle group fits: the day is not full,
     * and none of the day-before / same-day / day-after groups conflict with it.
     * Returns -1 if no such day exists.
     */
    private int findSafeDay(WeeklyPlan plan, MuscleGraph graph, String muscle) {
        for (int day = 0; day < 7; day++) {
            if (plan.muscleGroupsOnDay(day).size() >= MAX_GROUPS_PER_DAY) {
                continue; // this day is already full
            }
            if (!hasConflictAround(plan, graph, muscle, day)) {
                return day;
            }
        }
        return -1;
    }

    /** Check the day itself plus the day before and after for a conflict. */
    private boolean hasConflictAround(WeeklyPlan plan, MuscleGraph graph,
                                      String muscle, int day) {
        for (int d = day - 1; d <= day + 1; d++) {
            if (d < 0 || d > 6) {
                continue;
            }
            for (String g : plan.muscleGroupsOnDay(d)) {
                if (graph.conflicts(muscle, g)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Day that currently has the fewest muscle groups (used as a fallback). */
    private int emptiestDay(WeeklyPlan plan) {
        int best = 0;
        for (int day = 1; day < 7; day++) {
            if (plan.muscleGroupsOnDay(day).size() < plan.muscleGroupsOnDay(best).size()) {
                best = day;
            }
        }
        return best;
    }

    /**
     * Put a muscle group's top exercises on a day. We score every exercise of
     * that group for the goal, push them into a max-heap, then pull out the best
     * few. The heap guarantees the highest-scoring exercise comes out first.
     */
    private void addBestExercises(WeeklyPlan plan, int day, String muscle, String goal) {
        RankingHeap heap = new RankingHeap();
        for (Exercise ex : db.getByMuscle(muscle)) {
            heap.insert(ex, scoreFor(ex, goal));
        }
        int count = 0;
        while (!heap.isEmpty() && count < EXERCISES_PER_MUSCLE) {
            plan.addExercise(day, heap.extractMax());
            count++;
        }
    }

    /**
     * Score one exercise for a goal. A higher score means a better fit.
     * This is also the formula the "Top ranked exercises" menu option uses,
     * which is why it is public and static.
     *
     *   strength -> reward intensity, hard exercises and more sets
     *   fatburn  -> reward calories burned and high reps
     *   balanced -> a mix of everything
     */
    public static double scoreFor(Exercise ex, String goal) {
        double difficultyBonus;
        if (ex.getDifficulty().equals("Advanced")) {
            difficultyBonus = 20;
        } else if (ex.getDifficulty().equals("Intermediate")) {
            difficultyBonus = 10;
        } else {
            difficultyBonus = 0;
        }

        if (goal.equals("strength")) {
            return ex.getIntensity() * 10 + difficultyBonus + ex.getSets() * 2;
        } else if (goal.equals("fatburn")) {
            return ex.getCalories() * 0.5 + ex.getIntensity() * 4 + ex.getReps() * 0.5;
        } else { // balanced
            return ex.getIntensity() * 6 + ex.getCalories() * 0.2 + ex.getSets() * 1.5;
        }
    }
}
