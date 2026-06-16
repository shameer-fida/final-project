import java.util.ArrayList;
import java.util.List;

/**
 * MuscleGraph
 *
 * An undirected graph that models which muscle groups "conflict" with each
 * other. Two muscle groups are joined by an edge if they should NOT be trained
 * on the same day or on back-to-back days, because they share the workload and
 * need recovery time.
 *
 * Example: Chest and Triceps are connected, because almost every chest press
 * also works the triceps. Training them on consecutive days would overtrain
 * the triceps.
 *
 * We store the graph as an "adjacency list": for every muscle (a node) we keep
 * a list of the muscles it is connected to (its neighbours). This is memory
 * efficient and makes graph traversal (BFS / DFS) simple.
 */
public class MuscleGraph {

    // muscle name -> list of neighbouring (conflicting) muscle names
    private MyHashMap<String, List<String>> adjacency;

    public MuscleGraph() {
        adjacency = new MyHashMap<>();
    }

    /** Add a muscle group as a node in the graph (only if it is not there yet). */
    public void addMuscle(String muscle) {
        if (!adjacency.containsKey(muscle)) {
            adjacency.put(muscle, new ArrayList<>());
        }
    }

    /**
     * Connect two muscle groups with a conflict edge.
     * Because the graph is undirected, we add the link in BOTH directions.
     */
    public void addConflict(String a, String b) {
        addMuscle(a);
        addMuscle(b);
        if (!adjacency.get(a).contains(b)) {
            adjacency.get(a).add(b);
        }
        if (!adjacency.get(b).contains(a)) {
            adjacency.get(b).add(a);
        }
    }

    /** Get the neighbours (conflicting muscles) of a muscle group. */
    public List<String> getNeighbours(String muscle) {
        List<String> n = adjacency.get(muscle);
        return (n == null) ? new ArrayList<>() : n;
    }

    /** True if two muscle groups directly conflict (share an edge). */
    public boolean conflicts(String a, String b) {
        List<String> n = adjacency.get(a);
        return n != null && n.contains(b);
    }

    /** All muscle groups (nodes) in the graph. */
    public List<String> getAllMuscles() {
        return adjacency.keys();
    }

    /**
     * The "degree" of a muscle = how many conflicts it has.
     * The scheduler uses this to place the most-connected muscles first.
     */
    public int degree(String muscle) {
        return getNeighbours(muscle).size();
    }

    /**
     * Breadth First Search (BFS) starting from one muscle.
     * It visits the start muscle, then all of its direct neighbours, then their
     * neighbours, and so on - one "level" at a time. A queue (First In, First
     * Out) decides which muscle to visit next; here we use a list plus a "head"
     * pointer as that queue.
     *
     * Returns the muscles in the order they were visited.
     */
    public List<String> bfs(String start) {
        List<String> visited = new ArrayList<>();
        List<String> queue = new ArrayList<>(); // a list used as a simple FIFO queue
        int head = 0;                            // points at the front of the queue

        queue.add(start);
        while (head < queue.size()) {
            String current = queue.get(head); // look at the front of the queue
            head++;                           // move the front pointer forward
            if (visited.contains(current)) {
                continue;                     // skip muscles we have already done
            }
            visited.add(current);
            for (String neighbour : getNeighbours(current)) {
                if (!visited.contains(neighbour)) {
                    queue.add(neighbour);     // add neighbours to the back
                }
            }
        }
        return visited;
    }

    /**
     * Depth First Search (DFS) starting from one muscle.
     * It goes as deep as possible along one path before backing up. We use
     * recursion, which quietly uses the program's call stack to remember where
     * to return to.
     *
     * Returns the muscles in the order they were visited.
     */
    public List<String> dfs(String start) {
        List<String> visited = new ArrayList<>();
        dfsHelper(start, visited);
        return visited;
    }

    private void dfsHelper(String current, List<String> visited) {
        visited.add(current);
        for (String neighbour : getNeighbours(current)) {
            if (!visited.contains(neighbour)) {
                dfsHelper(neighbour, visited); // dive deeper
            }
        }
    }
}
