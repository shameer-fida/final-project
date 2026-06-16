import java.util.List;
import java.util.Scanner;

/**
 * ForgeFitApp
 *
 * The console front-end. This class is the "controller": it shows the menu,
 * reads what the user types, and calls the right pieces of the system. Each
 * menu option is built to show off one of our data structures or algorithms:
 *
 *   1  Generate plan        -> Scheduler (graph colouring) + RankingHeap
 *   3  Search exercises     -> ExerciseTrie (prefix search)
 *   4  Top ranked exercises -> RankingHeap (max-heap)
 *   5  Add exercise         -> ConflictDetector (graph) + MyHashMap lookup
 *   7/8 Undo / Redo         -> HistoryStack (two stacks)
 *   10 Muscle graph demo    -> MuscleGraph BFS / DFS
 *
 * All keyboard input goes through small helper methods so bad input never
 * crashes the program.
 */
public class ForgeFitApp {

    private ExerciseDB db;
    private Scheduler scheduler;
    private ConflictDetector detector;

    private WeeklyPlan currentPlan;
    private HistoryStack<WeeklyPlan> undoStack;
    private HistoryStack<WeeklyPlan> redoStack;

    private String currentGoal;
    private Scanner scanner;

    public ForgeFitApp() {
        db = new ExerciseDB();
        scheduler = new Scheduler(db);
        detector = new ConflictDetector(db.getMuscleGraph());

        currentPlan = new WeeklyPlan();          // start with an empty week
        undoStack = new HistoryStack<>();
        redoStack = new HistoryStack<>();

        currentGoal = "balanced";
        scanner = new Scanner(System.in);
    }

    /** Main loop: show the menu and keep handling choices until the user exits. */
    public void run() {
        printBanner();
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter choice: ", 0, 10);
            switch (choice) {
                case 1:  generatePlan();       break;
                case 2:  printPlan();          break;
                case 3:  searchExercises();    break;
                case 4:  topRankedExercises(); break;
                case 5:  addExercise();        break;
                case 6:  removeExercise();     break;
                case 7:  undo();               break;
                case 8:  redo();               break;
                case 9:  checkConflicts();     break;
                case 10: showMuscleGraph();    break;
                case 0:
                    running = false;
                    System.out.println("\nThanks for using ForgeFit. Train smart, recover stronger!");
                    break;
            }
        }
    }

    // ------------------------------------------------------------------
    //  Menu actions
    // ------------------------------------------------------------------

    /** Option 1: build a fresh weekly plan for a chosen goal. */
    private void generatePlan() {
        String goal = askGoal();
        currentGoal = goal;
        saveStateForUndo();                       // remember the old plan first
        currentPlan = scheduler.generatePlan(goal);
        System.out.println("\nGenerated a new plan for goal: " + goal);
        printPlan();
    }

    /** Option 3: prefix search powered by the Trie. */
    private void searchExercises() {
        String prefix = readLine("Type the start of an exercise name: ");
        List<Exercise> results = db.search(prefix);
        if (results.isEmpty()) {
            System.out.println("No exercises start with \"" + prefix + "\".");
            return;
        }
        System.out.println("\nMatches for \"" + prefix + "\":");
        for (int i = 0; i < results.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + results.get(i).shortInfo());
        }
    }

    /** Option 4: rank every exercise for a goal using the max-heap. */
    private void topRankedExercises() {
        String goal = askGoal();
        RankingHeap heap = new RankingHeap();
        for (Exercise ex : db.getAllExercises()) {
            heap.insert(ex, Scheduler.scoreFor(ex, goal));
        }
        System.out.println("\nTop 10 exercises for goal: " + goal);
        int rank = 1;
        while (!heap.isEmpty() && rank <= 10) {
            Exercise ex = heap.extractMax();
            System.out.println("  " + padRight(rank + ".", 4)
                    + padRight(ex.getName(), 24)
                    + "(" + ex.getMuscleGroup() + ")  score "
                    + String.format("%.1f", Scheduler.scoreFor(ex, goal)));
            rank++;
        }
    }

    /** Option 5: add an exercise to a day, warning about muscle conflicts. */
    private void addExercise() {
        String name = readLine("Exercise name to add: ");
        Exercise ex = db.getExercise(name);
        if (ex == null) {
            System.out.println("\"" + name + "\" is not in the database. Try option 3 to search.");
            return;
        }
        int day = readInt("Which day? (1 = Mon ... 7 = Sun): ", 1, 7) - 1;

        // Ask the graph whether this is a good idea.
        String warning = detector.checkBeforeAdding(currentPlan, day, ex.getMuscleGroup());
        if (warning != null) {
            System.out.println("WARNING: " + warning);
            String yn = readLine("Add it anyway? (y/n): ");
            if (!yn.toLowerCase().startsWith("y")) {
                System.out.println("Cancelled, nothing was added.");
                return;
            }
        }

        saveStateForUndo();
        currentPlan.addExercise(day, ex);
        System.out.println("Added " + ex.getName() + " to " + WeeklyPlan.DAY_NAMES[day] + ".");
    }

    /** Option 6: remove an exercise from a day by its number. */
    private void removeExercise() {
        if (currentPlan.isEmpty()) {
            System.out.println("The plan is empty, nothing to remove.");
            return;
        }
        printPlan();
        int day = readInt("Remove from which day? (1 = Mon ... 7 = Sun): ", 1, 7) - 1;
        if (currentPlan.getDay(day).isEmpty()) {
            System.out.println(WeeklyPlan.DAY_NAMES[day] + " is a rest day, nothing to remove.");
            return;
        }
        int number = readInt("Which exercise number? ", 1, currentPlan.getDay(day).size());

        saveStateForUndo();
        Exercise removed = currentPlan.removeExercise(day, number - 1);
        if (removed == null) {
            undoStack.pop();   // the move failed, so drop the snapshot we just saved
            System.out.println("That number was not valid, nothing removed.");
        } else {
            System.out.println("Removed " + removed.getName() + " from " + WeeklyPlan.DAY_NAMES[day] + ".");
        }
    }

    /** Option 7: undo the last change using the undo stack. */
    private void undo() {
        if (undoStack.isEmpty()) {
            System.out.println("Nothing to undo.");
            return;
        }
        redoStack.push(currentPlan.deepCopy()); // save current state so we can redo
        currentPlan = undoStack.pop();
        System.out.println("Undo done.");
        printPlan();
    }

    /** Option 8: redo a change that was just undone. */
    private void redo() {
        if (redoStack.isEmpty()) {
            System.out.println("Nothing to redo.");
            return;
        }
        undoStack.push(currentPlan.deepCopy());
        currentPlan = redoStack.pop();
        System.out.println("Redo done.");
        printPlan();
    }

    /** Option 9: scan the whole plan for recovery conflicts. */
    private void checkConflicts() {
        if (currentPlan.isEmpty()) {
            System.out.println("The plan is empty, so there are no conflicts.");
            return;
        }
        List<String> warnings = detector.findConflicts(currentPlan);
        if (warnings.isEmpty()) {
            System.out.println("\nNo conflicts found. This plan respects recovery time.");
        } else {
            System.out.println("\nFound " + warnings.size() + " issue(s):");
            for (String w : warnings) {
                System.out.println("  - " + w);
            }
        }
    }

    /** Option 10: print the muscle graph, then run BFS and DFS from a muscle. */
    private void showMuscleGraph() {
        MuscleGraph graph = db.getMuscleGraph();
        System.out.println("\nMuscle conflict graph (who should not be trained back-to-back):");
        for (String muscle : graph.getAllMuscles()) {
            System.out.println("  " + padRight(muscle, 10) + " -> " + graph.getNeighbours(muscle));
        }

        String input = readLine("Explore connections from which muscle? ");
        String muscle = matchMuscle(input);
        if (muscle == null) {
            System.out.println("\"" + input + "\" is not a known muscle group.");
            return;
        }
        System.out.println("BFS from " + muscle + ": " + graph.bfs(muscle));
        System.out.println("DFS from " + muscle + ": " + graph.dfs(muscle));
    }

    // ------------------------------------------------------------------
    //  Small helpers
    // ------------------------------------------------------------------

    /** Ask the user for a training goal and return the internal goal key. */
    private String askGoal() {
        System.out.println("\nChoose your goal:");
        System.out.println("  1. Build Strength");
        System.out.println("  2. Burn Fat");
        System.out.println("  3. Balanced");
        int choice = readInt("Goal: ", 1, 3);
        if (choice == 1) return "strength";
        if (choice == 2) return "fatburn";
        return "balanced";
    }

    /**
     * Save a snapshot of the current plan onto the undo stack and clear the
     * redo stack (because making a new change starts a new history branch).
     */
    private void saveStateForUndo() {
        undoStack.push(currentPlan.deepCopy());
        redoStack.clear();
    }

    /** Print the current weekly plan in a readable layout. */
    private void printPlan() {
        if (currentPlan.isEmpty()) {
            System.out.println("\nNo plan yet. Use option 1 to generate one.");
            return;
        }
        System.out.println("\n===== Weekly Plan (goal: " + currentGoal + ") =====");
        for (int day = 0; day < 7; day++) {
            List<Exercise> list = currentPlan.getDay(day);
            if (list.isEmpty()) {
                System.out.println(padRight(WeeklyPlan.DAY_NAMES[day], 4) + ": Rest day");
            } else {
                System.out.println(padRight(WeeklyPlan.DAY_NAMES[day], 4) + ": "
                        + currentPlan.muscleGroupsOnDay(day));
                for (int i = 0; i < list.size(); i++) {
                    System.out.println("      " + (i + 1) + ". " + list.get(i).shortInfo());
                }
            }
        }
        System.out.println("==========================================");
    }

    /** Match user text to a real muscle name, ignoring case. null if no match. */
    private String matchMuscle(String input) {
        for (String muscle : db.getMuscleGraph().getAllMuscles()) {
            if (muscle.equalsIgnoreCase(input.trim())) {
                return muscle;
            }
        }
        return null;
    }

    /** Pad a string on the right with spaces so columns line up. */
    private String padRight(String text, int width) {
        StringBuilder sb = new StringBuilder(text);
        while (sb.length() < width) {
            sb.append(' ');
        }
        return sb.toString();
    }

    /** Read an integer between min and max, asking again on bad input. */
    private int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value < min || value > max) {
                    System.out.println("Please enter a number from " + min + " to " + max + ".");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("That was not a number, please try again.");
            }
        }
    }

    /** Read a line of text from the user. */
    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private void printBanner() {
        System.out.println("==================================================");
        System.out.println("                 F O R G E F I T");
        System.out.println("        The Intelligent Workout Architect");
        System.out.println("           Train Smart. Recover Stronger.");
        System.out.println("==================================================");
        System.out.println("Loaded " + db.totalExercises() + " exercises across 8 muscle groups.");
    }

    private void printMenu() {
        System.out.println("\n--------------- MENU ---------------");
        System.out.println(" 1. Generate weekly plan");
        System.out.println(" 2. View current plan");
        System.out.println(" 3. Search exercises (prefix)");
        System.out.println(" 4. Top ranked exercises");
        System.out.println(" 5. Add exercise to a day");
        System.out.println(" 6. Remove exercise from a day");
        System.out.println(" 7. Undo last change");
        System.out.println(" 8. Redo");
        System.out.println(" 9. Check plan for conflicts");
        System.out.println("10. Muscle graph (BFS / DFS demo)");
        System.out.println(" 0. Exit");
        System.out.println("------------------------------------");
    }
}
