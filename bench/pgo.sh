#!/bin/bash
# Whether a build that knows which code is hot is faster. Trains on other programs than it is measured with.
set -x
commit=/work/w/commit; git worktree add -q --detach $commit d77d43722
(cd $commit && python3 tools/build_blood.py) || exit 1
cp /work/w/bin/bloody-kotlin /work/w/kc-plain
cd /work/w/stage/bloody-kotlin
export HOME=/work/w/home BLOOD_JOBS=4 BLOOD_KEEP_SYMS=1 CLANG_MODULE_CACHE_PATH=/work/w/cache/clang
mkdir -p /work/w/prof
time blood build compiler.main --release --lto thin --db .blood --pgo generate=/work/w/prof -o /work/w/kc-train 2>&1 | tail -20
ls -l /work/w/kc-train || exit 0
lib=$KOTLIN_HOME/lib/kotlin-stdlib.jar
cd $GITHUB_WORKSPACE
python3 - <<'P'
import sys
from pathlib import Path
sys.path.insert(0, "tools")
import check_server
t = Path("/work/w/src"); (t / "train").mkdir(parents=True); (t / "g").mkdir()
check_server.program(t / "train", 40)
for i in range(20): (t / "g" / f"G{i}.kt").write_text(Path("bench/generic.kt.in").read_text().replace("{i}", str(i)))
P
export LLVM_PROFILE_FILE=/work/w/prof/%p-%m.profraw
for i in 1 2 3; do /work/w/kc-train -cp $lib -jvm-target 17 -d /work/w/tmp/o /work/w/src/train/*.kt > /dev/null; /work/w/kc-train -cp $lib -jvm-target 17 -d /work/w/tmp/o /work/w/src/g/*.kt > /dev/null; done
n=0; for f in tests/cases/*.kt tests/cases/*/*.kt; do [ -f $f ] && /work/w/kc-train -cp $lib -jvm-target 17 -d /work/w/tmp/o $f > /dev/null 2>&1; n=$((n+1)); [ $n -ge 300 ] && break; done
ls -l /work/w/prof | head; du -sh /work/w/prof
ls /usr/bin/llvm-profdata* /usr/lib/llvm-*/bin/llvm-profdata /work/w/tools/blood/ 2>/dev/null
cd /work/w/stage/bloody-kotlin
use=/work/w/prof
if ls /work/w/prof/*.profraw > /dev/null 2>&1; then
  for p in /usr/lib/llvm-*/bin/llvm-profdata; do $p merge -o /work/w/all.profdata /work/w/prof/*.profraw && use=/work/w/all.profdata; done
fi
time blood build compiler.main --release --lto thin --db .blood --pgo use=$use -o /work/w/kc-pgo 2>&1 | tail -20
ls -l /work/w/kc-pgo || exit 0
time blood build compiler.main --release --lto full --db .blood -o /work/w/kc-full 2>&1 | tail -5
time blood build compiler.main --release --opt s --lto thin --db .blood -o /work/w/kc-small 2>&1 | tail -5
mkdir -p /work/w/kc /work/w/tries; cp /work/w/kc-plain /work/w/tries/kc-plain; for x in pgo full small; do [ -f /work/w/kc-$x ] && cp /work/w/kc-$x /work/w/tries/; done
ls -l /work/w/tries
cd $GITHUB_WORKSPACE
python3 - <<'P'
import sys
from pathlib import Path
sys.path.insert(0, "bench")
import run as b
b.SRC.mkdir(exist_ok=True); b.OUT.mkdir(exist_ok=True)
tries = sorted(Path("/work/w/tries").iterdir(), key=lambda p: p.name != "kc-plain")
b.compare("small", tries, ["-cp", b.STDLIB, *b.write("small", {"Main.kt": 'fun main() = println("hello")\n'})], 9, [])
b.compare("large 251", tries, ["-cp", b.STDLIB, *b.prefixed("large250", 250)], 5, [])
t = (b.ROOT / "bench/generic.kt.in").read_text()
b.compare("generic 100", tries, ["-cp", b.STDLIB, *b.write("generic100", {f"G{i:03}.kt": t.replace("{i}", str(i)) for i in range(100)})], 5, [])
P
exit 0
