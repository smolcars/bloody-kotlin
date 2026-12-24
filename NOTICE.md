# Notices

Original work in bloody-kotlin is under the [MIT license](LICENSE).
The following sources retain their own terms. Pins are in the [plan](docs/PLAN.md).

| Material | Source | Terms |
| --- | --- | --- |
| Kotlin compiler code, patches derived from it and its translation to Blood | [kc](https://github.com/barteo/kotlin-compiler-go), its authors and contributors | [Apache License 2.0](licenses/kc/LICENSE) and [third-party notices](licenses/kc/THIRD_PARTY_NOTICES.md), including Kotlin and IntelliJ Platform code in the parser |
| Translated Go standard library code | [Go](https://go.dev/), Copyright 2009 The Go Authors | [BSD 3-Clause](licenses/Go.txt) |
| Translator and runtime | [bloody-tsc](https://github.com/smolcars/bloody-tsc), Copyright (c) 2026 smolcars | [MIT](LICENSE) |

The Go patches record changes to kc before translation. The translator
converts Go to Blood and overlays replace selected library operations.
Adapted library code retains the notices and terms of its source.

The reference compiler, Android apps and their build outputs are separate
test inputs. This project is independent of JetBrains, Go and Blood.
