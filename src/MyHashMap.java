import java.util.ArrayList;
import java.util.List;

/**
 * MyHashMap&lt;K, V&gt;
 *
 * A simple hash map built from scratch using "separate chaining".
 * Instead of using Java's built-in HashMap, we implement our own so the
 * project actually demonstrates how hashing works.
 *
 * How it works:
 *  - We keep an array of "buckets".
 *  - Each bucket is a small list of entries (a key and its value).
 *  - To find the bucket for a key, we take key.hashCode() and squeeze it
 *    into the array size using the modulus (%) operator.
 *  - If two different keys land in the same bucket (a "collision"), we just
 *    add both to that bucket's list. This is what "chaining" means.
 *
 * In ForgeFit this stores: exercise name -> Exercise object
 * and gives O(1) average-time lookups.
 */
public class MyHashMap<K, V> {

    /** One key-value pair stored inside a bucket. */
    private static class Entry<K, V> {
        K key;
        V value;
        Entry(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    private List<Entry<K, V>>[] buckets;            // array of bucket lists
    private int size;                               // how many pairs are stored
    private static final double LOAD_FACTOR = 0.75; // grow the table at 75% full

    @SuppressWarnings("unchecked")
    public MyHashMap() {
        buckets = new List[16]; // start with 16 buckets
        size = 0;
    }

    /** Turn a key into a valid bucket index (always positive, always in range). */
    private int bucketIndex(K key) {
        int hash = (key == null) ? 0 : key.hashCode();
        // The "& 0x7fffffff" clears the sign bit so the number is never negative.
        return (hash & 0x7fffffff) % buckets.length;
    }

    /** Insert a key with its value. If the key already exists, update its value. */
    public void put(K key, V value) {
        int index = bucketIndex(key);
        if (buckets[index] == null) {
            buckets[index] = new ArrayList<>();
        }
        // If the key is already in this bucket, just update it.
        for (Entry<K, V> entry : buckets[index]) {
            if (entry.key.equals(key)) {
                entry.value = value;
                return;
            }
        }
        // Otherwise it is a new key, so add it to the bucket.
        buckets[index].add(new Entry<>(key, value));
        size++;

        // If the table is getting crowded, grow it so lookups stay fast.
        if ((double) size / buckets.length > LOAD_FACTOR) {
            resize();
        }
    }

    /** Get the value stored for a key, or null if the key is not present. */
    public V get(K key) {
        int index = bucketIndex(key);
        if (buckets[index] != null) {
            for (Entry<K, V> entry : buckets[index]) {
                if (entry.key.equals(key)) {
                    return entry.value;
                }
            }
        }
        return null;
    }

    /** True if the key exists in the map. */
    public boolean containsKey(K key) {
        return get(key) != null;
    }

    /** Remove a key (and its value). Returns true if something was removed. */
    public boolean remove(K key) {
        int index = bucketIndex(key);
        if (buckets[index] != null) {
            for (int i = 0; i < buckets[index].size(); i++) {
                if (buckets[index].get(i).key.equals(key)) {
                    buckets[index].remove(i);
                    size--;
                    return true;
                }
            }
        }
        return false;
    }

    /** Returns a list of every key currently stored. */
    public List<K> keys() {
        List<K> allKeys = new ArrayList<>();
        for (List<Entry<K, V>> bucket : buckets) {
            if (bucket != null) {
                for (Entry<K, V> entry : bucket) {
                    allKeys.add(entry.key);
                }
            }
        }
        return allKeys;
    }

    /** Returns a list of every value currently stored. */
    public List<V> values() {
        List<V> allValues = new ArrayList<>();
        for (List<Entry<K, V>> bucket : buckets) {
            if (bucket != null) {
                for (Entry<K, V> entry : bucket) {
                    allValues.add(entry.value);
                }
            }
        }
        return allValues;
    }

    public int size() {
        return size;
    }

    /**
     * Double the number of buckets and re-insert everything.
     * We do this so the buckets do not get too long (long buckets would slow
     * lookups down towards O(n)).
     */
    @SuppressWarnings("unchecked")
    private void resize() {
        List<Entry<K, V>>[] old = buckets;
        buckets = new List[old.length * 2];
        size = 0; // put() will count everything again as we re-insert
        for (List<Entry<K, V>> bucket : old) {
            if (bucket != null) {
                for (Entry<K, V> entry : bucket) {
                    put(entry.key, entry.value);
                }
            }
        }
    }
}
