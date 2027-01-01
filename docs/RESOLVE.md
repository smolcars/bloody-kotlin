# Call resolution

[compiler/resolve](../compiler/resolve) finds what a call means the way JetBrains' K2 does.
Nothing in the compiler calls it yet. [Issue 1374](https://github.com/smolcars/bloody-kotlin/issues/1374)
has the steps.

## Which K2 file each part follows

The K2 files are under `compiler/fir/resolve/src/org/jetbrains/kotlin/fir/resolve/calls`.

| Part | K2 source |
| --- | --- |
| [groups](../compiler/resolve/groups.blood) | `tower/TowerGroup.kt` |
| [levels](../compiler/resolve/levels.blood) | `tower/TowerLevels.kt`, `tower/TowerLevelHandler.kt` |
| [collector](../compiler/resolve/collector.blood) | `candidate/CandidateCollector.kt`, `CandidateApplicability.kt` in `compiler/resolution.common` |
| [place](../compiler/resolve/place.blood) | What the caller describes: `FirTowerDataContext` and `FirTowerDataElement` in `ImplicitReceiverUtils.kt`, and what the order reads of `candidate/CallInfo.kt`, `candidate/CallKind.kt` and `QualifierReceiver.kt` |

## Tests

`blood test compiler/resolve` runs the package's tests. Where a test has a Kotlin program in
its comment, kotlinc 2.5.0 printed what the comment says. An expectation that comes only
from K2's code is marked `from K2's code, not run`.
