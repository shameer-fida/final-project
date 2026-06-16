import java.util.ArrayList;
import java.util.List;

/**
 * ExerciseDB
 *
 * This is the "data layer" of ForgeFit. It loads all the exercises the app
 * knows about and stores them in three of our custom data structures at once:
 *
 *   1. MyHashMap<String, Exercise>  -> look up an exercise instantly by name
 *   2. ExerciseTrie                 -> search exercises by typing a prefix
 *   3. MuscleGraph                  -> which muscle groups conflict with each other
 *
 * The HashMap key is always the lowercase exercise name, so searching is not
 * case-sensitive. The Trie keeps the original (properly capitalised) name so
 * search results still look nice.
 */
public class ExerciseDB {

    private MyHashMap<String, Exercise> exercises = new MyHashMap<>();
    private ExerciseTrie trie = new ExerciseTrie();
    private MuscleGraph muscleGraph = new MuscleGraph();

    public ExerciseDB() {
        loadExercises();
        buildMuscleGraph();
    }

    /**
     * Helper that adds one exercise to BOTH the hash map and the trie.
     * Keeping this in one place means the two structures never get out of sync.
     */
    private void add(String name, String muscle, int sets, int reps,
                     String difficulty, int intensity, int calories) {
        Exercise ex = new Exercise(name, muscle, sets, reps, difficulty, intensity, calories);
        exercises.put(name.toLowerCase(), ex);  // key is lowercase for easy lookup
        trie.insert(name);                       // trie keeps the original name
    }

    /** Seed the database with a fixed set of common gym exercises. */
    private void loadExercises() {
        // --- Chest ---
        add("Bench Press", "Chest", 4, 8, "Intermediate", 8, 250);
        add("Incline Dumbbell Press", "Chest", 3, 10, "Intermediate", 7, 220);
        add("Push Up", "Chest", 3, 15, "Beginner", 5, 150);
        add("Cable Fly", "Chest", 3, 12, "Beginner", 4, 130);

        // --- Back ---
        add("Deadlift", "Back", 4, 5, "Advanced", 10, 350);
        add("Pull Up", "Back", 3, 8, "Intermediate", 8, 200);
        add("Bent Over Row", "Back", 4, 8, "Intermediate", 7, 240);
        add("Lat Pulldown", "Back", 3, 12, "Beginner", 5, 160);

        // --- Shoulders ---
        add("Overhead Press", "Shoulders", 4, 8, "Intermediate", 7, 200);
        add("Lateral Raise", "Shoulders", 3, 15, "Beginner", 4, 110);
        add("Front Raise", "Shoulders", 3, 12, "Beginner", 4, 100);
        add("Arnold Press", "Shoulders", 3, 10, "Advanced", 6, 180);

        // --- Biceps ---
        add("Barbell Curl", "Biceps", 3, 10, "Beginner", 5, 120);
        add("Hammer Curl", "Biceps", 3, 12, "Beginner", 5, 120);
        add("Preacher Curl", "Biceps", 3, 10, "Intermediate", 5, 130);

        // --- Triceps ---
        add("Tricep Dip", "Triceps", 3, 12, "Intermediate", 6, 160);
        add("Tricep Pushdown", "Triceps", 3, 12, "Beginner", 4, 110);
        add("Skull Crusher", "Triceps", 3, 10, "Intermediate", 5, 140);
        add("Close Grip Bench Press", "Triceps", 4, 8, "Advanced", 8, 240);

        // --- Legs ---
        add("Barbell Squat", "Legs", 4, 8, "Advanced", 9, 300);
        add("Leg Press", "Legs", 4, 10, "Intermediate", 7, 260);
        add("Lunges", "Legs", 3, 12, "Beginner", 6, 200);
        add("Leg Extension", "Legs", 3, 15, "Beginner", 4, 140);

        // --- Glutes ---
        add("Hip Thrust", "Glutes", 4, 10, "Intermediate", 7, 220);
        add("Romanian Deadlift", "Glutes", 4, 8, "Advanced", 8, 280);
        add("Glute Bridge", "Glutes", 3, 15, "Beginner", 4, 120);

        // --- Core ---
        add("Plank", "Core", 3, 60, "Beginner", 4, 90);
        add("Hanging Leg Raise", "Core", 3, 12, "Intermediate", 6, 130);
        add("Russian Twist", "Core", 3, 20, "Beginner", 4, 100);
        add("Cable Crunch", "Core", 3, 15, "Beginner", 4, 110);
    }

    /**
     * Build the muscle conflict graph.
     *
     * Each muscle group is a node. We draw an edge between two groups when they
     * should NOT be trained on back-to-back days, because they share a lot of
     * the same load and need time to recover.
     *
     *   - "Push" muscles form a triangle: Chest, Shoulders, Triceps.
     *   - "Pull" muscles: Back pairs with Biceps.
     *   - Lower body: Legs pairs with Glutes.
     *   - Core is light, so it conflicts with nothing.
     */
    private void buildMuscleGraph() {
        String[] groups = { "Chest", "Back", "Shoulders", "Biceps",
                            "Triceps", "Legs", "Glutes", "Core" };
        for (String g : groups) {
            muscleGraph.addMuscle(g);
        }

        // push triangle
        muscleGraph.addConflict("Chest", "Triceps");
        muscleGraph.addConflict("Chest", "Shoulders");
        muscleGraph.addConflict("Shoulders", "Triceps");
        // pull pair
        muscleGraph.addConflict("Back", "Biceps");
        // lower body pair
        muscleGraph.addConflict("Legs", "Glutes");
    }

    /** Look up a single exercise by name (case-insensitive). null if missing. */
    public Exercise getExercise(String name) {
        return exercises.get(name.toLowerCase());
    }

    /** Prefix search using the Trie, e.g. "ba" -> Barbell Curl, Barbell Squat... */
    public List<Exercise> search(String prefix) {
        List<Exercise> results = new ArrayList<>();
        for (String name : trie.searchByPrefix(prefix)) {
            Exercise ex = getExercise(name);
            if (ex != null) {
                results.add(ex);
            }
        }
        return results;
    }

    /** Return every exercise that belongs to a given muscle group. */
    public List<Exercise> getByMuscle(String muscle) {
        List<Exercise> result = new ArrayList<>();
        for (Exercise ex : exercises.values()) {
            if (ex.getMuscleGroup().equalsIgnoreCase(muscle)) {
                result.add(ex);
            }
        }
        return result;
    }

    /** Every exercise in the database. */
    public List<Exercise> getAllExercises() {
        return exercises.values();
    }

    public MuscleGraph getMuscleGraph() {
        return muscleGraph;
    }

    public int totalExercises() {
        return exercises.size();
    }
}
