# Repository Agent Guide

## Mission

Keep this repository a library in which every complexity claim is enforced by a
measurement. The counted operation is the product; the data structures are the
material it is demonstrated on.

## Non-negotiable rules

- Preserve clean-room provenance. Do not copy source from historical coursework,
  tutorials, team projects, textbooks, or generated code.
- Never commit credentials, databases, personal data, uploaded media, IDE state,
  dependency folders, or build output.
- Every public operation takes a `Counter` and charges itself. An operation that
  does real work without charging for it makes every fit that includes it a lie.
- Charge the same way everywhere: `comparison()` for a key comparison,
  `move()` for an element written into a slot, `probe()` for a structural step.
  A sorter that counts a swap as one move and another that counts it as two
  cannot be compared, which defeats the point of the shared interface.
- Never assert on elapsed time. If a claim cannot be expressed as a count, state
  it in prose and say why it is not tested.
- When a measurement contradicts a javadoc claim, the javadoc is what changes.
  Two claims in this repository were corrected that way and both corrections are
  recorded in the class comments; do not quietly relax an assertion instead.
- Keep the runnable path on the Java standard library. JUnit 5 is test scope.
  A new runtime dependency needs a documented decision in `docs/architecture.md`.
- Add a deterministic test for every structure or algorithm change, including a
  test for the input that breaks it.
- Seed every random generator explicitly. A failing test must fail again on the
  next run and on someone else's machine.

## Required checks

Run from the repository root:

```text
mvn -q compile
mvn test
```

Update `TASKS.md` and `docs/architecture.md` whenever a decision or a supported
behaviour changes.
