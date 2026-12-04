# PROG2004 Assessment 2 — Theme Park Attraction and Visitor Management System (`A2-rwang`)

## Overview

Java backbone for a single-day theme park attraction and visitor management system covering **Modules 3–6** (OOP principles, advanced Java collections, file I/O with exception handling, and multithreaded concurrency).

## Project Structure (`src/`)

- **Part 1 — People**: `Person.java` (abstract base), `Staff.java`, `Visitor.java` (`Comparable<Visitor>`, `equals`/`hashCode` by numeric ID), `VisitorNameTicketComparator.java` (`Comparator<Visitor>`)
- **Part 2 — Attractions & Safety Inspection**: `Inspectable.java` (interface), `Attraction.java` (abstract template), `Ride.java` (`extends Attraction implements Inspectable`), `Show.java` (`extends Attraction`), `Toilet.java` (`implements Inspectable`)
- **Parts 3–5 — Waiting Line, Visit History & Cycles**: Implemented inside `Attraction.java` using `Queue<Visitor>` (`ArrayDeque`) and `LinkedList<Visitor>` with `Iterator<Visitor>`
- **Part 6 — Park Management**: `ThemePark.java` (`HashMap<Integer, Attraction>` for single-step ID lookup, `HashSet<Visitor>` for distinct visitor counting)
- **Part 7 — Backup & Restore**: `ParkIO.java` (tagged CSV format using `BufferedWriter`/`BufferedReader` with `try-with-resources`, graceful missing-file handling, and per-line malformed-record recovery)
- **Part 8 — Concurrency**: `AttractionCycleTask.java` (`Runnable`), fixed thread pool (`Executors.newFixedThreadPool`), `awaitTermination()`, and `synchronized` shared park-wide counter in `ThemePark.java`
- **Driver & Interactive Mode**: `AssignmentTwo.java` (startup mode selector for Parts 1–8 demo or interactive console), `ParkConsole.java` + `data/preset_park.csv` (interactive console mode with pre-populated CSV data, runtime additions, and save-back)

## Build & Run

```bash
javac -encoding UTF-8 src/*.java
# Launch with startup mode selector (1 = Parts 1-8 Demo, 2 = Interactive Console)
java -cp src AssignmentTwo
# Direct shortcuts
java -cp src AssignmentTwo --demo
java -cp src AssignmentTwo --interactive
```

## GenAI Declaration

I acknowledge that I have used Generative AI tools to complete this assessment in accordance with the conditions outlined in the Assessment Brief. I used Gemini to research initial object-oriented design ideas, conduct a brainstorming session, and assist with debugging and verification under the Unit Assessor's guidelines.
