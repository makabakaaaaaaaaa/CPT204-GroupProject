# CPT204 Group Project

## Project Overview

This repository contains the Java project skeleton for the CPT204 group project: **Urban Infrastructure Inspection System**.

The system is designed to process candidate inspection locations, select high-priority targets using sorting algorithms, and compute shortest paths between selected locations on a weighted graph.

Current repository status:

- Java project skeleton has been created.
- Package structure, class declarations, method signatures, fields, and TODO comments are prepared.
- Detailed algorithm implementations will be completed manually by team members.
- No final sorting, graph, CSV parsing, benchmarking, or path reconstruction logic has been implemented yet.

---

## Project Structure

```text
src/
├── app/
│   ├── Main.java
│   ├── TaskARunner.java
│   └── TaskBRunner.java
│
├── model/
│   ├── CandidateLocation.java
│   ├── Edge.java
│   └── PathResult.java
│
├── io/
│   ├── CandidateDataLoader.java
│   ├── GraphDataLoader.java
│   ├── SelectedTargetReader.java
│   └── SelectedTargetWriter.java
│
├── sorting/
│   ├── Sorter.java
│   ├── BubbleSorter.java
│   ├── QuickSorter.java
│   ├── MergeSorter.java
│   ├── SortBenchmark.java
│   └── SortResult.java
│
└── graph/
    ├── WeightedGraph.java
    ├── DijkstraSolver.java
    └── NodeDistance.java
```text
