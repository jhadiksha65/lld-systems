package cache;

import java.util.*;

/**
 * LFU (Least Frequently Used) Cache — O(1) get and put.
 *
 * Uses three maps:
 *   keyToVal  : key → value
 *   keyToFreq : key → access frequency
 *   freqToKeys: freq → ordered set of keys (insertion-ordered for tie-breaking)
 */
public class LFUCache<K, V> {

    private final int capacity;
    private int minFreq;
    private final Map<K, V> keyToVal = new HashMap<>();
    private final Map<K, Integer> keyToFreq = new HashMap<>();
    private final Map<Integer, LinkedHashSet<K>> freqToKeys = new HashMap<>();

    public LFUCache(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("Capacity must be > 0");
        this.capacity = capacity;
    }

    public V get(K key) {
        if (!keyToVal.containsKey(key)) return null;
        incrementFreq(key);
        return keyToVal.get(key);
    }

    public void put(K key, V value) {
        if (keyToVal.containsKey(key)) {
            keyToVal.put(key, value);
            incrementFreq(key);
            return;
        }
        if (keyToVal.size() == capacity) {
            evict();
        }
        keyToVal.put(key, value);
        keyToFreq.put(key, 1);
        freqToKeys.computeIfAbsent(1, k -> new LinkedHashSet<>()).add(key);
        minFreq = 1;
    }

    private void incrementFreq(K key) {
        int freq = keyToFreq.get(key);
        keyToFreq.put(key, freq + 1);
        freqToKeys.get(freq).remove(key);
        if (freqToKeys.get(freq).isEmpty()) {
            freqToKeys.remove(freq);
            if (minFreq == freq) minFreq++;
        }
        freqToKeys.computeIfAbsent(freq + 1, k -> new LinkedHashSet<>()).add(key);
    }

    private void evict() {
        LinkedHashSet<K> keys = freqToKeys.get(minFreq);
        K evictKey = keys.iterator().next();  // LRU among least-frequent
        keys.remove(evictKey);
        if (keys.isEmpty()) freqToKeys.remove(minFreq);
        keyToVal.remove(evictKey);
        keyToFreq.remove(evictKey);
        System.out.println("  [LFU EVICT] key='" + evictKey + "'");
    }

    public void printCache() {
        System.out.println("LFU Cache contents: " + keyToVal + " | freqs: " + keyToFreq);
    }
}
