import java.util.ArrayList;
import java.util.List;

/**
 * HistoryStack&lt;T&gt;
 *
 * A simple stack (Last In, First Out) built from scratch. The most recently
 * pushed item is always the first one to be popped back off.
 *
 * ForgeFit uses TWO of these stacks together to give a full Undo / Redo system:
 *  - before every change we push a snapshot of the plan onto the UNDO stack,
 *  - pressing undo pops that snapshot back (and pushes the current plan onto
 *    the REDO stack so the change can be re-applied).
 *
 * Push, pop and peek are all O(1).
 */
public class HistoryStack<T> {

    private List<T> items = new ArrayList<>();

    /** Put an item on top of the stack. */
    public void push(T item) {
        items.add(item);
    }

    /** Remove and return the top item, or null if the stack is empty. */
    public T pop() {
        if (isEmpty()) {
            return null;
        }
        return items.remove(items.size() - 1);
    }

    /** Look at the top item without removing it. */
    public T peek() {
        if (isEmpty()) {
            return null;
        }
        return items.get(items.size() - 1);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int size() {
        return items.size();
    }

    /** Empty the stack (used to reset the redo history after a fresh change). */
    public void clear() {
        items.clear();
    }
}
