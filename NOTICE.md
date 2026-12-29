# Notices

Original work in bloody-kotlin is under the [MIT license](LICENSE).
The following sources retain their own terms. Pins are in the [plan](docs/PLAN.md).

| Material | Source | Terms |
| --- | --- | --- |
| Kotlin compiler, package tests, conformance harness and fixtures, and the Gradle hook | [kc](https://github.com/barteo/kotlin-compiler-go), its authors and contributors | [Apache License 2.0](licenses/kc/LICENSE) and [third-party notices](licenses/kc/THIRD_PARTY_NOTICES.md), including Kotlin and IntelliJ Platform code in the parser |
| Decoder of DEFLATE data, adapted from Go's standard library | [Go](https://go.dev/), Copyright 2009 The Go Authors | [BSD 3-Clause](licenses/Go.txt) |
| Tables of characters | [Unicode Character Database](https://www.unicode.org/ucd/) 15.0.0 and 12.1.0, Copyright 1991-2026 Unicode, Inc. | [Unicode License V3](licenses/Unicode.txt) |
| Runtime, host operations, interop tests and logo lettering | [bloody-tsc](https://github.com/smolcars/bloody-tsc), Copyright (c) 2026 smolcars | [MIT](LICENSE) |

The Blood sources are a modified translation. We have since rewritten the
standard library code for this compiler and removed what it didn't use.
See the [original patches](https://github.com/smolcars/bloody-kotlin/tree/bfdb101/patches).
The Go license still applies to `compiler/archive/inflate.blood`. The tables
from Unicode are in `compiler/text/unicode/tables.blood`.

The runtime includes project changes. Each part retains its own terms.

The reference compiler, Android apps and their build outputs are separate
test inputs. This project is independent of JetBrains, Go and Blood.
