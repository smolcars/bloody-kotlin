# Notices

Original work in bloody-kotlin is under the [MIT license](LICENSE).
The following sources retain their own terms. Pins are in the [plan](docs/PLAN.md).

| Material | Source | Terms |
| --- | --- | --- |
| Kotlin compiler, package tests, conformance harness and fixtures, and the Gradle hook | [kc](https://github.com/barteo/kotlin-compiler-go), its authors and contributors | [Apache License 2.0](licenses/kc/LICENSE) and [third-party notices](licenses/kc/THIRD_PARTY_NOTICES.md), including Kotlin and IntelliJ Platform code in the parser |
| Translated Go standard library code | [Go](https://go.dev/), Copyright 2009 The Go Authors | [BSD 3-Clause](licenses/Go.txt) |
| Compatibility runtime, library overlays and interop tests | [bloody-tsc](https://github.com/smolcars/bloody-tsc), Copyright (c) 2026 smolcars | [MIT](LICENSE) |

The Blood sources are a modified translation. The last export combined
the compiler, its tests and the conformance harness, and adapted the entry
points and platform detection. See the [original patches](https://github.com/smolcars/bloody-kotlin/tree/bfdb101/patches).
The translated standard library is in `compiler/go`. The same Go license
applies to code and tables adapted from that library in these locations.

- `compiler/archive`, `compiler/byteio`, `compiler/display`, `compiler/failures`,
  `compiler/files`, `compiler/harness/inputs.blood`, `compiler/host`,
  `compiler/numeric`, `compiler/options`, `compiler/parallel`, `compiler/protocol`,
  `compiler/schedule`, `compiler/streams` and `compiler/text`, including
  the Unicode range and case tables.
- `rt/binary`, `rt/clock`, `rt/duration`, `rt/numbers`, `rt/order.blood`,
  `rt/paths`, `rt/pattern`, `rt/quoted`, `rt/scan.blood`, `rt/shared`, `rt/text.blood` and
  `rt/utf8.blood`.

The runtime includes project changes.
The shared tables in
`compiler/gen`, `compiler/anon`, `compiler/typeid` and `compiler/lit` include
data from all three sources. Each part retains its own terms.

The reference compiler, Android apps and their build outputs are separate
test inputs. This project is independent of JetBrains, Go and Blood.
