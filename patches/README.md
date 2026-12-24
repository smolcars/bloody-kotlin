# Local kc patches

These changes to the [pinned Apache-2.0 compiler](../NOTICE.md) are
candidates for upstream discussion. Keep them local. Run
`python3 tools/apps/build_go.py` to apply the numbered series in filename
order to a separate checkout. The directory name records the expected
Git tree. Run the checks below from that directory with the
[compiler test prerequisites](../docs/BASELINES.md) available.

## 0001 · Delegated Compose properties

A temporary getter used to select bridges lacked the Compose parameters.
The resulting extra zero-argument getter could call itself. Carry over the
Compose calling convention. Check the existing delegated property and
a second property against JetBrains' JVM signatures on case-sensitive
storage with `go test -count=1 ./internal/driver -run '^TestCompose$'`.
