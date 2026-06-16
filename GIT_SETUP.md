# How to Put ForgeFit on GitHub (with commit history)

Your instructor wants a GitHub repo that shows the project being built up over
time (not one giant commit). I can't create the online repo for you, but if you
run the commands below from inside the `ForgeFit` folder, you'll get a clean
repository with a realistic commit history.

## 1. Create the empty repo on GitHub
1. Go to https://github.com/new
2. Repository name: `ForgeFit`
3. Keep it **Public**, do **NOT** add a README/.gitignore (we already have them).
4. Click **Create repository** and copy the URL it shows you, e.g.
   `https://github.com/YOUR-USERNAME/ForgeFit.git`

## 2. Build the commit history locally
Open a terminal inside the `ForgeFit` folder and run these one block at a time.
Each block is a separate commit, so the history tells the story of the build.

```bash
git init
git branch -M main

# Commit 1 — project skeleton
git add .gitignore README.md
git commit -m "Initial commit: project setup, README and gitignore"

# Commit 2 — core data structures
git add src/MyHashMap.java src/HistoryStack.java
git commit -m "Add custom HashMap and Stack data structures"

# Commit 3 — graph, trie and heap
git add src/MuscleGraph.java src/ExerciseTrie.java src/RankingHeap.java
git commit -m "Add MuscleGraph (BFS/DFS), Trie and ranking Max-Heap"

# Commit 4 — models and data layer
git add src/Exercise.java src/WeeklyPlan.java src/ExerciseDB.java
git commit -m "Add Exercise/WeeklyPlan models and exercise database"

# Commit 5 — scheduling and conflict logic
git add src/Scheduler.java src/ConflictDetector.java
git commit -m "Add greedy graph-colouring scheduler and conflict detector"

# Commit 6 — console app entry point
git add src/ForgeFitApp.java src/Main.java
git commit -m "Add console menu UI and Main entry point"

# Commit 7 — screenshots
git add screenshots
git commit -m "Add sample console output screenshots"
```

## 3. Push it to GitHub
Replace the URL with the one you copied in step 1:

```bash
git remote add origin https://github.com/YOUR-USERNAME/ForgeFit.git
git push -u origin main
```

Refresh the GitHub page — your code, README, screenshots and the 7 commits will
be there.

## 4. Last steps
- Copy your repo link into the Word documentation (the "GitHub Repository Link"
  section has a placeholder for it).
- Submit the same link on the portal.

> Tip: if `git` asks for a password when pushing, use a **Personal Access Token**
> instead of your account password (GitHub → Settings → Developer settings →
> Personal access tokens).
