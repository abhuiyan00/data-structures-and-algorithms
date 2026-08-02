# Architecture

## The one decision everything else follows from

**Count operations; never measure time.**

A timing test asserting that merge sort beats insertion sort is a test about the machine it
ran on. It passes on a quiet laptop, fails on a loaded CI runner, and tells you nothing about
either algorithm when it does. Operation counts have none of that: for a fixed input they are
exactly reproducible, so an asymptotic claim becomes an ordinary assertion with an exact
expected value.

The cost is that every operation must be charged explicitly, which is why `Counter` appears
in almost every signature in this library. That is intrusive, and it is the point — the cost
of an operation is part of its contract here, so it is part of its type.

```mermaid
flowchart LR
    A[Algorithm] -->|comparison / move / probe| C[Counter]
    C --> M["GrowthFit.measure(sizes, work)"]
    M --> D["List&lt;Measurement&gt;"]
    D --> F["GrowthFit.classify"]
    F --> V["Growth verdict"]
    V --> T["assertEquals in a JUnit test"]
```

## Three kinds of work, charged separately

| Method | Charged for | Why it is its own category |
|---|---|---|
| `comparison()` | one key comparison | the quantity the `n log n` sorting bound is about |
| `move()` | one element written into a slot | selection sort's whole argument is that it makes `n` of these and `n^2` comparisons |
| `probe()` | a structural step: a pointer hop, a slot probe, a node visit | linked traversal and hash probing do work that is neither of the above |

`total()` sums all three and is what the fitter normally reads. The separation matters when a
claim is about one kind specifically — that counting sort makes *zero* comparisons, or that
selection sort minimises *moves* — and those tests read the individual accessors.

## How the fit works, and what it does not claim

For each candidate growth function `g`, take the constant `c` that best explains the data —
the mean of `ops(n) / g(n)` — and score the candidate by the mean of
`|ops(n) - c*g(n)| / ops(n)`. Lowest score wins.

Two properties are deliberate:

- **Scale-free.** Multiplying every count by 37 changes nothing, because the constant is
  divided out. The fit reports an order and only an order, which is exactly what asymptotic
  notation claims.
- **Deterministic.** It consumes counts, never times.

Three things it does not do:

- It is **not a proof**. It measures the sizes it was given over the inputs it was given. A
  quadratic worst case hiding behind a linear average is a property of the input generator,
  which is why the quicksort test feeds it a sorted array on purpose.
- It **cannot name a class outside its candidate set**. Shell sort is `O(n^(3/2))` and jump
  search is `O(sqrt n)`; neither is a candidate, so those two are asserted negatively —
  "not quadratic", "cost doubles when `n` quadruples" — rather than being forced into a box.
- It is **entitled to disagree at small `n`**. `n/4 + 1000` genuinely is better explained by a
  constant when `n <= 512`. `GrowthFitTest.additiveConstantsDominateSmallSizes` asserts both
  the disagreement and its resolution at larger sizes.

## Layering

```text
dsa.complexity     the instrument: Counter, Growth, Measurement, GrowthFit
      |
      v
dsa.collections    list contract over three representations, stack, ring-buffer queue
dsa.sorting        seven comparison sorts behind one interface; integer sorts beside them
dsa.search         linear, binary, jump, quickselect
dsa.hashing        chaining and open addressing behind one map contract
dsa.trees          BST, AVL, binary heap
dsa.sets           union-find, hash set (delegating to dsa.hashing)
      |
      v
dsa.graphs         adjacency lists; traversal, shortest paths, spanning trees
dsa.strings        pattern search behind one interface, trie
dsa.techniques     memoisation, dynamic programming, greedy, backtracking
dsa.npc            exact, cleverly exact, and approximate solvers for hard problems
```

Nothing below the line depends on anything above it except `dsa.complexity`, and the upper
packages reuse the lower ones rather than reimplementing them: `Dijkstra` and `Prim` take
their priority queue from `dsa.trees.BinaryHeap`, `Kruskal` takes its cycle test from
`dsa.sets.DisjointSet`, and `CountedHashSet` is a thin delegation to `dsa.hashing.IMap`. Each
of those reuses is also an argument in the library's own terms: a set is a map that remembers
nothing, so implementing it twice would be two chances to be wrong instead of one.

## Decisions worth recording

**One interface per algorithm family, with a registry.** `Sorter`, `Search` and
`PatternSearch` each have a static `all()` that the parameterised tests iterate. Adding an
implementation to that list subjects it to every shared test at once, which is the intended
way to add one.

**Lazy deletion instead of an indexed priority queue.** Dijkstra and Prim push a new heap
entry rather than decreasing a key, and discard stale entries on extraction. The heap can
then hold `m` entries rather than `n`, so the bound is `O(m log m)`; since `m < n^2`,
`log m < 2 log n` and the order is unchanged. A constant factor was traded for not having to
build and explain an indexed heap. `TASKS.md` carries the follow-up to measure that trade.

**Failure modes are tests, not warnings.** The suite contains an adversarial hash whose every
key collides, a delete that would orphan entries in a probe run, sorted insertion into an
unbalanced tree, and greedy change-making on `{1, 3, 4}`. A structure whose guarantee is
conditional should be measured on the input that breaks the condition.

**When the measurement contradicts the documentation, the documentation changes.** Two claims
were corrected this way during the build:

- *Repeated heap insertion is `O(n log n)`.* True of the worst case, false of the typical
  one: on shuffled keys it measures linear, because a random key sifts up about one level.
  The class comment now states both, and the suite asserts the linearithmic case on
  descending keys where it genuinely appears.
- *Linear probing is merely slower than double hashing.* With nearly consecutive hashes it is
  worse than that — its total is neither constant per operation nor monotonic in `n`. It is
  excluded from the shared amortised-constant test and has a dedicated one instead, rather
  than the shared assertion being loosened for every implementation.

**Boxed types and free allocation.** `CountedArrayList<Integer>` boxes, `Graph` allocates an
`Edge` record per arc, and `Trie` holds a `HashMap` per node. All three cost real performance
and none of them changes an operation count. Where the trade would change what is being
taught it is documented at the site — the trie's map-versus-array choice, for instance.

## What this library is not

It is not a replacement for `java.util`. The collections here are not thread-safe, not
fail-fast, and not tuned. They are instrumented, which `java.util` is not, and that is the
only axis on which they are better.
