# Visual Guide

![How a complexity claim becomes a failing test](visual-guide.svg)

The upper lane is the whole mechanism: an algorithm charges a counter as it works, the counts
are collected over a doubling series of sizes, the fitter divides out the best constant and
picks the growth function with the lowest mean relative error, and a test asserts the result.
No stopwatch appears anywhere in that chain, which is why the verdict does not change with
the machine.

The lower panel is one case, with the numbers taken from the suite rather than from memory.
Quicksort is run twice on the same already sorted array. With the last element as pivot every
partition is empty on one side, the work quadruples each time the input doubles, and the fit
is `O(n^2)`. With the median of first, middle and last, the same sorted input becomes the best
case, the work slightly more than doubles, and the fit is `O(n log n)`. At `n = 2048` that is
2,096,121 operations against 22,278 — a factor of ninety-four, from one line of difference.

Reproduce it:

```powershell
mvn test -Dtest=SortingTest#pivotRuleDecidesQuicksortsFate
```
