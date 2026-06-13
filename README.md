# Low-Level Design (LLD) Systems in Java

Four classic LLD interview problems implemented in clean, well-structured Java 21.

---

## Projects

### 1. 🅿️ Parking Lot System
**Location:** `parking-lot/`

Multi-level parking facility with automatic spot allocation.

**Features:**
- Multiple floors, each with configurable spots per vehicle type (MOTORCYCLE, CAR, TRUCK)
- Auto-assigns nearest available spot on the lowest floor first
- Issues `ParkingTicket` with UUID-based Ticket ID, floor, and spot number
- Two swappable **pricing strategies** (Strategy Pattern):
  - `HourlyPricing` — ₹20/hr (motorcycle), ₹50/hr (car), ₹100/hr (truck)
  - `FlatRatePricing` — fixed fee regardless of duration
- Availability report per floor and per vehicle type
- Singleton `ParkingLot` instance

**Design Patterns:** Singleton, Strategy

**Run:**
```bash
cd parking-lot && javac -d out $(find src -name "*.java") && java -cp out parking.Main
```

---

### 2. 🛗 Elevator System
**Location:** `elevator/`

Control system for M elevators across N floors with smart assignment.

**Features:**
- Each elevator tracks: current floor, direction (UP/DOWN/IDLE), door status (OPEN/CLOSED)
- Elevator assignment priority:
  1. Elevator already moving toward the request floor (same direction)
  2. Idle elevator (closest)
  3. Any closest elevator
- SCAN algorithm — elevator picks up stops in sorted order along its direction
- Floor-by-floor movement simulation with door open/close events

**Run:**
```bash
cd elevator && javac -d out $(find src -name "*.java") && java -cp out elevator.Main
```

---

### 3. 🗄️ LRU Cache
**Location:** `lru-cache/`

O(1) get and put cache with two eviction policies explained.

**Features:**
- `LRUCache<K, V>` — Doubly-linked list + HashMap for O(1) operations
- `LFUCache<K, V>` — Three-map design (keyToVal, keyToFreq, freqToKeys) for O(1) LFU

**Eviction Policies (detailed comments in `LRUCache.java`):**

| Policy | Evicts | Best For | Trade-off |
|--------|--------|----------|-----------|
| **LRU** | Least recently accessed | General caching, temporal locality | Poor for rare-but-important items |
| **LFU** | Least frequently accessed | Skewed access patterns (hot items) | Frequency bias — stale popular items linger |

**Run:**
```bash
cd lru-cache && javac -d out $(find src -name "*.java") && java -cp out cache.Main
```

---

### 4. 🗜️ Huffman Encoding System
**Location:** `huffman/`

Lossless text compression using Huffman codes.

**Steps:**
1. **Frequency Table** — count character occurrences
2. **Huffman Tree** — min-heap merges two lowest-frequency nodes repeatedly
3. **Code Generation** — left=`0`, right=`1`; DFS traversal assigns codes
4. **Encode** — replace each character with its Huffman code
5. **Decode** — walk the tree bit-by-bit, emit character at each leaf

**Result on sample input:** ~50% compression ratio

**Run:**
```bash
cd huffman && javac -d out $(find src -name "*.java") && java -cp out huffman.Main
```

---

## Project Structure

```
lld-systems/
├── parking-lot/
│   └── src/main/java/parking/
│       ├── VehicleType.java
│       ├── Vehicle.java
│       ├── ParkingSpot.java
│       ├── ParkingTicket.java
│       ├── PricingStrategy.java   ← HourlyPricing + FlatRatePricing
│       ├── ParkingFloor.java
│       ├── ParkingLot.java        ← Singleton
│       └── Main.java
├── elevator/
│   └── src/main/java/elevator/
│       ├── Direction.java
│       ├── DoorStatus.java
│       ├── ElevatorRequest.java
│       ├── Elevator.java
│       ├── ElevatorController.java
│       └── Main.java
├── lru-cache/
│   └── src/main/java/cache/
│       ├── LRUCache.java          ← Eviction policy explanations here
│       ├── LFUCache.java
│       └── Main.java
└── huffman/
    └── src/main/java/huffman/
        ├── HuffmanNode.java
        ├── HuffmanCoding.java
        └── Main.java
```

---

## Requirements

- Java 21+

No build tool (Maven/Gradle) required. Compile and run with `javac` / `java` directly.
