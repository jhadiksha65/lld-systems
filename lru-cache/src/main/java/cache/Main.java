package cache;

public class Main {
    public static void main(String[] args) {
        System.out.println("===== LRU Cache Demo =====");
        LRUCache<Integer, String> lru = new LRUCache<>(3);
        lru.put(1, "A"); lru.printCache();
        lru.put(2, "B"); lru.printCache();
        lru.put(3, "C"); lru.printCache();
        System.out.println("get(1) = " + lru.get(1));  // 1 becomes MRU
        lru.printCache();
        lru.put(4, "D");  // should evict key=2 (LRU)
        lru.printCache();
        System.out.println("get(2) = " + lru.get(2));  // should be null (evicted)
        lru.printCache();

        System.out.println("\n===== LFU Cache Demo =====");
        LFUCache<Integer, String> lfu = new LFUCache<>(3);
        lfu.put(1, "X"); lfu.put(2, "Y"); lfu.put(3, "Z");
        lfu.get(1); lfu.get(1); lfu.get(2);   // freq: 1→3, 2→2, 3→1
        lfu.printCache();
        lfu.put(4, "W");  // evicts key=3 (lowest freq=1)
        lfu.printCache();
        System.out.println("get(3) = " + lfu.get(3));  // null – evicted
    }
}
