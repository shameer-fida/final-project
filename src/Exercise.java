/**
 * Exercise
 *
 * A simple data-holder (model) class describing one exercise and its details.
 * These objects are stored in the exercise database (MyHashMap) and ranked by
 * the RankingHeap.
 */
public class Exercise {

    private String name;        // e.g. "Bench Press"
    private String muscleGroup; // e.g. "Chest"
    private int sets;
    private int reps;
    private String difficulty;  // "Beginner", "Intermediate" or "Advanced"
    private int intensity;      // how demanding it is, on a scale of 1-10
    private int calories;       // rough calories burned in one session

    public Exercise(String name, String muscleGroup, int sets, int reps,
                    String difficulty, int intensity, int calories) {
        this.name = name;
        this.muscleGroup = muscleGroup;
        this.sets = sets;
        this.reps = reps;
        this.difficulty = difficulty;
        this.intensity = intensity;
        this.calories = calories;
    }

    // --- getters ---
    public String getName()        { return name; }
    public String getMuscleGroup() { return muscleGroup; }
    public int getSets()           { return sets; }
    public int getReps()           { return reps; }
    public String getDifficulty()  { return difficulty; }
    public int getIntensity()      { return intensity; }
    public int getCalories()       { return calories; }

    /** A short one-line description used when printing a plan. */
    public String shortInfo() {
        return name + " (" + muscleGroup + ") - " + sets + "x" + reps
                + ", " + difficulty + ", intensity " + intensity + "/10";
    }

    @Override
    public String toString() {
        return name;
    }
}
