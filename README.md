# ⚡ ForgeFit — The Intelligent Workout Architect

> **Train Smart. Recover Stronger.**

ForgeFit is a Java console application that builds a smart weekly workout plan
for you. Instead of just listing exercises, it treats your muscle groups as a
**conflict graph** — muscles that share a lot of load (like Chest and Triceps)
should not be trained on back-to-back days. ForgeFit uses that graph to
automatically schedule your week so every muscle gets enough recovery time.

This project was built for the **Data Structures & Algorithms** semester
project (BS Software Engineering, 4th Semester). The goal is to show real,
hand-written data structures working together to solve a practical problem.

---

## ✨ Features

- **Auto-generate a weekly plan** using greedy graph colouring, so conflicting
  muscle groups never land on the same day or on neighbouring days.
- **Three training goals** — Build Strength, Burn Fat, or Balanced — each one
  changes how exercises are scored and ranked.
- **Instant prefix search** over 30 exercises (type `ba` → Barbell Curl,
  Barbell Squat).
- **Top-ranked exercises** for any goal, powered by a max-heap.
- **Conflict detection** that warns you when a plan breaks recovery rules.
- **Undo / Redo** for every change you make to a plan.
- **Muscle graph explorer** with BFS and DFS traversals.

---

## 🧱 Data Structures Used (5)

Every one of these is implemented from scratch — no `java.util.HashMap`,
`Stack`, or `PriorityQueue` is used for the core logic.

| # | Data Structure | File | Where it is used |
|---|----------------|------|------------------|
| 1 | **HashMap** (separate chaining) | `MyHashMap.java` | Instant exercise lookup by name; backs the graph's adjacency list |
| 2 | **Graph** (adjacency list + BFS/DFS) | `MuscleGraph.java` | Models which muscle groups conflict; drives scheduling |
| 3 | **Trie** (prefix tree) | `ExerciseTrie.java` | Fast "search as you type" by exercise name |
| 4 | **Max-Heap** (priority queue) | `RankingHeap.java` | Ranks exercises by a goal-based score |
| 5 | **Stack** | `HistoryStack.java` | Undo / Redo history of plan edits |

> `ArrayList` is used only as a general-purpose container (plumbing), not as
> one of the five core structures.

---

## 🧮 Algorithms Implemented

- **Greedy Graph Colouring** — schedules muscle groups onto days, hardest
  (most-conflicted) first.
- **Breadth First Search (BFS)** and **Depth First Search (DFS)** — explore the
  muscle conflict graph.
- **Heap operations** (bubble-up / bubble-down) — keep the ranking heap ordered.
- **Selection Sort** — orders muscle groups by their conflict count.

---

## ▶️ How to Run

**Requirement:** Java JDK 17 or higher (developed and tested on **Java JDK 21**).

```bash
# 1. Go into the source folder
cd src

# 2. Compile all the Java files
javac *.java

# 3. Run the program
java Main
```

Then just follow the on-screen menu (enter a number and press Enter).

---

## 📂 Project Structure

```
ForgeFit
├── src
│   ├── Main.java              # entry point
│   ├── ForgeFitApp.java       # console menu (controller)
│   ├── Exercise.java          # model: one exercise
│   ├── WeeklyPlan.java        # model: 7-day plan (+ deep copy for undo)
│   ├── ExerciseDB.java        # loads data, builds the trie & graph
│   ├── Scheduler.java         # greedy graph-colouring planner
│   ├── ConflictDetector.java  # checks a plan against the graph
│   ├── MyHashMap.java         # (1) custom hash map
│   ├── MuscleGraph.java       # (2) custom graph + BFS/DFS
│   ├── ExerciseTrie.java      # (3) custom trie
│   ├── RankingHeap.java       # (4) custom max-heap
│   └── HistoryStack.java      # (5) custom stack
├── screenshots                # sample console output
└── README.md
```

---

## 👤 Author

**Shameer Fida** — Roll No. **L1S24BSSE0055**
Course: Data Structures & Algorithms — 4th Semester
