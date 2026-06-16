import java.util.ArrayList;
import java.util.List;

/**
 * WeeklyPlan
 *
 * Holds the workout plan for one week. The week is just 7 days (Mon..Sun) and
 * each day keeps its own list of exercises. We use a List of Lists for this:
 * the outer list is the 7 days, and each inner list is the exercises on that
 * day.
 *
 * This class also knows how to make a "deep copy" of itself. That copy is what
 * the undo/redo feature stores on the HistoryStack, so that changing the plan
 * later does not secretly change the saved snapshot as well.
 */
public class WeeklyPlan {

    // Short day labels, index 0 = Monday ... index 6 = Sunday.
    public static final String[] DAY_NAMES =
            { "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun" };

    private List<List<Exercise>> days;

    public WeeklyPlan() {
        days = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            days.add(new ArrayList<>());   // start every day empty
        }
    }

    /** Return the list of exercises on a given day (0 = Mon ... 6 = Sun). */
    public List<Exercise> getDay(int dayIndex) {
        return days.get(dayIndex);
    }

    /** Add one exercise to a day. */
    public void addExercise(int dayIndex, Exercise exercise) {
        days.get(dayIndex).add(exercise);
    }

    /**
     * Remove the exercise at a given position on a given day.
     * The position is 0-based. Returns the removed exercise, or null if the
     * position was not valid.
     */
    public Exercise removeExercise(int dayIndex, int position) {
        List<Exercise> day = days.get(dayIndex);
        if (position < 0 || position >= day.size()) {
            return null;
        }
        return day.remove(position);
    }

    /**
     * Return the distinct muscle groups trained on a day, e.g. ["Chest", "Glutes"].
     * Used both for printing and by the scheduler/conflict checks.
     */
    public List<String> muscleGroupsOnDay(int dayIndex) {
        List<String> groups = new ArrayList<>();
        for (Exercise ex : days.get(dayIndex)) {
            if (!groups.contains(ex.getMuscleGroup())) {
                groups.add(ex.getMuscleGroup());
            }
        }
        return groups;
    }

    /** True if the whole week has no exercises at all. */
    public boolean isEmpty() {
        for (int i = 0; i < 7; i++) {
            if (!days.get(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Make an independent copy of this plan.
     *
     * We build brand-new day lists so the copy has its own containers. The
     * Exercise objects themselves are shared (they never change once created,
     * so sharing them is safe). This is exactly what we need for undo/redo:
     * editing the live plan won't touch a snapshot we saved earlier.
     */
    public WeeklyPlan deepCopy() {
        WeeklyPlan copy = new WeeklyPlan();
        for (int i = 0; i < 7; i++) {
            copy.days.set(i, new ArrayList<>(this.days.get(i)));
        }
        return copy;
    }
}
