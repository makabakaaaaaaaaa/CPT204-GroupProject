# Urban Infrastructure Inspection System (CPT204 Group Coursework)

## 1. Quick Start

### Environment

- **JDK:** 21
- **Maven:** 3.8+
- Run commands in project root (folder containing `pom.xml`)
- This repository has **no Maven Wrapper** (`mvnw` / `mvnw.cmd`), so use `mvn`

### Verify Environment

**Windows PowerShell**

```powershell
java -version
mvn -version
```

**macOS/Linux**

```bash
java -version
mvn -version
```

### Build

```bash
mvn clean compile
```

### Run Console Workflow (Task A + Task B)

```bash
mvn clean compile exec:java -Dexec.mainClass=app.Main
```

### Run JavaFX Visualization

```bash
mvn clean javafx:run
```

Configured JavaFX entry class:

- `visualization.home.MainVisualizationApp`

---

## 2. Project Overview

This project implements an urban infrastructure inspection workflow with two linked tasks:

- **Task A (Sorting):** rank candidate locations by priority and select Top 10 targets.
- **Task B (Graph/Path):** compute shortest paths on a weighted graph using selected targets.

The repository also includes a JavaFX visualization layer for dashboard-style result presentation.

## 3. Technology Stack and Environment

- **Language:** Java
- **Build tool:** Maven
- **UI:** JavaFX (managed by Maven dependencies)

Project compiler configuration:

- `maven.compiler.release=21`

## 4. Runnable Entry Points

The current project has these runnable entry points:

1. **Full console workflow:** `app.Main`
2. **JavaFX visualization:** `visualization.home.MainVisualizationApp`

There is **no independent `main` method** in `TaskARunner` or `TaskBRunner`; they are invoked by `app.Main`.

## 5. Repository Layout

> Note: this project is configured to compile from `src` (not `src/main/java`).

```text
src/
  app/
    Main.java
    TaskARunner.java
    TaskBRunner.java
  data/
    candidates_A.csv
    candidates_B.csv
    candidates_C.csv
    paths.csv
  model/
    CandidateLocation.java
    Edge.java
    PathResult.java
  io/
    CandidateDataLoader.java
    GraphDataLoader.java
    SelectedTargetReader.java
    SelectedTargetWriter.java
  sorting/
    Sorter.java
    BubbleSorter.java
    QuickSorter.java
    MergeSorter.java
    SortBenchmark.java
    SortResult.java
  graph/
    WeightedGraph.java
    DijkstraSolver.java
    NodeDistance.java
  visualization/
    common/
    home/
    taska/
    taskb/
    visualization.css
output/
  selected_targets.csv   (generated/updated by Task A)
pom.xml
README.md
```

## 6. Setup

### 6.1 Get the project

- Clone repository or unzip project package.
- Open terminal in the project root.

### 6.2 Clean compile

```bash
mvn clean compile
```

## 7. Expected Outputs

### Task A expected behavior

- Read candidate datasets from `src/data/candidates_A.csv`, `B`, `C`
- Run **Bubble Sort**, **Quick Sort**, **Merge Sort** benchmarks
- Print runtime and Top 10 results in console
- Validate Top 10 consistency across algorithms
- Generate/update `output/selected_targets.csv`

### Task B expected behavior

- Read graph data from `src/data/paths.csv`
- Read selected targets from `output/selected_targets.csv`
- Run shortest path cases and print path/cost outputs

### JavaFX expected behavior

- Open Home dashboard and Task A / Task B visualization pages
- Show Task A runtime comparison, top targets, and overview charts/tables

## 8. Test and Packaging

### 8.1 Run tests

No dedicated test sources were found in the current repository.
If tests are added later, run:

```bash
mvn test
```

### 8.2 Package

```bash
mvn clean package
```

## 9. JavaFX Dependency Note

JavaFX dependencies are already declared in `pom.xml` (`javafx-base`, `javafx-graphics`, `javafx-controls`, version `21.0.5`).
Under normal conditions, users **do not need** to manually download JavaFX SDK jars.

## 10. Troubleshooting

### 10.1 `mvn` not recognized

- Install Maven and ensure `mvn` is in system PATH.
- Restart terminal/IDE after updating PATH.

### 10.2 Wrong JDK version / compilation errors

- Ensure JDK 21 is active for terminal and IDE Maven runner.
- Re-check with:
  - `java -version`
  - `mvn -version`

### 10.3 JavaFX runtime/module errors

- Confirm `pom.xml` has:
  - OpenJFX dependencies
  - `javafx-maven-plugin`
  - correct JavaFX `mainClass`
- Re-run:
  - `mvn clean javafx:run`

### 10.4 Missing input CSV files

- Ensure these files exist:
  - `src/data/candidates_A.csv`
  - `src/data/candidates_B.csv`
  - `src/data/candidates_C.csv`
  - `src/data/paths.csv`

### 10.5 Missing output folder or `selected_targets.csv`

- Run Task A (via `app.Main`) first.
- If needed, create `output/` directory manually, then rerun.

### 10.6 Main class not found

- Use fully qualified names exactly:
  - `app.Main`
  - `visualization.home.MainVisualizationApp`

## 11. If JavaFX run command fails

If `mvn javafx:run` fails, check:

1. JDK version is 21 and Maven is using the same JDK.
2. `pom.xml` includes:
   - `org.openjfx:javafx-base`
   - `org.openjfx:javafx-graphics`
   - `org.openjfx:javafx-controls`
3. `javafx-maven-plugin` is present and `mainClass` is `visualization.home.MainVisualizationApp`.
4. Command is executed in the project root where `pom.xml` exists.

---

For coursework submission, keep both execution modes available:

- Console workflow evidence (`app.Main`)
- JavaFX visualization demonstration (`MainVisualizationApp`)
