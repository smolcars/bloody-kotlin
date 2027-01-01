---
name: kotlin-differential-test
description: Compare bloody-kotlin with Kotlin 2.5.0 and a fixed main build, replay a regression or design focused tests for interactions. Use for compiler changes and independent verification.
---

# Compare the same complete programs

Follow AGENTS.md and docs/INDEPENDENCE.md for storage and setup. Pin the JDK, Kotlin 2.5.0, Blood, base and candidate revisions. Build both project compilers with `proof build` in their respective checkouts. Keep separate binaries. Verify which revision produced each.

## Choose the observation

Use the same source bytes, options, library inputs and case IDs for all three runs. Execute in the candidate checkout with the new cases and its freshly built default compiler. Set BASE to the verified absolute path of the older binary and CASE to the case name or file stem. An explicit `--compiler` path skips automatic origin verification in tools/proof/work.blood. Run the comparisons separately and inspect both results, including the expected failure on the base.

```sh
proof compare-cases --compiler "$BASE" "$CASE"
proof compare-cases "$CASE"
```

- Use `// NAMES:` for diagnostic names, order and locations. Run executable controls separately. For interop, put library files under `// FILE: lib/...` and inspect each compiler pairing. See tools/proof/compare_cases.blood.
- Make a wrong choice observable. Print which overload ran, the value, state changes and exception order where relevant. Exercise inferred types with a distinguishing use.
- Cross the changed rule with a nearby feature in the same expression. For labeled returns, put a builder inside a returned branch used in a range test. Independent builder and return suites miss this interaction.

## Extend the focused check

Pick the applicable family. For example, for builders use the fixed seed, then replay the exact reported statement. Replace the sample statement with the failing one.

```sh
proof compare-generated --base "$BASE" --seed 1 --count 0 --trees 0 --builders 400
proof compare-generated --base "$BASE" 'builder: if (b) { removeAt(0) } else { 1 }'
```

Other families include `--calls`, `--nulls`, `--casts`, `--reads`, `--removes`, `--returns` and `--overloads`. Reads do not exercise assignments. Use `proof compare-broken` for eligible invalid mutations. Run `proof compare-generated --replay --base "$BASE"` for complete interaction cases in `tests/generated/Regressions.kt`. Preserve the whole reproducer as a new `// CASE: run NAME` or `// CASE: reject NAME` section with its own `fun main()`. Generated refusal alone does not prove diagnostic parity.

## Judge each input

- Candidate agrees with Kotlin — fixed or still correct.
- Candidate repeats the exact base mismatch — record the existing gap. If it is the requested fix, the task remains incomplete.
- Base and candidate both refuse a program that Kotlin accepts, or the candidate refuses one that Kotlin refuses and neither base nor candidate reports Kotlin's error — record the existing gap, even when their errors differ or the base accepted it.
- Candidate introduces a difference or changes an existing wrong result in any other way — block. Improvements elsewhere cannot cancel it.
- Missing input, skipped required check, stale build, runtime hang or inconsistent repeat — withhold a passing verdict and isolate the cause. A replay can prove a crash or compiler timeout fixed when only the base fails that way and the candidate agrees with Kotlin.

Keep the whole program when reducing. If Kotlin and base reject it and the candidate accepts it, block even when the base rejected a different line. Save the input, seed, revisions, observed results and replay command. Keep private logs out of reports.
