import java.util.ArrayList;
import java.util.List;

/**
 * ExerciseTrie
 *
 * A Trie (also called a prefix tree) that powers the exercise search /
 * autocomplete feature. Every exercise name is stored letter by letter
 * starting from the root. To find all exercises that begin with whatever the
 * user typed, we walk down the matching letters and then collect everything
 * stored below that point.
 *
 * This makes prefix search very fast: the time depends only on the length of
 * the typed prefix (O(L)), not on how many exercises are stored.
 *
 * Note: we only follow the letters a-z when building the path (spaces and
 * capital letters are ignored for the path), but we remember the original,
 * properly spelled name at the end of each word so we can show it back to the
 * user exactly as written.
 */
public class ExerciseTrie {

    /** One node in the tree. */
    private static class TrieNode {
        TrieNode[] children = new TrieNode[26]; // one slot for each letter a-z
        boolean isEndOfWord = false;            // true if a full word ends here
        String fullName = null;                 // the original exercise name
    }

    private TrieNode root = new TrieNode();

    /** Convert a character to an index 0-25, or -1 if it is not a letter a-z. */
    private int letterIndex(char c) {
        c = Character.toLowerCase(c);
        if (c >= 'a' && c <= 'z') {
            return c - 'a';
        }
        return -1; // ignore spaces, digits and symbols
    }

    /** Insert an exercise name into the trie. */
    public void insert(String name) {
        TrieNode current = root;
        for (int i = 0; i < name.length(); i++) {
            int index = letterIndex(name.charAt(i));
            if (index == -1) {
                continue; // skip spaces etc.
            }
            if (current.children[index] == null) {
                current.children[index] = new TrieNode();
            }
            current = current.children[index];
        }
        current.isEndOfWord = true;
        current.fullName = name; // keep the nicely formatted name
    }

    /**
     * Return every exercise name that begins with the given prefix.
     * Step 1: walk down the trie following the prefix letters.
     * Step 2: collect every complete word found at or below that node.
     */
    public List<String> searchByPrefix(String prefix) {
        List<String> results = new ArrayList<>();
        TrieNode current = root;

        // Step 1 - follow the prefix.
        for (int i = 0; i < prefix.length(); i++) {
            int index = letterIndex(prefix.charAt(i));
            if (index == -1) {
                continue;
            }
            if (current.children[index] == null) {
                return results; // nothing starts with this prefix
            }
            current = current.children[index];
        }

        // Step 2 - gather everything under this node.
        collectWords(current, results);
        return results;
    }

    /** Visit the whole sub-tree and add every complete word we find. */
    private void collectWords(TrieNode node, List<String> results) {
        if (node == null) {
            return;
        }
        if (node.isEndOfWord) {
            results.add(node.fullName);
        }
        for (int i = 0; i < 26; i++) {
            if (node.children[i] != null) {
                collectWords(node.children[i], results);
            }
        }
    }
}
