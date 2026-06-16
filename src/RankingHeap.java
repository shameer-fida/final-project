import java.util.ArrayList;
import java.util.List;

/**
 * RankingHeap  (a Max-Heap / Priority Queue)
 *
 * A binary max-heap built on top of an array (an ArrayList here). The exercise
 * with the HIGHEST "score" is always kept at the top, so we can pull out the
 * best-fitting exercises first.
 *
 * Heap rule: every parent's score is greater than or equal to its children's
 * scores. We keep this rule true after every insert ("bubble up") and after
 * every removal ("bubble down"). Both operations are O(log N), because the
 * heap behaves like a balanced binary tree stored neatly inside an array.
 *
 * In ForgeFit the score comes from the user's goal (build strength, burn fat,
 * or balanced), so the meaning of "best" changes depending on what the user
 * wants to achieve.
 */
public class RankingHeap {

    /** A single item in the heap: an exercise and the score we ranked it by. */
    private static class ScoredExercise {
        Exercise exercise;
        double score;
        ScoredExercise(Exercise exercise, double score) {
            this.exercise = exercise;
            this.score = score;
        }
    }

    private List<ScoredExercise> heap = new ArrayList<>();

    // --- helpers for moving around the array-based tree ---
    private int parent(int i) { return (i - 1) / 2; }
    private int left(int i)   { return 2 * i + 1; }
    private int right(int i)  { return 2 * i + 2; }

    private void swap(int i, int j) {
        ScoredExercise temp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, temp);
    }

    /** Add an exercise with its score, then restore the heap order. */
    public void insert(Exercise exercise, double score) {
        heap.add(new ScoredExercise(exercise, score));
        bubbleUp(heap.size() - 1);
    }

    /** Move a newly added item up while its parent has a smaller score. */
    private void bubbleUp(int i) {
        while (i > 0 && heap.get(i).score > heap.get(parent(i)).score) {
            swap(i, parent(i));
            i = parent(i);
        }
    }

    /** Remove and return the exercise with the highest score. */
    public Exercise extractMax() {
        if (heap.isEmpty()) {
            return null;
        }
        Exercise best = heap.get(0).exercise;
        // Move the last item to the top, then push it down into its right place.
        ScoredExercise last = heap.remove(heap.size() - 1);
        if (!heap.isEmpty()) {
            heap.set(0, last);
            bubbleDown(0);
        }
        return best;
    }

    /** Move an item down while one of its children has a bigger score. */
    private void bubbleDown(int i) {
        int size = heap.size();
        while (true) {
            int largest = i;
            if (left(i) < size && heap.get(left(i)).score > heap.get(largest).score) {
                largest = left(i);
            }
            if (right(i) < size && heap.get(right(i)).score > heap.get(largest).score) {
                largest = right(i);
            }
            if (largest == i) {
                break; // the heap rule is satisfied, we can stop
            }
            swap(i, largest);
            i = largest;
        }
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    public int size() {
        return heap.size();
    }
}
