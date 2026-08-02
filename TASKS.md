# Engineering Tasks

## Completed in the clean-room baseline

- [x] Build the measuring instrument: `Counter`, `Growth`, `Measurement`, `GrowthFit`.
- [x] Calibrate the instrument against sequences whose growth is known by construction,
      including the case where it is entitled to disagree with the asymptotic claim.
- [x] Implement the list contract over an array, a one-way linked list, and a two-way
      cycled list with a sentinel; measure the indexing difference rather than assert it.
- [x] Implement a stack and a ring-buffer queue; show that `n` dequeues stay linear.
- [x] Implement seven comparison sorts behind one interface and enforce each one's
      declared growth, stability, and best case.
- [x] Implement counting and radix sort; assert zero key comparisons for the first.
- [x] Implement linear, binary, and jump search, plus quickselect.
- [x] Implement separate chaining and open addressing with three probe rules, with
      tombstones and a regression test for the delete that orphans entries.
- [x] Implement BST, AVL, and binary heap; measure the degenerate case and the balance.
- [x] Implement union-find with union by rank and path compression.
- [x] Implement graph traversal, three shortest-path algorithms, topological sort, and
      two minimum spanning tree algorithms; cross-check them against each other.
- [x] Implement four string search algorithms and a trie.
- [x] Implement memoisation, dynamic programming, greedy, and backtracking with the
      counterexamples that show where greedy fails.
- [x] Implement exact, meet-in-the-middle, and pseudo-polynomial subset sum; exact,
      Held-Karp, and nearest-neighbour TSP.
- [x] Correct two javadoc claims that the measurements contradicted, in the class
      comments rather than by loosening the assertions.
- [x] Add CI, a visual guide, provenance, and licensing.

## Deliberate next steps

- [ ] Add a red-black tree beside the AVL tree and measure the trade the two make:
      fewer rotations per update against a looser height bound.
- [ ] Add a B-tree and count node accesses rather than comparisons, so the structure
      that exists for external memory is measured on the axis it optimises.
- [ ] Add an indexed priority queue with `decrease-key` and measure it against the lazy
      deletion Dijkstra and Prim currently use, to confirm the constant-factor claim.
- [ ] Add suffix arrays with LCP and compare against the trie on the same corpus.
- [ ] Add a space counter beside the operation counter. Several claims here are about
      memory — merge sort's auxiliary array, Held-Karp's table, the trie's branching —
      and none of them is currently enforced.
- [ ] Add a fitting candidate for `O(n^(3/2))` so shell sort and jump search can be
      asserted positively instead of by exclusion.
- [ ] Add a JMH harness in a separate profile, so the wall-clock story can be told
      where it is genuinely the right instrument, without contaminating the unit tests.
