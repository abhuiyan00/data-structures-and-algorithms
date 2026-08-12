# Data Structures and Algorithms

A Java library in which every complexity claim is a test, not a comment.

Each structure and algorithm takes a `Counter` and charges itself for the work it does.
A test then runs it over a doubling series of input sizes, fits the measured counts to a
growth class, and fails if the fit disagrees with the claim in the javadoc. Nothing here is
timed, so the verdict is identical on a fast machine, a loaded CI runner, and a laptop on
battery.

![Counted quicksort operations plotted on a log scale over doubling input sizes: the last-element pivot climbs from 8,121 to 2,096,121 and fits O(n²), while median-of-three climbs from 882 to 22,278 and fits O(n log n) — on the identical sorted array](docs/visual-guide.svg)

## What this demonstrates

- **Counted operations instead of wall-clock time.** Counts are deterministic for a fixed
  input, so an asymptotic claim becomes an ordinary unit-test assertion.
- **Scale-free fitting.** A candidate growth function is scored by mean relative error after
  the best constant is divided out, so a constant factor cannot make linear look quadratic.
  The fit reports an order and nothing else — exactly the claim asymptotic notation makes.
- **The same algorithm measured on the input that flatters it and the input that ruins it.**
  Quicksort is measured with two pivot rules on the same sorted array and comes out quadratic
  for one and linearithmic for the other.
- **Claims that turned out to be folklore.** Repeated heap insertion is linear on shuffled
  input, not linearithmic; the textbook gap only appears on descending keys, and the test
  says so in both directions.
- **Failure modes as first-class tests.** Adversarial hashing, primary clustering under
  linear probing, tombstones orphaning entries, sorted insertion degenerating a search tree,
  greedy change-making on `{1, 3, 4}`.
- **Where the technique stops working.** The `npc` package holds an exact solver and a
  cleverer exact solver for the same problems, so "still exponential" and "twice the
  reachable instance size" can be read off the same counter.

Java 21, Maven, JUnit 5. No runtime dependencies.

## Sixty-second tour

```powershell
mvn test
```

224 tests. The interesting ones print nothing and assert a growth class.

Explore in this order:

| Stop | File | Question answered |
|---|---|---|
| 1 | `src/main/java/dsa/complexity/Counter.java` | What is being measured, and why not time? |
| 2 | `src/main/java/dsa/complexity/GrowthFit.java` | How does a measurement become a growth class? |
| 3 | `src/test/java/dsa/complexity/GrowthFitTest.java` | How is the instrument itself calibrated? |
| 4 | `src/main/java/dsa/sorting/QuickSort.java` | Why is the pivot rule the algorithm? |
| 5 | `src/test/java/dsa/sorting/SortingTest.java` | Which javadoc claims are actually enforced? |
| 6 | `src/main/java/dsa/hashing/OpenAddressingHashMap.java` | What does a deletion cost a hash table? |
| 7 | `src/main/java/dsa/trees/AvlTree.java` | What does the balance invariant buy and cost? |
| 8 | `src/main/java/dsa/npc/TravellingSalesman.java` | What does "still exponential" mean in numbers? |

## How a claim is enforced

```java
int[] sizes = GrowthFit.doubling(128, 5);          // 128, 256, 512, 1024, 2048

assertEquals(Growth.QUADRATIC, GrowthFit.classify(GrowthFit.measure(sizes,
        (counter, n) -> new QuickSort(QuickSort.Pivot.LAST).sort(ascending(n), NATURAL, counter))));

assertEquals(Growth.LINEARITHMIC, GrowthFit.classify(GrowthFit.measure(sizes,
        (counter, n) -> new QuickSort(QuickSort.Pivot.MEDIAN_OF_THREE).sort(ascending(n), NATURAL, counter))));
```

Same input, same algorithm, one line of difference in the pivot rule, two different growth
classes — asserted rather than asserted-about.

## Packages

| Package | Contents | The claim under test |
|---|---|---|
| `dsa.complexity` | `Counter`, `Growth`, `Measurement`, `GrowthFit` | the instrument, calibrated against known sequences |
| `dsa.collections` | array list, one-way linked list, two-way cycled list with sentinel, stack, ring-buffer queue | indexing is constant or linear depending on storage; appends amortise |
| `dsa.sorting` | insertion, selection, bubble, shell, merge, quick, heap | which sorts are stable, which have a bad input, which have none |
| `dsa.sorting.integer` | counting sort, radix sort | the `n log n` bound is about comparison sorts, and these make none |
| `dsa.search` | linear, binary, jump, quickselect | when sorting first pays for itself |
| `dsa.hashing` | separate chaining, open addressing with three probe rules | amortised constant, and the conditions it depends on |
| `dsa.trees` | BST, AVL, binary heap | what balancing costs and what it prevents |
| `dsa.sets` | union-find, hash set with set algebra | near-constant merge and membership |
| `dsa.graphs` | adjacency-list graph, BFS/DFS, Dijkstra, Bellman-Ford, Floyd-Warshall, topological sort, Kruskal, Prim | which algorithm the weights and the acyclicity let you use |
| `dsa.strings` | naive, KMP, Rabin-Karp, Boyer-Moore-Horspool, trie | four ideas about what to keep after a mismatch |
| `dsa.techniques` | memoisation, dynamic programming, greedy, backtracking | when greedy is provably right, and the counterexamples for when it is not |
| `dsa.npc` | subset sum, travelling salesman | exact, cleverly exact, and approximate |

## Three results worth reading the tests for

**Repeated heap insertion is linear on average.** The claim that building a heap by `n`
insertions costs `O(n log n)` is a worst-case statement that is routinely repeated as though
it described the typical case. On shuffled keys the measurement comes out linear, because a
random key lands near the bottom and sifts up barely one level. The gap appears on descending
keys, and `TreeTest` asserts both.

**Linear probing is not merely slower — with the wrong keys it stops being constant per
operation.** With keys `"key0".."key8191"`, whose hashes are nearly consecutive, its measured
total is neither linear nor monotonic in `n`, while double hashing on the same keys is a
clean straight line. The suite excludes linear probing from the shared amortised-constant
test and gives it a dedicated one, rather than loosening the assertion for everyone.

**An additive constant beats the fitter at small sizes, and that is the fitter being
correct.** `n/4 + 1000` classifies as constant at `n <= 512` and as linear at `n >= 8192`.
Asymptotic behaviour is a statement about large `n`; a measurement at small `n` is entitled
to disagree, and `GrowthFitTest` records the disagreement instead of hiding it.

## Verification

```powershell
mvn -q compile
mvn test
```

CI runs the suite on Java 21 and 25.

## Scope and provenance

This is a teaching library, not a replacement for `java.util`. It allocates freely, it holds
boxed types, and its collections are not thread-safe or fail-fast. What it does that
`java.util` does not is tell you what it cost.

The syllabus of a data structures and algorithms course supplied the topic list — the
sequence of structures, the classical algorithms, the standard analyses. Everything in this
repository was written from that topic list. See `NOTICE` for provenance and `TASKS.md` for
intentional next steps.

## Technology

- **Java** — implementations in `src/main/java/dsa/` keep collections, graph algorithms, search, sorting, and exact solvers in one typed teaching library.
- **Maven** — `pom.xml` defines the Java release and supplies the repeatable compile-and-test entry point used by the repository.
- **JUnit Jupiter** — `src/test/java/dsa/` checks semantic behavior and the growth classifications associated with each implementation.
- **`dsa.complexity.Counter`** — the library's own instrumentation records comparisons, probes, and moves so `GrowthFit` can classify measured work without timing a machine.

## Skills demonstrated

- Implementing data structures with explicit representation invariants.
- Comparing algorithmic strategies on inputs that expose their different growth behavior.
- Designing deterministic instrumentation for complexity experiments.
- Testing graph, tree, hashing, sorting, string, and dynamic-programming contracts.

## License

MIT ([`LICENSE`](LICENSE)); provenance and third-party test/build tooling notices are in [`NOTICE`](NOTICE).
