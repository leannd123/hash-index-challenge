# Hash-Based Index and Collection Analyzer

Programming Challenge 6.19, CSC 223: Data Structures and Analysis of Algorithms

Author: LeAnn Johnson

## Chosen domain

Software issue tickets. Each ticket has a key (type prefix plus number, such as `BUG 101`), a category, a name, a priority score from 0 to 10, and a set of tags. The program loads 22 sample tickets.

## How to compile and run

The project was built in BlueJ 6.0.0 with Java 21 and JUnit 5. The repository separates source files into `src/` and test files into `test/`. There are no package statements.

1. Download or clone the repository.
2. Create a new project in BlueJ.
3. Copy all five Java source files from `src/` and all four Java test files from `test/` into the same BlueJ project folder.
4. Open the project in BlueJ and click **Compile**.
5. To run the program, right-click `ChallengeApp` and choose `void main(String[] args)`. It needs no input and prints the same output every run.
6. To run the tests, click **Run Tests** in the left panel.

## Files

| File | Purpose |
|---|---|
| `RecordKey.java` | Immutable, normalized, comparable key |
| `IndexedRecord.java` | Validated ticket record with a defensively copied tag set |
| `RecordIndex.java` | Add, find, update and remove; insertion-order and sorted-key views |
| `CollectionAnalyzer.java` | Frequencies, unique tags, tag comparison, summary statistics, collection-choice explanation |
| `ChallengeApp.java` | Program flow and formatted output |
| `RecordKeyTest.java`, `IndexedRecordTest.java`, `RecordIndexTest.java`, `CollectionAnalyzerTest.java` | 13 JUnit tests |

## Collection implementations used and why

| Role | Implementation | Reason |
|---|---|---|
| Primary index | `HashMap<RecordKey, IndexedRecord>` | Expected O(1) lookup by key; one record per key |
| Insertion-order report | `LinkedHashSet<RecordKey>` | Hash collections give no order guarantee; a linked set remembers first-added order |
| Sorted-key report | `TreeSet<RecordKey>` | Keeps keys in `compareTo` order without a separate sort |
| Unique tags | `HashSet<String>` | Distinct membership in expected O(1) |
| Category and tag counts | `HashMap<String, Integer>` copied into a `TreeMap` | Counting with `merge`; the `TreeMap` copy makes reports alphabetical and repeatable |
| Tag comparison | Copies of the tag sets | `addAll`, `retainAll` and `removeAll` never change stored tickets |

## Known limitations

- Data is in memory only. Nothing is saved or loaded from a file, and the sample tickets are hard-coded.
- `add` rejects a duplicate key and does not overwrite it. Replacing a ticket requires `update`.
- `RecordIndex` keeps three structures in step, so its add and remove are expected O(log n) instead of O(1).
- The program is not thread-safe.
- Tags are lower-cased, but categories keep their case, so "Bug" and "bug" would count as different categories.
- The program has no menu. It demonstrates every operation with fixed data.

## Test coverage summary

All 13 tests pass (see `docs/Challenge_TestResults.png`).

| Class | Tests | What they cover |
|---|---:|---|
| `RecordKeyTest` | 2 | Normalization with equal keys and hash codes; invalid key rejection |
| `IndexedRecordTest` | 1 | Invalid data rejection; tag set copied and unmodifiable |
| `RecordIndexTest` | 7 | Add and lookup by an equal key; duplicate rejection; missing keys; update keeps size and position; removal from every view; insertion order versus sorted order (BUG 2 before BUG 10); two unequal keys with the same hash code both retrievable |
| `CollectionAnalyzerTest` | 3 | Category, tag and unique-tag counts; union, intersection, difference and operand order; summary statistics, including after a removal and for an empty index |

## Evidence

- `docs/Challenge_Compilation.png`: BlueJ project showing the source and test classes after compilation.
- `docs/Challenge_Output.txt`: full program output from a clean run.
- `docs/Challenge_TestResults.png`: BlueJ test window showing 13 tests, 0 errors, 0 failures.
- `docs/DesignExplanation.md`: design explanation.

## AI-Use Disclosure

I used ChatGPT to review my code against the assignment requirements, check my complexity analysis, review my documentation, and evaluate my work against the grading rubric. I reviewed the feedback and double checked my explanations of HashMap operations, RecordIndex operations, and TreeMap range queries. I compiled and tested the application in BlueJ and verified that all 13 automated tests passed with zero errors and failures.
