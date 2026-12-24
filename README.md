# bloody-kotlin

A Kotlin/JVM compiler project targeting Kotlin 2.5.0. The first step is to
get [kc](https://github.com/barteo/kotlin-compiler-go) building real Android
apps in Go. Once it passes [Gate 1](docs/PLAN.md), the plan is to translate
the compiler to [Blood](https://github.com/anomalyco/blood) with go2blood.

The [work log](docs/TODO.md) tracks progress. See the [reference results](docs/BASELINES.md)
for known failures and the [build instructions](docs/APPS.md) to reproduce
the app checks or build the pinned Go compiler.

See [NOTICE.md](NOTICE.md) for licenses and upstream credits.
