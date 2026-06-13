package cache;

import java.util.HashMap;
import java.util.Map;

/**
 * LRU (Least Recently Used) Cache
 *
 * Implementation uses a doubly-linked list + HashMap for O(1) get and put.
 *
 * EVICTION POLICIES (explained below the class):
 *   1. LRU  – evict the least recently accessed item
 *   2. LFU  – evict the least frequently accessed item (separate class)
 */
public class LRUCache<K, V> {

    // ---- Doubly-linked list node ----------------------------------------
    private static class Node<K, V> {
        K key;
        V value;
        Node<K, V> prev, next;

        Node(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    private final int capacity;
    private final Map<K, Node<K, V>> map;
    // Sentinel head = least recent, tail = most recent
    private final Node<K, V> head, tail;
    private int size;

    public LRUCache(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("Capacity must be > 0");
        this.capacity = capacity;
        this.map = new HashMap<>();
        head = new Node<>(null, null);
        tail = new Node<>(null, null);
        head.next = tail;
        tail.prev = head;
    }

    /**
     * Returns value for key, or null if absent.
     * Accessing a key marks it most recently used.
     */
    public V get(K key) {
        Node<K, V> node = map.get(key);
        if (node == null) return null;
        moveToTail(node);   // mark as recently used
        return node.value;
    }

    /**
     * Inserts or updates key-value.
     * If cache is full, evicts the least recently used key (head).
     */
    public void put(K key, V value) {
        Node<K, V> existing = map.get(key);
        if (existing != null) {
            existing.value = value;
            moveToTail(existing);
            return;
        }
        if (size == capacity) {
            evict();
        }
        Node<K, V> node = new Node<>(key, value);
        insertAtTail(node);
        map.put(key, node);
        size++;
    }

    // ---- private helpers ------------------------------------------------

    private void evict() {
        Node<K, V> lru = head.next;   // least recently used
        removeNode(lru);
        map.remove(lru.key);
        size--;
        System.out.println("  [EVICT] key='" + lru.key + "'");
    }

    private void removeNode(Node<K, V> node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    private void insertAtTail(Node<K, V> node) {
        node.prev = tail.prev;
        node.next = tail;
        tail.prev.next = node;
        tail.prev = node;
    }

    private void moveToTail(Node<K, V> node) {
        removeNode(node);
        insertAtTail(node);
    }

    // ---- diagnostics ---------------------------------------------------

    public int size() { return size; }
    public int capacity() { return capacity; }

    /** Print cache contents from LRU → MRU. */
    public void printCache() {
        System.out.print("Cache [LRU→MRU]: ");
        Node<K, V> cur = head.next;
        while (cur != tail) {
            System.out.print(cur.key + "=" + cur.value);
            if (cur.next != tail) System.out.print(" → ");
            cur = cur.next;
        }
        System.out.println(" (size=" + size + "/" + capacity + ")");
    }
}

/*
 * ==========================================================================
 * CACHE EVICTION POLICIES
 * ==========================================================================
 *
 * 1. LRU – Least Recently Used (implemented above)
 * ─────────────────────────────────────────────────
 * Concept : Evict the item that was accessed least recently.
 * Rationale: Assumes recently used data is more likely to be used again
 *            (temporal locality).
 * Data structure: Doubly-linked list (order of access) + HashMap (O(1) lookup).
 *   - get/put both cost O(1).
 * When to use: General-purpose caching, web page caches, CPU TLB caches.
 *
 * Example (capacity = 3):
 *   put(1,A) → [1]
 *   put(2,B) → [1,2]
 *   put(3,C) → [1,2,3]
 *   get(1)   → [2,3,1]   (1 moved to MRU)
 *   put(4,D) → [3,1,4]   (2 evicted – was LRU)
 *
 *
 * 2. LFU – Least Frequently Used
 * ──────────────────────────────
 * Concept : Evict the item with the fewest total accesses.
 *           On a tie, evict the least recently used among them.
 * Rationale: Items accessed very rarely in the past are unlikely to be
 *            needed soon.
 * Data structure: HashMap<key, (value, freq)> + HashMap<freq, LinkedHashSet<key>>
 *                 + a minFreq pointer – all O(1).
 * When to use: When access patterns are skewed (some items are hot, others
 *              almost never used), e.g., DNS resolvers, CDN edge nodes.
 *
 * Trade-off vs LRU:
 *   LRU is better for workloads with recency bias (recent = hot).
 *   LFU is better when popular items should stay cached regardless of
 *   recent activity (e.g., a rarely-changed config that is read millions of times).
 *   LFU can suffer from cache pollution by historically frequent but now
 *   stale items ("frequency bias").
 * ==========================================================================
 */
