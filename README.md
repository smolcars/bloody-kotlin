# bloody-kotlin

A Kotlin/JVM compiler targeting Kotlin 2.5.0. The patched Go compiler
[kc](https://github.com/barteo/kotlin-compiler-go) built noah, Mihon,
Wikipedia and LibreTube. All 5,178 unit tests passed on one executable.
The [Go results](docs/GO.md) describe the compiler checks, the debug
variants and how we ruled out fallback to kotlinc.

The next step is to translate kc to [Blood](https://github.com/anomalyco/blood)
with go2blood. The [plan](docs/PLAN.md#phases-and-exit-checks) defines Gate 2.
The [work log](docs/TODO.md) records what is complete and where to resume.

See the [reference results](docs/BASELINES.md) for known failures and
the [build instructions](docs/APPS.md) to reproduce the app checks or
build the pinned Go compiler.

See [NOTICE.md](NOTICE.md) for licenses and upstream credits.
